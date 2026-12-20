package org.wastingnotime.catcare

import android.app.Application
import android.net.Uri
import android.os.Bundle
import androidx.core.content.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * UI snapshots are immutable; SQLite work stays off the UI thread. Drafts survive process
 * recreation.
 */
data class CareSnapshot(
    val cats: List<CareStore.Cat> = emptyList(),
    val tasks: List<CareStore.Task> = emptyList(),
    val history: Map<String, List<CareStore.History>> = emptyMap(),
    val comments: Map<String, List<CareStore.Comment>> = emptyMap(),
    val summaries: Map<String, CareStore.CatSummary> = emptyMap(),
    val loaded: Boolean = false,
    // Transient cause of this refreshed snapshot; never persisted or replayed on loading.
    val completedTaskId: String? = null,
)

data class CareMessage(
    val resource: Int,
    val arguments: List<String> = emptyList(),
    val nextDue: String? = null,
    val completion: CareCompletion? = null,
)

data class CareCompletion(val taskId: String, val coat: String)

class CareViewModel(
    application: Application,
    private val saved: SavedStateHandle,
    private val service: CareService,
) : AndroidViewModel(application) {
    private val preferences = application.getSharedPreferences("MainActivity", 0)
    private val mutableSnapshot = MutableStateFlow(CareSnapshot())
    val snapshot = mutableSnapshot.asStateFlow()
    val screen = saved.getStateFlow("screen", "today")
    val selected = saved.getStateFlow("selected", preferences.getString("cat", null).orEmpty())
    val draft = saved.getStateFlow("draft", Bundle())
    val discardPrompt = saved.getStateFlow("discardPrompt", false)
    val reminderPrompt = saved.getStateFlow("reminderPrompt", false)
    val restoreBackupSetup = saved.getStateFlow("restoreBackupSetup", false)
    private var recordReactionEntry: String? = null

    internal fun consumeRecordReaction(entryId: String): Boolean {
        if (recordReactionEntry != entryId) return false
        recordReactionEntry = null
        return true
    }

    private var completionReactionTask: String? = null

    internal fun consumeCompletionReaction(taskId: String): Boolean {
        if (completionReactionTask != taskId) return false
        completionReactionTask = null
        return true
    }

    val entryId = saved.getStateFlow("entryId", "")
    val errorField = saved.getStateFlow("errorField", "")
    private val mutableBusy = MutableStateFlow(false)
    val busy = mutableBusy.asStateFlow()
    private val mutableError = MutableStateFlow<Int?>(null)
    val error = mutableError.asStateFlow()
    private val mutableMessage = MutableStateFlow<CareMessage?>(null)
    val message = mutableMessage.asStateFlow()
    private val mutableReveal = MutableStateFlow<String?>(null)
    val reveal = mutableReveal.asStateFlow()

    init {
        runAction { withContext(Dispatchers.IO) { reload() } }
    }

    @Volatile private var pendingBloom: Int? = null

    internal fun takeBloom(stage: Int): Boolean {
        if (pendingBloom != stage) return false
        pendingBloom = null
        return true
    }

    private fun reload(completedTaskId: String? = null, careSaved: Boolean = false) {
        val data = service.snapshot()
        if (careSaved) {
            val zone = java.time.ZoneId.systemDefault()
            val stage = plantStage(data.history, zone)
            if (stage > plantStage(snapshot.value.history, zone)) pendingBloom = stage
        }
        mutableSnapshot.value = CareSnapshot(
            data.cats,
            data.tasks,
            data.history,
            data.comments,
            data.summaries,
            true,
            completedTaskId,
        )
        CareReminders.sync(getApplication())
        val backups = CareBackups(getApplication())
        runCatching { backups.ensureScheduled() }
            .onFailure { backups.preferences.edit().putBoolean("failed", true).apply() }
    }

    private fun runAction(waitForCurrent: Boolean = false, action: suspend () -> Unit) {
        if (mutableBusy.value) {
            // Picker results can arrive while the activity is still reloading on resume.
            if (waitForCurrent)
                viewModelScope.launch {
                    busy.first { !it }
                    runAction(waitForCurrent, action)
                }
            return
        }
        mutableBusy.value = true
        mutableError.value = null
        viewModelScope.launch {
            try {
                action()
                val cats = mutableSnapshot.value.cats
                if (cats.none { it.id == selected.value })
                    selectCat(cats.firstOrNull()?.id.orEmpty())
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (error: Exception) {
                saved["errorField"] =
                    if (error is CareValidation)
                        when (error.issue) {
                            CareIssue.NAME -> "name"
                            CareIssue.TITLE -> "title"
                            CareIssue.DESCRIPTION,
                            CareIssue.COMMENT -> "description"
                            CareIssue.CAT -> "cat"
                            CareIssue.ADOPTION -> "adoption"
                            CareIssue.RECURRENCE -> "interval"
                            CareIssue.TIME,
                            CareIssue.DST -> "dueTime"
                            CareIssue.DATE,
                            CareIssue.DATETIME,
                            CareIssue.RECURRENCE_DATE,
                            CareIssue.DEFER,
                            CareIssue.OCCURRENCE -> "dueDate"
                            else -> ""
                        }
                    else ""
                mutableError.value =
                    if (error is CareValidation) issueLabel(error.issue) else R.string.error_storage
            } finally {
                mutableBusy.value = false
                consumeNotification()
            }
        }
    }

    fun retry() = runAction { withContext(Dispatchers.IO) { reload() } }

    fun navigate(route: String) {
        if (route == screen.value) return
        if (route != "entry") recordReactionEntry = null
        saved["restoreBackupSetup"] = false
        if (route in listOf("today", "cats", "notes", "history")) {
            saved["backStack"] = arrayListOf<String>()
        } else {
            saved["backStack"] =
                ArrayList(saved.get<ArrayList<String>>("backStack").orEmpty() + screen.value)
        }
        saved["screen"] = route
        clearError()
    }

    fun back() {
        recordReactionEntry = null
        saved["restoreBackupSetup"] = false
        val stack = saved.get<ArrayList<String>>("backStack").orEmpty()
        saved["screen"] = stack.lastOrNull() ?: "today"
        saved["backStack"] = ArrayList(stack.dropLast(1))
        clearError()
    }

    fun openHistoryEntry(id: String) {
        if (recordReactionEntry != id) recordReactionEntry = null
        saved["entryId"] = id
        navigate("entry")
    }

    fun dismissReminderPrompt() {
        saved["reminderPrompt"] = false
    }

    fun openNotificationTask(id: String) {
        // Queue until initial data is loaded; never replace an unfinished editor.
        saved["notificationTask"] = id
        consumeNotification()
    }

    private fun consumeNotification() {
        val id = saved.get<String>("notificationTask") ?: return
        if (!snapshot.value.loaded || !draft.value.isEmpty || busy.value) return
        saved["notificationTask"] = null
        navigate("today")
        if (snapshot.value.tasks.any { it.id == id && it.state == "planned" })
            openEditor("actions", id)
        else mutableMessage.value = CareMessage(R.string.task_no_longer_pending)
    }

    fun selectCat(id: String) {
        saved["selected"] = id
        preferences.edit { putString("cat", id) }
    }

    fun clearError() {
        mutableError.value = null
        saved["errorField"] = ""
    }

    fun clearMessage(expected: CareMessage) {
        mutableMessage.compareAndSet(expected, null)
    }

    fun clearReveal() {
        mutableReveal.value = null
    }

    fun field(key: String, value: String) {
        saved["draft"] = Bundle(draft.value).apply {
            putString(key, value)
            if (getString("kind") == "task") {
                if (key == "title") putBoolean("titleCustomized", true)
                if (key == "category" && !getBoolean("titleCustomized", true)) {
                    putString("title", suggestedCareTitle(value))
                }
            }
        }
        clearError()
    }

    fun requestCloseEditor() {
        if (busy.value) return
        val baseline = saved.get<Bundle>("draftBaseline")
        val current = draft.value
        val editable =
            current.getString("kind") in listOf("cat", "task", "record", "observation", "comment", "defer")
        @Suppress("DEPRECATION")
        val changed =
            baseline != null &&
                (baseline.keySet() + current.keySet()).any { baseline.get(it) != current.get(it) }
        if (editable && changed) saved["discardPrompt"] = true else closeEditor()
    }

    fun keepEditing() {
        saved["discardPrompt"] = false
    }

    fun closeEditor() {
        if (!busy.value) {
            if (draft.value.getString("kind") == "restore") discardRestore()
            saved["draft"] = Bundle()
            saved["draftBaseline"] = null
            saved["discardPrompt"] = false
            clearError()
            consumeNotification()
        }
    }

    private fun suggestedCareTitle(category: String): String =
        AppLanguage.context(getApplication()).getString(
            if (categoryLabel(category) == R.string.category_other) R.string.care_title_other
            else categoryLabel(category)
        )

    fun openEditor(kind: String, target: String? = null, catId: String? = null) {
        val state = snapshot.value
        val task = state.tasks.find { it.id == target }
        val cat = state.cats.find { it.id == target }
        saved["draft"] =
            Bundle().apply {
                putString("kind", kind)
                putString("target", target)
                if (kind == "cat") {
                    putString("name", cat?.name.orEmpty())
                    putString("birth", cat?.birth.orEmpty())
                    putString("adoption", cat?.adoption.orEmpty())
                    putString("coat", cat?.coat ?: "gray")
                }
                if (kind in listOf("task", "defer", "actions", "complete", "cancel")) {
                    putString(
                        "cat",
                        task?.catId ?: catId ?: state.cats.singleOrNull()?.id.orEmpty(),
                    )
                    putString("title", task?.title ?: suggestedCareTitle(Categories.first()))
                    putBoolean("titleCustomized", task != null)
                    putString("category", task?.category ?: Categories.first())
                    val scheduled =
                        task
                            ?.due
                            ?.takeIf { it.isNotEmpty() }
                            ?.let {
                                ZonedDateTime.parse(it).withZoneSameInstant(ZoneId.systemDefault())
                            }
                    putString("dueDate", scheduled?.toLocalDate()?.toString().orEmpty())
                    putString("dueTime", scheduled?.toLocalTime()?.toString().orEmpty())
                    putString("zone", ZoneId.systemDefault().id)
                    putString(
                        "repeatMode",
                        if ((task?.months ?: 0) > 0) "months"
                        else if ((task?.days ?: 0) > 0) "days" else "none",
                    )
                    putString(
                        "interval",
                        when {
                            (task?.months ?: 0) > 0 -> task!!.months
                            (task?.days ?: 0) > 0 -> task!!.days
                            else -> 1
                        }.toString(),
                    )
                    putInt("version", task?.version ?: 0)
                    if (kind == "defer") {
                        putString("dueDate", "")
                        putString("dueTime", "")
                    }
                }
                if (kind in listOf("record", "observation")) {
                    putString("cat", catId ?: selected.value)
                    putString("type", "observation")
                    val moment = ZonedDateTime.now().withSecond(0).withNano(0)
                    putString("dueDate", moment.toLocalDate().toString())
                    putString("dueTime", moment.toLocalTime().toString())
                    putString("zone", moment.zone.id)
                }
            }
        saved["draftBaseline"] = Bundle(draft.value)
        saved["discardPrompt"] = false
        clearError()
    }

    fun saveEditor() {
        val values = Bundle(draft.value)
        fun value(key: String) = values.getString(key).orEmpty()
        runAction {
            val command = CareEdit(
                kind = CareEditKind.valueOf(value("kind").uppercase()),
                target = values.getString("target"),
                version = values.getInt("version"),
                adoption = value("adoption"),
                birth = value("birth"),
                cat = value("cat"),
                category = value("category"),
                coat = value("coat"),
                description = value("description"),
                dueDate = value("dueDate"),
                dueTime = value("dueTime"),
                interval = value("interval"),
                name = value("name"),
                repeatMode = value("repeatMode"),
                title = value("title"),
                type = value("type"),
                zone = value("zone"),
            )
            val result = withContext(Dispatchers.IO) { service.save(command) }
            // A committed mutation must not be resubmitted if refreshing the UI fails.
            saved["draft"] = Bundle()
            saved["draftBaseline"] = null
            if (value("kind") == "delete") pendingBloom = null
            val targetTask = snapshot.value.tasks.find { it.id == values.getString("target") }
            val cat = snapshot.value.cats.find { it.id == (targetTask?.catId ?: value("cat")) }
            val catName = cat?.name.orEmpty()
            val completion = if (value("kind") == "complete" && targetTask != null && cat != null) {
                completionReactionTask = targetTask.id
                CareCompletion(targetTask.id, cat.coat)
            } else null
            mutableMessage.value = when (value("kind")) {
                "delete" -> CareMessage(R.string.message_deleted)
                "complete" -> CareMessage(R.string.message_completed, listOf(catName), result, completion)
                "record", "observation" -> CareMessage(R.string.message_note_saved, listOf(catName))
                else -> CareMessage(R.string.message_saved)
            }
            withContext(Dispatchers.IO) {
                reload(
                    if (value("kind") == "complete") values.getString("target") else null,
                    careSaved = value("kind") in listOf("complete", "record", "observation"),
                )
            }
            when (value("kind")) {
                "cat" -> {
                    selectCat(result.orEmpty())
                    navigate("cats")
                    mutableReveal.value = result
                }
                "record", "observation" -> {
                    selectCat(value("cat"))
                    if (StorybookMoment.forRecord(value("type")) != null) {
                        recordReactionEntry = result
                    }
                    openHistoryEntry(result!!)
                }
                "comment" -> {
                    snapshot.value.history.values
                        .flatten()
                        .find { it.id == result }
                        ?.let { selectCat(it.catId) }
                    if (screen.value != "entry") openHistoryEntry(result!!)
                }
                "task" -> {
                    val prefs = CareReminders.preferences(getApplication())
                    if (
                        value("dueDate").isNotEmpty() &&
                            !prefs.getBoolean("setupOffered", false) &&
                            (!prefs.getBoolean("enabled", true) ||
                                !CareReminders.allowed(getApplication()))
                    ) {
                        prefs.edit { putBoolean("setupOffered", true) }
                        saved["reminderPrompt"] = true
                    }
                }
            }
        }
    }

    fun prepareExport(cat: String?) {
        saved["exportScope"] = cat ?: "*"
    }

    fun export(uri: Uri?) {
        // A document result may arrive before the restored activity finishes loading SQLite.
        if (uri != null && busy.value) {
            viewModelScope.launch {
                busy.first { !it }
                export(uri)
            }
            return
        }
        val scope = saved.get<String>("exportScope")
        saved["exportScope"] = null
        if (uri == null) return
        if (scope == null) {
            mutableError.value = R.string.error_export_scope
            return
        }
        runAction {
            try {
                withContext(Dispatchers.IO) {
                    val bytes =
                        service.export(scope.takeUnless { it == "*" }).toByteArray(Charsets.UTF_8)
                    requireNotNull(
                            getApplication<Application>()
                                .contentResolver
                                .openOutputStream(uri, "wt")
                        )
                        .use { it.write(bytes) }
                }
                mutableMessage.value = CareMessage(R.string.message_exported)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableError.value = R.string.error_export
            }
        }
    }

    fun configureBackup(uri: Uri?) {
        if (uri == null) return
        backupAction(R.string.backup_saved, waitForCurrent = true) {
            val backups = CareBackups(getApplication())
            backups.configure(uri)
            backups.write()
        }
    }

    fun backupNow() = backupAction(R.string.backup_saved) { CareBackups(getApplication()).write() }

    fun disableBackup() = backupAction { CareBackups(getApplication()).disable() }

    private fun backupAction(
        success: Int = R.string.backup_updated,
        waitForCurrent: Boolean = false,
        action: () -> Unit,
    ) =
        runAction(waitForCurrent) {
            try {
                withContext(Dispatchers.IO) { action() }
                saved["restoreBackupSetup"] = false
                mutableMessage.value = CareMessage(success)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableError.value = R.string.backup_error
            }
        }

    fun prepareRestore(uri: Uri?) {
        if (uri == null) return
        runAction(waitForCurrent = true) {
            try {
                val preview =
                    withContext(Dispatchers.IO) {
                        val bytes =
                            requireNotNull(
                                    getApplication<Application>()
                                        .contentResolver
                                        .openInputStream(uri)
                                )
                                .use {
                                    val output = java.io.ByteArrayOutputStream()
                                    val buffer = ByteArray(8192)
                                    while (true) {
                                        val count = it.read(buffer)
                                        if (count < 0) break
                                        require(
                                            output.size() + count <= CareBackupDocument.MAX_BYTES
                                        )
                                        output.write(buffer, 0, count)
                                    }
                                    output.toByteArray()
                                }
                        require(bytes.size <= CareBackupDocument.MAX_BYTES)
                        val text = bytes.toString(Charsets.UTF_8)
                        val backup = CareBackupDocument.parse(text)
                        val file =
                            java.io.File.createTempFile(
                                "restore-",
                                ".json",
                                getApplication<Application>().cacheDir,
                            )
                        try {
                            file.writeText(text)
                        } catch (error: Exception) {
                            file.delete()
                            throw error
                        }
                        file.absolutePath to
                            Bundle().apply {
                                putString("kind", "restore")
                                putInt("cats", backup.count("cats"))
                                putInt("tasks", backup.count("tasks"))
                                putInt("history", backup.count("history"))
                                putInt("comments", backup.count("observation_comments"))
                            }
                    }
                discardRestore()
                saved["restoreFile"] = preview.first
                saved["draft"] = preview.second
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                mutableError.value = R.string.restore_error
            }
        }
    }

    fun restoreBackup() = runAction {
        try {
            withContext(Dispatchers.IO) {
                val file = java.io.File(requireNotNull(saved.get<String>("restoreFile")))
                service.restore(file.readText())
            }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            mutableError.value = R.string.restore_error
            return@runAction
        }
        // Replacement committed: close confirmation before refreshing to prevent resubmission.
        pendingBloom = null
        discardRestore()
        saved["draft"] = Bundle()
        saved["selected"] = ""
        val backupsEnabled = withContext(Dispatchers.IO) { CareBackups(getApplication()).status().enabled }
        if (backupsEnabled) {
            saved["restoreBackupSetup"] = false
            mutableMessage.value = CareMessage(R.string.restore_success)
        } else {
            navigate("data")
            saved["restoreBackupSetup"] = true
        }
        withContext(Dispatchers.IO) { reload() }
    }

    private fun discardRestore() {
        saved.get<String>("restoreFile")?.let { java.io.File(it).delete() }
        saved["restoreFile"] = null
    }

    override fun onCleared() {
        service.close()
    }
}
