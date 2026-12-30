# Cat Care documentation

The [repository README](../README.md) maps the Android app, public site, local
web/API demo, and domain simulation.

## Current references

- **Android** — See the [build and behavior guide](../apps/mobile/README.md),
  [technology stack](../apps/mobile/docs/technology-stack.md), and
  [privacy policy](privacy-policy.md). The [mobile contract](../contracts/mobile.md)
  covers storage and backups. Use the app guide and source for current navigation
  and SDK requirements.
- **Public site** — See the [site guide](../apps/site/README.md) for bilingual
  pages, walkthrough assets, preview, and deployment.
- **Local web and API** — See the [runtime guide](../sandboxes/runtime/README.md),
  [API contract](../contracts/api/cat-care-v1.md), and
  [web-to-API mapping](../apps/web/contracts/api-mapping.md).
- **Domain simulation** — See the [simulation guide](../sandboxes/simulation/README.md)
  and [model 0.1.0 release decision](../work/changes/model-release-2026-09-01/release_decision.md).

## Architecture decisions

These records describe decisions at the time they were made. Later decisions and
the current references above describe how those choices evolved.

- [0001 · Owner MVP and service boundaries](adr/0001-owner-mvp.md)
- [0002 · Offline Android owner app](adr/0002-offline-owner-android.md)
- [0003 · Kotlin and Compose](adr/0003-kotlin-compose-android.md)
- [0004 · Android navigation and user-selected backups](adr/0004-mobile-navigation-and-backups.md)
- [0005 · Daily care and card interactions](adr/0005-daily-care-ux.md)
- [0006 · Android application identity](adr/0006-wnt-android-identity.md)

## Design, assessments, and evidence

- [Android visual style](design/android-visual-style.md) and
  [care card creation](design/care-editor.md) describe established design choices.
- The [microinteractions review](design/microinteractions-proposal.md) records
  the implemented increments and the proposals still under consideration.
- The [WNT-145 assessment](assessment/wnt-145-production-gaps.md) records the
  October 2026 web/API baseline and its production gates.
- [Run records](../runs/) hold dated build, device, and delivery evidence.
