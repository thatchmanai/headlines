package dev.portal.headlines;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Xml;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.xmlpull.v1.XmlPullParser;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * Headlines — a rotating headline display for the Portal Mini.
 * Fetches RSS/Atom feeds directly (no account, no service). As
 * shipped (v1.26), no feed is active: the app carries a built-in
 * directory of direct publisher feeds that the user searches and
 * adds from in Settings, and any RSS/Atom address can be added by
 * hand. Nothing is fetched until the user adds a feed.
 * Crossfades one headline at a time over a blurred photograph.
 * No publisher photo is fetched or displayed at any setting
 * (v1.27 design change: the feed-photo path is removed entirely).
 * The only pictures on the face are the bundled licensed
 * backdrops, and every one of them is displayed blurred (v1.29):
 * backgrounds are atmosphere, not depiction. An earlier
 * per-article illustration feature (v1.27–v1.29: openly licensed
 * pictures found per-article on Openverse and Wikimedia
 * Commons) was removed entirely in v1.30, on the owner's
 * ruling: the app fetches headline text only, and no picture
 * is looked up for any story.
 * Auto-refreshes; tap opens the story. Framework-only, no
 * libraries, a single source file.
 */
public class MainActivity extends Activity {

    // ---- Built-in feed directory: name shown on screen, feed URL,
    // category, search keywords. DATA ONLY (v1.26 design change):
    // none of these feeds is active as shipped and none is ever
    // fetched until the user adds it from Settings -> Feeds, where
    // the directory is searched and browsed. Direct publisher RSS
    // only (v1.24 design change: the two outlets that arrived through
    // Google News RSS search endpoints — WTOV and Reuters — were
    // removed with the endpoints; see GATE.md). Before v1.26 this
    // list was the active default; installs that ran an earlier
    // version keep it as their saved list (see migrateFeedList).
    static final String[][] FEED_DIRECTORY = {
        {"WTRF",            "https://www.wtrf.com/feed/", "Local — Ohio Valley",
         "wheeling west virginia tv television local ohio valley"},
        {"The Intelligencer","https://www.theintelligencer.net/feed/", "Local — Ohio Valley",
         "wheeling newspaper local ohio valley"},
        {"The Times Leader","https://www.timesleaderonline.com/feed/", "Local — Ohio Valley",
         "martins ferry newspaper local ohio valley"},
        {"Marietta Times",  "https://www.mariettatimes.com/feed/", "Local — Ohio Valley",
         "marietta ohio newspaper local washington county"},
        {"ABC News",        "https://feeds.abcnews.com/abcnews/topstories", "National",
         "national us america television"},
        {"CBS News",        "https://www.cbsnews.com/latest/rss/main", "National",
         "national us america television"},
        {"NPR",             "https://feeds.npr.org/1001/rss.xml", "National",
         "national public radio us america"},
        {"BBC News",        "https://feeds.bbci.co.uk/news/rss.xml", "World",
         "world international britain uk british"},
        {"BBC US & Canada", "https://feeds.bbci.co.uk/news/world/us_and_canada/rss.xml", "World",
         "world us canada america international"},
        {"Wall Street Journal","https://feeds.a.dj.com/rss/RSSWorldNews.xml", "National",
         "business finance wall street world national"},
    };

    // The effective feed list: the user's saved list (Settings ->
    // Feeds). Each entry is {name, url, strip-suffix}; a feed added
    // by address has a name derived from its address and an empty
    // suffix. As shipped (v1.26) there is no default list: with no
    // saved list the app has no active feeds and fetches nothing,
    // until the user adds feeds from the built-in directory or by
    // address.
    java.util.List<String[]> feedDefs() {
        java.util.List<String[]> out = new ArrayList<>();
        android.content.SharedPreferences sp =
                getSharedPreferences("headlines", MODE_PRIVATE);
        if (sp.contains("feed_list")) {
            String saved = sp.getString("feed_list", "");
            if (saved != null && !saved.isEmpty()) {
                for (String line : saved.split("\n")) {
                    String[] p = line.split("\t", -1);
                    if (p.length >= 2 && p[0].length() > 0 && p[1].length() > 0)
                        out.add(new String[]{p[0], p[1], ""});
                }
            }
        }
        return out;   // a saved list stands even if it is empty;
                      // no saved list means no active feeds
    }

    // One-time v1.26 migration, run from onCreate before anything
    // reads the feed list. Before v1.26 an install with no saved
    // list silently used the shipped list as its active feeds; that
    // list was never the user's own choice, but blanking it on
    // update would still take a working screen dark. So: if this
    // install shows signs of an earlier version (a headline cache,
    // or any saved setting — both written only by a version that
    // has run before), the old shipped list is written out as the
    // saved list and the install keeps exactly the feeds it had.
    // A genuinely fresh install has neither cache nor settings and
    // starts with no active feeds, as v1.26 ships. The
    // "feed_setup_done" marker makes the check run once, so
    // settings a v1.26 user saves later can never retrigger it.
    void migrateFeedList() {
        android.content.SharedPreferences sp =
                getSharedPreferences("headlines", MODE_PRIVATE);
        if (sp.contains("feed_list") || sp.contains("feed_setup_done")) return;
        boolean legacy = cacheFile().exists() || !sp.getAll().isEmpty();
        android.content.SharedPreferences.Editor ed = sp.edit();
        ed.putBoolean("feed_setup_done", true);
        if (legacy) {
            StringBuilder sb = new StringBuilder();
            for (String[] d : FEED_DIRECTORY)
                sb.append(d[0]).append('\t').append(d[1]).append('\n');
            ed.putString("feed_list", sb.toString());
        }
        ed.apply();
    }

    void saveFeedDefs(java.util.List<String[]> defs) {
        StringBuilder sb = new StringBuilder();
        for (String[] d : defs) sb.append(d[0]).append('\t').append(d[1]).append('\n');
        getSharedPreferences("headlines", MODE_PRIVATE).edit()
                .putString("feed_list", sb.toString()).apply();
    }

    // The Feeds panel's reset (v1.26): clears the active list to
    // empty and saves it that way (a saved empty list stands, like
    // any saved list), leaving the user in front of the finder to
    // build a new one. Before v1.26 this restored the shipped list.
    void clearFeedDefs() {
        saveFeedDefs(new ArrayList<String[]>());
    }

    // The host of a feed address, or null when the address has no
    // usable one (the add-feed validation: a pasted "https:///x.y"
    // must not pass on the strength of its fallback name).
    static String feedHost(String url) {
        try {
            String h = new URL(url).getHost();
            return (h != null && h.length() > 0 && h.contains(".")) ? h : null;
        } catch (Exception e) {
            return null;
        }
    }

    // A feed's display name from its address: the host, minus the
    // usual feed-server prefixes ("feeds.bbci.co.uk" -> "bbci.co.uk").
    static String feedNameFor(String url) {
        String host = feedHost(url);
        if (host != null) {
            String h = host.toLowerCase(Locale.US);
            for (String pre : new String[]{"www.", "feeds.", "feed.", "rss."})
                if (h.startsWith(pre)) { h = h.substring(pre.length()); break; }
            if (h.length() > 0) return h;
        }
        return url;
    }
    static final int[] CHIP_COLORS = {
        0xFF7FB2F0, 0xFFF0A35E, 0xFF8FD0A8, 0xFFE8C97A, 0xFFC9A8E8, 0xFFF28B82,
        0xFF8AB4F8, 0xFFF4A9C0, 0xFFE57373, 0xFFCE93D8, 0xFFB0BEC5, 0xFFFFB74D
    };

    static final long ROTATE_MS = 10000;
    static final long REFRESH_MS = 15 * 60 * 1000;
    static final int MAX_ITEMS = 60;
    static final String UA = "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Mobile Safari/537.36";

    static class Item {
        String source; int color; String title; String link; long when;
    }

    final Handler ui = new Handler(Looper.getMainLooper());
    final List<Item> items = new ArrayList<>();
    final List<Item> master = new ArrayList<>();   // unfiltered; items is the filtered view
    FrameLayout settingsPanel, creditsPanel, feedsPanel;
    LinearLayout feedsListCol, finderListCol;
    TextView feedMsg, creditsBody;
    android.widget.EditText feedUrlInput, feedSearchInput;
    boolean resumed = false;
    boolean wakeOnlyTap = false;
    boolean fading = false;   // a story crossfade is in progress
    boolean downPillsShown = false;   // pills were shown when the current gesture began
    Runnable unpressTask;   // the delayed pressed-colour reset, cancellable
    TextView unpressPill;   // the pill that reset belongs to
    final Runnable retryTask = new Runnable() {
        @Override public void run() { startFetch(); }
    };
    TextView obitPill, arrestPill;
    TextView pillWx, pillSet, pillDismiss;
    // Pill-tap interception (Dec 27, 2026, live field report): a real
    // finger tap on a pill could miss the pill's small exact bounds —
    // the root face then treated it as a story tap and opened the
    // article, with no pressed feedback at all. dispatchTouchEvent
    // now claims any tap inside a pill's expanded hit rect, paints
    // the pill pressed (red for HIDE STORY) on DOWN, and runs the
    // pill's action on UP. pendingPill != null means the current
    // gesture belongs to a pill, never to the story face.
    TextView pillNext;
    TextView pendingPill;
    int pendingPillAction = -1;   // 0 = hide, 1 = weather, 2 = settings, 3 = next story
    final java.util.ArrayList<String> dismissed = new java.util.ArrayList<>();
    boolean pillsShown = true;
    final Runnable hidePillsTask = new Runnable() {
        @Override public void run() { fadePills(false); }
    };
    int idx = -1;
    long lastFetch = 0;
    boolean fetching = false;

    FrameLayout stage;
    ImageView photo;
    TextView chip, headline, meta, counter, status;

