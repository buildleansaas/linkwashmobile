# LinkWash on iPhone

iOS doesn't let an app clean links silently when you copy them. The closest natural setup uses the Shortcuts app and the Action Button or a Personal Automation.

## Option A: Action Button (one press)

Use this for links you copy and want cleaned.

1. Copy a link in any app.
2. Press the Action Button (Settings → Action Button → Shortcut → *Wash Clipboard*).
3. The clean link replaces the clipboard.

Back Tap also works: Settings → Accessibility → Touch → Back Tap → Double Tap → *Wash Clipboard*.

## Option B: Personal Automation (runs when you open an app)

Use this for hands-off cleaning when you open the app where you usually paste links.

1. Shortcuts → Automation → **+** → **App** → pick Messages, Safari, Discord, Mail or any app where you paste links.
2. Choose "Run Immediately" and pick the *Wash Clipboard* shortcut.
3. Turn off "Ask Before Running" so it runs silently.

Caveat: this runs when you open the app, not when you copy. Some iOS versions show a "pasted from" banner when a shortcut reads the clipboard. Test this on your phone before you share the setup with others.

## The *Wash Clipboard* shortcut

The clipboard cleaning rules are in [`src/clean.js`](../src/clean.js). A Shortcut can't run JavaScript, so use the rules as a list of params to remove:

1. **Get Clipboard**
2. **Text** (set it to the list below, one per line) and **Split** it
3. Repeat **Replace Text** (regex on) for each param, or use one regex from the list below
4. **Set Clipboard** to the result

The shortcut needs to handle these cases:

- Remove `utm_*`, `fbclid`, `gclid`, `msclkid`, `igsh`, `mc_eid`, `_hsenc`, `ref_src` and the other global params.
- For X / Twitter post links, remove the whole query.
- For YouTube, remove `si`, `feature`, `pp`, `ab_channel`. Keep `v`, `t` and `list`.
- For Amazon product pages, keep only `amazon.com/dp/ASIN`.

**Correction:** the regex in an earlier draft only covered `utm_`, `fbclid`, `gclid`, `mc_` and `igshid`. That misses most of the list, so use the full `src/clean.js` list instead.

Rules are complex enough that a Shortcut version will drift from the JavaScript. Keep the tests in `test/clean.test.js` as the reference, and run the Shortcut against them by hand after each change.

## Share the shortcut

Shortcuts → select *Wash Clipboard* → Share → Copy iCloud Link. Publish the link with these instructions.

## Test checklist (not done yet)

- [ ] Copy an X link with `?s=20&t=…`, press the button, paste: the clean link comes out.
- [ ] Copy a YouTube link with `&t=42s&si=…`: keeps `t=42s`, drops `si`.
- [ ] Copy a link with no trackers: comes out unchanged.
- [ ] Copy plain text that isn't a link: comes out unchanged.
- [ ] Automation runs without a prompt on the apps you picked.
