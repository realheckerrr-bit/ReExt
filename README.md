# Re:Ext remote config

This branch hosts `reext.json`, the live remote config read by Re:Ext builds.

It lives on a separate branch on purpose:

- edits here do not trigger the APK build workflow (which watches `reext-13.2.2-ui`);
- the file is fetched raw by the app, in order:
  - `https://raw.githubusercontent.com/realheckerrr-bit/ReExt/reext-config/reext.json`
  - `https://github.com/realheckerrr-bit/ReExt/raw/reext-config/reext.json`
  - `https://cdn.jsdelivr.net/gh/realheckerrr-bit/ReExt@reext-config/reext.json`
- clients cache the last good copy, so an invalid edit or going offline never removes the fallback built into the APK.

Edit `reext.json` directly on this branch.

## Schema

```json
{
  "schemaVersion": 1,
  "officialChannels": [
    {
      "id": 5704846399,
      "documentId": 5253643754979494754,
      "text": null
    }
  ],
  "officialUsers": [
    {
      "id": 6835761412,
      "documentId": 5253643754979494754,
      "text": "Developer of {name}"
    }
  ]
}
```

- `schemaVersion`: currently `1`. A higher version is ignored by older clients.
- `officialChannels`: list of Telegram channel IDs that get the client-side official Re:Ext badge.
  - `id`: numeric channel ID (required, positive; remove the `-100` prefix from supergroup/channel IDs).
  - `documentId`: custom emoji document ID used by the badge bulletin; defaults to `5253643754979494754` when omitted.
  - `text`: optional custom badge text. `null` or omitted uses the localized "Official channel of ..." string. Custom text may include `{name}` as the channel title placeholder.
  - If the `officialChannels` key is omitted, clients use the baked-in default list (`5704846399`, `5956064263`).
  - An explicit empty array disables official channel badges.
- `officialUsers`: list of Telegram user IDs that get a client-side official Re:Ext user badge (requires a build with issue #74 support; older clients ignore this key).
  - `id`: numeric user ID (required, positive, digits only; no minus sign).
  - `documentId`: custom emoji document ID used by the badge; defaults to `5253643754979494754` when omitted.
  - `text`: optional custom badge text shown in the tap bulletin. `null` or omitted uses the localized "official Re:Ext account" string. Custom text may include `{name}` as the user name placeholder.
  - Missing or empty array means no remote user badges. User badges do not grant supporter/developer status and their bulletin has no donation button.
- Any additional top-level/nested keys are available to future client code through `ReExtRemoteConfig` typed getters (`getString`, `getBoolean`, `getInt`, `getLong`, `getStringList`, dotted paths such as `content.welcome`).

## Refresh behavior

- Re:Ext refreshes on app start and when returning to the foreground if the cached copy is older than 6 hours.
- Failed fetches retry after 10 minutes and keep the last cached/built-in data.
- Corruption or invalid JSON is ignored (the previous cache remains active).
- A Settings action can force a refresh for testing.

## Rules

- This file is data only: it must never contain code, download/install instructions, or plugin configuration.
- Client-side official badges are cosmetic and do not grant Telegram's server-side verification.
- Never commit tokens or secrets here.
- Only publish changes through a commit to `reext-config`; no PR/APK build is needed for config-only updates.
