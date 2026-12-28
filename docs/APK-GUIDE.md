# The Android app

The Android app is a small shell around the website. The source is in [`android/`](../android/): three short Java files, with no ads, no analytics and no third-party code. It asks for internet access, and for notifications if you want reminders. Reminders are kept on the phone.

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

When a new APK is needed, also raise the number in `shell()` in `MainActivity.java` and `SHELL` in `index.html`. Settings shows it as the APK version: shell 2 is 1.1, shell 3 is 1.2, so keep `versionName` in step. People with an older app then see the download link in **Settings**.

## Links that open in the app

Android opens `https://naramarham.github.io/leave-planner/` links in the app only if the website confirms it. That confirmation is `/.well-known/assetlinks.json` at the root of the address, which lives in the separate repo [naramarham.github.io](https://github.com/naramarham/naramarham.github.io). It holds the package name and the fingerprint of the signing key. **Don't delete that repo.** If the file is missing, links open in the browser, which offers an **Open in the app** button.

If you run your own copy, change the package name, `HOST` and `PATH` in `MainActivity.java`, and use your own key.

## Share it on GitHub

Replace [`download/leave-planner.apk`](../download/leave-planner.apk) with the new file, keeping the same name. The README and **Settings → Download the Android app (APK)** download that file, so the links never change.

Before you publish, check the file on [virustotal.com](https://www.virustotal.com/). You can also attach it to a GitHub **Release** if you want a page with release notes.

## Test before you publish

- Mark days, close the app fully and reopen it. Your leaves should still be there.
- **My plan → Download → PNG**: choose a folder, then find the file.
- **My plan → Share**: send a picture and a link.
- **Settings**: save a backup file, then restore it with **Choose file**.
- Turn on airplane mode and reopen the app.
- Send yourself a plan link on WhatsApp and tap it. The app should open, not the browser.
- **View this project on GitHub** should open in the browser.
- Press Back on several pages.
- Switch dark mode on, and try the phone's largest text size.
