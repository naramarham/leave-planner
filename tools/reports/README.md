# Reports from the app

The form under **Settings > Report a problem or idea** sends messages to a small Google Apps Script. The script emails them to the Google account that owns it. Nobody needs a GitHub account, and the owner's email address is never in the app or in this repository.

The script can only send email and see its owner's address. It cannot read the mailbox.

## Limits

- The app: one message a minute and five a day from each device
- The script: 5 messages a minute and 50 a day for everybody together, and never the same message twice within six hours

## Change something

1. Open [script.google.com](https://script.google.com) with the account that owns the script, then **Leave Planner reports**.
2. Edit `Code.gs`, for example `PER_DAY`, and save.
3. Choose **Deploy > Manage deployments**, the pencil, **Version: New version**, **Deploy**. The address stays the same, so the app needs no change.

**To stop all messages:** **Deploy > Manage deployments > Archive**. The app then tells people that the message could not be sent and keeps their text.

**If no emails arrive:** choose `sendTest` in the bar above the code and press **Run**. The log shows the reason. The usual one is a missing permission: press **Review permissions** and tick **Send email as you**.

## Use it in your own copy

1. Create a project on [script.google.com](https://script.google.com) and paste `Code.gs`. Turn on **Project settings > Show appsscript.json** and paste that file too.
2. **Deploy > New deployment > Web app**, run as **Me**, access **Anyone**. When Google asks for permission, tick **every** box.
3. Put the web app address into `REPORTS` in `index.html`. If it is empty, the form is hidden and the app links to GitHub instead.
