# Prayer Clock

Native Android starter project for a premium prayer clock.

## Important status disclosure

This ZIP contains an initial functional project scaffold, not a fully verified production release. The current implementation includes a compact offline solar calculation baseline, Compose clock UI, a Glance widget receiver, a basic notification alarm receiver, and a GitHub Actions workflow.

Before religious or production use, validate prayer calculations against authoritative local timetables for each region and calculation method. The current calculator implements Karachi-style 18° Fajr / 18° Isha and Hanafi Asr as a baseline; it does not yet implement every listed global method, high-latitude rule, or full city database.

The starter app currently uses Batkhela coordinates (34.62, 71.97) and Pakistan flag as initial sample settings. Replace this with persisted GPS/manual location selection before public release. The widget currently uses the same starter coordinates.

No Adhan recording is bundled. The notification uses the device's default alarm sound. Add only an audio file whose license permits redistribution and document its author, source URL, license name, and license URL in `AUDIO_LICENSES.md`.

## Build

Open this folder in Android Studio, or push its contents to GitHub and run the workflow in Actions.

The workflow builds a debug APK and release AAB. Release signing is not configured in this initial scaffold. Configure a secure signing setup before Play Store release.

## Permissions

- Location: optional, for future automatic location selection.
- Notifications: prayer alerts on Android 13+.
- Exact alarms: precise prayer notifications where Android permits.
- Boot completed: alarm restoration receiver.
- Vibration: optional alert feedback.

## Themes

The UI includes three color palettes: Midnight Platinum, Royal Champagne Gold, and Deep Ocean Blue.

## Known limitations to resolve before production

- Persist location, alarm toggles, and themes using DataStore.
- Schedule tomorrow's alarms and reschedule after every alarm.
- Add full GPS/manual city search and country flag dataset.
- Add complete 14-language translations.
- Complete small/medium/large adaptive widget layouts and refresh strategy.
- Add full calculation methods and high-latitude rules.
- Add user-imported MP3/OGG playback and license-verified bundled Adhan.
- Add release signing via GitHub Secrets.
- Run an actual Android build and device tests.
