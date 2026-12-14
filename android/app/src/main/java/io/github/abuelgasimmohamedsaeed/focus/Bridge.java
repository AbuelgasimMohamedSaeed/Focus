package io.github.abuelgasimmohamedsaeed.focus;

import android.content.Context;
import android.provider.Settings;
import android.webkit.JavascriptInterface;

/** What the web app can ask of Android. Seen in the page as window.FocusAndroid. */
final class Bridge {
    private final MainActivity activity;
    private final Context app;

    Bridge(MainActivity activity) {
        this.activity = activity;
        this.app = activity.getApplicationContext();
    }

    /** The running sit changed (or ended, as "null"). */
    @JavascriptInterface
    public void sitState(String json) {
        Engine.update(app, json);
        boolean running = Sit.parse(json) != null;
        activity.runOnUiThread(() -> activity.sitChanged(running));
    }

    /** Open (true) or close (false) the floating mini window. False when Android first needs the user's permission. */
    @JavascriptInterface
    public boolean mini(boolean on) {
        activity.runOnUiThread(() -> {
            if (on) activity.openFloating();
            else activity.closeMini(true);
        });
        return true;
    }

    /** Mars, the 3D garden, plays sideways and full screen like a game: true turns the phone to landscape and hides the phone's bars, false brings everything back. */
    @JavascriptInterface
    public void landscape(boolean on) {
        activity.runOnUiThread(() -> {
            activity.setRequestedOrientation(on
                    ? android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                    : android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
            activity.immersive(on); // and the whole screen, edge to edge
        });
    }

    /** Automatic backup to Download › Focus backups. */
    @JavascriptInterface
    public void saveBackup(String json) {
        new Thread(() -> Backups.save(app, json)).start();
    }

    /** The newest backup, or "" when there is none. */
    @JavascriptInterface
    public String findBackup() {
        return Backups.newest(app);
    }

    /** The page's background color, so the status-bar area matches it (white when a Dhikr goal is reached). */
    @JavascriptInterface
    public void barColor(String hex) {
        activity.runOnUiThread(() -> activity.barColor(hex));
    }

    /** The page's colours at the top and the bottom of the screen. */
    @JavascriptInterface
    public void barColors(String top, String bottom) {
        activity.runOnUiThread(() -> activity.barColors(top, bottom));
    }

    /** Which linked group this device is in ("" = not linked), so Android can watch your other devices' sit with Focus closed. */
    @JavascriptInterface
    public void link(String key, String dev) {
        Link.set(app, key, dev);
    }

    /** Count-up: the last "Yes" (sit time) Android holds for this sit, including one pressed on the notification. 0 if none. */
    @JavascriptInterface
    public long checkOk(long startAt) {
        Sit s = Sit.load(app);
        return s != null && s.startAt == startAt ? s.ok : 0;
    }

    /** A vibration made by Android itself: "tap" (short and strong), "goal" or "end". */
    @JavascriptInterface
    public void vibrate(String kind) {
        Engine.buzz(app, kind);
    }

    /** True when the line at the top can be drawn ("Display over other apps" is on for Focus). */
    @JavascriptInterface
    public boolean lineReady() {
        return Settings.canDrawOverlays(app);
    }

    @JavascriptInterface
    public void setupLine() {
        activity.runOnUiThread(() -> activity.askOverlay(false));
    }

    /** "en" or "ar": the language Android's own screens (notifications) should use. */
    @JavascriptInterface
    public void setLanguage(String lang) {
        L.set(app, lang);
    }

    /** Dhikr is being counted on screen: keep the screen on, and let the volume buttons count. */
    @JavascriptInterface
    public void dhikrMode(boolean on) {
        activity.runOnUiThread(() -> activity.dhikrMode(on));
    }

    /** The 7 pm note that the new day has started. */
    @JavascriptInterface
    public void dhikrReminder(boolean on) {
        Reminder.set(app, on);
    }

    /** Saves a background photo to Pictures › Focus. urls: the addresses to try, one per line. */
    @JavascriptInterface
    public void savePhoto(String urls, String name) {
        new Thread(() -> Photos.save(app, urls.split("\n"), name)).start();
    }

    @JavascriptInterface
    public void dim(boolean on) {
        activity.runOnUiThread(() -> activity.dim(on));
    }

    @JavascriptInterface
    public String version() {
        return activity.versionName();
    }
}
