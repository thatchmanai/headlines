# Changelog

Headlines was designed, built, and iterated on one Portal Mini on a
single day — Dec 27, 2026. Versions 1.0–1.14 were bench builds from
that day's session; 1.15 was the first build to go through the full
reviewer gate, and 1.30 is the first public release. On-device
verification ended at v1.18; versions 1.19–1.30 were panel-reviewed
and compile-verified but not reinstalled on the device.

## 1.30 — Per-article illustrations removed; blurred bundled backdrops only

The Legal Checkpoint re-run on 1.29 credited the blur and still
held publication on the illustration feature itself: the pairing
risk that remains after the blur (E11), and the residual that
license metadata cannot prove an uploader held the rights (E12).
The owner took the design-change route once more and removed the
feature the two flags attach to.

- The per-article illustration feature is gone entirely: no
  Openverse or Wikimedia Commons lookups, no Story illustrations
  setting, no first-enable notice, no illustration credits, and
  no illustration fields in the headline cache — the cache
  format is now v4 (five fields per story; v2/v3 caches are
  still read for their headlines, and their illustration fields
  are dropped on the floor). The app fetches headline text only.
- Every story is shown over one of the bundled backdrop
  photographs, still blurred at display time as in 1.29. The
  bundled set and its credits are unchanged (PHOTO-CREDITS.txt).
- One defect fix in the feed fetcher: the redirect-downgrade
  refusal now tests URL schemes case-insensitively, so a feed
  address typed with an uppercase scheme cannot slip an
  https → http downgrade past it.
- Text corrections from the 1.29 round: the blur claims are
  scoped — the blur reduces detail; a large or well-known face,
  sign or landmark may still be recognizable — and the 1.29
  entry's cache-format sentence is corrected in place below (it
  was the 1.27 format that stored none of the attribution
  fields; the 1.28 format stored them but allowed them empty).

## 1.29 — Every background blurred; the 1.28 round's fixes

The Legal Checkpoint re-run on 1.28 closed the attribution and
feed-terms items and completed the full panel, but one flag
remained at escalate tier: behind the opt-in, a keyword-matched
illustration can still be a photograph of a real, identifiable
person or business standing behind an unrelated damaging
headline. The owner's mitigation, adopted as this release: blur
every background, to reduce the detail any background shows.
(Scoped in 1.30: a large or well-known face, sign or landmark
may still be recognizable, and the blur was not verified on a
device.)

- Every background on the face — a bundled backdrop or an
  illustration — is now displayed blurred: the picture is shrunk
  hard and stretched back at render time, to reduce detail; a
  large or well-known face, sign or landmark may still be
  recognizable (scoped in 1.30, as above). The blur is applied at
  display time to whatever background is selected; no code path
  shows a sharp background photograph. Backgrounds are
  atmosphere, not depiction. The bundled and openly licensed
  pictures' licenses permit the adaptation; the blur is a
  modification disclosed as such, and full attribution remains
  required (wording scoped in 1.30).
- Attribution is now a hard requirement, not a best effort: a
  lookup result whose work title, page address, or license
  address is missing is not accepted, and a cached illustration
  carried over from the 1.27 cache format — which stored none of
  those — or from the 1.28 format with any of them empty, is
  dropped on load and looked up afresh, so every
  illustration shown carries its complete credit.
- The no-illustration guard gains the remaining accusatory stems
  (sued, convicted, assault, robbery, theft, scam, harassment,
  corruption, felony, bribery, fired, and their inflections).
- The Photo credits panel no longer claims an illustration is
  "on the face" for a story whose illustration is merely
  resolved: the claim is gated on the setting being on and an
  illustration actually displayed. Its display note now names
  the blur, the darkening gradient, and the text drawn over the
  picture. An illustration landing during a story crossfade is
  held until the fade completes, so it cannot sit under the
  previous headline.
- Text corrections from the same round: the feed-address
  credential refusal is scoped in the panel and the README (it
  covers the username/password part; a token in an address's
  path or query is not detected and would be stored, displayed,
  and transmitted); illustrations are stated to be obtained
  independently and may occasionally coincide with a photograph
  the publisher used; the Privacy section discloses that the
  accepted picture is fetched from its serving host (and any
  redirect destinations), which sees the picture's address and
  the device's address; INSTALL carries the not-device-installed
  caveat for builds after 1.18 and hedges its first-add timing;
  and the license-metadata caveat now reads "license metadata as
  reported by those services (from uploaders and source
  collections), which they do not guarantee". The Legal
  Checkpoint re-ran on this package; its outcome is recorded in
  GATE.md.

