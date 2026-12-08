# Chirp

Identify bird sounds in real time, on the Light Phone III.

A fork of [woheller69/whoBIRD](https://github.com/woheller69/whoBIRD), restyled to look native on
the LP3. The bird identification itself is unchanged from upstream: on-device BirdNET, over 6,000
species worldwide, no internet needed once the model is downloaded.

| Identified | Collection | Settings |
|---|---|---|
| ![Identified](docs/screenshots/identified.png) | ![Collection](docs/screenshots/collection.png) | ![Settings](docs/screenshots/settings.png) |

## What this fork changes

- Every screen uses [Light's `sdk:ui`](https://github.com/lightphone/light-sdk) components, pinned
  as a git submodule under `light-sdk/`. Black and white, grid-based, low motion.
- Each identified bird's colour photo is the one deliberate accent against the monochrome UI.
- The observation history becomes **Collection**: a full-bleed photo grid with per-entry detail
  and delete.
- Settings are trimmed to what matters on a single dedicated phone. Audio source, high-pass
  filter, Bluetooth, spectrogram, notification sound, high-contrast theme and weighted meta model
  are gone.

Installs alongside the original whoBIRD rather than replacing it: the application id is
`org.woheller69.whobird.chirp`.

## Install

Download the APK from [Releases](../../releases):

```sh
adb install Chirp-v1.0.2.apk
```

Coming from 1.0.0 or 1.0.1? Uninstall it first (`adb uninstall org.woheller69.whobird.chirp`):
those two were signed with different keys, so nothing installs over them. From 1.0.2 on, updates
install in place.

On first start it downloads the BirdNET model (~39 MB), then begins listening.

## Settings

**Location**: search a place by name, or use GPS. Used to weight how likely a species is where you
are. Long-press to switch back to automatic GPS.

**Threshold**: minimum confidence before a detection is logged. Lower catches more borderline
calls, at the cost of more false positives.

**Save recordings**: keeps the audio clip for each detection so it can be replayed from
Collection. Files go to the Music directory and are never deleted automatically; clear them from
the "Recordings" row in Settings.

**Colour photos**: shows bird photos in colour or leaves them grayscale. The row only appears once
colour is possible, which takes a one-time grant:
`adb shell pm grant org.woheller69.whobird.chirp android.permission.WRITE_SECURE_SETTINGS`.

## Building

Needs JDK 17. Clone with submodules:

```sh
git clone --recurse-submodules https://github.com/barry7007/LightBirdIdentifier.git
cd LightBirdIdentifier
./gradlew assembleDebug
```

If your default JDK is newer than 17, pass `-Dorg.gradle.java.home=/path/to/jdk-17`.

## Licence and credits

GPLv3. Original app © [woheller69](https://github.com/woheller69)
([upstream repo](https://github.com/woheller69/whoBIRD)); this fork's restyling and Collection
changes are released under the same licence. If you find the app useful, consider
[supporting the original author](https://www.paypal.com/donate?hosted_button_id=XVXQ54LBLZ4AA).

- Built on the [BirdNET framework](https://github.com/kahst/BirdNET-Analyzer) by
  [@kahst](https://github.com/kahst) (Cornell Lab of Ornithology), CC BY-NC-SA 4.0:
  **non-commercial use only, attribution required**
- BirdNET TFLite models are downloaded at first start from
  [whoBird-TFlite](https://github.com/woheller69/whoBIRD-TFlite), likewise CC BY-NC-SA 4.0
  (Cornell Lab of Ornithology). They are not bundled in the APK.
- Label files from BirdNET are used under GPL 3.0 with
  [permission from the author](https://github.com/woheller69/whoBIRD/issues/1)
- Code from [TensorFlow](https://www.tensorflow.org/lite/examples) examples, Apache 2.0
- [Zip4j](https://github.com/srikanth-lingala/zip4j) and [iirj](https://github.com/berndporr/iirj),
  Apache 2.0
- Light Phone III UI components from
  [lightphone/light-sdk](https://github.com/lightphone/light-sdk) (`light-sdk/` submodule, pinned
  to v0.0.11), MIT
- Species photos from the [Macaulay Library](https://www.macaulaylibrary.org/) (Cornell Lab of
  Ornithology), individually copyrighted and shown with photographer credit
- Location search via [Open-Meteo Geocoding](https://open-meteo.com/); reverse geocoding via
  [OpenStreetMap Nominatim](https://nominatim.openstreetmap.org/) under its
  [usage policy](https://operations.osmfoundation.org/policies/nominatim/)

Not affiliated with The Light Phone, the Cornell Lab of Ornithology, or woheller69.
