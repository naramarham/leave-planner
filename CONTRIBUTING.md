# Contributing to Leave Planner

Thank you for helping. Everyone is welcome, and small, focused changes are the easiest to review.

## Without writing code

- **Correct a holiday:** open a [holiday issue](https://github.com/naramarham/leave-planner/issues/new?template=wrong-holiday.md) with the country, year, date and an official source, such as a government notice.
- **Report a problem:** open a [bug report](https://github.com/naramarham/leave-planner/issues/new?template=bug-report.md).
- **Suggest an idea:** open a [feature request](https://github.com/naramarham/leave-planner/issues/new?template=feature-request.md).

Hide anything private, such as real leave plans, before you post a screenshot.

## Good first contributions

- Check one country's official 2027 holiday list and correct the dates in [`holidays.json`](holidays.json) ([how to](docs/HOLIDAYS.md))
- Add a country that is missing
- Test the app on your phone and report what looks wrong

## Change the code

For anything large, open an issue first so we can agree on the approach before you spend time on it.

1. Press **Fork** at the top of the repository to make your own copy.
2. Download your copy and create a branch:

   ```bash
   git clone https://github.com/YOUR-USERNAME/leave-planner.git
   cd leave-planner
   git checkout -b fix-holiday-date
   ```

3. Start it with `python3 -m http.server 8000`, then open `http://localhost:8000`.
4. Make your change and test it.
5. Commit, push your branch, and open a **pull request** explaining what changed and why.

For a small fix, you can skip the download: open the file on GitHub, press the pencil icon, and GitHub will guide you through the pull request.

### Ground rules

- Keep the app in a single `index.html`, without anything that has to be downloaded. The only outside code is the signing part of [TweetNaCl.js](https://tweetnacl.js.org) (public domain), built in.
- Check it at phone and desktop widths, in light and dark mode.
- Existing saved plans, shared links and backups must still open.
- Don't add tracking, advertising or anything that sends a user's plan elsewhere.
- Leave `VERSION` alone in a pull request. The maintainer raises it for each release.
- If you change the list of files in `sw.js`, also change the `CACHE` name.

## Release a new version

People see a **What's new** message after every update. It is shown automatically, but the text has to be written. For every version:

1. Raise `VERSION` in `index.html`.
2. Add the version at the top of [`whatsnew.json`](whatsnew.json), with `new` and `fixed` texts in every language. One short sentence each, about something a user will notice. For a version nobody will notice, write `"none": true` instead, and no message appears.
3. Add the same changes to [`CHANGELOG.md`](CHANGELOG.md), and the version number to the README.
4. Run `node tools/check-release.js`. It fails when a text or a language is missing, or when a text has private or technical details in it.

To run the check automatically before every push: `git config core.hooksPath tools/hooks`.

**Never write in these texts:** names, contact details, passwords or keys, how something works inside, or how a security problem could be used.

## Add a country

All holiday data is in the `COUNTRIES` object in `index.html`.

1. Copy an existing country and change its name, default weekend and moon-sighting offset.
2. Fill in `fixed` (same date every year) and `lunar` (Islamic calendar) holidays. Months in `fixed` and `years` start at 0, so January is `0`.
3. Put holidays that can't be calculated under `years`, listed by year.
4. Add the country code to `COUNTRY_ORDER`, and its time zone to `TZ_COUNTRY`.
5. Link your official source in the pull request.

## Improve a translation

**Urdu, Arabic, Chinese, Hindi and Spanish** are built in. Their text is in the `L10N` table in `index.html`: the English comes first, followed by the five languages in that order.

**All other languages** are separate files in the `lang/` folder, such as `lang/fr.json`. You can edit them on GitHub without touching any code.

- Keep words in braces, such as `{n}`, exactly as they are.
- Don't change the English text on the left. The app uses it to find the translation.
- Don't use `<`, `>` or double quotes inside a translation. The app ignores such lines.

### Add a language

1. Copy a file in `lang/`, name it with the two-letter language code, and set the same `code` inside.
2. Translate the text on the right, and the counting forms in `units`.
3. Add the code and the language's own name to `PACKS` in `index.html`. For a right-to-left language, also add its code where `RTL` is set.

When existing texts change, raise `PACK_V` in `index.html` so that saved languages are refreshed.

## Being credited

When your pull request is merged, your profile appears in the contributors section of the README. The picture can take a while to update.

## Be kind

Be respectful and patient, and criticise ideas rather than people. Comments that insult or harass others will be removed.

By contributing, you agree that your work is released under the project's [MIT License](LICENSE).
