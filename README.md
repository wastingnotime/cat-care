# Cat Care

Cat Care helps you plan everyday care and keep a history for your cats. The
Android app works offline without an account. It keeps records, recurring care,
reminders, and notes on your device, with export and backup restore through
Android’s file picker. Illustrated scenes and the Memory Book are part of the app.

- [Get Cat Care on Google Play](https://play.google.com/store/apps/details?id=org.wastingnotime.catcare)
- Watch the walkthrough in [English](https://wastingnotime.org/cat-care/) or [Brazilian Portuguese](https://wastingnotime.org/cat-care/pt-br/).
- [Move your records from Cat Care Deluxe](apps/mobile/README.md#moving-from-cat-care-deluxe) or read the [Android privacy policy](docs/privacy-policy.md).

## What’s in this repository

| Surface | What it does | Start here |
| --- | --- | --- |
| Android app | Kotlin, Jetpack Compose, and SQLite. The owner manages care, records, and backups on the device. | [Build and test Android](apps/mobile/README.md) |
| Public site | Bilingual landing pages, app walkthroughs, and privacy pages served by a Cloudflare Worker. | [Build and preview the site](apps/site/README.md) |
| Local web and API demo | A SolidStart client and Go API for trying owner and assigned-veterinarian workflows with fixture accounts. Data lives in memory and resets when the API restarts. | [Run the demo](sandboxes/runtime/README.md) · [Web source guide](apps/web/README.md) · [API source guide](apps/api/README.md) |
| Domain simulation | A deterministic Python model for testing care states, transitions, and timelines. The released model informs the local prototype. | [Run the simulation](sandboxes/simulation/README.md) |

## Developer quick start

- **Android** — Run `make mobile-apk` with JDK 21 and Android SDK Platform 36 installed. The [Android build guide](apps/mobile/README.md#build-and-install) covers SDK setup and installation.
- **Public site** — Run `npm ci` and `npm run build` from the repository root.
- **Local web and API demo** — Run `make dev` from the repository root, then open [the local web client](http://127.0.0.1:5173). See [runtime setup and demo accounts](sandboxes/runtime/README.md).

Android runs independently of the web/API prototype. The [documentation index](docs/README.md) links to design notes, architecture decisions, contracts, and delivery evidence.
