# Host integration contract

| Field | Value |
| --- | --- |
| Saver ID | `chromatic-plumes` |
| Repository | `jeremykenedy/chromatic-plumes` |
| Package | `com.jeremykenedy.chromaticplumes` |
| Dream | `com.jeremykenedy.chromaticplumes/.PlumeDreamService` |
| Settings | `com.jeremykenedy.chromaticplumes/.SettingsActivity` |
| APK | `chromatic-plumes.apk` |
| Checksum | `chromatic-plumes.apk.sha256` |
| Preview | `res/drawable-nodpi/screensaver_preview.jpg` |
| Schema | `content://com.jeremykenedy.chromaticplumes.settings/schema` |
| Values | `content://com.jeremykenedy.chromaticplumes.settings/settings` |

Use [the 1.0.0 release](https://github.com/jeremykenedy/chromatic-plumes/releases/tag/v1.0.0) and verify the APK against its checksum. The signing certificate SHA256 is `708d1509aa37a9db3e194e9afa3a5e6b63a0f668de95bcbc2a556c8958dda65b`.

Query the provider for accepted values, then write one key at a time. Settings apply when the next preview or dream begins.

```sh
adb -s YOUR_TV_IP:5555 shell content query --uri content://com.jeremykenedy.chromaticplumes.settings/schema
adb -s YOUR_TV_IP:5555 shell content update --uri content://com.jeremykenedy.chromaticplumes.settings/settings --bind key:s:palette --bind value:s:jade
```

The provider exposes only visual preferences. Fire TV UI discovers the installed DreamService independently of its download catalog. For a new catalog pin, check the exact release size and digest, regenerate the preview from the reviewed scene, and verify selection, preview and Back on TV. The Toolkit registry uses the same ID, component and APK name.

The preview activity is `com.jeremykenedy.chromaticplumes/.PreviewActivity`. API 23 is the minimum. The Apache-2.0 release APK has 58406 bytes. Its SHA-256 digest is `3874d96cbba9058002ee31fea7c0003c3cf8aa93aa89a29f9493d2b3d68cb09c`.
