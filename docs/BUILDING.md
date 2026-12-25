# Build and tests

Use JDK 21, Android SDK platform 36, build-tools 36.0.0, Python 3.12, ShellCheck, curl, OpenSSL and zip. Set ANDROID_HOME to your SDK folder.

Run `bash test.sh` for host checks, then `bash build.sh --unsigned` for review. For a local signed build run `bash build.sh`. The first local build creates a unique keystore and password file under ~/.android. Preserve those files privately for future builds. A new signing key cannot update a copy installed from the public release.

The renderer uses the GLSL programs under assets. Two sources feed a moving dye field. The renderer transports the dye, corrects the velocity field and shades the overlapping wisps. The app requests no Android permissions and makes no network requests. The separate installer downloads the release only when invoked.

The host coverage gates require 100% lines and branches for the settings resolver and Python installer. Device checks exercise the Android activities, provider, GL renderer and dream lifecycle separately.
