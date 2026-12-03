#!/usr/bin/env python3
"""Daily Google Play Console statistics report for Sunnah365.

Pulls, using a service account:
  * Installs / uninstalls / active devices  - Play Console GCS export (stats/installs)
  * Ratings                                 - Play Console GCS export (stats/ratings)
  * Crash rate & ANR rate (Android vitals)  - Play Developer Reporting API
  * Recent reviews                          - Android Publisher API

Writes a Markdown report to stdout (or --out). Each section fails independently,
so a missing permission only blanks that section.

Env:
  PLAY_SERVICE_ACCOUNT_JSON  service-account key JSON (content, not a path)
  PLAY_PACKAGE_NAME          default com.sunnah365.learn
  PLAY_GCS_BUCKET            e.g. pubsite_prod_rev_01234567890123456789 (optional;
                             without it the installs/ratings sections are skipped)
"""
import argparse
import csv
import datetime as dt
import io
import json
import os
import sys

import requests
from google.auth.transport.requests import Request
from google.oauth2 import service_account

SCOPES = [
    "https://www.googleapis.com/auth/playdeveloperreporting",
    "https://www.googleapis.com/auth/androidpublisher",
    "https://www.googleapis.com/auth/devstorage.read_only",
]
REPORTING = "https://playdeveloperreporting.googleapis.com/v1beta1"
PUBLISHER = "https://androidpublisher.googleapis.com/androidpublisher/v3"


class Client:
    def __init__(self, sa_info):
        self.creds = service_account.Credentials.from_service_account_info(sa_info, scopes=SCOPES)

    def _headers(self):
        if not self.creds.valid:
            self.creds.refresh(Request())
        return {"Authorization": f"Bearer {self.creds.token}"}

    def get(self, url, **params):
        r = requests.get(url, headers=self._headers(), params=params, timeout=60)
        if r.status_code == 404:
            return None
        r.raise_for_status()
        return r

    def post(self, url, body):
        r = requests.post(url, headers=self._headers(), json=body, timeout=60)
        r.raise_for_status()
        return r.json()


# ---------- helpers ----------

def num(v):
    try:
        return float(str(v).replace(",", "").strip())
    except (TypeError, ValueError):
        return None


def fmt(v, pct=False, digits=0):
    if v is None:
        return "–"
    if pct:
        return f"{v * 100:.2f}%"
    return f"{v:,.{digits}f}"


def delta(cur, base, pct=False):
    if cur is None or base is None:
        return ""
    d = cur - base
    if pct:
        return f" ({'+' if d >= 0 else ''}{d * 100:.2f} pp vs 7-day avg)"
    if base == 0:
        return ""
    return f" ({'+' if d >= 0 else ''}{d / base * 100:.0f}% vs 7-day avg)"


def months_back(n):
    today = dt.date.today().replace(day=1)
    out = []
    for _ in range(n):
        out.append(today.strftime("%Y%m"))
        today = (today - dt.timedelta(days=1)).replace(day=1)
    return out


def read_gcs_csv(client, bucket, obj):
    url = f"https://storage.googleapis.com/storage/v1/b/{bucket}/o/{requests.utils.quote(obj, safe='')}"
    r = client.get(url, alt="media")
    if r is None:
        return []
    raw = r.content
    for enc in ("utf-16", "utf-8-sig", "utf-8"):
        try:
            text = raw.decode(enc)
            break
        except UnicodeDecodeError:
            continue
    return list(csv.DictReader(io.StringIO(text)))


def gcs_rows(client, bucket, kind, pkg):
    rows = []
    for ym in reversed(months_back(2)):
        rows += read_gcs_csv(client, bucket, f"stats/{kind}/{kind}_{pkg}_{ym}_overview.csv")
    rows = [r for r in rows if r.get("Date")]
    rows.sort(key=lambda r: r["Date"])
    return rows


def col(row, *names):
    for n in names:
        if n in row and num(row[n]) is not None:
            return num(row[n])
    return None


