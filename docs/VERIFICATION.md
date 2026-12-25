# Chromatic Plumes 1.0.0 checks

| Device | Result |
| --- | --- |
| Physical Fire TV AFTDEC012E, API 30 | Preview rendered and exited. The original screensaver and timers remained in place. |
| Google TV API 34 emulator | Select opened Preview. Back returned to settings. Automatic idle started the dream and Select ended it. |

The physical display capture is 1920x1080. The app limits the long edge of its render surface to 1280 pixels. Short SurfaceFlinger samples during development measured about 29 frames per second. These samples do not establish sustained performance, thermal behavior or 4K output.

The [thumbnail source](../art/screenshots/preview-source-firetv.png) is an unedited Fire TV capture before packaging. The [gallery](CONFIGURATION.md) shows the signed release. Android-free settings logic and installer tests passed their full line and branch coverage gates.

Physical Fire OS automatic idle, reboot persistence and other models remain unverified. Volunteers with other devices can report the model, OS and observed behavior on [GitHub](https://github.com/jeremykenedy/chromatic-plumes/issues).