## 1.28 — Illustrations behind an informed opt-in; the reviewers' fixes

The Legal Checkpoint re-run on 1.27 completed the full panel for
the first time and closed the feed-terms flag on the owner's
documented decision, but raised two flags on the illustration
feature itself: the attribution was incomplete (no work title,
source or license links; a truncated creator name; unfiltered
restricted Commons works), and default-on keyword pairing could
put an unvetted photograph of an identifiable person behind an
unrelated damaging headline. The owner chose one more design
round — the reviewers' own alternatives — over accepting the
residuals:

- Story illustrations are OFF as shipped. No lookup runs until
  the user turns the toggle on, and the first enable shows a
  plain notice — automatic, unvetted matching; a picture can
  mismatch the story and may show real, identifiable people —
  that the user acknowledges before the feature turns on.
- Attribution completed: each illustration now retains its work
  title, its page address, and its license's address alongside
  the creator (no longer truncated) and license, and the Photo
  credits panel shows the full credit for the illustration on
  the face, noting it is centre-cropped to fill the screen and
  downsampled when larger than the display.
- Commons works carrying Restrictions or non-free metadata are
  refused, on top of the license whitelist.
- The no-illustration guard's vocabulary is broadened to the
  accusatory set (accused, fraud, lawsuit, scandal, abuse,
  investigation, charges, and their kin), and the text scopes
  the guard as approximate rather than absolute.
- The feed fetcher now refuses private-network addresses on its
  first address and every redirect hop, as the illustration
  fetcher already did. The illustration lookup's user-agent
  carries the project's repository address, as Wikimedia's
  policy asks.
- A pasted feed address containing a username or password is
  refused (it would be stored and displayed in full), and adding
  an http:// feed draws a cleartext warning in the panel.