def latest_with_baseline(rows, *names):
    vals = [(r["Date"], col(r, *names)) for r in rows]
    vals = [(d, v) for d, v in vals if v is not None]
    if not vals:
        return None, None, None
    date, cur = vals[-1]
    prev = [v for _, v in vals[-8:-1]]
    base = sum(prev) / len(prev) if prev else None
    return date, cur, base


# ---------- sections ----------

def section_installs(client, bucket, pkg):
    rows = gcs_rows(client, bucket, "installs", pkg)
    if not rows:
        return "_No installs export found yet (Play can take a few days to start the export)._"
    metrics = [
        ("New installs (users)", ("Daily User Installs",)),
        ("Uninstalls (users)", ("Daily User Uninstalls",)),
        ("Install events", ("Install events", "Daily Device Installs")),
        ("Update events", ("Update events", "Daily Device Upgrades")),
        ("Uninstall events", ("Uninstall events", "Daily Device Uninstalls")),
        ("Active devices", ("Active Device Installs", "Current Device Installs")),
        ("Total user installs", ("Total User Installs",)),
    ]
    lines, day = [], None
    for label, names in metrics:
        d, cur, base = latest_with_baseline(rows, *names)
        if d is None:
            continue
        day = day or d
        trend = "" if label.startswith(("Active", "Total")) else delta(cur, base)
        lines.append(f"| {label} | {fmt(cur)}{trend} |")
    if not lines:
        return "_Installs export found but no recognised columns._"
    return f"Latest day in export: **{day}**\n\n| Metric | Value |\n|---|---|\n" + "\n".join(lines)


def section_ratings(client, bucket, pkg):
    rows = gcs_rows(client, bucket, "ratings", pkg)
    if not rows:
        return "_No ratings export found yet._"
    d, daily, _ = latest_with_baseline(rows, "Daily Average Rating")
    _, total, _ = latest_with_baseline(rows, "Total Average Rating")
    return (f"Latest day: **{d or rows[-1]['Date']}** · daily avg rating **{fmt(daily, digits=2)}** · "
            f"overall avg rating **{fmt(total, digits=2)}**")


def vitals_metric(client, pkg, metric_set, metrics):
    meta = client.get(f"{REPORTING}/apps/{pkg}/{metric_set}").json()
    end = None
    for f in meta.get("freshnessInfo", {}).get("freshnesses", []):
        if f.get("aggregationPeriod") == "DAILY":
            end = f["latestEndTime"]
    if not end:
        return None
    end_date = dt.date(end["year"], end["month"], end["day"])
    start_date = end_date - dt.timedelta(days=8)
    tz = end.get("timeZone", {"id": "America/Los_Angeles"})
    body = {
        "timelineSpec": {
            "aggregationPeriod": "DAILY",
            "startTime": {"year": start_date.year, "month": start_date.month, "day": start_date.day, "timeZone": tz},
            "endTime": end,
        },
        "metrics": metrics,
        "pageSize": 100,
    }
    rows = client.post(f"{REPORTING}/apps/{pkg}/{metric_set}:query", body).get("rows", [])
    out = []
    for r in rows:
        s = r["startTime"]
        vals = {m["metric"]: num(m.get("decimalValue", {}).get("value")) for m in r.get("metrics", [])}
        out.append((f"{s['year']:04d}-{s['month']:02d}-{s['day']:02d}", vals))
    out.sort()
    return out


