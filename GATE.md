# Gate record — Headlines 1.30 (first public release)

How this release was reviewed before publication, what the reviewers
found, and what was fixed or accepted. All reviewers named here are
automated AI tools; no human attorney reviewed this release, and
nothing in this record is a legal opinion or a certification.

## The stack, in order

1. **Scanners** — a grep-class credential sweep and an
   outward-identity scan of the exact public tree (no dedicated
   secrets scanner is installed in this environment — item 5
   states the method honestly): no leaks, no personal data beyond
   the author's public name, GitHub handle, and the home region
   noted in item 5, no machine names, no working or review files.
2. **Copilot CLI gate** — full review of v1.15 (1 blocker, 11 majors,
   14 minors, all dispositioned), then fix-hunk re-checks of every
   later version: v1.19 (0/3/8, then 0/0/3, then 0/0/0 across three
   rounds), v1.20 (1 blocker, 2 majors, 5 minors — the blocker was a
   tree that did not compile), v1.21 (0/0/4), v1.22 (0/0/0),
   v1.23 (0/0/0), v1.24 (0/0/3 — three verified minors in the new
   feed-management code, all fixed — then 0/0/0 on the fix hunks,
   and 0/0/0 on the post-checkpoint accuracy fixes), v1.25 (0/0/0 —
   the story-photos opt-in code delta, every claim verified correct
   on the first pass; the v1.25 text delta re-checked alongside it
   at 0/0/1 — the one minor was this stack line's own first draft
   claiming the text result before the text check had run; the
   line was corrected and the correction re-checked), v1.26 (0/0/0 —
   the no-active-feeds delta: eight claims covering the removed
   default fallback, the one-time migration that keeps existing
   installs' feeds, the CLEAR ALL reset, and the finder, all
   verified correct on the first pass, text delta included),
   v1.27 (first pass: claims 1–5 and 8 correct; one minor — the
   illustration API fetcher followed redirects automatically — and
   two majors: resolved illustrations lost across a feed refresh,
   and this file's own text still on 1.26; all three fixed; the
   fix round found one further minor, the API deadline bounding
   only body reads, fixed so a deadline check opens every hop;
   this file's outcome line was that round's one post-screen
   item, discharged in 1.28), v1.28 (0/0/0 — ten claims covering
   the illustrations default-off change and first-enable notice,
   the completed attribution fields and credits view, the Commons
   Restrictions/NonFree filter, the broadened guard vocabulary,
   the feed fetcher's per-hop private-address check, the
   credential refusal and cleartext warning, the
   illustration-lookup user-agent, and the cache-format change,
   all verified correct on the first pass; the re-check's one
   disclosed gap — the in-app credits text not read line-by-line —
   was closed by a coordinator grep whose only hits were accurate
   per-version history), v1.29 (0/0/0 — eight claims covering the
   display-time blur on every background, the credits-panel claim
   gating, the crossfade landing hold, attribution completeness
   at acceptance and on cache load, the added guard stems, the
   lookup user-agent version, and the in-code texts, all verified
   correct; three diff-limited minors were verified or fixed
   against the full source by the coordinator, and the two fix
   hunks were re-checked at 0/0/0), v1.30 (0/0/0 — six
   feature-removal claims: no illustration lookup code remains,
   no illustration setting remains, no illustration state or
   cache fields remain, the blur path is intact as the only
   background path, everything else is unchanged apart from the
   case-insensitive redirect-downgrade test, and the in-code
   texts describe v1.30 truthfully; all verified correct on the
   first pass).
3. **Antigravity adversarial pass** — review of v1.19: 0 blockers,
   5 majors, 6 minors, 1 note. Re-check of the fixes in v1.22: four
   majors confirmed fixed, the fifth (image pipeline) left two
   minor gaps, both fixed in v1.23 and verified in the Copilot
   re-check of that version.
