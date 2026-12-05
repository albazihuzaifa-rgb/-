# Project status

This archive is an initial build-oriented implementation, not a claim of production completeness.

Implemented in this archive:
- Native Kotlin Android project structure and Compose UI.
- Three visual palettes.
- Solar-based prayer time calculation baseline with Karachi-style angles and Hanafi Asr.
- Basic notification alarm receiver and scheduling entry point.
- Glance home-screen widget receiver.
- Boot/time-change receiver.
- GitHub Actions workflow for debug APK and release AAB task.
- Custom geometric launcher icon without crescent, star, or mosque.
- Audio licensing record template.

Not yet implemented or verified:
- All 14 complete translations.
- Global country/city database, country flags for all countries, GPS/manual selection UI.
- All named prayer calculation methods and high-latitude rules.
- Full persistent preferences and robust next-day alarm rescheduling.
- Complete responsive small/medium/large widget variants and widget refresh orchestration.
- User-import MP3/OGG playback and bundled licensed Adhan.
- Release signing and Play Store validation.
- Actual Gradle build and device testing.

Do not publish or rely on prayer times until validated against trusted local timetables.
