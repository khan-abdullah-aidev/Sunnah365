# Daily Play Console stats

`.github/workflows/play-stats-daily.yml` runs every day at 04:17 UTC (or on demand from
the Actions tab → *Play Console daily stats* → *Run workflow*). It posts a report as a
comment on the issue **"Play Console daily stats"**, which it opens the first time. Subscribe
to that issue to get the report by notification or email. Each report covers:

- **Installs**: new and lost users, install/update/uninstall events and active devices, with the change against the 7-day average
- **Ratings**: the daily and overall average
- **Android vitals**: crash and ANR rates, checked against Play's bad-behaviour thresholds
- **Reviews**: new reviews from the last 24 h

## One-time setup

1. **Service account.** In Google Cloud Console, open any project. Enable the
   *Google Play Developer Reporting API* and the *Google Play Android Developer API*.
   Create a service account and download a JSON key for it.
2. **Grant Play access.** In Play Console, go to *Users and permissions* → *Invite new users*
   and enter the service account's email. Give it access to the Sunnah365 app with the
   *View app information and download bulk reports (read-only)* permission.
   Also tick *View financial data* only if you later want revenue figures.
3. **GitHub secret.** In the repo, go to *Settings → Secrets and variables → Actions* and add
   a secret named `PLAY_SERVICE_ACCOUNT_JSON`. Its value is the whole contents of the JSON key.
4. **Installs/ratings (optional but recommended).** In Play Console, open *Download reports →
   Statistics* → *Copy Cloud Storage URI*. The URI looks like `gs://pubsite_prod_rev_0123…/stats/`.
   Add a repository **variable** (not a secret) named `PLAY_GCS_BUCKET` with just the bucket
   name `pubsite_prod_rev_0123…`.

Permissions for a new service account can take up to 24 h to apply. Vitals and the exports
also lag by 1–3 days, so each report shows the latest day available.

Run locally:
```
pip install -r tools/play_stats/requirements.txt
PLAY_SERVICE_ACCOUNT_JSON="$(cat key.json)" PLAY_GCS_BUCKET=pubsite_prod_rev_… \
  python tools/play_stats/daily_report.py
```
