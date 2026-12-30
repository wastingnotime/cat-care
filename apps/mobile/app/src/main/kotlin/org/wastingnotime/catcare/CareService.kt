package org.wastingnotime.catcare

import android.content.Context
import java.time.Instant
import java.time.ZoneId

enum class CareEditKind { CAT, TASK, RECORD, OBSERVATION, COMMENT, DEFER, COMPLETE, CANCEL, DELETE }

data class CareData(
    val cats: List<CareStore.Cat>,
    val tasks: List<CareStore.Task>,
    val history: Map<String, List<CareStore.History>>,
    val comments: Map<String, List<CareStore.Comment>>,
    val summaries: Map<String, CareStore.CatSummary>,
)

data class CareEdit(
    val kind: CareEditKind,
    val target: String?,
    val version: Int,
    val adoption: String,
    val birth: String,
    val cat: String,
    val category: String,
    val coat: String,
    val description: String,
    val dueDate: String,
    val dueTime: String,
    val interval: String,
    val name: String,
    val repeatMode: String,
    val title: String,
    val type: String,
    val zone: String,
)

class CareService(context: Context) : AutoCloseable {
    private val store = CareStore(context)

    fun snapshot(now: Instant = Instant.now()): CareData {
        val cats = store.cats()
        val history = cats.associate { it.id to store.history(it.id) }
        return CareData(
            cats,
            store.tasks(null),
            history,
            history.values.flatten().associate { it.id to store.comments(it.id) },
            cats.associate { it.id to store.summary(it.id, now) },
        )
    }

    fun export(catId: String?) = store.export(catId)
    fun restore(text: String) = store.restore(text)
    override fun close() = store.close()

    fun save(command: CareEdit): String? {
        fun interval(unit: String): Int {
            if (command.repeatMode != unit) return 0
            val number = command.interval.toIntOrNull()
            careRequire(number != null && number > 0, CareIssue.RECURRENCE)
            return number!!
        }
        fun scheduled() =
            CareRules.due(command.dueDate, command.dueTime, ZoneId.of(command.zone))
        val target = command.target
        val task =
            target
                ?.let { id -> store.tasks(null).find { it.id == id } }
                ?.copy(version = command.version)
        fun requireTask() = task ?: throw CareValidation(CareIssue.TASK_MISSING)
        fun chosenCat(): String = CareRules.required(command.cat, CareIssue.CAT)
        return when (command.kind) {
            CareEditKind.CAT ->
                store.saveCat(
                    target,
                    command.name,
                    command.birth,
                    command.adoption,
                    command.coat,
                )
            CareEditKind.TASK -> {
                careRequire(target == null || task != null, CareIssue.TASK_MISSING)
                store.saveTask(
                    chosenCat(),
                    task,
                    command.title,
                    command.category,
                    scheduled(),
                    interval("days"),
                    interval("months"),
                    if (task != null && scheduled() == task.due) task.zone
                    else command.zone,
                )
                null
            }
            CareEditKind.RECORD, CareEditKind.OBSERVATION -> {
                store.record(
                    chosenCat(),
                    command.type,
                    command.description,
                    CareRules.occurrence(
                        command.dueDate,
                        command.dueTime,
                        ZoneId.of(command.zone),
                        Instant.now(),
                    ),
                )
            }
            CareEditKind.COMMENT -> {
                store.comment(requireNotNull(target), command.description)
                target
            }
            CareEditKind.DEFER -> {
                store.transition(requireTask(), "deferred", scheduled())
                null
            }
            CareEditKind.COMPLETE -> {
                val completed = requireTask()
                store.transition(completed, "completed", "")
                CareRules.successor(completed.due, completed.days, completed.months, ZoneId.of(completed.zone))
            }
            CareEditKind.CANCEL -> {
                store.transition(requireTask(), "cancelled", "")
                null
            }
            CareEditKind.DELETE -> {
                store.delete(target)
                null
            }
        }
    }
}
