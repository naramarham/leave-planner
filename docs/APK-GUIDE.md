# Turn Leave Planner into an Android app (webintoapp.com)

You have two routes. **Choose Route A if you want people to get updates without installing a new APK.** With Route B the files are locked inside the APK, so every update means a new download.

## Route A: Online URL (recommended)

1. Publish the site with GitHub Pages (see the main README).
2. On webintoapp.com open **App Maker → Online URL**.
3. Paste your site address: `https://naramarham.github.io/leave-planner/`
4. Fill in:
   - **App name:** Leave Planner
   - **Package name:** lowercase, no spaces, for example `com.yourname.leaveplanner`. This cannot change after you publish.
   - **Version:** 1.0
5. Click **Next**, set the icon to `assets/icon-512.png`, then build.

## Route B: HTML Files (ZIP)

1. Download `leave-planner-site.zip` (files at the root, `index.html` first level).
2. On webintoapp.com choose **App Maker → HTML Files → Select ZIP File**.
3. Fill in the same details as above and click **Next**.

## How updates reach people

| | Route A: Online URL | Route B: ZIP |
| --- | --- | --- |
| You publish a change on GitHub | The app gets it the next time it opens online | Nothing changes in the installed app |
| App was left open in the background | A **Version … is ready** notice appears with **Update now** | A notice appears with **Get the new version** |
| **Settings → Check for updates** | Updates inside the app | Opens the repository's Releases page |
| User must install a new APK | No | Yes, every time |

**To release an update:** raise `VERSION` near the top of the script in `index.html` (for example `1.0.0` to `1.1.0`), add a line to `CHANGELOG.md`, and commit. GitHub Pages can take several minutes to show it.

Even with Route A, you need a new APK to change the app's name, icon, permissions or web address, or if a future Android version requires it. Use the same package name and signing key, otherwise Android won't install it over the old app.

For Route B, attach each new APK to a GitHub **Release**, because the button opens that page.

## Test before you publish

- Route A: raise `VERSION` on GitHub, wait for the site to update, then press **Check for updates** in the installed app.

- Open the app on a real phone: calendar fits, no sideways scroll.
- Mark days, close the app, reopen: your leaves should still be there.
- Try **Download** (PNG and HTML) and **Share**. Wrapped apps sometimes block downloads, so Share may be the reliable one.
- Update the app over the old version (same package name and signing key): your leaves should still be there.
- In Settings, copy a backup code, clear the app's **storage/data** in Android settings, reopen, paste the code and restore.
- Try **Save backup file** and **Choose file** too. If the wrapper blocks them, the backup code still works.
- Switch dark mode on and export again.

## Before you build

Set your GitHub repo name in `index.html` (`var REPO = ...`) so the **Report a wrong holiday** link works inside the app. Shared links open the same page, so they also work once the site is on GitHub Pages.
