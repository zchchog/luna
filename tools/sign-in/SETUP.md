# Setting up Luna's email sign-in (free, one time)

Luna signs people in by email: they type their email, get a 6-digit code, and type it in. The list of emails that may sign in
is a Google Sheet. A small script on that sheet sends the codes. Nothing here costs anything.

1. **A Gmail just for Luna.** Make a new free Gmail (for example a luna-invites one). Codes are emailed *from* it.
2. **A Google Sheet.** While signed in to that Gmail, go to sheets.google.com and start a blank sheet.
   - Rename the tab at the bottom from "Sheet1" to exactly `Allowed`.
   - In column A, type the email addresses that may sign in, one per row (put your own in too).
3. **The script.** In the sheet: Extensions > Apps Script. Delete what's there, then paste the whole of `Code.gs` (in this folder).
   Press the save icon.
4. **Publish it as a web app.** Deploy > New deployment > the cog next to "Select type" > Web app.
   - Execute as: **Me**
   - Who has access: **Anyone**
   - Deploy. Google asks you to allow it (it needs to send email and use the sheet). If it says "Google hasn't verified this app",
     choose Advanced > Go to ... (unsafe) > Allow. That's normal for your own script.
5. **Copy the "Web app" address** (it ends in `/exec`). Open it in a browser: it should answer `{"ok":true,"service":"luna-sign-in"}`.
6. **Give that address to Luna** (it goes in `SignInConfig.URL`), then publish an update.

Day to day:
- **Add someone:** type their email in column A of `Allowed`.
- **Remove someone:** delete their email from `Allowed`. Their Luna asks them to sign in again the next time it opens online.
- **See who is signed in:** the `Sessions` tab (made automatically). Deleting a row there signs that one box out.
- **Limits:** about 100 emails a day from a normal Gmail, plenty for family and friends.
- If you ever change the script, use Deploy > Manage deployments > edit > New version, so the address stays the same.