def section_vitals(client, pkg):
    parts = ["| Metric | Latest day | Value | Bad-behaviour threshold |", "|---|---|---|---|"]
    specs = [
        ("crashRateMetricSet", "userPerceivedCrashRate", "User-perceived crash rate", 0.0109),
        ("crashRateMetricSet", "crashRate", "Crash rate", None),
        ("anrRateMetricSet", "userPerceivedAnrRate", "User-perceived ANR rate", 0.0047),
        ("anrRateMetricSet", "anrRate", "ANR rate", None),
    ]
    cache = {}
    for ms, metric, label, threshold in specs:
        if ms not in cache:
            names = [s[1] for s in specs if s[0] == ms] + ["distinctUsers"]
            cache[ms] = vitals_metric(client, pkg, ms, names) or []
        rows = [(d, v.get(metric)) for d, v in cache[ms] if v.get(metric) is not None]
        if not rows:
            parts.append(f"| {label} | – | – | |")
            continue
        d, cur = rows[-1]
        prev = [v for _, v in rows[-8:-1]]
        base = sum(prev) / len(prev) if prev else None
        flag = ""
        if threshold is not None:
            flag = f"{threshold * 100:.2f}%" + (" ⚠️ over" if cur > threshold else " ✅")
        parts.append(f"| {label} | {d} | {fmt(cur, pct=True)}{delta(cur, base, pct=True)} | {flag} |")
    users = cache.get("crashRateMetricSet") or []
    if users and users[-1][1].get("distinctUsers") is not None:
        parts.append(f"\nDistinct users in vitals sample (latest day): **{fmt(users[-1][1]['distinctUsers'])}**")
    return "\n".join(parts)


def section_reviews(client, pkg):
    r = client.get(f"{PUBLISHER}/applications/{pkg}/reviews", maxResults=50)
    reviews = (r.json() if r else {}).get("reviews", [])
    since = dt.datetime.now(dt.timezone.utc) - dt.timedelta(days=1)
    recent = []
    for rv in reviews:
        uc = next((c["userComment"] for c in rv.get("comments", []) if "userComment" in c), None)
        if not uc:
            continue
        ts = dt.datetime.fromtimestamp(int(uc["lastModified"]["seconds"]), dt.timezone.utc)
        if ts >= since:
            recent.append((ts, uc))
    if not recent:
        return f"No new reviews in the last 24 h ({len(reviews)} with text in the API's 7-day window)."
    out = [f"**{len(recent)}** new review(s) in the last 24 h:\n"]
    for ts, uc in sorted(recent, key=lambda x: x[0], reverse=True)[:15]:
        text = " ".join(uc.get("text", "").split())[:300]
        out.append(f"- {'★' * int(uc.get('starRating', 0))}{'☆' * (5 - int(uc.get('starRating', 0)))} "
                   f"(v{uc.get('appVersionName', '?')}, {ts:%Y-%m-%d %H:%M} UTC) — {text}")
    return "\n".join(out)


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--out")
    args = ap.parse_args()

    pkg = os.environ.get("PLAY_PACKAGE_NAME", "com.sunnah365.learn")
    bucket = os.environ.get("PLAY_GCS_BUCKET", "").strip().removeprefix("gs://").strip("/")
    sa = os.environ.get("PLAY_SERVICE_ACCOUNT_JSON")
    if not sa:
        sys.exit("PLAY_SERVICE_ACCOUNT_JSON is not set")
    client = Client(json.loads(sa))

    sections = [("📱 Android vitals", lambda: section_vitals(client, pkg)),
                ("💬 Reviews", lambda: section_reviews(client, pkg))]
    if bucket:
        sections = [("📥 Installs", lambda: section_installs(client, bucket, pkg)),
                    ("⭐ Ratings", lambda: section_ratings(client, bucket, pkg))] + sections
    else:
        sections.append(("📥 Installs & ⭐ Ratings",
                         lambda: "_Skipped: set the `PLAY_GCS_BUCKET` repository variable to enable._"))

    out = [f"## Play Console daily stats — `{pkg}` — {dt.date.today():%Y-%m-%d}\n"]
    failures = 0
    for title, fn in sections:
        out.append(f"### {title}\n")
        try:
            out.append(fn())
        except Exception as e:  # keep other sections going
            failures += 1
            msg = str(e)
            if isinstance(e, requests.HTTPError) and e.response is not None:
                msg = f"HTTP {e.response.status_code}: {e.response.text[:300]}"
            out.append(f"_Error: {msg}_")
        out.append("")
    out.append("_Install/rating exports and vitals lag Play Console by 1–3 days; the latest available day is shown._")
    report = "\n".join(out)
    if args.out:
        with open(args.out, "w") as f:
            f.write(report)
    print(report)
    sys.exit(1 if failures == len(sections) else 0)


if __name__ == "__main__":
    main()
