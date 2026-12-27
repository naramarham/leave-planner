# The Android app

The Android app is a small shell around the website. The source is in [`android/`](../android/): two short Java files, with no ads, no analytics and no third-party code. It asks for internet access only.

## How updates reach people

| You change | What happens |
| --- | --- |
| The website (almost everything) | The app gets it the next time it opens online. If it was left open, a **Version … is ready** notice appears. **Settings → Check for updates** also works |
| The shell (name, icon, Android code) | People install a new APK over the old one. Their leaves stay, if the package name and signing key are the same |

**To release a website update:** raise `VERSION` near the top of the script in `index.html`, add a line to `CHANGELOG.md`, and commit. GitHub Pages can take several minutes to show it.

## Build the APK

You need the signing key and its password. **Never commit the key or share it.** Without it, no future APK can replace the installed one.

On Ubuntu:

```bash
sudo apt install aapt apksigner dalvik-exchange zipalign libandroid-23-java openjdk-21-jdk-headless
KEYSTORE=/path/to/leave-planner-key.p12 KEYPASS='your password' ./android/build.sh
```

The result is `android/build/leave-planner.apk`. For each new APK, raise `versionCode` and `versionName` in `android/AndroidManifest.xml`.

If you run your own copy, change the package name, `HOST` and `PATH` in `MainActivity.java`, and use your own key.

## Share it on GitHub

1. On the repository page, open **Releases → Create a new release**.
2. Create a tag that matches the version, for example `v1.1.0`, and use the same text as the title.
3. Drag `leave-planner.apk` into the attachments box, then press **Publish release**.

The README and **Settings → Download the Android app (APK)** open the latest release. Before you publish, check the file on [virustotal.com](https://www.virustotal.com/).

## Test before you publish

- Mark days, close the app fully and reopen it. Your leaves should still be there.
- **My plan → Download → PNG**: choose a folder, then find the file.
- **My plan → Share**: send a picture and a link.
- **Settings**: save a backup file, then restore it with **Choose file**.
- Turn on airplane mode and reopen the app.
- **View this project on GitHub** should open in the browser.
- Press Back on several pages.
- Switch dark mode on, and try the phone's largest text size.
