# WildTrack for Android

A native Android app (Kotlin + Jetpack Compose) for **WildTrack**: the animals that have really
been recorded in South Korea, with photos, sounds, the best months to see them and where they live.

It uses the same PHP API as the website ([wildtrack-lq88.onrender.com](https://wildtrack-lq88.onrender.com)),
which gets its data from [GBIF](https://www.gbif.org) and Wikipedia.

## Status

| Part | State |
|---|---|
| Encyclopedia: 12 animal groups | ✅ first version |
| Group: most-recorded animals with photos | ✅ first version |
| Animal: photos, IUCN status, sound, description, classification, month chart | ✅ first version |
| Search: English, scientific and Korean names, works offline | ✅ first version |
| Map: sightings near a place, radius, groups, coloured pins (osmdroid) | ✅ first version |
| "See on the map" for one animal, "Near me" location | ✅ first version |
| Saved animals (♥) and offline copies of everything seen | ✅ first version |

## Tech

- Kotlin, Jetpack Compose, Material 3, Navigation Compose
- MVVM: ViewModels + a repository
- Retrofit, OkHttp and kotlinx.serialization for the WildTrack API
- Coil for photos, Android MediaPlayer for sounds

## Run it

1. Open this folder in Android Studio.
2. Press **Run ▶** (emulator or a phone with USB debugging).

The API address is `API_BASE_URL` in `app/build.gradle.kts`. To use the website running in XAMPP on
your PC from the emulator, set it to `http://10.0.2.2/CAPR-F2026-WildlifeTracker/public/api/`.

The free server sleeps when nobody uses it, so the first request can take up to a minute.

## Credits

Animal records, photos and sounds: GBIF.org and its data publishers (mostly iNaturalist).
Descriptions: Wikipedia (CC BY-SA). Photos and sounds belong to their authors under their licences.

Font: [Inter](https://rsms.me/inter/) by Rasmus Andersson (SIL Open Font License 1.1), the same font as the website.
