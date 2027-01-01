# Update the holidays

You can correct holiday dates by editing one small file, [`holidays.json`](../holidays.json). You don't need to write code, raise the version or build a new APK. The website and the Android app both read this file.

## Change a date

1. Open [`holidays.json` in the GitHub editor](https://github.com/naramarham/leave-planner/edit/main/holidays.json) and sign in.
2. Find the country code under `changes`: `PK` Pakistan, `SA` Saudi Arabia, `AE` United Arab Emirates, `TR` Türkiye, `BD` Bangladesh, `KW` Kuwait, `QA` Qatar, `EG` Egypt, `ID` Indonesia, `MY` Malaysia, `GB` England and Wales, `XS` Scotland, `XN` Northern Ireland.
3. Add one line per date, written as year-month-day:

   | Write | What it does |
   |---|---|
   | `"2027-03-10": "yes"` | Confirms a tentative holiday |
   | `"2027-06-15": "no"` | Removes a holiday |
   | `"2027-03-13": "Eid ul Fitr (Day 4)"` | Adds a holiday, or renames the one on that date |
   | `"2027-03-13": "Eid ul Fitr (Day 4)?"` | The same, but tentative, because of the `?` at the end |

4. Set `updated` to today's date.
5. Press **Commit changes**. The website usually updates within a few minutes.

## Example

Egypt moves the 25 January holiday to Thursday, and Pakistan confirms Eid:

```json
"changes": {
  "PK": {
    "2027-03-10": "yes",
    "2027-03-11": "yes",
    "2027-03-12": "yes"
  },
  "SA": {},
  "EG": {
    "2027-01-25": "no",
    "2027-01-28": "Revolution Day (January 25, moved)"
  }
}
```

Every line inside the braces ends with a comma, **except the last one**. This is the most common mistake.

## Check that it worked

Open the app, go to **Settings** and scroll to the holiday notes. **Holiday dates updated** should show your new date. If it still shows the old one after ten minutes, there is a mistake in the file, usually a comma or a quotation mark. The app then keeps using the last version that worked, so nothing breaks. Paste the file into [jsonlint.com](https://jsonlint.com) to find the mistake.

## When a full official list is published

- Correct every date that differs, and confirm the others with `"yes"`.
- Add the country and year under `official`, for example `"official": { "PK": 2027 }`. This removes the "expected dates" message for that year.
- Change or delete the country's line under `notes`. This text is shown in Settings.

## Where to look

| Country | Official source |
|---|---|
| United Kingdom | [GOV.UK, UK bank holidays](https://www.gov.uk/bank-holidays) |
| Pakistan | [Cabinet Division, Public Holidays](https://cabinet.gov.pk/Detail/OTE2ODBiYmItZmI0MS00NDAwLWE5NGUtYmE1MGVjYzllMzAz) |
| Malaysia | [Prime Minister's Department, 2027 list](https://www.kabinet.gov.my/storage/2026/08/HKA_2027.pdf) |
| United Arab Emirates | [Federal Authority for Government Human Resources](https://www.fahr.gov.ae) |
| Others | Search for the country, the year and "public holidays", and use a government or national news agency page |

In 2026, Pakistan published its list on 19 January. Eid and other Islamic holidays are confirmed only a day or two before, when the moon is sighted.
