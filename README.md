# Headlines

A rotating headline display for the Facebook Portal Mini. One story at a
time, full-screen, over a blurred photograph: a new headline
every 10 seconds, refreshed from the feeds every 15 minutes. The
photograph is one of the bundled backdrop photographs. Every
background is blurred (since 1.29): backgrounds are atmosphere,
not depiction; the blur reduces detail, though a large or
well-known face, sign or landmark may still be recognizable. It is never
a photo supplied by the story's own feed, which the app does not
fetch or display at any setting.
Tap a story to read it in the browser.
Built for a device that sits on a counter and is read from across the
room — big type, no accounts. It ships with no feed switched on: the
first time you open Settings you pick your feeds from a built-in
directory, or add your own by address.

Headlines is a single-file, framework-only Android app (no libraries, no
build system beyond a Makefile and the Android SDK tools), written for
the Portal Mini's Android 9/10 firmware (API 28+).

## The face

- **Story area** — source chip, headline (up to three lines), and the
  timeline line (how long ago, from the feed's own timestamp), over a
  blurred bundled backdrop photograph. The blur is applied to every
  background, to reduce detail; a large or well-known face, sign or
  landmark may still be recognizable.
- **HIDE STORY** (bottom-left) — removes the current story from the
  rotation. Hidden stories stay hidden across refreshes,
  reboots, and app updates (the most recent 200 hidden links are
  remembered; older ones can return); Settings has a reset.
- **NEXT STORY** — skip to the next story without hiding this one.
- **WEATHER** (bottom-centre) — one tap to the companion weather app,
  [Stillwatch WX](https://github.com/thatchmanai/stillwatch-wx), if it
  is installed. If it isn't, the pill simply isn't there.
- **SETTINGS** (bottom-right) — content filters, feed management,
  and photo credits.
- All four pills fade out after 10 seconds without a touch and come
  back on the next touch. The tap that wakes them never opens a story,
  and a tap anywhere near a pill belongs to the pill, not the story
  underneath.

## Feeds

**As shipped, no feed is active.** The app fetches nothing and shows
no stories until you add feeds. What it carries is a built-in
**directory** of direct publisher RSS feeds — outlet names,
addresses, and categories, stored in the app as data. The directory
is never fetched or polled; it is a list to choose from.

Settings → Feeds → MANAGE is the finder: search the directory by
outlet name, or by topic and place keywords ("NPR", "Ohio",
"business"), or browse it by category, and tap ADD on the outlets
you want. Adding a feed activates it at once. The directory holds:

- **Local — Ohio Valley:** WTRF, The Intelligencer, The Times
  Leader, Marietta Times
- **National:** ABC News, CBS News, NPR, Wall Street Journal
- **World:** BBC News, BBC US & Canada

Every directory entry is the outlet's own feed, published by the
outlet (or its parent company) at the outlet's own feed address,
and fetched from there once you add it. (Earlier builds in this
version line shipped an active default list, and two outlets — WTOV
and Reuters — arrived through Google News RSS search endpoints;
1.24 removed those endpoints and the outlets that arrived through
them, and 1.26 removed the active defaults themselves. See
`GATE.md`.)

**You can also add any RSS/Atom feed by its address**, and remove
any feed in your list. Changes take effect at once and persist
across restarts; CLEAR ALL empties the list and leaves you in front
of the finder to build a new one. A feed you add is fetched from
this device in exactly the same way as one from the directory, and
its stories carry its name — derived from the feed's address — on
the source chip. An address containing a username or password is
refused: it would be stored on the device, shown in the list in
full, and sent on every fetch. That refusal covers the address's
username/password part only; a token embedded in an address's path
or query string is not detected, and such an address would be
stored, displayed in the list, and transmitted to its host on every
fetch — do not paste token-bearing addresses. The panel warns you
when an address you add uses http://, because that feed is then
fetched in cleartext.

**Stated plainly:** the directory's local section is one region's
outlets. There is no ZIP-code setup in this release — a design for
generating the local layer from any ZIP was written during
development but is not built and is not included here. If your
region isn't the Ohio Valley, the national and world sections still
work, and you can add your own local feeds by address.

Stories are dealt round-robin by source, in your list's order, so a
prolific wire feed doesn't crowd out the local papers. Up to 60
stories rotate; the list is cached on the device, so a cold start
shows the last headlines immediately instead of a blank screen.

## Photos

No photo supplied by a story's own feed is ever fetched or displayed,
at any setting — that path does not exist in the app. The app looks
up no picture for any story either: an earlier per-article
illustration feature (openly licensed pictures found per story on
Openverse and Wikimedia Commons) was removed entirely in 1.30, on
the owner's decision after the gate's Legal Checkpoint re-ran on
1.29 — see `GATE.md`. The only pictures on the face are the bundled
backdrop photographs:

- **The backdrop** is one of the bundled photographs, chosen by
  headline keywords — a calm sky for grim and sports news, a storm
  field for weather and farm stories, the U.S. Capitol at dusk for
  U.S. politics, generic scenes intended to be anonymous for local
  stories, a city-lights backdrop intended to be nondescript for
  international and unmatched
  stories. Every backdrop is shown blurred. The choice is
  deterministic, so a story always wears the same backdrop.

Backdrops are intended as illustrations only — they do not depict
the story, and no backdrop is presented as the story's own
location, though a recognizable backdrop could be mistaken for a
depiction; the blur and this notice are the mitigations. They are
not labelled on the main display itself; this notice and the one in
**Settings → Photo credits** are where that is stated. The set
aims for no recognisable places, with one deliberate exception:
the U.S. Capitol
photograph illustrates U.S. federal-politics stories — the institution
those stories are about, used as a symbol, the way a newspaper icon
would be. Every bundled photo is credited in `PHOTO-CREDITS.txt` and
in the app itself under **Settings → Photo credits**.

## Content filters

Settings carries two big content toggles, both on by default:

- **Obituaries**
- **Police and Arrest News**

Classification is keyword-based and approximate, on the headline
(and, for obituaries, the link as well). Turning a category off removes its
stories immediately; turning it back on restores them, because the
unfiltered list is kept underneath.

## Privacy

- One permission: INTERNET. No accounts, analytics, advertising, crash
  reporting, location, or contacts.
- The app fetches the feeds in your list — the ones you have added
  from the built-in directory or by address; none are active as
  shipped. Feed servers see the device's IP address, as with any
  fetch, and a Chrome browser user-agent string: the app presents
  itself to feed servers as a Chrome browser, because several feeds
  serve a reduced response, or refuse, to clients that identify as
  unknown automated agents (observed during development). The
  practice is stated plainly here; the project's gate record
  (`GATE.md`) records the reviewers' terms-of-service flag on it
  and the owner's explicit acceptance of the practice on the
  record. No identifiers, cookies, or referrers are added by the
  app. The feeds are third-party services with their own terms.
- On the device, in private app storage: the headline cache, your
  settings (the two content filters), your feed list, and the list
  of hidden-story links (up to 200).
- Tapping a story opens it in the system browser. Only http/https
  links are allowed to leave the app.
- The directory's feeds are fetched over HTTPS, and the fetcher refuses
  a redirect that would downgrade a feed to HTTP. A feed you add
  yourself may use an http:// address and is then fetched in
  cleartext — that is why the app permits cleartext traffic. Feed
  fetches check the addresses a host name resolves to and refuse
  private-network addresses — the check runs on the first address
  and every redirect hop — so untrusted input is blocked from
  aiming the app at the local network in the ordinary case.
  The check is best-effort: names are resolved separately from the
  connection, so a DNS answer that changes in between (rebinding)
  is a known residual, recorded in `GATE.md`.

## Install

See `INSTALL.md`. In short: sideload the release APK with `adb`
(Portal devices have no Play Store for apps like this), or build from
source with `make`.

## Known limitations

- Feed discovery is the built-in directory (search and category
  browse) plus addresses you paste; the app derives a pasted feed's
  display name from its address. There is no wider web search for
  feeds and no OPML import.
- Keyword content filters are blunt: they will occasionally hide a
  story that merely mentions a funeral home, and miss a police story
  that uses none of the keywords.
- targetSdk 28: the app targets the Android 9 (API 28) behaviour
  level of the Portal firmware it was built for; API 28 is also
  the minimum it will install on.
- The display stays on while the app is in front (that is its job);
  on an OLED screen, long static display risks burn-in. The Portal
  Mini's panel is LCD.

## Credits

Created by Scott Thatcher, with Muse (Henry), an AI assistant —
design and build, with on-device verification on a real Portal Mini
through v1.18 (the later gate-fix and design-change builds, 1.19
through 1.30, were panel-reviewed and compile-verified but not
reinstalled on the device) — and gate review by automated AI
reviewers (Copilot and Antigravity, plus a five-model automated
legal-risk screening pass, the project's "Legal Checkpoint", whose
seats are named in `GATE.md`). The review is AI-assisted throughout:
it is not a legal opinion, no attorney reviewed this release, and
the named tools' makers do not endorse this project.

Headlines is an independent project. It is not affiliated with or
endorsed by Meta, Facebook, or any news outlet named in this
document; outlet names are used only to identify the device and
the feed sources. Headlines belong to their publishers; the
bundled photographs remain under their own licenses, named in
`PHOTO-CREDITS.txt`.

Development record: designed, built, and iterated through 31 version
codes (v1.0–v1.30) on a single day, Dec 27, 2026, on one Portal Mini —
including a full reviewer-panel gate on v1.15 (1 blocker, 11 majors,
14 minors, all dispositioned) and fix-hunk re-checks for every version
after it, with on-device verification of the user-facing changes
through v1.18; the v1.19–v1.23 gate-fix builds were panel-reviewed
and compile-verified but not reinstalled on the device, and 1.24–1.30 —
the design-change builds — were panel-reviewed and compile-verified the
same way. The re-checks' verified findings were fixed in the release
build (1.19 through 1.30); the few findings left open are recorded as
accepted residuals in `GATE.md`. Version 1.24 exists because the
Legal Checkpoint's escalation flags on the 1.23 package were resolved
by changing the app's design, on the owner's decision; version 1.25
narrows that design once more, on the same owner's decision after the
checkpoint re-ran on 1.24 — story photos off by default, with a
Settings opt-in; version 1.26 removes the shipped active feed
defaults on the same basis — no feed is switched on as shipped, and
the former defaults remain only as a searchable built-in directory;
version 1.27 removes the publisher-photo feature altogether —
no feed photo is fetched or displayed at any setting — and gives
stories openly licensed illustrations instead, found per-article
and credited on the face; version 1.28 moves those illustrations
behind an informed opt-in (off as shipped, with a first-enable
notice), completes their attribution in the Photo credits panel,
filters restricted Commons works, and broadens the no-illustration
guard, on the owner's decision after the checkpoint re-ran on 1.27;
and version 1.29 blurs every background on the face — backdrop or
illustration — on the owner's decision after the checkpoint re-ran
on 1.28, to reduce the detail any background shows, and applies
that run's verified fix-tier items. Version 1.30 removes the
per-article illustration feature entirely, on the owner's decision
after the checkpoint re-ran on 1.29: that run's two remaining
escalations attached to the illustration feature, and the shipped
app now fetches headline text only, over the bundled blurred
backdrops. The
checkpoint's remaining feed-terms
flag was resolved by the owner's explicit documented decision,
recorded in `GATE.md`. `GATE.md` tells that story.

## License

Source-available under the **PolyForm Noncommercial License 1.0.0**
(see `LICENSE`). In plain terms: you may use, copy, modify, and share
the software for noncommercial purposes — personal projects, research,
education, and noncommercial porting to other Portal hardware all count.
Commercial use is not permitted. PolyForm Noncommercial is not an
OSI-approved open-source license; it is a source-available license
with a noncommercial condition. This summary is informational only,
not legal advice; the full text of `LICENSE` controls, and its
permitted-purpose provisions define exactly who may use the
software and how.

The bundled backdrop photographs are **not** covered by that license;
they remain under their own licenses (CC BY 4.0, CC BY-SA 3.0, CC0,
and the Unsplash License) — see `PHOTO-CREDITS.txt`. No other
pictures are fetched or shown at run time.

---

Total time on this topic to this release: one day — Dec 27, 2026,
from the first build (v1.0) through this release (v1.30), including
the full reviewer-gate sequence recorded in `GATE.md`. (Topic time
and release time are the same here: the whole topic is that one day,
and this release is its only publication.)