4. **Legal Checkpoint** — a five-model automated legal-risk screen
   (Copilot, Antigravity, Claude, Codex, Gemini) over the full
   staged package (README, INSTALL, CHANGELOG, PHOTO-CREDITS,
   LICENSE, source, manifest, Makefile) under the project's
   Legal Checkpoint Protocol v1.4. The full record of every run
   is kept with the project records (LEGAL-CHECK.md); what
   follows is the chronology, in past tense, with each item's
   resolution scoped to what actually resolved it.

   - **Run on the 1.23 package (Dec 27, 2026): held — escalation
     pending.** Two escalate-to-attorney flags, both about the
     app's content model rather than its text: (E1) full-screen
     display and blurred-fill compositing of publishers' feed
     photos in a distributed app, and (E2) the compiled-in feed
     list's use of Google News RSS search endpoints, together
     with publisher feeds whose terms may restrict redistribution
     in third-party apps. The owner took the design-change route:
     rather than accept the flagged design or send it to an
     attorney, he had the app changed.
   - **Version 1.24** removed the Google News RSS endpoints and
     the full-screen and blurred-fill-composite display of feed
     photos (thumbnails only, licensed backdrops, direct
     publisher RSS only, user-editable feed list). **Re-run on
     1.24: held — escalation pending.** The removed conduct was
     not re-raised; the flags landed on what the design change
     had kept: (E3) displaying publishers' feed photos at any
     size may itself require permission, (E4) the shipped direct
     publisher feeds' terms were not verified for a distributed
     app's use, and a fix-tier flag on the Chrome user-agent
     practice — disclosed in the README, but disclosure is not
     the owner's acceptance.
   - **The owner then ruled by design twice more.** Version 1.25
     made story photos ship OFF by default, with a Settings
     opt-in restoring the 1.24 thumbnail behaviour — the E3
     design-out for the shipped default (its residual, opt-in
     display, was still open at that point). Version 1.26
     removed the shipped active feed defaults — no feed is
     switched on as shipped, and the former defaults survive
     only as a built-in directory, data in the app, never
     fetched, which the user searches and adds from in
     Settings → Feeds — the E4 design-out for the shipped
     product (its residual, the directory feeds' unverified
     terms, was still open at that point). An install that ran
     an earlier version keeps its feeds: the old shipped list is
     written out as that install's own saved list on first run.
   - **The Chrome user-agent practice was resolved by the
     owner's explicit documented acceptance** on the record
     (Dec 27, 2026, 6:01 PM ET): the practice as disclosed in
     the README, accepted with the direction to run the
     checkpoint and publish.
   - **Re-run on the final 1.26 package (Dec 27, 2026): held —
     two escalations, one seat short.** The user-agent item was
     closed by the acceptance, and neither removed conduct was
     re-raised. Two new escalate-to-attorney flags named the
     residuals precisely: (E5) an opted-in user still displays
     publisher photos without documented permission, and (E6)
     the directory still offers ten feeds whose terms were
     never verified, user selection notwithstanding. The Gemini
     seat did not run (AI Studio free-tier quota refusals, three
     attempts) and was recorded as a shortfall owed to the next
     run. The run's verified fix-tier text items were queued for
     the resolution round and are applied in the 1.27 package
     (this chronology among them; the INSTALL environment-
     password note; the CC0 license in the README's parenthetical;
     the softened "outlet's own servers" sentence; the
     sideloading-risk line; the "reduced size" wording item is
     moot — the thumbnail it described no longer exists).
   - **The owner's final rulings (Dec 27, 2026, evening)** closed
     both residuals. E5 was resolved **by design**: version 1.27
     removes the publisher-photo feature entirely — no feed photo
     is fetched or displayed at any setting — and gives stories
     per-article openly licensed illustrations instead (Openverse
     and Wikimedia Commons; CC0, public domain, CC BY and
     CC BY-SA only; credited on the face as illustrations). E6
     was resolved **by the owner's explicit documented
     decision**: RSS feeds are published by outlets to be fetched
     and displayed by readers; Headlines displays feed-provided
     headlines in a reader and taps through to the publisher for
     full stories; it does not republish full text or publisher
     photos; he accepts the remaining risk that individual feed
     terms vary and were not individually reviewed. Both decisions
     are recorded verbatim in substance in LEGAL-CHECK.md.
   - **Re-run on the final 1.27 package (Dec 27, 2026): held —
     two new escalations, full panel.** The panel completed all
     five seats for the first time since the 1.24 run (Gemini ran
     and returned no flags), and E6 stood closed by the owner's
     decision. Two new escalate-to-attorney flags landed on the
     illustration feature itself: (E7) its attribution was
     incomplete — the credit omitted the work's title, source and
     license links, the app cropped without indicating the change,
     and upstream license metadata does not itself prove an
     uploader held the rights; and (E9) illustrations on by
     default could pair an unvetted photograph of an identifiable
     person or business with an unrelated damaging headline
     (defamation / false light), with Commons Restrictions
     metadata unfiltered and the exclusion vocabulary narrow. The
     same run's third escalate (E8) was the directory feed-terms
     passage (E6) restated at escalate tier; it stood resolved by
     the owner's explicit documented decision recorded for E6 and
     was not a basis for that hold. The owner took the
     design-change route once more: version 1.28
     adopts the reviewers' named alternatives — illustrations off
     by default behind a first-enable notice, attribution
     completed and surfaced in the Photo credits panel,
     Restrictions and non-free filtering, the broadened guard
     vocabulary — and applies the run's verified fix-tier items
     (the feed fetcher's private-address check, the lookup
     user-agent's project address, credential-bearing feed
     addresses refused, and the text corrections).
   - The Legal Checkpoint re-ran on the 1.28 package on
     Dec 27, 2026 (207,977-byte input; all five seats read it in
     full — Gemini's first attempt was refused on its service's
     per-minute quota and its retry completed with NO FLAGS).
     24 flags raw, 0 noise. Two record items were discharged by
     this run's own GATE.md entries (the outcome line the
     CHANGELOG points to, and the v1.28 Copilot stack line above);
     the Chrome user-agent and the directory feed-terms residual
     stand closed on the owner's earlier documented decisions.
     One seat (Codex) raised the remaining illustration-pairing
     risk — a mismatched illustration, behind the opt-in, can
     still show a real, identifiable person behind an unrelated
     damaging headline — at escalate-to-attorney tier (E10; a
     second seat raised the same substance at note tier).
     **Publication was held at E10**: the owner's Dec 27, 2026,
     8:32 PM ET ruling adopted the design remedies but did not by
     its terms accept the risk remaining after them, and no
     attorney review was on record. The run's twelve verified
     fix-tier items were queued, unapplied at that point, in the
     project record for the resolution round; the screened tree
     stood unchanged as the record. Resolution: the owner's
     explicit documented decision on the remaining pairing risk,
     or attorney review, then the fix round and a confirmation
     re-run on the final text. No repository, release, or
     catalog submission existed yet.
   - The owner took the design-change route again on
     Dec 27, 2026, 9:23 PM ET — "Let's make all background photos
     blurred" — and version 1.29 implements it (every background
     blurred at render time; no code path shows a sharp
     background) together with the 1.28 run's twelve queued
     fix-tier items. The Legal Checkpoint re-ran on the final
     1.29 package on Dec 27, 2026 ET (Dec 27–28 UTC)
     (222,837-byte input,
     SHA-256 64b95f8a…; all five seats read it in full —
     Gemini's first attempt was refused on its service's
     per-minute quota and its retry completed with NO FLAGS).
     **Publication was held again, on the same point in its
     remaining form**: three seats (Copilot, Codex, Antigravity)
     credited the blur and still raised the pairing risk that
     remains after it at escalate-to-attorney tier (E11) — the
     blur is unverified on a device and cannot be certified to
     make every face, sign or landmark unrecognizable, the
     guard vocabulary cannot catch every damaging headline, and
     the Photo credits panel pairs the headline in text with
     the illustration's work title, which the blur does not
     touch — and Codex also re-raised the metadata-proves-rights
     residual at escalate tier (E12). Both flags name the same
     remedy: attorney review, or the owner's explicit
     documented acceptance of the risk remaining after the
     mitigations. Neither ruling on record accepts that
     remainder by its terms — both are design remedies — so the
     run stopped at the checkpoint, per the protocol. Six
     verified fix-tier items from this run were queued unapplied
     at that point in the project record (including a genuine
     defect the screen caught in the new attribution gate:
     Android's `optString` returns the literal string "null" for
     JSON null values, which the completeness checks would
     pass). No repository, release, or catalog submission
     existed yet. Full record: LEGAL-CHECK.md, "Headlines 1.29"
     section.
   - **The owner removed the flagged feature.** On
     Dec 27, 2026, 9:58 PM ET, the owner ruled: "Drop
     per-article illustrations — blurred bundled backdrops
     only, then publish." Version 1.30 implements it: the
     illustration feature is removed entirely — no Openverse or
     Wikimedia Commons lookups, no Story illustrations setting
     or first-enable notice, no illustration credits, no
     illustration fields in the cache (now format v4), no
     keyword extraction for images — and every story is shown
     over the bundled, credited backdrop photographs, still
     blurred at display time. E11 and E12 both attached to the
     removed feature; of the 1.29 run's six queued fix items,
     the three that concerned illustration code (the
     `optString` "null" defect, the Openverse Restrictions
     bypass, and the credits-panel headline↔title pairing) are
     moot with the feature gone, and the three text items (the
     scoped blur claim, this file's item 1 wording, and the
     CHANGELOG cache-format sentence) are fixed in the 1.30
     tree. The Legal Checkpoint re-ran on the final 1.30
     package on Dec 27, 2026 ET (175,844-byte input, SHA-256
     6646a842…; the full input was submitted to all five seats —
     Copilot's chunked-read log and Gemini's read_file log show
     full coverage, Claude and Codex took it on stdin,
     Antigravity's flags quote the input's last file). **No
     seat raised an escalate-to-attorney flag** (23 flags raw:
     Copilot 3, Claude 5, Codex 7, Antigravity 8, Gemini NO
     FLAGS) — E11 and E12 were not re-raised, because the
     feature they attached to no longer exists. The run's
     verified fix-tier items were applied (the CHANGELOG 1.29
     entry's two absolute blur sentences scoped in place, the
     1.28 and 1.29 bullets above put in the past tense, the
     README's private-address claim qualified in place, the
     "attribution is unchanged" wording corrected in
     PHOTO-CREDITS, the CHANGELOG and the source comment, and
     this file's item 1 and item 5 wording aligned), the fix
     hunks were re-checked by Copilot at 0 blockers / 0 majors,
     and a confirmation re-run on the fixed tree (176,611-byte
     input, SHA-256 bab04d35…) completed the panel again with
     **no escalate-to-attorney flag from any seat** (22 flags
     raw; Gemini NO FLAGS). Its remaining fix-tier items were
     wording qualifications of the same kind — the README
     backdrop and private-address sentences qualified in place,
     the backdrop labels scoped to "intended to be", the
     CHANGELOG opening's on-device caveat added, and this
     file's record lines completed — applied and re-checked by
     Copilot at 0 blockers / 0 majors, where the cycle closes
     under the protocol's capped-termination rule; the one
     substantive disposition was Codex's bundled-photo
     provenance flag, answered on the record: each bundled
     photo's provenance was human-verified page by page when
     the set was built and is recorded per photo in
     PHOTO-CREDITS.txt, and the backdrops-only design is the
     owner's documented ruling above. Full record:
     LEGAL-CHECK.md, "Headlines 1.30" section.
   - **Publication stop-point (Dec 27, 2026, ~10:35 PM ET).**
     With the checkpoint passed, the release keystore generated
     and the release-signed 1.30 build verified, publication
     halted at the repo-creation step: a runtime execution-risk
     notice flagged this staging tree's content, and git
     operations in it were prohibited without the owner's
     explicit approval of processing the folder (the same
     pattern as the Stillwatch publish halt earlier that day).
     The tree was left exactly as staged — no commit, no remote,
     nothing pushed. The owner approved processing the folder on
     Dec 28, 2026, 9:05 AM ET ("Proceed with the Headlines
     publish in that folder"), and publication resumed from the
     staged tree, unchanged.
   - **Publication completed (Dec 28, 2026).** The public
     repository `thatchmanai/headlines` was created from this
     staged tree and pushed; the v1.30 GitHub release carries
     the release-signed APK (SHA-256 8cabcc56…), verified by
     read-back — the release asset's API digest and an
     independent download both match the local build hash, and
     the README renders on the repository home. A 192×192
     `docs/icon.png` was added for the app catalogs. The clone
     kit was refreshed to the release-signed 1.30 APK, and the
     catalog submissions were filed: Immortal PR #288
     (starbrightlab/immortal, `catalog.json`, "Portal Originals")
     and OpenPortal PR #34 (andronedev/openportal, against
     `develop`) — both open for their maintainers at the time of
     this entry. Device install and the debug→release
     signing-line migration on the owner's aunt's Portal Mini
     remain owed: the Mini was unreachable on adb throughout,
     and the migration must not wipe her stored feed list when
     it happens. Full record: LEGAL-CHECK.md, completion
     section.
5. **Outward scan** of the final tree, repeated after every fix.
   The v1.28 scan (grep-class pattern review of the 18-file tree;
   no dedicated secrets scanner is installed on the build
   machine) found no hometown, email addresses, IP addresses,
   device serials, machine names, or credential references — only
   the intended public byline and generic build instructions.
   The v1.29 scan (same method, same 18 files) found the same:
   no hometown, email addresses, IP addresses (a carrier-grade
   NAT range in a code comment aside), device serials, machine
   names, or credential references. The v1.30 scan (same method,
   same 18 files) found the same again: no hometown named, email
   addresses, IP addresses (the same carrier-grade NAT range in
   a code comment aside), device serials, machine names, or
   credential references — the only credential-word hits are the
   documentation of the credential-URL refusal and the env-var
   keystore build instructions, which carry no secret values
   (only the public Android debug-keystore default, `android`).
   No hometown is named anywhere in the tree; the local feed
   directory and the local-story keyword list do name the
   author's home region next to his public name, which is
   recorded openly here rather than scanned away.

## Accepted residuals

Recorded openly as accepted residuals:

- A tap that lands during the 260 ms story crossfade is dropped by
  design; the next tap works.
- The feed fetcher's private-address check resolves host names
  separately from the connection, so a DNS answer that changes in
  between (rebinding) could still reach a private address. The
  check covers every resolved address, loopback, private,
  link-local, carrier-grade NAT and IPv6 unique-local ranges, and
  is re-run on every redirect hop.
- Backdrop and filter keyword matching uses whole words plus
  anchored stems; a stem can over-match (a place name containing a
  stem, for example). Matching only ever chooses a backdrop or a
  filter category — never story content.
- The four face pills' click listeners are a fallback path only;
  the touch interception is the tap path. Accessibility-service
  clicks on a pill are gated by the same wake-tap guard as finger
  taps.