- Text corrections from the same round: the app displays
  headlines (not "headlines and summaries"); an illustration "is
  not chosen to depict the story's events", with the misleading
  possibilities stated; the license-metadata caveat (the
  services' crowdsourced metadata is not guaranteed) is stated
  in the README and PHOTO-CREDITS.txt; the Privacy section
  discloses that lookup keywords can include names from
  headlines, sent with the device's address; and the Known
  limitations name the mismatched-illustration risk plainly.
  The Legal Checkpoint re-ran on this package; its outcome is
  recorded in GATE.md.

## 1.27 — No publisher photos at all; openly licensed illustrations

The Legal Checkpoint re-run on 1.26 left the photo flag standing in
its narrowed form: even off by default with a Settings opt-in, the
app could display a publisher's photograph, and opt-in plus
attribution does not by itself establish the right. The owner's
answer is the final design change in this line: the publisher-photo
feature is removed, and stories get openly licensed illustrations
instead.

- The feed-photo path is deleted entirely: feed-supplied images
  (media:content, media:thumbnail, image enclosures, images in the
  article body) are no longer even read, and no publisher photo is
  fetched or displayed at any setting. The Story photos toggle from
  1.24/1.25 goes with it.
- Each story may now carry an illustration: keywords from the
  headline are looked up on Openverse (api.openverse.org, keyless),
  with Wikimedia Commons as the fallback. A result is accepted only
  when its license metadata is on a whitelist — CC0, public domain,
  CC BY, CC BY-SA; CC BY-NC, CC BY-ND and unlicensed results are
  rejected. The accepted picture is shown full-face with an
  on-screen credit — "Illustration: *maker* via Openverse ·
  CC BY 2.0" — and is always labelled an illustration, never the
  story's own photo. No match or a failure leaves the story on its
  bundled backdrop, and a story's resolved illustration is cached
  on the device so the lookup runs once per story.
- Editorial guards: obituary and police/arrest stories and
  headlines with grim vocabulary are never illustrated, and the
  lookup terms pass through the same stopword and sensitivity
  treatment as the backdrop rules. Settings gains a Story
  illustrations toggle (default on) as an off switch.
- The headline cache moves to a v2 format carrying the resolved
  illustration and its credit; a v1 cache is still read for its
  headlines, but its stored feed-photo addresses are deliberately
  dropped, never picked up as illustrations.
- The checkpoint's remaining flag — the feed directory's terms,
  unverified feed by feed — is resolved by the owner's explicit
  documented decision, recorded in GATE.md: RSS feeds are
  published to be fetched and displayed by readers, the app shows
  feed-provided headlines in a reader and taps through to the
  publisher, and it republishes neither full text nor publisher
  photos; he accepts the remaining risk that individual feed terms
  vary and were not individually reviewed. The Chrome user-agent
  acceptance from the 1.26 round stands. The Legal Checkpoint
  re-ran on this package; its outcome is recorded in GATE.md.

## 1.26 — No active feeds as shipped; a feed finder instead

The Legal Checkpoint re-run on 1.24 left a feed flag standing (E4 in
the project record): the shipped defaults themselves — ten publisher
feeds compiled in as the active list, their terms never reviewed.
The owner's answer is again a design change rather than an
acceptance: the app no longer ships with any feed switched on.

- A fresh install starts with an empty feed list: nothing is
  fetched, no stories rotate, and the face says so and points at
  Settings → Feeds.
- The ten former defaults become a built-in directory — name,
  address, category, search keywords — stored as data in the app
  and never fetched or polled. Settings → Feeds gains a finder:
  search by outlet name or by topic and place keywords, or browse
  by category (Local — Ohio Valley, National, World), and tap ADD
  to activate a feed at once. The paste-an-address add from 1.24
  stays, and an offering already in the list shows ADDED and cannot
  be added twice.
- Reset becomes CLEAR ALL: it empties the list, saves it empty, and
  leaves the user in front of the finder, instead of restoring the
  old defaults.
- Existing installs are not blanked: on the first run of 1.26, an
  install that ran an earlier version has the old shipped list
  written out as its own saved list, so its feeds carry over
  exactly. A list the user saved themselves — including one they
  emptied — is respected exactly as before.
- Nothing else changes: story photos still ship off with the
  Settings opt-in, and the filters, backdrops, and pills are as in
  1.25.

## 1.25 — Story photos off by default

After the Legal Checkpoint re-ran on the 1.24 package (see
GATE.md), the owner chose to narrow the design once more rather
than accept the remaining thumbnail flag as it stood:

- Story photos are OFF by default. As shipped, the app fetches
  and displays no publisher photo at all: every story face is the
  bundled licensed backdrop and the headline text, and no
  story-photo fetch is ever started.
- Settings gains a third toggle, Story photos (default OFF).
  Turning it on restores the 1.24 behaviour exactly — the story's
  own feed photo as a small, unmodified thumbnail with its
  "Photo via" credit. Turning it off removes any shown thumbnail
  at once, stops further photo fetches, and keeps a photo already
  in flight from landing on the face.
- Nothing else changes: the shipped direct feed list, feed
  management, the content filters, backdrops and pills are as in
  1.24.

## 1.24 — Design change: thumbnails, licensed backdrops, direct feeds

The Legal Checkpoint on the 1.23 package raised two
escalate-to-attorney flags, both about the app's content model
rather than its text: feed photos displayed full-screen and
composited into blurred-fill derivatives, and a compiled-in feed
list that reached two outlets through Google News RSS search
endpoints (see GATE.md). The owner chose the design-change route
over shipping the flagged design, and this release is that change:

- Feed photos are thumbnails now: small, shown at reduced size
  with their proportions kept, with a "Photo via" credit naming
  the feed they came from. The full-screen feed-photo path and the
  blurred-fill composite treatment are deleted — no code path
  renders a publisher's photo full-screen or composited.
- The full-screen backdrop is always one of the bundled, credited,
  openly licensed photographs.
- The shipped feed list is direct publisher RSS only. WTOV and
  Reuters, which arrived through Google News RSS search endpoints,
  are removed with the endpoints.
- The feed list is user-editable (Settings → Feeds → MANAGE): add
  any RSS/Atom feed by address, remove any feed including the
  shipped ones, reset to the shipped defaults. The list persists
  across restarts, and removing a feed removes its stories from the
  rotation.
- Photo credits completed for the Lorem Picsum photographs: three
  now carry their direct Unsplash page URLs in PHOTO-CREDITS.txt,
  resolved from the Picsum API by photo ID and verified against the
  pages themselves. The fourth (picsum 1031) could not be verified
  that way — its recorded page did not resolve — so it was replaced
  with a CC0 Wikimedia Commons photograph with complete provenance
  (see PHOTO-CREDITS.txt).
- The Legal Checkpoint re-ran on this package; its outcome is
  recorded in GATE.md.

## 1.23 — Adversarial re-check residuals

The adversarial re-check of 1.20–1.22 confirmed four of its five
majors fixed and no new blockers or majors; the fifth (the image
pipeline) had two minor gaps left, both fixed here: a feed's
`content:encoded` body is now searched for the story photo when the
short description has none (WordPress feeds put the photo in the
body), and a photo download that finishes while a *different*
story sharing the same image URL is on screen now lands on that
story too.

## 1.22 — Final re-check minors

The re-check of 1.21 came back with no blockers and no majors; its
four minors were dispositioned, and the three worth fixing are
fixed here: the headline-cache snapshot is now taken on the UI
thread (the worker thread only writes it), "cardiac arrests" is
struck from the arrest filter like the singular, "arresting" no
longer matches (an "arresting photo" is not a police story), and
"deadly"/"fatally" reach the grim backdrop. The fourth — the image
fetcher's remaining theoretical gaps (a non-image body served
under an image content type is remembered as dead, DNS answers are
checked separately from the connection) — is recorded as an
accepted residual in GATE.md.

