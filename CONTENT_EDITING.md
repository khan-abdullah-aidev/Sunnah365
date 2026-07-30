# Editing the 23 days of content

All the app's day-by-day content lives in **one file**:

```
app/src/main/assets/content/days.json
```

You do not need to touch any code to change what the app says. Open that file in
any plain-text editor (Notepad works; VS Code is nicer) and edit the text between
the quotation marks.

## What one day looks like

```json
{
  "day": 3,
  "phase": "safar",
  "isPlaceholder": false,
  "title":        { "en": "Ten Years, Not One Harsh Word", "hi": "दस साल, एक भी कठोर शब्द नहीं" },
  "source":       { "en": "Sahih al-Bukhari 6038", "hi": "सहीह अल-बुख़ारी 6038" },
  "story":        { "en": "...", "hi": "..." },
  "heartLine":    { "en": "...", "hi": "..." },
  "reflection":   { "en": "...", "hi": "..." },
  "amal":         { "en": "...", "hi": "..." },
  "tomorrowHint": { "en": "...", "hi": "..." }
}
```

| Field | What it is | Where it appears |
|---|---|---|
| `day` | 1–23. Do not change or reorder. | — |
| `phase` | `safar` (days 1–14), `amal` (15–21), `taalluq` (22–23) | Section headings on the home screen |
| `isPlaceholder` | `true` while the day is unfinished, `false` once final | Not shown to users — it's your checklist |
| `title` | Short title of the day | Home screen + top of the story |
| `source` | The real hadith/Seerah reference, or `null` | Held with the content for scholar review |
| `story` | The short Seerah moment | Daily story screen |
| `heartLine` | One gentle line | The tinted card under the story |
| `reflection` | The question with no wrong answer | Reflection screen |
| `amal` | The one small action | Amal screen |
| `tomorrowHint` | One line teasing tomorrow | Bottom of the amal screen |

## Rules that matter

1. **Every text field needs both `en` and `hi`.** If the Hindi isn't ready, leave
   the placeholder text there rather than deleting the `"hi"` line — a missing
   key will stop the app from loading.
2. **`source` must be real or `null`.** Never invent a hadith number. If a day's
   reference hasn't been confirmed by your scholar, leave `"source": null` and
   set `"isPlaceholder": true`.
3. **Keep the punctuation exactly as-is** — every `"`, `,`, `{`, and `}` matters.
   If you delete one by accident the app won't open. Paste your edited file into
   <https://jsonlint.com> (or ask your developer) to check it before shipping.
4. **A double quote inside your text must be escaped** as `\"`. Example:
   `"He said, \"uff\" to no one."`
5. **Don't add or remove days.** The app expects exactly 23.

## Shipping a content change

Editing the file changes the app only after a rebuild. Hand the edited
`days.json` to whoever builds the app; they run one command and upload the new
version to the Play Store. No code changes are involved.

## Before release

Search the file for `PLACEHOLDER` and for `"isPlaceholder": true`. Both should
be gone from every one of the 23 days before the app goes live.
