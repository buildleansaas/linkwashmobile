# LinkWash Mobile

Removes tracking junk from links on iPhone and Android. It's the mobile sibling of the [LinkWash Chrome extension](https://github.com/buildleansaas/linkwash) and uses the same cleaning rules.

You share `https://x.com/someone/status/2115497330082504960?s=20&t=AbCdEf`.
You get `https://x.com/someone/status/2115497330082504960`.

## What's in this repo

| Path | What it is |
| --- | --- |
| `src/clean.js` | The cleaning rules, copied unchanged from LinkWash (pure JavaScript, no platform APIs). |
| `test/clean.test.js` | The same 30 rule tests as LinkWash. Run with `npm test`. |
| `android/ShareReceiver/` | A Kotlin share target with no UI. Shares a link, copies the cleaned link, closes. |
| `docs/android.md` | Setup for Android, including the Gradle build and the sideload path. |
| `docs/ios.md` | Setup for iPhone with Shortcuts, the Action Button and personal automations. |
| `PRIVACY.md` | What the apps store and send (nothing, and nothing leaves the device). |

## Quick start

- **iPhone:** follow [docs/ios.md](docs/ios.md). No App Store app is needed for the Shortcut route.
- **Android:** follow [docs/android.md](docs/android.md) to build the share receiver.

## Verification status

- `npm test`: 30 of 30 rule tests pass on Node 22 (local run).
- Kotlin code: written as a port of the same rules, **not compiled or run on a device yet**. See the Android doc for the checks still to do.
- iOS Shortcut: a recipe, **not yet tested on a device**. See the iOS doc for the test checklist.

## What it removes

Not "everything after the `?`". That breaks YouTube (`?v=`), Google (`?q=`) and shop pages. LinkWash removes known tracking parameters and keeps the rest:

- everywhere: `utm_*`, `fbclid`, `gclid`, `msclkid`, `igsh`, `mc_eid`, `_hsenc`, `ref_src` and about 40 more
- X / Twitter post links: the whole query (`s`, `t`, `a`)
- YouTube: `si`, `feature`, `pp`, `ab_channel` and other share codes
- Amazon product pages: shortened to `amazon.com/dp/ASIN`
- Spotify, TikTok, Instagram, Reddit, LinkedIn, Facebook, Google, Bing, eBay, AliExpress, Medium, Substack: their share and tracking params

The full list is in [`src/clean.js`](src/clean.js).

This removes known tracking parameters. It doesn't make you anonymous: your IP address, redirects and fingerprinting still work.

## Develop

```sh
npm test    # cleaning rules (node:test)
```

Found a link it should clean but doesn't? Open an issue with the link (remove anything personal first).

MIT licensed. Built by [Build Lean SaaS](https://vibehowto.com/projects/linkwash).