## 1.21 — Re-check round on the 1.20 fixes

The fix-hunk re-check of 1.20 (1 blocker, 2 majors, 5 minors)
caught real defects in the fixes themselves; all are fixed here:

- A missing helper (the panel-open check the resume path calls)
  meant the 1.20 tree did not compile; the check now exists and is
  shared by both call sites.
- Cancelling a pill's delayed colour reset could strand that pill
  in its pressed colour; the cancel now restores it on the spot.
- The whole-word backdrop matching had dropped inflections
  (kills, crashed, flooding, farmers, democratic) and two local
  exclusions (Washington State, Washington University); anchored
  stem checks restore them, and the Capitol test no longer lets a
  local Washington dateline veto a national story — or vice versa.
- The Police and Arrest filter's exclusions no longer veto a story
  outright ("deputy mayor charged with…" is filtered again), and
  "arrests"/"arresting" match.
- The headline cache write is serialized, and the image fetcher's
  deadline now bounds the whole redirect chain, an HTML response
  or empty body counts as a transient failure rather than a
  permanently dead image, and the private-address check covers
  every resolved address, carrier-grade NAT and IPv6 unique-local
  ranges.

## 1.20 — Adversarial-review fixes

An automated AI adversarial review of the 1.19 build (0 blockers,
5 majors, 6 minors) — every checkable claim was verified against the
source, and the real ones are fixed here:

- A wake-up tap landing exactly on a faded pill could fire that pill
  through its click listener (the pills turn visible mid-gesture) —
  including HIDE STORY. Pill clicks now only count for a gesture that
  began with the pills shown, and the WEATHER pill re-checks its
  companion at tap time.
- Tapping WEATHER with the companion missing could freeze the
  rotation; the launch is guarded and only counts when it happens.
- Image fetching: redirects between HTTP and HTTPS are followed by
  hand (many image CDNs require it), streams and connections are
  closed on every path, private-network addresses are refused, a
  photo that finishes after a refresh still lands on its story, and
  URLs that can never be a photo (tracking pixels, undecodable
  responses) are remembered permanently instead of being re-fetched
  — and re-pinging their trackers — every refresh.
- Backdrop and filter matching is whole-word throughout: "corn" no
  longer fires on "corner", "barn" no longer fires on "Barnesville",
  a cardiac arrest is not a police story, and a deputy mayor is not
  a deputy. "President" only earns the Capitol backdrop alongside a
  genuinely national marker.
- One bundled backdrop was removed: reviewed closely, the dusk
  skyline used for local stories is a recognizable Chicago skyline —
  an identifiable real place, which does not ship as generic scenery.
  Local stories now alternate the two remaining anonymous scenes.
- Undated stories no longer claim to be "just in": they show no
  time and sort last in their source. The headline cache writes
  atomically. NEXT STORY re-seats itself from HIDE STORY's real
  width, so a larger accessibility font cannot overlap the two.
- Photo credits completed: license URLs in PHOTO-CREDITS.txt, and
  both credit texts now state that the photos are not covered by the
  app's license.

## 1.19 — Publish re-check fixes

The fix-hunk re-check of 1.15–1.18 verified most of the gate round
and caught real defects in the newest code. Fixed here:

- Pill gestures are now fully deterministic: a claimed pill gesture
  resolves even if the pills fade mid-press (it can no longer fire
  later on an unrelated tap); rotation pauses while a finger is on a
  pill; pill actions don't fire during a story crossfade, when the
  story on screen is not yet the story the counter names; dragging
  off a pill cancels it instead of firing it.
- Where two pills' expanded tap areas overlap, the nearest pill wins
  — the seam between HIDE STORY and NEXT STORY can no longer hand a
  tap to HIDE by ordering.