    final Runnable advanceTask = new Runnable() {
        @Override public void run() { advance(); }
    };
    final Runnable refreshTask = new Runnable() {
        @Override public void run() { startFetch(); ui.postDelayed(this, REFRESH_MS); }
    };

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        buildUi();
        migrateFeedList();
        loadCache();
        loadDismissed();
        applyFilters();
        if (!items.isEmpty()) { idx = 0; showCurrent(false); }
        else if (feedDefs().isEmpty())
            status.setText("No feeds yet.\nOpen Settings → Feeds to find and add feeds.");
        else status.setText("Getting the latest headlines…");
        // Warm the stock-photo cache off the UI thread (gate fix).
        new Thread(new Runnable() {
            @Override public void run() {
                for (String bk : new String[]{"sky", "storm", "capitol",
                        "city1", "city3", "blur1", "blur2"}) stockBitmap(bk);
            }
        }, "headline-stock").start();
        startFetch();
    }

    @Override protected void onResume() {
        super.onResume();
        resumed = true;
        ui.removeCallbacks(refreshTask);
        ui.postDelayed(refreshTask, REFRESH_MS);
        if (!panelOpen()) scheduleAdvance(ROTATE_MS);
        pokePills();
        // Companion presence can change while we were away.
        if (pillWx != null) {
            pillWx.setVisibility(getPackageManager()
                    .getLaunchIntentForPackage("dev.portal.weather") != null
                    ? View.VISIBLE : View.GONE);
        }
        if (!panelOpen() && !items.isEmpty()) showCurrent(true);
        if (System.currentTimeMillis() - lastFetch > 10 * 60 * 1000) startFetch();
    }

    @Override protected void onPause() {
        super.onPause();
        resumed = false;
        clearPendingPill(false);
        ui.removeCallbacks(advanceTask);
        ui.removeCallbacks(refreshTask);
        ui.removeCallbacks(hidePillsTask);
        ui.removeCallbacks(retryTask);
    }

    @Override protected void onDestroy() {
        clearPendingPill(false);
        ui.removeCallbacks(advanceTask);
        ui.removeCallbacks(refreshTask);
        ui.removeCallbacks(hidePillsTask);
        ui.removeCallbacks(retryTask);
        super.onDestroy();
    }

    @Override public void onBackPressed() {
        if (creditsPanel != null && creditsPanel.getVisibility() == View.VISIBLE) {
            creditsPanel.setVisibility(View.GONE);
            settingsPanel.setVisibility(View.VISIBLE);
        } else if (feedsPanel != null && feedsPanel.getVisibility() == View.VISIBLE) {
            feedsPanel.setVisibility(View.GONE);
            settingsPanel.setVisibility(View.VISIBLE);
        } else if (settingsPanel != null && settingsPanel.getVisibility() == View.VISIBLE) {
            closeSettings();
        } else {
            super.onBackPressed();
        }
    }

    // Pills fade after 10 s without a touch; any touch brings them
    // back (Dec 27, 2026 — same behaviour as the companion weather app).
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent ev) {
        if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN) {
            // Recorded before anything can change it: the pills'
            // own click listeners (below) use this to tell a genuine
            // press from a wake-up tap (adversarial-review fix).
            downPillsShown = pillsShown;
            cancelUnpress();
        }
        boolean onFace = (settingsPanel == null || settingsPanel.getVisibility() != View.VISIBLE)
                && (creditsPanel == null || creditsPanel.getVisibility() != View.VISIBLE)
                && (feedsPanel == null || feedsPanel.getVisibility() != View.VISIBLE);
        // A claimed pill gesture is resolved FIRST, whatever state the
        // pills or panels reached mid-gesture. Resolving it only
        // inside the pills-shown branch could leave the claim set
        // after a long press straddling the fade, to fire on some
        // later unrelated tap (publish re-check fix).
        if (pendingPill != null) {
            if (ev.getAction() == android.view.MotionEvent.ACTION_UP) {
                final int act = pendingPillAction;
                boolean inRect = pillAt(ev.getRawX(), ev.getRawY()) == pendingPill;
                clearPendingPill(inRect);
                pokePills();
                boolean fired = false;
                // Fire only on the face, not mid-crossfade (the story
                // on screen is not yet the story idx names), and only
                // if the finger lifted on or near the pill — dragging
                // off a pill is a cancel, not a press.
                if (onFace && !fading && inRect) {
                    if (act == 0) { dismissCurrent(); fired = true; }
                    else if (act == 3) { advance(); fired = true; }
                    else if (act == 1) {
                        // fired only on an actual launch: a missing
                        // or unlaunchable companion must not freeze
                        // the rotation (adversarial-review fix).
                        try {
                            Intent wx = getPackageManager().getLaunchIntentForPackage("dev.portal.weather");
                            if (wx != null) { startActivity(wx); fired = true; }
                        } catch (Exception ignored) { }
                    } else if (act == 2) { openSettings(); fired = true; }
                }
                if (!fired) scheduleAdvance(6000);
                return true;
            }
            if (ev.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
                clearPendingPill(false);
                scheduleAdvance(6000);
                return true;
            }
            return true;   // MOVE etc.: the pill owns this gesture
        }
        // Pill taps are claimed here, before the face can see them —
        // but only on the news face (never over Settings/Credits,
        // whose own buttons handle their taps), and only while the
        // pills are actually shown (a tap on faded pills is a wake
        // tap, per the gate fix below).
        if (onFace && pillsShown) {
            if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                TextView hit = pillAt(ev.getRawX(), ev.getRawY());
                if (hit != null) {
                    pendingPill = hit;
                    pendingPillAction = hit == pillDismiss ? 0 : hit == pillWx ? 1 : hit == pillNext ? 3 : 2;
                    setPillPressed(hit, true);
                    // The story must not rotate out from under a
                    // finger that is already on a pill.
                    ui.removeCallbacks(advanceTask);
                    pokePills();
                    return true;
                }
            }
        }
        if (ev.getAction() == android.view.MotionEvent.ACTION_DOWN) {
            // If the pills were hidden, this tap's job is to wake
            // them — it must not ALSO open the story (gate fix).
            wakeOnlyTap = !pillsShown;
            pokePills();
        }
        return super.dispatchTouchEvent(ev);
    }

    // Cancelling the delayed reset must not strand the colour: the
    // pill it belonged to is restored on the spot (re-check fix).
    void cancelUnpress() {
        if (unpressTask != null) { ui.removeCallbacks(unpressTask); unpressTask = null; }
        if (unpressPill != null) { setPillPressed(unpressPill, false); unpressPill = null; }
    }

    void clearPendingPill(boolean holdColour) {
        final TextView p = pendingPill;
        pendingPill = null; pendingPillAction = -1;
        if (p == null) return;
        cancelUnpress();
        if (holdColour) {
            // Hold the pressed colour a beat after the finger lifts,
            // so the acknowledgement is actually seen (the finger was
            // covering the pill until now). The reset is tracked, and
            // cancelling it restores the colour immediately.
            unpressPill = p;
            unpressTask = new Runnable() {
                @Override public void run() {
                    unpressTask = null; unpressPill = null; setPillPressed(p, false);
                }
            };
            ui.postDelayed(unpressTask, 300);
        } else {
            setPillPressed(p, false);
        }
    }

    // The pill a point belongs to, or null. An exact hit wins
    // outright. Otherwise the EXPANDED hit rects (14dp on every side)
    // decide, and where two expanded rects overlap — neighbouring
    // pills sit closer than twice the expansion — the NEAREST pill by
    // distance to its real bounds wins, so the seam between HIDE
    // STORY and NEXT STORY can never hand a tap to the destructive
    // action by iteration order. The expansion exists because finger
    // taps land less precisely than machine-placed taps, especially
    // at the screen's bottom edge.
    TextView pillAt(float rawX, float rawY) {
        TextView[] pills = { pillDismiss, pillNext, pillWx, pillSet };
        TextView best = null;
        int bestDist = Integer.MAX_VALUE;
        for (TextView p : pills) {
            if (p == null || p.getVisibility() != View.VISIBLE) continue;
            android.graphics.Rect r = new android.graphics.Rect();
            p.getGlobalVisibleRect(r);
            if (r.contains((int) rawX, (int) rawY)) return p;
            android.graphics.Rect e = new android.graphics.Rect(r);
            e.inset(-dp(14), -dp(14));
            if (e.contains((int) rawX, (int) rawY)) {
                int dx = rawX < r.left ? r.left - (int) rawX
                        : rawX > r.right ? (int) rawX - r.right : 0;
                int dy = rawY < r.top ? r.top - (int) rawY
                        : rawY > r.bottom ? (int) rawY - r.bottom : 0;
                int d = dx * dx + dy * dy;
                if (d < bestDist) { bestDist = d; best = p; }
            }
        }
        return best;
    }

    // The pills' own click listeners are only a fallback — the
    // dispatchTouchEvent interception above is the tap path, and it
    // claims every tap that starts on a shown pill. A click that
    // arrives here therefore came from a gesture the interception
    // deliberately did not claim: a wake-up tap (the pills were
    // faded when the finger landed; fadePills makes them VISIBLE
    // mid-dispatch, and a visible view under the finger would
    // otherwise receive the click and fire — including HIDE STORY),
    // or a tap that landed during the fade-out (pillsShown is
    // already false by then, so downPillsShown is false). Both must
    // do nothing: the gesture's only job was to wake the pills.
    boolean pillClickOk() {
        return downPillsShown && !fading;
    }

    // True while Settings or Photo Credits covers the face: the
    // story underneath must not rotate or redraw behind the panel.
    boolean panelOpen() {
        return (settingsPanel != null && settingsPanel.getVisibility() == View.VISIBLE)
                || (creditsPanel != null && creditsPanel.getVisibility() == View.VISIBLE)
                || (feedsPanel != null && feedsPanel.getVisibility() == View.VISIBLE);
    }

    // Pressed feedback for the face pills. Normal styling matches the
    // pills' buildUi backgrounds; pressed is a solid, unmistakable
    // colour — red for HIDE STORY (as requested), blue for the
    // other three.
    void setPillPressed(TextView p, boolean pressed) {
        GradientDrawable gd = new GradientDrawable();
        if (pressed) {
            gd.setColor(p == pillDismiss ? 0xFFB3261E : 0xFF33658A);
        } else {
            gd.setColor(Color.argb(110, 8, 10, 18));
        }
        gd.setCornerRadius(dp(15));
        gd.setStroke(1, Color.argb(60, 255, 255, 255));
        p.setBackground(gd);
    }

    void pokePills() {
        if (!pillsShown) fadePills(true);
        ui.removeCallbacks(hidePillsTask);
        ui.postDelayed(hidePillsTask, 10000);
    }

    void fadePills(boolean show) {
        if (!show && pendingPill != null) {
            // The fade kills the gesture, and the face never saw
            // its DOWN — so nothing else re-arms rotation. Do it
            // here (re-check round 2 fix).
            clearPendingPill(false);
            scheduleAdvance(6000);
        }
        pillsShown = show;
        TextView[] pills = { pillWx, pillSet, pillDismiss, pillNext };
        for (final TextView p : pills) {
            if (p == null || p.getVisibility() == View.GONE) continue;
            p.animate().cancel();
            if (show) {
                float from = p.getAlpha();
                p.setVisibility(View.VISIBLE);
                p.setAlpha(from);
                p.animate().alpha(1f).setDuration(350);
            } else {
                p.animate().alpha(0f).setDuration(600).withEndAction(new Runnable() {
                    @Override public void run() {
                        if (!pillsShown) p.setVisibility(View.INVISIBLE);
                    }
                });
            }
        }
    }

    // ---------------- UI ----------------

    void buildUi() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(0xFF0B0E13);

        stage = new FrameLayout(this);
        root.addView(stage, new FrameLayout.LayoutParams(-1, -1));

        photo = new ImageView(this);
        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);
        stage.addView(photo, new FrameLayout.LayoutParams(-1, -1));

        View scrim = new View(this);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{0x00000000, 0x55000000, 0xE6000000});
        g.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        scrim.setBackground(g);
        FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-1, -1);
        stage.addView(scrim, sp);


        LinearLayout text = new LinearLayout(this);
        text.setOrientation(LinearLayout.VERTICAL);
        // Bottom padding must clear the pill row with a real gap:
        // pill top sits at ~63dp from the bottom (16dp margin +
        // ~47dp pill), so 62dp left the meta/timeline line touching
        // the pills (reported live, Dec 27). 84dp leaves ~21dp clear.
        text.setPadding(dp(40), 0, dp(40), dp(84));
        FrameLayout.LayoutParams tp = new FrameLayout.LayoutParams(-1, -2);
        tp.gravity = Gravity.BOTTOM;
        stage.addView(text, tp);

        chip = new TextView(this);
        chip.setTextSize(19);
        chip.setTypeface(Typeface.DEFAULT_BOLD);
        chip.setShadowLayer(6, 0, 2, 0xAA000000);
        text.addView(chip);

        headline = new TextView(this);
        headline.setTextSize(43);
        headline.setTextColor(Color.WHITE);
        headline.setTypeface(Typeface.DEFAULT_BOLD);
        headline.setMaxLines(3);
        headline.setEllipsize(android.text.TextUtils.TruncateAt.END);
        headline.setShadowLayer(8, 0, 3, 0xCC000000);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1, -2);
        hp.topMargin = dp(10);
        text.addView(headline, hp);

        meta = new TextView(this);
        meta.setTextSize(17);
        meta.setTextColor(0xFFC9D4E0);
        meta.setShadowLayer(5, 0, 2, 0xAA000000);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = dp(10);
        text.addView(meta, mp);

        counter = new TextView(this);
        counter.setTextSize(15);
        counter.setTextColor(0x99FFFFFF);
        FrameLayout.LayoutParams cp = new FrameLayout.LayoutParams(-2, -2);
        cp.gravity = Gravity.TOP | Gravity.RIGHT;
        cp.topMargin = dp(18); cp.rightMargin = dp(24);
        root.addView(counter, cp);

        // Companion switch chip (the standalone-pair convention, Dec 27, 2026):
        // one tap to the weather face. Hides itself if Stillwatch isn't installed.
        TextView wxChip = new TextView(this);
        pillWx = wxChip;
        wxChip.setText("WEATHER");
        wxChip.setTextSize(15);
        wxChip.setTypeface(Typeface.DEFAULT_BOLD);
        wxChip.setTextColor(0xFFE8EEF4);
        wxChip.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable cgd = new GradientDrawable();
        cgd.setColor(Color.argb(110, 8, 10, 18));
        cgd.setCornerRadius(dp(15));
        cgd.setStroke(1, Color.argb(60, 255, 255, 255));
        wxChip.setBackground(cgd);
        final Intent wxIntent = getPackageManager().getLaunchIntentForPackage("dev.portal.weather");
        if (wxIntent == null) wxChip.setVisibility(View.GONE);
        wxChip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (!pillClickOk()) return;
                try {
                    Intent wx = getPackageManager().getLaunchIntentForPackage("dev.portal.weather");
                    if (wx != null) startActivity(wx);
                } catch (Exception ignored) { }
            }
        });
        FrameLayout.LayoutParams wxp = new FrameLayout.LayoutParams(-2, -2);
        wxp.gravity = Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL;
        wxp.bottomMargin = dp(16);
        root.addView(wxChip, wxp);

        // Settings entry — bottom-right pill, same chrome family.
        TextView setChip = new TextView(this);
        pillSet = setChip;
        setChip.setText("SETTINGS");
        setChip.setTextSize(15);
        setChip.setTypeface(Typeface.DEFAULT_BOLD);
        setChip.setTextColor(0xFFE8EEF4);
        setChip.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable sgd = new GradientDrawable();
        sgd.setColor(Color.argb(110, 8, 10, 18));
        sgd.setCornerRadius(dp(15));
        sgd.setStroke(1, Color.argb(60, 255, 255, 255));
        setChip.setBackground(sgd);
        setChip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (pillClickOk()) openSettings(); }
        });
        FrameLayout.LayoutParams sxp = new FrameLayout.LayoutParams(-2, -2);
        sxp.gravity = Gravity.BOTTOM | Gravity.RIGHT;
        sxp.bottomMargin = dp(16); sxp.rightMargin = dp(18);
        root.addView(setChip, sxp);

        // Hide-story pill — bottom-left, completing the row. Removes
        // the current story from the rotation for good. Labelled
        // "HIDE STORY", not "DISMISS": dismiss reads as closing the
        // menu, hide-story names the thing it acts on (noted
        // Dec 27, 2026).
        TextView disChip = new TextView(this);
        pillDismiss = disChip;
        disChip.setText("HIDE STORY");
        disChip.setTextSize(15);
        disChip.setTypeface(Typeface.DEFAULT_BOLD);
        disChip.setTextColor(0xFFE8EEF4);
        disChip.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable dgd2 = new GradientDrawable();
        dgd2.setColor(Color.argb(110, 8, 10, 18));
        dgd2.setCornerRadius(dp(15));
        dgd2.setStroke(1, Color.argb(60, 255, 255, 255));
        disChip.setBackground(dgd2);
        disChip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (pillClickOk()) dismissCurrent(); }
        });
        FrameLayout.LayoutParams dxp = new FrameLayout.LayoutParams(-2, -2);
        dxp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        dxp.bottomMargin = dp(16); dxp.leftMargin = dp(18);
        root.addView(disChip, dxp);

        // Next-story pill — same row, right of HIDE STORY (added
        // Dec 27, 2026: "news needs a next story button — a pill
        // that disappears with the hide story, settings, etc."). It
        // is a full member of the pill family: same chrome, same
        // 10 s fade, same expanded-hit-rect tap handling. Tapping it
        // skips to the next story WITHOUT hiding the current one.
        // Left margin 168dp clears HIDE STORY's measured bounds
        // (18..144 at density 1) with a gap; the build verification
        // measures the real bounds and adjusts if they collide.
        TextView nextChip = new TextView(this);
        pillNext = nextChip;
        nextChip.setText("NEXT STORY");
        nextChip.setTextSize(15);
        nextChip.setTypeface(Typeface.DEFAULT_BOLD);
        nextChip.setTextColor(0xFFE8EEF4);
        nextChip.setPadding(dp(16), dp(13), dp(16), dp(13));
        GradientDrawable ngd = new GradientDrawable();
        ngd.setColor(Color.argb(110, 8, 10, 18));
        ngd.setCornerRadius(dp(15));
        ngd.setStroke(1, Color.argb(60, 255, 255, 255));
        nextChip.setBackground(ngd);
        nextChip.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { if (pillClickOk()) advance(); }
        });
        final FrameLayout.LayoutParams nxp = new FrameLayout.LayoutParams(-2, -2);
        nxp.gravity = Gravity.BOTTOM | Gravity.LEFT;
        nxp.bottomMargin = dp(16); nxp.leftMargin = dp(168);
        root.addView(nextChip, nxp);
        // The 168dp margin above is the measured fit at the default
        // font scale; once HIDE STORY has a real width (a larger
        // accessibility font makes it wider), re-seat NEXT STORY
        // from that width so the two can never overlap.
        disChip.post(new Runnable() {
            @Override public void run() {
                if (disChip.getWidth() <= 0) return;
                nxp.leftMargin = dp(18) + disChip.getWidth() + dp(24);
                nextChip.setLayoutParams(nxp);
            }
        });

        status = new TextView(this);
        status.setTextSize(24);
        status.setTextColor(0xFFC9D4E0);
        status.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams stp = new FrameLayout.LayoutParams(-1, -2);
        stp.gravity = Gravity.CENTER;
        root.addView(status, stp);

        root.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY; long downT;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = e.getX(); downY = e.getY(); downT = System.currentTimeMillis();
                    ui.removeCallbacks(advanceTask);
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_UP) {
                    float dx = Math.abs(e.getX() - downX), dy = Math.abs(e.getY() - downY);
                    boolean wake = wakeOnlyTap;
                    wakeOnlyTap = false;
                    if (!wake && !fading && System.currentTimeMillis() - downT < 400 && dx < dp(30) && dy < dp(30)) openCurrent();
                    scheduleAdvance(6000);
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_CANCEL) {
                    // A cancelled gesture must not freeze the
                    // rotation (gate fix): re-arm without a click.
                    wakeOnlyTap = false;
                    scheduleAdvance(6000);
                    return true;
                }
                return false;
            }
        });
        setContentView(root);

        // ---- Settings overlay (hidden until the SETTINGS pill is tapped) ----
        settingsPanel = new FrameLayout(this);
        settingsPanel.setBackgroundColor(Color.argb(218, 8, 10, 14));
        settingsPanel.setVisibility(View.GONE);
        settingsPanel.setClickable(true);
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView sTitle = new TextView(this);
        sTitle.setText("What shows on this screen");
        sTitle.setTextSize(27);
        sTitle.setTypeface(Typeface.DEFAULT_BOLD);
        sTitle.setTextColor(0xFFF2F6FA);
        col.addView(sTitle);
        col.addView(settingsRow("Obituaries", "show_obits", true));
        col.addView(settingsRow("Police and Arrest News", "show_arrests", true));
        col.addView(actionRow("Hidden stories", "RESET", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dismissed.clear();
                saveDismissed();
                applyFilters();
            }
        }));
        col.addView(actionRow("Photo credits", "VIEW", new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (creditsBody != null)
                    creditsBody.setText(CREDITS_TEXT);
                settingsPanel.setVisibility(View.GONE);
                creditsPanel.setVisibility(View.VISIBLE);
            }
        }));
        col.addView(actionRow("Feeds", "MANAGE", new View.OnClickListener() {
            @Override public void onClick(View v) { openFeeds(); }
        }));
        TextView doneBtn = new TextView(this);
        doneBtn.setText("DONE");
        doneBtn.setTextSize(17);
        doneBtn.setTypeface(Typeface.DEFAULT_BOLD);
        doneBtn.setTextColor(0xFFFFFFFF);
        doneBtn.setGravity(Gravity.CENTER);
        doneBtn.setPadding(dp(20), dp(12), dp(20), dp(12));
        GradientDrawable dgd = new GradientDrawable();
        dgd.setColor(0xFF33658A);
        dgd.setCornerRadius(dp(15));
        doneBtn.setBackground(dgd);
        doneBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { closeSettings(); }
        });
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(-1, -2);
        dlp.topMargin = dp(30);
        col.addView(doneBtn, dlp);
        FrameLayout.LayoutParams colp = new FrameLayout.LayoutParams(dp(660), -2);
        colp.gravity = Gravity.CENTER;
        settingsPanel.addView(col, colp);
        root.addView(settingsPanel, new FrameLayout.LayoutParams(-1, -1));

        // ---- Photo credits overlay ----
        creditsPanel = new FrameLayout(this);
        creditsPanel.setBackgroundColor(Color.argb(232, 8, 10, 14));
        creditsPanel.setVisibility(View.GONE);
        creditsPanel.setClickable(true);
        LinearLayout ccol = new LinearLayout(this);
        ccol.setOrientation(LinearLayout.VERTICAL);
        TextView cTitle = new TextView(this);
        cTitle.setText("Photo credits");
        cTitle.setTextSize(27);
        cTitle.setTypeface(Typeface.DEFAULT_BOLD);
        cTitle.setTextColor(0xFFF2F6FA);
        ccol.addView(cTitle);
        android.widget.ScrollView scroll = new android.widget.ScrollView(this);
        TextView cBody = new TextView(this);
        creditsBody = cBody;
        cBody.setText(CREDITS_TEXT);
        cBody.setTextSize(17);
        cBody.setTextColor(0xFFC9D4E0);
        cBody.setPadding(0, dp(14), dp(8), dp(14));
        cBody.setLineSpacing(0, 1.25f);
        scroll.addView(cBody);
        LinearLayout.LayoutParams scp = new LinearLayout.LayoutParams(-1, 0, 1f);
        scp.topMargin = dp(8);
        ccol.addView(scroll, scp);
        TextView cDone = new TextView(this);
        cDone.setText("DONE");
        cDone.setTextSize(17);
        cDone.setTypeface(Typeface.DEFAULT_BOLD);
        cDone.setTextColor(0xFFFFFFFF);
        cDone.setGravity(Gravity.CENTER);
        cDone.setPadding(dp(20), dp(12), dp(20), dp(12));
        GradientDrawable cgd2 = new GradientDrawable();
        cgd2.setColor(0xFF33658A);
        cgd2.setCornerRadius(dp(15));
        cDone.setBackground(cgd2);
        cDone.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                creditsPanel.setVisibility(View.GONE);
                settingsPanel.setVisibility(View.VISIBLE);
            }
        });
        LinearLayout.LayoutParams cdlp = new LinearLayout.LayoutParams(-1, -2);
        cdlp.topMargin = dp(16);
        ccol.addView(cDone, cdlp);
        FrameLayout.LayoutParams cfp = new FrameLayout.LayoutParams(dp(660), -1);
        cfp.gravity = Gravity.CENTER;
        cfp.topMargin = dp(70);
        cfp.bottomMargin = dp(70);
        creditsPanel.addView(ccol, cfp);
        root.addView(creditsPanel, new FrameLayout.LayoutParams(-1, -1));

        // ---- Feeds overlay (Settings -> Feeds -> MANAGE) ----
        feedsPanel = new FrameLayout(this);
        feedsPanel.setBackgroundColor(Color.argb(232, 8, 10, 14));
        feedsPanel.setVisibility(View.GONE);
        feedsPanel.setClickable(true);
        LinearLayout fcol = new LinearLayout(this);
        fcol.setOrientation(LinearLayout.VERTICAL);
        TextView fTitle = new TextView(this);
        fTitle.setText("Feeds");
        fTitle.setTextSize(27);
        fTitle.setTypeface(Typeface.DEFAULT_BOLD);
        fTitle.setTextColor(0xFFF2F6FA);
        fcol.addView(fTitle);
        TextView fNote = new TextView(this);
        fNote.setText("No feeds are active until you add them. Search the built-in "
                + "directory or browse by category, or paste any RSS/Atom address "
                + "below; changes are kept across restarts. Addresses with a "
                + "username or password in them aren't accepted, and an http:// "
                + "feed is fetched unencrypted. The credential check covers the "
                + "address's username/password part only: a token inside an "
                + "address's path or query is not detected, and such an address "
                + "would be stored, shown in this list, and sent to its host.");
        fNote.setTextSize(15);
        fNote.setTextColor(0xFFC9D4E0);
        fNote.setPadding(0, dp(8), 0, 0);
        fcol.addView(fNote);
        // ---- Feed finder: search + browse over the built-in
        // directory (data only; adding is what activates a feed) ----
        feedSearchInput = new android.widget.EditText(this);
        feedSearchInput.setHint("Search outlets or topics — NPR, Ohio, business");
        feedSearchInput.setTextSize(16);
        feedSearchInput.setTextColor(0xFFF2F6FA);
        feedSearchInput.setHintTextColor(0x99FFFFFF);
        feedSearchInput.setSingleLine(true);
        feedSearchInput.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
        feedSearchInput.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable schgd = new GradientDrawable();
        schgd.setColor(Color.argb(120, 20, 26, 36));
        schgd.setCornerRadius(dp(10));
        schgd.setStroke(1, Color.argb(90, 255, 255, 255));
        feedSearchInput.setBackground(schgd);
        LinearLayout.LayoutParams srlp = new LinearLayout.LayoutParams(-1, -2);
        srlp.topMargin = dp(12);
        feedSearchInput.setLayoutParams(srlp);
        feedSearchInput.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void afterTextChanged(android.text.Editable s) { refreshFinder(); }
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
        });
        fcol.addView(feedSearchInput);
        android.widget.ScrollView findScroll = new android.widget.ScrollView(this);
        finderListCol = new LinearLayout(this);
        finderListCol.setOrientation(LinearLayout.VERTICAL);
        findScroll.addView(finderListCol);
        LinearLayout.LayoutParams fnlp = new LinearLayout.LayoutParams(-1, dp(168));
        fnlp.topMargin = dp(6);
        fcol.addView(findScroll, fnlp);
        TextView yourLbl = new TextView(this);
        yourLbl.setText("YOUR FEEDS");
        yourLbl.setTextSize(13);
        yourLbl.setTypeface(Typeface.DEFAULT_BOLD);
        yourLbl.setTextColor(0xFF8AB4F8);
        yourLbl.setPadding(0, dp(12), 0, 0);
        fcol.addView(yourLbl);
        android.widget.ScrollView fscroll = new android.widget.ScrollView(this);
        feedsListCol = new LinearLayout(this);
        feedsListCol.setOrientation(LinearLayout.VERTICAL);
        fscroll.addView(feedsListCol);
        LinearLayout.LayoutParams fscp = new LinearLayout.LayoutParams(-1, 0, 1f);
        fscp.topMargin = dp(6);
        fcol.addView(fscroll, fscp);
        LinearLayout addRow = new LinearLayout(this);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        addRow.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams arlp = new LinearLayout.LayoutParams(-1, -2);
        arlp.topMargin = dp(14);
        addRow.setLayoutParams(arlp);
        feedUrlInput = new android.widget.EditText(this);
        feedUrlInput.setHint("https://example.com/feed");
        feedUrlInput.setTextSize(16);
        feedUrlInput.setTextColor(0xFFF2F6FA);
        feedUrlInput.setHintTextColor(0x99FFFFFF);
        feedUrlInput.setSingleLine(true);
        feedUrlInput.setInputType(android.text.InputType.TYPE_TEXT_VARIATION_URI);
        feedUrlInput.setPadding(dp(12), dp(9), dp(12), dp(9));
        GradientDrawable igd = new GradientDrawable();
        igd.setColor(Color.argb(120, 20, 26, 36));
        igd.setCornerRadius(dp(10));
        igd.setStroke(1, Color.argb(90, 255, 255, 255));
        feedUrlInput.setBackground(igd);
        addRow.addView(feedUrlInput, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView addBtn = new TextView(this);
        addBtn.setText("ADD");
        addBtn.setTextSize(16);
        addBtn.setTypeface(Typeface.DEFAULT_BOLD);
        addBtn.setTextColor(0xFFFFFFFF);
        addBtn.setGravity(Gravity.CENTER);
        addBtn.setPadding(dp(22), dp(9), dp(22), dp(9));
        GradientDrawable agd = new GradientDrawable();
        agd.setColor(0xFF33658A);
        agd.setCornerRadius(dp(14));
        addBtn.setBackground(agd);
        LinearLayout.LayoutParams ablp = new LinearLayout.LayoutParams(-2, -2);
        ablp.leftMargin = dp(12);
        addBtn.setLayoutParams(ablp);
        addBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { addFeedFromInput(); }
        });
        addRow.addView(addBtn);
        fcol.addView(addRow);
        feedMsg = new TextView(this);
        feedMsg.setTextSize(15);
        feedMsg.setTextColor(0xFFE8C97A);
        feedMsg.setPadding(0, dp(8), 0, 0);
        fcol.addView(feedMsg);
        LinearLayout fBtnRow = new LinearLayout(this);
        fBtnRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams fbrlp = new LinearLayout.LayoutParams(-1, -2);
        fbrlp.topMargin = dp(16);
        fBtnRow.setLayoutParams(fbrlp);
        TextView resetBtn = new TextView(this);
        resetBtn.setText("CLEAR ALL");
        resetBtn.setTextSize(15);
        resetBtn.setTypeface(Typeface.DEFAULT_BOLD);
        resetBtn.setTextColor(0xFFFFFFFF);
        resetBtn.setGravity(Gravity.CENTER);
        resetBtn.setPadding(dp(18), dp(11), dp(18), dp(11));
        GradientDrawable rgd = new GradientDrawable();
        rgd.setColor(0xFF4A545E);
        rgd.setCornerRadius(dp(14));
        resetBtn.setBackground(rgd);
        resetBtn.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                // v1.26 reset: the list goes to empty (and stays
                // there — it is saved empty), and the finder above
                // is where a new list starts.
                clearFeedDefs();
                feedMsg.setText("List cleared. Find feeds above to build a new one.");
                refreshFeedsPanel();
                refreshFinder();
                onFeedsChanged();
                feedSearchInput.requestFocus();
            }
        });
        fBtnRow.addView(resetBtn, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView fDone = new TextView(this);
        fDone.setText("DONE");
        fDone.setTextSize(17);
        fDone.setTypeface(Typeface.DEFAULT_BOLD);
        fDone.setTextColor(0xFFFFFFFF);
        fDone.setGravity(Gravity.CENTER);
        fDone.setPadding(dp(20), dp(12), dp(20), dp(12));
        GradientDrawable fgd = new GradientDrawable();
        fgd.setColor(0xFF33658A);
        fgd.setCornerRadius(dp(15));
        fDone.setBackground(fgd);
        fDone.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                feedsPanel.setVisibility(View.GONE);
                settingsPanel.setVisibility(View.VISIBLE);
            }
        });
        LinearLayout.LayoutParams fdlp = new LinearLayout.LayoutParams(0, -2, 1f);
        fdlp.leftMargin = dp(12);
        fBtnRow.addView(fDone, fdlp);
        fcol.addView(fBtnRow);
        FrameLayout.LayoutParams ffp = new FrameLayout.LayoutParams(dp(660), -1);
        ffp.gravity = Gravity.CENTER;
        ffp.topMargin = dp(56);
        ffp.bottomMargin = dp(56);
        feedsPanel.addView(fcol, ffp);
        root.addView(feedsPanel, new FrameLayout.LayoutParams(-1, -1));
    }

    // ---- Feed management (Settings -> Feeds) ----

    void openFeeds() {
        settingsPanel.setVisibility(View.GONE);
        feedMsg.setText("");
        refreshFeedsPanel();
        refreshFinder();
        feedsPanel.setVisibility(View.VISIBLE);
    }

    // ---- Feed finder (the built-in directory) ----

    // Rebuilds the finder list from the directory: with no search
    // text it is the browse view, grouped by category; with a search
    // it is the flat list of matches. An offering whose address is
    // already in the active list shows ADDED and cannot be added
    // twice.
    void refreshFinder() {
        if (finderListCol == null) return;
        finderListCol.removeAllViews();
        String q = feedSearchInput == null ? ""
                : feedSearchInput.getText().toString().trim().toLowerCase(Locale.US);
        java.util.Set<String> active = new java.util.HashSet<>();
        for (String[] d : feedDefs()) active.add(d[1]);
        String lastCat = null;
        boolean any = false;
        for (String[] e : FEED_DIRECTORY) {
            if (!q.isEmpty() && !directoryMatches(e, q)) continue;
            any = true;
            if (q.isEmpty() && !e[2].equals(lastCat)) {
                lastCat = e[2];
                TextView hdr = new TextView(this);
                hdr.setText(e[2].toUpperCase(Locale.US));
                hdr.setTextSize(13);
                hdr.setTypeface(Typeface.DEFAULT_BOLD);
                hdr.setTextColor(0xFF8AB4F8);
                hdr.setPadding(0, dp(12), 0, dp(2));
                finderListCol.addView(hdr);
            }
            finderListCol.addView(directoryRow(e, active.contains(e[1])));
        }
        if (!any) {
            TextView none = new TextView(this);
            none.setText("No outlets match that search. Try a name, a place, or a "
                    + "topic — or paste a feed address below.");
            none.setTextSize(15);
            none.setTextColor(0xFFC9D4E0);
            none.setPadding(0, dp(12), 0, dp(6));
            finderListCol.addView(none);
        }
    }

    // A directory entry matches when every word of the search appears
    // in its name, category, or keywords ("ohio news" needs both).
    static boolean directoryMatches(String[] e, String q) {
        String hay = (e[0] + " " + e[2] + " " + e[3]).toLowerCase(Locale.US);
        for (String tok : q.split("\\s+"))
            if (!hay.contains(tok)) return false;
        return true;
    }

    LinearLayout directoryRow(final String[] e, boolean added) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(10);
        row.setLayoutParams(rlp);
        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView nm = new TextView(this);
        nm.setText(e[0]);
        nm.setTextSize(18);
        nm.setTextColor(0xFFE8EEF4);
        texts.addView(nm);
        TextView ct = new TextView(this);
        ct.setText(e[2]);
        ct.setTextSize(12);
        ct.setTextColor(0x99FFFFFF);
        texts.addView(ct);
        row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView btn = new TextView(this);
        btn.setText(added ? "ADDED" : "ADD");
        btn.setTextSize(14);
        btn.setTypeface(Typeface.DEFAULT_BOLD);
        btn.setTextColor(0xFFFFFFFF);
        btn.setGravity(Gravity.CENTER);
        btn.setPadding(dp(16), dp(8), dp(16), dp(8));
        GradientDrawable bgd = new GradientDrawable();
        bgd.setColor(added ? 0xFF4A545E : 0xFF33658A);
        bgd.setCornerRadius(dp(12));
        btn.setBackground(bgd);
        if (!added) {
            btn.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { addFeedDef(e[0], e[1]); }
            });
        }
        row.addView(btn);
        return row;
    }

    // Adds one feed to the saved list — from the finder, or by
    // address. Duplicates are refused by address. The change takes
    // effect at once, like every feed-list change (onFeedsChanged).
    boolean addFeedDef(String name, String url) {
        java.util.List<String[]> defs = feedDefs();
        for (String[] d : defs) {
            if (d[1].equals(url)) {
                feedMsg.setText("That feed is already in the list.");
                return false;
            }
        }
        defs.add(new String[]{name, url, ""});
        saveFeedDefs(defs);
        feedMsg.setText("Added " + name + " — fetching it now.");
        refreshFeedsPanel();
        refreshFinder();
        onFeedsChanged();
        return true;
    }

    void refreshFeedsPanel() {
        feedsListCol.removeAllViews();
        final java.util.List<String[]> defs = feedDefs();
        if (defs.isEmpty()) {
            TextView none = new TextView(this);
            none.setText("No feeds are active. Add from the finder above, or paste "
                    + "a feed address below.");
            none.setTextSize(17);
            none.setTextColor(0xFFC9D4E0);
            none.setPadding(0, dp(14), 0, dp(6));
            feedsListCol.addView(none);
            return;
        }
        for (int i = 0; i < defs.size(); i++) {
            final int at = i;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
            rlp.topMargin = dp(14);
            row.setLayoutParams(rlp);
            LinearLayout texts = new LinearLayout(this);
            texts.setOrientation(LinearLayout.VERTICAL);
            TextView nm = new TextView(this);
            nm.setText(defs.get(i)[0]);
            nm.setTextSize(19);
            nm.setTextColor(0xFFE8EEF4);
            texts.addView(nm);
            TextView ur = new TextView(this);
            ur.setText(defs.get(i)[1]);
            ur.setTextSize(12);
            ur.setTextColor(0x99FFFFFF);
            ur.setSingleLine(true);
            ur.setEllipsize(android.text.TextUtils.TruncateAt.END);
            texts.addView(ur);
            row.addView(texts, new LinearLayout.LayoutParams(0, -2, 1f));
            TextView rm = new TextView(this);
            rm.setText("REMOVE");
            rm.setTextSize(14);
            rm.setTypeface(Typeface.DEFAULT_BOLD);
            rm.setTextColor(0xFFFFFFFF);
            rm.setGravity(Gravity.CENTER);
            rm.setPadding(dp(16), dp(8), dp(16), dp(8));
            GradientDrawable rgd2 = new GradientDrawable();
            rgd2.setColor(0xFF7A2E2E);
            rgd2.setCornerRadius(dp(12));
            rm.setBackground(rgd2);
            rm.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    java.util.List<String[]> cur = feedDefs();
                    if (at < cur.size()) {
                        String gone = cur.get(at)[0];
                        cur.remove(at);
                        saveFeedDefs(cur);
                        feedMsg.setText("Removed " + gone + ".");
                    }
                    refreshFeedsPanel();
                    refreshFinder();
                    onFeedsChanged();
                }
            });
            row.addView(rm);
            feedsListCol.addView(row);
        }
    }

    void addFeedFromInput() {
        // Whitespace goes first: a pasted address carrying a tab
        // would otherwise be truncated at the tab on save (tab is
        // the saved list's field separator).
        String u = feedUrlInput.getText().toString().replaceAll("\\s", "");
        String low = u.toLowerCase(Locale.US);
        boolean ok = (low.startsWith("http://") || low.startsWith("https://"))
                && feedHost(u) != null;
        if (!ok) {
            feedMsg.setText("That doesn't look like a feed address — "
                    + "it should start with https:// and name a site.");
            return;
        }
        // Credential-bearing addresses are refused (v1.28): an
        // address with a username or password in it would be saved
        // on the device and shown in this list in full, and the
        // credential would ride along on every fetch.
        try {
            String ui = new URL(u).getUserInfo();
            if (ui != null && ui.length() > 0) {
                feedMsg.setText("That address contains a username or password — "
                        + "feed addresses with credentials in them aren't accepted.");
                return;
            }
        } catch (Exception ignored) { }
        if (addFeedDef(feedNameFor(u), u)) {
            feedUrlInput.setText("");
            if (low.startsWith("http://")) {
                // The add stands, but the cleartext fact is stated
                // where the user can see it (v1.28).
                feedMsg.setText("Added " + feedNameFor(u) + ". Note: this feed uses "
                        + "http://, so it is fetched unencrypted.");
            }
        }
    }

    // A feed-list change takes effect at once: stories from removed
    // feeds leave the rotation (applyFilters checks membership) and a
    // fresh fetch runs against the new list. If a fetch is already in
    // flight it is working from the old list, so a follow-up fetch is
    // queued for the moment it lands (the add message promises one).
    boolean refetchPending = false;
    void onFeedsChanged() {
        applyFilters();
        if (fetching) refetchPending = true;
        else startFetch();
    }

    static final String CREDITS_TEXT =
            "The app never displays a photo supplied by a story's own feed, "
            + "and it looks up no picture for any story: the only pictures "
            + "on the face are the bundled backdrop photographs below. "
            + "Every backdrop is shown blurred, to reduce detail; a large "
            + "or well-known face, sign or landmark in one may still be "
            + "recognizable. Backdrops are intended as illustrations only "
            + "— they do not depict the story.\n\n"
            + "Storm over a sunflower field — \u201CCumulonimbus storm clouds over sunflower "
            + "field, Ukraine\u201D by Domalchuk, CC BY 4.0 "
            + "(creativecommons.org/licenses/by/4.0), via Wikimedia Commons: "
            + "commons.wikimedia.org/wiki/File:Cumulonimbus_storm_clouds_over_sunflower_field_Ukraine.jpg "
            + "Resized.\n\n"
            + "Calm sky — \u201CCalm after the storm\u201D by C. Duran/ESO, CC BY 4.0 "
            + "(creativecommons.org/licenses/by/4.0), via Wikimedia Commons: "
            + "commons.wikimedia.org/wiki/File:Calm_after_the_storm_(calm_after_storm2-cc).jpg "
            + "Cropped to the sky only, resized.\n\n"
            + "U.S. Capitol at dusk — \u201CCapitol at Dusk 2\u201D by Martin Falbisoner, "
            + "CC BY-SA 3.0 (creativecommons.org/licenses/by-sa/3.0), via Wikimedia Commons: "
            + "commons.wikimedia.org/wiki/File:Capitol_at_Dusk_2.jpg "
            + "Resized.\n\n"
            + "Skyscrapers from below — by Davide Ragusa, CC0 "
            + "(creativecommons.org/publicdomain/zero/1.0), via Wikimedia Commons: "
            + "commons.wikimedia.org/wiki/File:Skyscrapers_from_below_(Unsplash).jpg "
            + "Cropped and resized.\n\n"
            + "Cafe scene and blurred city lights — photographs by Adam Przewoski "
            + "(unsplash.com/photos/umchkHwkdyM), Wojtek Witkowski "
            + "(unsplash.com/photos/h7rOzTmGxWE), and Vadim Sherbakov "
            + "(unsplash.com/photos/xS_RzdD5CFE), "
            + "via Unsplash (Unsplash License, unsplash.com/license), distributed by Lorem Picsum. "
            + "The two night scenes are shown heavily blurred.\n\n"
            + "The bundled photos are not covered by the app's PolyForm Noncommercial "
            + "license; each remains under the license named above.";

    LinearLayout settingsRow(String label, final String key, boolean def) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(26);
        row.setLayoutParams(rlp);
        TextView lab = new TextView(this);
        lab.setText(label);
        lab.setTextSize(22);
        lab.setTextColor(0xFFE8EEF4);
        row.addView(lab, new LinearLayout.LayoutParams(0, -2, 1f));
        final TextView pill = new TextView(this);
        pill.setTextSize(16);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(0xFFFFFFFF);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(22), dp(9), dp(22), dp(9));
        pill.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                android.content.SharedPreferences sp = getSharedPreferences("headlines", MODE_PRIVATE);
                boolean now = !sp.getBoolean(key, def);
                sp.edit().putBoolean(key, now).apply();
                stylePill(pill, now);
                applyFilters();
            }
        });
        stylePill(pill, getSharedPreferences("headlines", MODE_PRIVATE).getBoolean(key, def));
        if (key.equals("show_obits")) obitPill = pill;
        else if (key.equals("show_arrests")) arrestPill = pill;
        row.addView(pill);
        return row;
    }

    LinearLayout actionRow(String label, String btnText, View.OnClickListener act) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(-1, -2);
        rlp.topMargin = dp(26);
        row.setLayoutParams(rlp);
        TextView lab = new TextView(this);
        lab.setText(label);
        lab.setTextSize(22);
        lab.setTextColor(0xFFE8EEF4);
        row.addView(lab, new LinearLayout.LayoutParams(0, -2, 1f));
        TextView pill = new TextView(this);
        pill.setText(btnText);
        pill.setTextSize(16);
        pill.setTypeface(Typeface.DEFAULT_BOLD);
        pill.setTextColor(0xFFFFFFFF);
        pill.setGravity(Gravity.CENTER);
        pill.setPadding(dp(22), dp(9), dp(22), dp(9));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(0xFF33658A);
        gd.setCornerRadius(dp(14));
        pill.setBackground(gd);
        pill.setOnClickListener(act);
        row.addView(pill);
        return row;
    }

    // ---- Dismissed (hidden) stories ----

    void loadDismissed() {
        dismissed.clear();
        String s = getSharedPreferences("headlines", MODE_PRIVATE)
                .getString("dismissed_links", "");
        if (s != null && !s.isEmpty()) {
            for (String link : s.split("\n")) {
                if (!link.isEmpty()) dismissed.add(link);
            }
        }
    }

    void saveDismissed() {
        while (dismissed.size() > 200) dismissed.remove(0);
        StringBuilder sb = new StringBuilder();
        for (String link : dismissed) sb.append(link).append('\n');
        getSharedPreferences("headlines", MODE_PRIVATE).edit()
                .putString("dismissed_links", sb.toString()).apply();
    }

    void dismissCurrent() {
        if (items.isEmpty() || idx < 0 || idx >= items.size()) return;
        String link = items.get(idx).link;
        if (link != null && !link.isEmpty() && !dismissed.contains(link)) {
            dismissed.add(link);
            saveDismissed();
        }
        applyFilters();
        if (!items.isEmpty()) {
            if (idx < 0 || idx >= items.size()) idx = 0;
            showCurrent(true);
            scheduleAdvance(ROTATE_MS);
        } else {
            status.setText("Nothing left to show right now.");
        }
    }

    void stylePill(TextView pill, boolean on) {
        pill.setText(on ? "ON" : "OFF");
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(on ? 0xFF2E7D4F : 0xFF4A545E);
        gd.setCornerRadius(dp(14));
        pill.setBackground(gd);
    }

    void openSettings() {
        ui.removeCallbacks(advanceTask);
        android.content.SharedPreferences sp = getSharedPreferences("headlines", MODE_PRIVATE);
        if (obitPill != null) stylePill(obitPill, sp.getBoolean("show_obits", true));
        if (arrestPill != null) stylePill(arrestPill, sp.getBoolean("show_arrests", true));
        settingsPanel.setVisibility(View.VISIBLE);
    }

    void closeSettings() {
        settingsPanel.setVisibility(View.GONE);
        if (creditsPanel != null) creditsPanel.setVisibility(View.GONE);
        if (feedsPanel != null) feedsPanel.setVisibility(View.GONE);
        if (!items.isEmpty()) {
            if (idx < 0 || idx >= items.size()) idx = 0;
            showCurrent(true);
            scheduleAdvance(ROTATE_MS);
        } else if (feedDefs().isEmpty()) {
            status.setText("No feeds configured.\nFind feeds in Settings → Feeds.");
        } else if (master.isEmpty()) {
            // Nothing has loaded yet — that is not "filtered out".
            status.setText("Loading headlines…");
        } else {
            status.setText("Everything is filtered out right now.\nTurn a category back on in Settings.");
        }
    }

    // ---- Content filters (Dec 27, 2026) ----

    // Word-boundary matching: lowercase, every run of non-letters
    // becomes one space, then phrases are looked up space-padded —
    // so "DUI," and "OVI:" match, and URL slugs ("funeral-home")
    // match their spaced phrases too (gate fix).
    static String normWords(String s) {
        if (s == null) return " ";
        return " " + s.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+", " ").trim() + " ";
    }

    boolean isObituary(Item it) {
        String t = normWords(it.title) + normWords(it.link);
        return t.contains("obituar") || t.contains(" death notice ") || t.contains(" in memoriam ")
                || t.contains(" celebration of life ") || t.contains(" funeral home ");
    }

    boolean isArrest(Item it) {
        String t = normWords(it.title);
        // Not every "arrest" or "deputy" is a police story: a
        // cardiac arrest is medical, and a deputy mayor or deputy
        // director is an official, not an officer. Those phrases are
        // struck out before matching — not treated as a veto, so
        // "deputy mayor charged with…" still counts.
        t = t.replace(" cardiac arrest ", " ")
             .replace(" cardiac arrests ", " ")
             .replace(" deputy mayor ", " ")
             .replace(" deputy director ", " ")
             .replace(" deputy prime minister ", " ");
        return hasAny(t, " arrest ", " arrests ", " arrested ", " blotter ",
                " charged with ", " in custody ",
                " booked into ", " indicted ", " arraigned ", " mugshot ", " mugshots ",
                " county jail ", " pleads guilty ", " pleaded guilty ", " sentenced to ",
                " ovi ", " dui ", " wanted by police ", " police ", " sheriff ", " deputies ",
                " deputy ", " trooper ", " troopers ", " state patrol ", " highway patrol ",
                " police chase ", " standoff ");
    }

    void applyFilters() {
        android.content.SharedPreferences sp = getSharedPreferences("headlines", MODE_PRIVATE);
        boolean so = sp.getBoolean("show_obits", true);
        boolean sa = sp.getBoolean("show_arrests", true);
        List<Item> src = master.isEmpty() ? new ArrayList<>(items) : master;
        // Feed membership (v1.24): a story whose source is no longer
        // in the feed list — the user removed that feed — leaves the
        // rotation, whether it arrived by fetch or from the cache.
        java.util.Set<String> feedNames = new java.util.HashSet<>();
        for (String[] d : feedDefs()) feedNames.add(d[0]);
        ArrayList<Item> out = new ArrayList<>();
        for (Item it : src) {
            if (!feedNames.contains(it.source)) continue;
            if (!so && isObituary(it)) continue;
            if (!sa && isArrest(it)) continue;
            if (dismissed.contains(it.link)) continue;
            out.add(it);
        }
        items.clear();
        items.addAll(out);
        if (idx >= items.size()) idx = 0;
        if (items.isEmpty()) {
            // Nothing left to show: clear the last story's remains
            // rather than leaving them frozen under the note.
            chip.setText("");
            headline.setText("");
            meta.setText("");
            counter.setText("");
            photo.setImageBitmap(null);
        }
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    void scheduleAdvance(long ms) {
        ui.removeCallbacks(advanceTask);
        if (!items.isEmpty()) ui.postDelayed(advanceTask, ms);
    }

    void advance() {
        if (items.isEmpty()) return;
        // A second advance during a crossfade must not stack fades
        // or move idx twice for one visible change; the pending
        // rotation timer carries the rhythm on (re-check fix).
        if (fading) { scheduleAdvance(ROTATE_MS); return; }
        fading = true;
        idx = (idx + 1) % items.size();
        stage.animate().alpha(0f).setDuration(260).withEndAction(new Runnable() {
            @Override public void run() {
                fading = false;
                showCurrent(false);
                stage.animate().alpha(1f).setDuration(320).start();
            }
        }).start();
        scheduleAdvance(ROTATE_MS);
    }

    void showCurrent(boolean snap) {
        if (idx < 0 || idx >= items.size()) return;
        Item it = items.get(idx);
        status.setText("");
        chip.setText(it.source.toUpperCase(Locale.US));
        chip.setTextColor(it.color);
        headline.setText(it.title);
        String rel = relTime(it.when);
        meta.setText(rel.length() == 0 ? "tap to read the story"
                : rel + "   ·   tap to read the story");
        counter.setText((idx + 1) + " / " + items.size());
        // Every story is shown over its bundled backdrop — since
        // v1.30 the only background the face has.
        showStock(it);
    }

    // Every background is displayed blurred (v1.29, the owner's
    // E10 mitigation ruling; kept in v1.30 for the bundled
    // backdrops, now the only backgrounds the face has): the
    // bitmap is shrunk hard and stretched back, twice over, to
    // reduce detail — backgrounds are atmosphere, not depiction.
    // The blur is applied here, at display time, so no code path
    // can put a sharp photograph behind a headline; the cached
    // bitmaps stay as decoded and only the display is blurred.
    // It reduces detail rather than erasing it: a large or
    // well-known face, sign or landmark may still be
    // recognizable. The bundled pictures' licenses permit the
    // adaptation; the blur is a modification, disclosed as such
    // in the credits, and full attribution remains required.
    Bitmap blurredBg(Bitmap bm) {
        if (bm == null) return null;
        int w = bm.getWidth(), h = bm.getHeight();
        if (w < 16 || h < 16) return bm;
        Bitmap cur = bm;
        for (int i = 0; i < 2; i++) {
            int sw = Math.max(1, w / 14), sh = Math.max(1, h / 14);
            Bitmap small = Bitmap.createScaledBitmap(cur, sw, sh, true);
            Bitmap up = Bitmap.createScaledBitmap(small, w, h, true);
            if (small != cur) small.recycle();
            if (cur != bm) cur.recycle();
            cur = up;
        }
        return cur;
    }

    // ---- Stock photos: the bundled backdrop behind every story ----
    // Bundled in assets/photos/ (see PHOTO-CREDITS.txt for sources
    // and licenses). Picked by headline topic; grim stories get a
    // calm sky, never a scene.

    final java.util.Map<String, Bitmap> stockCache =
            java.util.Collections.synchronizedMap(new java.util.HashMap<String, Bitmap>());

    static boolean hasAny(String t, String... words) {
        for (String w : words) if (t.contains(w)) return true;
        return false;
    }

    String bucketFor(String title) {
        // Whole-token matching on the normalized title: a keyword
        // must be a word of its own, so "corn" cannot fire on
        // "corner", "dead" cannot fire on "deadline", and "barn"
        // cannot fire on "Barnesville" (adversarial-review fix;
        // word stems are checked separately where intended).
        String t = normWords(title);
        // Whole tokens first; the space-anchored stem checks after
        // each list catch inflections (kills, crashed, flooding,
        // farmers) without opening the substring door ("corn" still
        // cannot fire on "corner": the anchor needs a word boundary).
        if (hasAny(t, " killed ", " kill ", " dead ", " death ", " deaths ", " dies ", " died ",
                " deadly ", " fatal ", " fatally ", " murder ", " shooting ", " stabbed ",
                " crash ", " crashes ",
                " drowned ", " drowning ", " overdose ", " suicide ", " missing ",
                " war ", " missile ", " missiles ", " bombing ", " troops ", " soldier ",
                " soldiers ")
                || t.contains(" kill")
                || t.contains(" crash") || t.contains(" murder")
                || t.contains(" drown") || t.contains(" overdose")
                || t.contains(" fatalit")) return "sky";
        if (hasAny(t, " storm ", " storms ", " snow ", " flood ", " flooding ", " tornado ",
                " hurricane ", " blizzard ", " weather ", " forecast ", " drought ",
                " wildfire ", " wildfires ", " heat wave ")
                || t.contains(" storm") || t.contains(" flood")
                || t.contains(" tornado") || t.contains(" hurricane")
                || t.contains(" snow")) return "storm";
        // "Washington" alone is not the capital: Washington County,
        // Washington Township, Washington High School, Washington
        // State (the state, in dateline form) and Washington
        // University are local stories. And "president" alone is
        // not the White House either: school, university, company,
        // union, bank, college, council and board presidents are
        // local people. The national bucket needs a genuinely
        // national marker; the strongest markers (a president's
        // name, the White House, the Supreme Court) count even
        // alongside a local Washington dateline.
        boolean washLocal = hasAny(t, " washington county ", " washington township ",
                " washington high school ", " state of washington ",
                " washington state ", " washington university ");
        boolean presLocal = hasAny(t, " school president ", " university president ",
                " company president ", " union president ", " bank president ",
                " team president ", " club president ", " college president ",
                " council president ", " board president ");
        boolean dcStrong = hasAny(t, " trump ", " biden ", " white house ", " supreme court ");
        boolean dcStory = dcStrong
                || (!washLocal
                    && (hasAny(t, " congress ", " senate ", " federal ", " republican ",
                            " republicans ", " democrat ", " democrats ", " washington ")
                        || t.contains(" congress") || t.contains(" senator")
                        || t.contains(" democrat")
                        || (t.contains(" president ") && !presLocal)));
        if (dcStory) return "capitol";
        if (hasAny(t, " bengals ", " browns ", " steelers ", " buckeyes ", " ohio state ",
                " football ", " basketball ", " baseball ", " softball ", " soccer ",
                " hockey ", " golf ", " nascar ", " olympic ", " olympics ", " playoff ",
                " playoffs ", " coach ", " quarterback ", " tournament ", " wrestling ",
                " bowl ", " nfl ", " nba ", " mlb ", " nhl ", " ncaa ", " mountaineers ",
                " wvu ")
                || t.contains(" coach") || t.contains(" golf")
                || t.contains(" tournament")) return "sky";
        if (hasAny(t, " farm ", " farms ", " corn ", " soybean ", " soybeans ", " harvest ",
                " crops ", " livestock ", " barn ", " barns ")
                || t.contains(" agricultur") || t.contains(" farm")
                || t.contains(" crop") || t.contains(" harvest")) return "storm";
        // Local stories get a generic scene — never an identifiable
        // place, which would falsely claim to depict the story's location.
        if (hasAny(t, " ohio ", " west virginia ", " pittsburgh ", " wheeling ",
                " steubenville ", " marietta ", " clairsville ", " barnesville ",
                " martins ferry ", " bridgeport ", " shadyside ", " bellaire ",
                " moundsville ", " woodsfield ", " zanesville ", " weirton ",
                " follansbee ", " wellsburg ", " ohio valley ", " ohio river ",
                " monroe county ", " marshall county ", " wetzel county ")) return "city";
        // Everything else (international, unmatched): a blurred, nondescript
        // backdrop — atmosphere only, depicts nothing.
        return "blur";
    }

    void showStock(Item it) {
        String b = bucketFor(it.title);
        int h = it.title.hashCode() & 0x7fffffff;
        if (b.equals("city")) b = (h % 2 == 0) ? "city1" : "city3";
        else if (b.equals("blur")) b = "blur" + (1 + h % 2);
        Bitmap bm = stockBitmap(b);
        if (bm != null) photo.setImageBitmap(blurredBg(bm));
    }

    Bitmap stockBitmap(String bucket) {
        Bitmap bm = stockCache.get(bucket);
        if (bm != null) return bm;
        InputStream in = null;
        try {
            in = getAssets().open("photos/" + bucket + ".jpg");
            bm = BitmapFactory.decodeStream(in);
            if (bm != null) stockCache.put(bucket, bm);
        } catch (Exception ignored) {
        } finally {
            if (in != null) try { in.close(); } catch (Exception ignored) { }
        }
        return bm;
    }

    void openCurrent() {
        if (idx < 0 || idx >= items.size()) return;
        String link = items.get(idx).link;
        if (link == null || link.length() == 0) return;
        // Feed-supplied links are untrusted input: only web links
        // may leave the app (gate fix — no intent:/tel:/market:).
        String low = link.toLowerCase(Locale.US);
        if (!low.startsWith("http://") && !low.startsWith("https://")) return;
        try {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(link));
            i.addCategory(Intent.CATEGORY_BROWSABLE);
            startActivity(i);
        } catch (Exception ignored) { }
    }

    String relTime(long when) {
        if (when <= 0) return "";   // undated: claim no time at all
        long mins = (System.currentTimeMillis() - when) / 60000;
        if (mins < 2) return "Just in";
        if (mins < 60) return mins + " min ago";
        long hrs = mins / 60;
        if (hrs < 24) return hrs + (hrs == 1 ? " hr ago" : " hrs ago");
        long days = hrs / 24;
        if (days == 1) return "Yesterday";
        if (days < 7) return days + " days ago";
        return new SimpleDateFormat("MMM d", Locale.US).format(new Date(when));
    }

    // ---------------- Fetching ----------------

    void startFetch() {
        if (fetching) return;
        fetching = true;
        final java.util.List<String[]> defs = feedDefs();
        new Thread(new Runnable() {
            @Override public void run() {
                final List<Item> fresh = new ArrayList<>();
                // Per-feed groups, in feed-list order, for the
                // round-robin deal below.
                final List<List<Item>> bySource = new ArrayList<>();
                for (int f = 0; f < defs.size(); f++) {
                    String[] d = defs.get(f);
                    List<Item> g = new ArrayList<>();
                    try { g = fetchFeed(d[0], CHIP_COLORS[f % CHIP_COLORS.length], d[1], d[2]); }
                    catch (Throwable ignored) { }
                    Collections.sort(g, new Comparator<Item>() {
                        @Override public int compare(Item a, Item b) {
                            return Long.compare(b.when, a.when);
                        }
                    });
                    bySource.add(g);
                    fresh.addAll(g);
                }
                ui.post(new Runnable() {
                    @Override public void run() {
                        fetching = false;
                        if (refetchPending) {
                            // The feed list changed mid-fetch: run
                            // the queued fetch against the new list.
                            // This round's results still apply below
                            // (membership filtering keeps them
                            // honest); the new round overwrites them.
                            refetchPending = false;
                            startFetch();
                        }
                        lastFetch = System.currentTimeMillis();
                        // Remember the story on screen so a refresh
                        // does not swap it mid-read (gate fix).
                        String currentLink = (idx >= 0 && idx < items.size()) ? items.get(idx).link : null;
                        if (!fresh.isEmpty()) {
                            // Round-robin by source (feed order =
                            // local first) so a prolific wire feed
                            // doesn't crowd out the local papers.
                            master.clear();
                            java.util.Set<String> seen = new java.util.HashSet<>();
                            boolean added = true;
                            for (int round = 0; added && master.size() < MAX_ITEMS; round++) {
                                added = false;
                                for (List<Item> g : bySource) {
                                    if (round < g.size() && master.size() < MAX_ITEMS) {
                                        Item cand = g.get(round);
                                        // The same story can arrive
                                        // from two feeds; show it once.
                                        if (seen.add(cand.link)) master.add(cand);
                                        added = true;
                                    }
                                }
                            }
                            applyFilters();
                            if (currentLink != null) {
                                for (int i = 0; i < items.size(); i++) {
                                    if (currentLink.equals(items.get(i).link)) { idx = i; break; }
                                }
                            }
                            if (idx < 0 || idx >= items.size()) idx = 0;
                            // Rotate only on the visible face: a
                            // fetch landing while Settings or Credits
                            // is open updates the data, not the screen
                            // behind the panel (re-check fix).
                            if (resumed && !panelOpen()) {
                                showCurrent(true);
                                scheduleAdvance(ROTATE_MS);
                            }
                            // Snapshot here, on the UI thread: the
                            // lists are only mutated here, so the
                            // worker thread below writes a stable
                            // copy (re-check fix).
                            final java.util.List<Item> cacheSnap =
                                    new java.util.ArrayList<Item>(master.isEmpty() ? items : master);
                            new Thread(new Runnable() {
                                @Override public void run() { saveCache(cacheSnap); }
                            }, "headline-cache").start();
                        } else if (items.isEmpty() && resumed) {
                            if (defs.isEmpty()) {
                                status.setText("No feeds configured.\nFind feeds in Settings → Feeds.");
                            } else {
                                status.setText("No connection right now.\nHeadlines will appear when the connection is back.");
                                ui.removeCallbacks(retryTask);
                                ui.postDelayed(retryTask, 60000);
                            }
                        }
                    }
                });
            }
        }, "headline-fetch").start();
    }

    List<Item> fetchFeed(String name, int color, String url, String stripSuffix) throws Exception {
        // Redirects are followed by hand: HttpURLConnection will not
        // follow a cross-protocol (http -> https) redirect, which
        // silently killed the two BBC feeds (gate fix). Error
        // statuses are refused instead of being parsed as XML, and
        // the body is capped so a hostile or broken server cannot
        // stream forever.
        String u = url;
        for (int hop = 0; hop < 5; hop++) {
            // The private-address check covers feed fetches too
            // (v1.28): the initial address and every redirect hop
            // are refused if the host resolves to a private,
            // loopback or link-local address, so a feed address or
            // a redirect cannot aim the app at the local network.
            if (privateHost(u)) throw new Exception("private host");
            HttpURLConnection c = (HttpURLConnection) new URL(u).openConnection();
            c.setConnectTimeout(10000);
            c.setReadTimeout(15000);
            c.setInstanceFollowRedirects(false);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept", "application/rss+xml, application/atom+xml, application/xml, text/xml, */*");
            int code = c.getResponseCode();
            if (code == 301 || code == 302 || code == 303 || code == 307 || code == 308) {
                String loc = c.getHeaderField("Location");
                c.disconnect();
                if (loc == null) throw new Exception("redirect without Location");
                String next = new URL(new URL(u), loc).toString();
                // Feed content is HTTPS: a redirect may move hosts or
                // upgrade http -> https, but never downgrade
                // https -> http (re-check fix). The scheme tests are
                // case-insensitive (v1.30): an address typed with an
                // uppercase scheme must not slip past the refusal.
                if (u.toLowerCase(Locale.US).startsWith("https://")
                        && next.toLowerCase(Locale.US).startsWith("http://"))
                    throw new Exception("redirect downgrades to http");
                u = next;
                continue;
            }
            if (code < 200 || code >= 300) { c.disconnect(); throw new Exception("HTTP " + code); }
            InputStream in = new CappedStream(c.getInputStream(), 2L * 1024 * 1024,
                    System.currentTimeMillis() + 45000);
            try { return parseFeed(in, name, color, stripSuffix); }
            finally { in.close(); c.disconnect(); }
        }
        throw new Exception("too many redirects");
    }

    // An InputStream that fails past a byte cap, and past an
    // overall deadline — a server dribbling bytes one at a time
    // otherwise pins the fetch thread forever despite the per-read
    // timeout (re-check fix).
    static class CappedStream extends java.io.FilterInputStream {
        long left;
        final long deadline;
        CappedStream(InputStream in, long cap, long deadlineMs) {
            super(in); left = cap; deadline = deadlineMs;
        }
        private void checkDeadline() throws java.io.IOException {
            if (System.currentTimeMillis() > deadline)
                throw new java.io.IOException("feed too slow");
        }
        @Override public int read() throws java.io.IOException {
            checkDeadline();
            if (left <= 0) throw new java.io.IOException("body too large");
            int r = super.read();
            if (r >= 0) left--;
            return r;
        }
        @Override public int read(byte[] b, int off, int len) throws java.io.IOException {
            checkDeadline();
            if (left <= 0) throw new java.io.IOException("body too large");
            int n = super.read(b, off, (int) Math.min(len, left));
            if (n > 0) left -= n;
            return n;
        }
    }

    List<Item> parseFeed(InputStream in, String name, int color, String stripSuffix) throws Exception {
        List<Item> out = new ArrayList<>();
        XmlPullParser p = Xml.newPullParser();
        p.setInput(in, null);
        Item cur = null;
        boolean inItem = false;
        String tag = null;
        int ev = p.getEventType();
        try {
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                tag = p.getName();
                // Namespace processing is off, so names arrive prefixed
                // ("media:content", "dc:date") — compare local names.
                int colon = tag.indexOf(':');
                if (colon >= 0) tag = tag.substring(colon + 1);
                if ("item".equals(tag) || "entry".equals(tag)) {
                    cur = new Item(); cur.source = name; cur.color = color; inItem = true;
                } else if (inItem && cur != null) {
                    // Feed-supplied images (media:content,
                    // media:thumbnail, image enclosures, images in
                    // the body) are deliberately NOT read: no
                    // publisher photo is fetched or displayed at
                    // any setting, and no picture is looked up for
                    // a story (v1.30: the per-article illustration
                    // feature was removed entirely). The only
                    // pictures on the face are the bundled backdrops.
                    if ("link".equals(tag)) {
                        String href = p.getAttributeValue(null, "href");
                        if (href != null && (cur.link == null)) {
                            String rel = p.getAttributeValue(null, "rel");
                            if (rel == null || "alternate".equals(rel)) cur.link = href;
                        }
                    }
                }
            } else if (ev == XmlPullParser.TEXT && inItem && cur != null && tag != null) {
                String t = p.getText();
                if (t != null) {
                    if ("title".equals(tag) && (cur.title == null || cur.title.length() == 0)) cur.title = sanitizeTitle(t);
                    else if ("link".equals(tag) && cur.link == null) cur.link = t.trim();
                    else if (("pubDate".equals(tag) || "published".equals(tag) || "updated".equals(tag) || "date".equals(tag)) && cur.when == 0)
                        cur.when = parseDate(t.trim());
                }
            } else if (ev == XmlPullParser.END_TAG) {
                String end = p.getName();
                int ec = end.indexOf(':');
                if (ec >= 0) end = end.substring(ec + 1);
                if (("item".equals(end) || "entry".equals(end)) && cur != null) {
                    if (cur.title != null && cur.title.length() > 0 && cur.link != null && cur.link.length() > 0) {
                        if (stripSuffix != null && stripSuffix.length() > 0) {
                            String suf = " - " + stripSuffix;
                            if (cur.title.endsWith(suf)) cur.title = cur.title.substring(0, cur.title.length() - suf.length()).trim();
                        }
                        // Undated items keep when == 0: they sort
                        // last in their source and show no time,
                        // rather than claiming "just in"
                        // (adversarial-review fix).
                        out.add(cur);
                    }
                    cur = null; inItem = false;
                }
                tag = null;
            }
            ev = p.next();
        }
        } catch (Exception partial) {
            // A malformed or truncated tail must not cost the
            // items already parsed (gate fix): keep what we have.
        }
        return out;
    }

    // Feed titles sometimes carry markup or double-encoded entities
    // ("&amp;#8217;") that survive the parser as literal text.
    static String sanitizeTitle(String t) {
        if (t == null) return null;
        String s = t.replaceAll("<[^>]+>", " ").trim();
        StringBuilder sb = new StringBuilder();
        int i = 0;
        while (i < s.length()) {
            int a = s.indexOf("&#", i);
            if (a < 0) { sb.append(s.substring(i)); break; }
            int sc = s.indexOf(';', a);
            if (sc < 0 || sc - a > 10) { sb.append(s.substring(i)); break; }
            sb.append(s.substring(i, a));
            try {
                String num = s.substring(a + 2, sc);
                int cp = (num.startsWith("x") || num.startsWith("X"))
                        ? Integer.parseInt(num.substring(1), 16)
                        : Integer.parseInt(num);
                sb.append(Character.toChars(cp));
            } catch (Exception e) {
                sb.append(s.substring(a, sc + 1));
            }
            i = sc + 1;
        }
        s = sb.toString()
                .replace("&amp;", "&").replace("&quot;", "\"").replace("&apos;", "'")
                .replace("&lt;", "<").replace("&gt;", ">").replace("&nbsp;", " ")
                .replace("&rsquo;", "\u2019").replace("&lsquo;", "\u2018")
                .replace("&rdquo;", "\u201D").replace("&ldquo;", "\u201C")
                .replace("&mdash;", "\u2014").replace("&ndash;", "\u2013")
                .replace("&hellip;", "\u2026");
        return s.replaceAll("\\s+", " ").trim();
    }

    static final String[] DATE_PATTERNS = {
        "EEE, dd MMM yyyy HH:mm:ss Z", "EEE, dd MMM yyyy HH:mm:ss zzz",
        "dd MMM yyyy HH:mm:ss Z", "dd MMM yyyy HH:mm:ss zzz",
        "yyyy-MM-dd'T'HH:mm:ssZ", "yyyy-MM-dd'T'HH:mm:ss.SSSZ",
        "yyyy-MM-dd'T'HH:mm:ssXXX", "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd'T'HH:mm:ss'Z'", "yyyy-MM-dd'T'HH:mm:ss"
    };
    long parseDate(String s) {
        for (String pat : DATE_PATTERNS) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(pat, Locale.US);
                if (pat.endsWith("'Z'")) f.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                // Require the pattern to consume the WHOLE string:
                // plain parse() accepts a prefix, which let the
                // no-zone pattern swallow "...T10:00:00-05:00" and
                // silently drop the offset (re-check fix).
                java.text.ParsePosition pos = new java.text.ParsePosition(0);
                Date d = f.parse(s, pos);
                if (d != null && pos.getIndex() == s.length()) return d.getTime();
            } catch (Exception ignored) { }
        }
        return 0;
    }

    // Hosts are resolved first and private/loopback/link-local
    // addresses are refused: untrusted input (a feed address, or
    // a redirect one hands back) must not be able to aim the app
    // at the LAN. The feed fetcher runs this check on the initial
    // address and on every redirect hop (v1.28).
    static boolean privateHost(String urlStr) {
        try {
            String host = new URL(urlStr).getHost();
            if (host == null || host.length() == 0) return true;
            // Every resolved address counts: a name with one public
            // and one private record is private.
            for (java.net.InetAddress a : java.net.InetAddress.getAllByName(host)) {
                if (a.isLoopbackAddress() || a.isSiteLocalAddress()
                        || a.isLinkLocalAddress() || a.isAnyLocalAddress()) return true;
                byte[] b = a.getAddress();
                // Carrier-grade NAT (100.64.0.0/10) and IPv6
                // unique-local (fc00::/7) are not covered by the
                // checks above on every platform.
                if (b.length == 4 && (b[0] & 0xff) == 100 && (b[1] & 0xc0) == 64) return true;
                if (b.length == 16 && (b[0] & 0xfe) == 0xfc) return true;
            }
            return false;
        } catch (Exception e) {
            return true;
        }
    }

    // ---------------- Cache (cold start before the first fetch) ----------------

    File cacheFile() { return new File(getFilesDir(), "headlines-cache.tsv"); }

    // Called from a worker thread with a snapshot taken on the UI
    // thread. The write is serialized on this method, and the cache
    // is replaced by rename, so a kill mid-write can never leave a
    // truncated cache behind (adversarial-review fix).
    // Format v4 (v1.30): a "#v4" header line, then per story five
    // fields — source, colour, title, link, when. Formats v2
    // (v1.27) and v3 (v1.28) appended a story's resolved
    // illustration fields after those five; a cache in either
    // format is still read for its headlines and the extra fields
    // are dropped on the floor — v1.30 has no illustration
    // feature to carry them into. The v1 format's fifth field was
    // the feed-supplied photo address; it is likewise ignored,
    // and its timestamp is the sixth field.
    synchronized void saveCache(java.util.List<Item> snap) {
        OutputStreamWriter w = null;
        try {
            File tmp = new File(getFilesDir(), "headlines-cache.tmp");
            w = new OutputStreamWriter(new FileOutputStream(tmp), "UTF-8");
            w.write("#v4\n");
            for (Item it : snap) {
                w.write(clean(it.source) + "\t" + it.color + "\t" + clean(it.title) + "\t" +
                        clean(it.link) + "\t" + it.when + "\n");
            }
            w.close(); w = null;
            tmp.renameTo(cacheFile());
        } catch (Exception ignored) {
        } finally {
            if (w != null) try { w.close(); } catch (Exception ignored) { }
        }
    }


    void loadCache() {
        BufferedReader r = null;
        try {
            File f = cacheFile();
            if (!f.exists()) return;
            r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            String line = r.readLine();
            boolean headed = "#v2".equals(line) || "#v3".equals(line) || "#v4".equals(line);
            if (!headed && line == null) return;
            // In v1 the first line is already a story; under a
            // header it was the header, so the loop starts fresh.
            String pending = headed ? null : line;
            while (true) {
                if (pending != null) { line = pending; pending = null; }
                else line = r.readLine();
                if (line == null) break;
                String[] parts = line.split("\t", -1);
                if (parts.length < 5) continue;
                Item it = new Item();
                it.source = parts[0];
                try { it.color = Integer.parseInt(parts[1]); } catch (Exception e) { it.color = 0xFFFFFFFF; }
                it.title = parts[2]; it.link = parts[3];
                if (headed) {
                    // v2/v3 rows may carry illustration fields
                    // after the timestamp; they are not read.
                    try { it.when = Long.parseLong(parts[4]); } catch (Exception e) { it.when = 0; }
                } else {
                    // v1: parts[4] is the old feed-photo address —
                    // ignored on purpose (see saveCache). parts[5]
                    // is the timestamp.
                    if (parts.length < 6) continue;
                    try { it.when = Long.parseLong(parts[5]); } catch (Exception e) { it.when = 0; }
                }
                master.add(it);
            }
        } catch (Exception ignored) {
        } finally {
            if (r != null) try { r.close(); } catch (Exception ignored) { }
        }
    }


    static String clean(String s) { return s == null ? "" : s.replace("\t", " ").replace("\n", " ").replace("\r", " "); }
}
