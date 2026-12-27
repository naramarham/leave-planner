<div align="center">

<a href="https://naramarham.github.io/leave-planner/">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="docs/screenshots/banner-dark.png">
    <img src="docs/screenshots/banner-light.png" alt="Leave Planner on a computer and a phone" width="100%">
  </picture>
</a>

<br><br>

[![Website](https://img.shields.io/website?url=https%3A%2F%2Fnaramarham.github.io%2Fleave-planner%2F&up_message=online&label=website&style=flat-square)](https://naramarham.github.io/leave-planner/)
[![License: MIT](https://img.shields.io/badge/license-MIT-2563EB?style=flat-square)](LICENSE)
[![Last commit](https://img.shields.io/github/last-commit/naramarham/leave-planner?style=flat-square)](https://github.com/naramarham/leave-planner/commits)
[![Stars](https://img.shields.io/github/stars/naramarham/leave-planner?style=flat-square)](https://github.com/naramarham/leave-planner/stargazers)
[![Issues](https://img.shields.io/github/issues/naramarham/leave-planner?style=flat-square)](https://github.com/naramarham/leave-planner/issues)
[![Contributors](https://img.shields.io/github/contributors/naramarham/leave-planner?style=flat-square)](https://github.com/naramarham/leave-planner/graphs/contributors)
[![PRs welcome](https://img.shields.io/badge/PRs-welcome-22C55E?style=flat-square)](CONTRIBUTING.md)
![Dependencies: none](https://img.shields.io/badge/dependencies-none-F59E0B?style=flat-square)
![Works offline](https://img.shields.io/badge/works-offline-0D9488?style=flat-square)

### [Open the app](https://naramarham.github.io/leave-planner/)

[Features](#features) · [Screenshots](#screenshots) · [Languages](#languages) · [Countries](#countries) · [Quick start](#quick-start) · [Privacy](#privacy) · [Contributing](#contributing)

</div>

## Why Leave Planner?

HR portals let you **apply** for leave. They don't help you **explain** it. Leave Planner lets you mark the days, see how long the break really is once weekends and public holidays are counted, and send your manager a clear picture before you apply.

<table>
<tr>
<td width="34%" valign="top"><img src="docs/screenshots/demo.gif" alt="Choosing an idea, checking it on the calendar and sharing it" width="100%"></td>
<td valign="top">

**How it works**

1. **Set up.** Choose your country and enter the leave days you have.
2. **Pick your days.** Tap them yourself, or let Ideas find the longest break for the fewest leave days.
3. **Check it.** See the total days off, the leave used and the day you return.
4. **Send it.** Share a link or an image with your manager.

No account setup required.

</td>
</tr>
</table>

## Features

| | |
|---|---|
| **Smart ideas** | Finds breaks of up to 7 or 10 days that join your leave to weekends and public holidays |
| **16 languages** | Six built in and ten more to download, with full right-to-left layouts |
| **Ten countries** | National and Islamic holidays, with each country's usual weekend |
| **Five leave types** | Annual, casual, sick, maternity and paternity, with a separate balance for each year |
| **Your employer's rules** | For each leave type, count working days, working days + holidays, or calendar days |
| **Carry over** | Set how many unused days your employer lets you take into next year |
| **Honest dates** | Holidays that depend on moon sighting are marked as tentative |
| **Year view** | All 12 months, holidays and breaks on one page |
| **Easy sharing** | Link, PNG, HTML, plain text, or a calendar file for Google Calendar, Outlook and Apple Calendar |
| **Backup and restore** | Save a file or copy a short code |
| **Light and dark mode** | Exports match the mode you use |
| **Works offline** | Opens without a connection after the first visit |
| **Easy updates** | Tells you when a new version is ready, and keeps your leaves when you update |

## Screenshots

### Mobile

<img src="docs/screenshots/mobile.png" alt="Five phone screens: choosing a language, the calendar, ideas, the year view and the plan" width="100%">

### Desktop

<img src="docs/screenshots/desktop.png" alt="Five desktop pages: calendar, home, ideas, year and my plan" width="100%">

### Tablet

<img src="docs/screenshots/tablet.png" alt="Five tablet pages: home, calendar, ideas, year and my plan" width="100%">

## Languages

**Built in:** English, Urdu, Arabic, Chinese, Hindi and Spanish.<br>
**Download in Settings:** Bengali, French, German, Indonesian, Japanese, Malay, Persian, Portuguese, Russian and Turkish. A downloaded language stays on the device and works offline.

The app starts in your browser's language when it is available. Translations were written with AI help, so [corrections from native speakers](CONTRIBUTING.md#improve-a-translation) are very welcome.

## Countries

| Country | Default weekend | Country | Default weekend |
|---|---|---|---|
| Pakistan | Sat–Sun | Kuwait | Fri–Sat |
| Saudi Arabia | Fri–Sat | Qatar | Fri–Sat |
| United Arab Emirates | Sat–Sun | Egypt | Fri–Sat |
| Türkiye | Sat–Sun | Indonesia | Sat–Sun |
| Bangladesh | Fri–Sat | Malaysia | Sat–Sun |

> [!IMPORTANT]
> Holiday lists were checked for **2026**. Later years show expected dates until each country publishes its official list. Always check your office calendar before you book.

<details>
<summary><b>How the holiday dates work</b></summary>
<br>

- **Fixed holidays** repeat on the same date every year.
- **Islamic holidays** are calculated from the Umm al-Qura calendar, adjusted for each country, and marked as tentative. They can move by a day or two, and you can confirm or remove them in the app.
- **Holidays that can't be calculated**, such as Chinese New Year, Nyepi, Coptic Easter, collective leave and moved days, are listed for 2026 only. The app tells you when a year is missing them.
- **Not included:** most provincial, state and optional holidays, and extra days announced at short notice.

</details>

## Quick start

**Use it online:** [naramarham.github.io/leave-planner](https://naramarham.github.io/leave-planner/)

**Android app:** download the APK from the [latest release](https://github.com/naramarham/leave-planner/releases/latest).

**Run it on your computer:**

```bash
git clone https://github.com/naramarham/leave-planner.git
cd leave-planner
python3 -m http.server 8000
```

Then open `http://localhost:8000`. You can also double-click `index.html`, but offline support needs a web address.

<details>
<summary><b>Host your own copy on GitHub Pages</b></summary>
<br>

1. Fork this repository.
2. Go to **Settings → Pages**.
3. Choose **Deploy from a branch**, then `main` and `/ (root)`, and save.
4. In `index.html`, change `REPO` and `SITE` to your own addresses.

</details>

<details>
<summary><b>Build an Android app</b></summary>
<br>

See the [APK guide](docs/APK-GUIDE.md).

</details>

## Privacy

- Your plan is saved **only on your device**. There is no account and no server that stores it.
- **No ads and no analytics**, on the website or in the Android app.
- The Android app asks for one permission, internet access. Its source code is in [`android/`](android/).
- To check for updates and download languages, the app contacts **GitHub Pages**. It never sends your plan.
- A **shared link** contains your leave dates and leave types, but not your balances. Anyone who has the link can read it.
- Clearing your browser's site data deletes your plan, so keep a backup from **Settings**.

## Built with

Plain HTML, CSS and JavaScript, with no framework and no build step.

```text
leave-planner/
├── index.html             The whole app
├── sw.js                  Offline support
├── manifest.webmanifest   Home Screen install details
├── lang/                  Downloadable languages
├── assets/                Icons and social preview
├── docs/                  APK guide and screenshots
└── .github/               Issue and pull request templates
```

## Contributing

Leave Planner is open source, and help is welcome. You don't need to be a programmer.

| You can | Where to start |
|---|---|
| **Correct a holiday** | [Report a wrong or missing holiday](https://github.com/naramarham/leave-planner/issues/new?template=wrong-holiday.md) |
| **Report a problem** | [Open a bug report](https://github.com/naramarham/leave-planner/issues/new?template=bug-report.md) |
| **Suggest an idea** | [Open a feature request](https://github.com/naramarham/leave-planner/issues/new?template=feature-request.md) |
| **Improve a translation** | See [how translations work](CONTRIBUTING.md#improve-a-translation) |
| **Add a country or improve the code** | Read [CONTRIBUTING.md](CONTRIBUTING.md) |

### Contributors

Thank you to everyone who has improved Leave Planner.

<a href="https://github.com/naramarham/leave-planner/graphs/contributors">
  <img src="https://contrib.rocks/image?repo=naramarham/leave-planner" alt="People who have contributed to Leave Planner">
</a>

## License

Released under the [MIT License](LICENSE). You can use, change and share it, including commercially, as long as you keep the license notice.

<div align="center">
<br>

If Leave Planner helped you get a break approved, consider giving it a star.

</div>