- Feed fetches refuse HTTPS→HTTP redirect downgrades, and the feed
  reader now has the overall deadline the 1.15 entry promised (45 s
  per feed, on top of the byte cap); an `Error` in a feed fetch can
  no longer wedge the refresh state.
- A story whose photo is still downloading shows its stock backdrop
  first instead of the *previous* story's photo; the real photo
  replaces it when it lands. Failed image URLs are retried on the
  next successful refresh round instead of being poisoned for the
  life of the process.
- A fetch completing while Settings or Credits is open updates the
  data without rotating the screen behind the panel.
- Date parsing now requires the whole string to match its pattern,
  so ISO offsets ("-05:00") are honoured instead of silently dropped.
- "Washington County / Township / State" stories no longer get the
  U.S. Capitol backdrop; the in-app photo credits carry the work and
  license URLs; the Settings empty state no longer claims stories
  are "filtered out" while the first fetch is still loading.
- Round 2 of the re-check caught two more: a finger held on a pill
  past the 10-second fade could leave rotation stalled (the fade now
  re-arms it), and the Makefile's signing passwords are variables
  (`KS_PASS` / `KEY_PASS`) instead of a hardcoded debug password.

## 1.18 — NEXT STORY pill

- New NEXT STORY pill, right of HIDE STORY: skip to the next story
  without hiding the current one. It is a full member of the pill row —
  same chrome, same 10-second idle fade, same generous tap area.
- Carries everything from 1.15–1.17 below.

## 1.17 — Timeline spacing

- The story text block's bottom padding rose (62dp → 84dp) so the
  timeline line (the story's time) clears the taller pill row with a
  measured 21px gap instead of touching it.

## 1.16 — HIDE STORY finger-tap fix

- A real finger tap that landed slightly outside the HIDE STORY pill's
  exact bounds used to fall through to the story face and open the
  article — machine-placed taps had verified the centre and missed
  this. Taps within 14dp of any pill now belong to that pill.
- Pills paint a pressed state the moment a finger lands — red for
  HIDE STORY, blue for the others — held briefly after the finger
  lifts, and the pills grew taller (~47dp targets).

## 1.15 — The gate round

The full reviewer-panel review of the app as it stood (1 blocker,
11 majors, 14 minors) and the fixes:

- Photo credits completed (author, license, source link, change
  notes for every bundled photo) and added in-app under
  Settings → Photo credits.
- Both BBC feeds moved to HTTPS — the HTTP URLs redirected in a way
  the fetcher didn't follow, so both had been silently dead.
- The wake-up tap (pills faded) no longer opens the story.
- Rotation can no longer freeze on a cancelled gesture.
- Story links restricted to http/https; image downloads capped in
  bytes and time, downsampled on both dimensions, decoded under a
  Throwable catch (an oversized image can no longer kill the app);
  tracking-pixel-sized images rejected in favour of the stock photo;
  failed image URLs are negative-cached and de-duplicated.
- Identifiable real places (a named hospital entrance, a specific
  church) removed as generic backdrops, in the assets and the code.
- The Police and Arrest News filter broadened to actually cover
  police news, with word-boundary matching so "DUI," and "OVI:" match
  and substrings don't over-fire; obituary link matching fixed.
- Fetch hardening: partial results survive a malformed feed, an
  overall deadline stops a dribbling server, HTTP status is checked,
  the current story is preserved across refreshes, UI updates are
  gated on the activity being resumed, and the empty state clears the
  previous story instead of leaving it frozen on screen.

## 1.12–1.14 — Pill fade, HIDE STORY

- All pills fade after 10 seconds without a touch and return on any
  touch (1.12).
- HIDE STORY pill (1.13–1.14): per-story dismiss with a persistent
  on-device hidden list, a Settings reset row, and the text block
  lifted so the timeline line clears the pill row.

## 1.9–1.11 — Content settings, companion pill

- Settings panel with Obituaries and Police and Arrest News toggles,
  effective immediately and persistent.
- WEATHER pill (bottom-centre) launches Stillwatch WX and hides
  itself when the companion isn't installed.

## 1.7–1.8 — Backdrop photos, low-resolution handling

- Bundled credited backdrops for stories with no feed photo, chosen
  by headline keywords; local stories get anonymous city scenes,
  international stories a blurred nondescript backdrop.
- Low-resolution feed photos shown sharp over a blurred fill of
  themselves instead of being stretched full-bleed.

## 1.2 — First working build

- The 12-feed set (locals round-robin first), 10-second rotation,
  15-minute refresh, tap-to-open in the browser, on-device cache so
  headlines show immediately after a reboot.
