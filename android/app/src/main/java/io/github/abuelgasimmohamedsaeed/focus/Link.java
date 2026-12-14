package io.github.abuelgasimmohamedsaeed.focus;

import android.app.job.JobInfo;
import android.app.job.JobScheduler;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Your linked devices, seen from the phone with Focus closed: about every 15 minutes Android reads the sit your devices
 * share (/live/KEY/state), so a sit started on the laptop still gets its "time's up" and "Still focusing?" notifications
 * here. "Yes" on the notification is written back, so no device stops the sit.
 */
final class Link {
    static final String DB = "https://focus-board-45ebd-default-rtdb.asia-southeast1.firebasedatabase.app";
    private static final int JOB = 7701;

    private static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("focus.link", Context.MODE_PRIVATE);
    }

    static String key(Context c) {
        return prefs(c).getString("key", "");
    }

    static String dev(Context c) {
        return prefs(c).getString("dev", "");
    }

    /** The page says which linked group this device is in ("" = not linked). Starts or stops the background check. */
    static void set(Context c, String key, String dev) {
        String k = key == null ? "" : key, d = dev == null ? "" : dev;
        prefs(c).edit().putString("key", k).putString("dev", d).apply();
        JobScheduler js = c.getSystemService(JobScheduler.class);
        if (js == null) return;
        if (k.isEmpty()) {
            js.cancel(JOB);
            return;
        }
        if (js.getPendingJob(JOB) != null) return;
        js.schedule(new JobInfo.Builder(JOB, new ComponentName(c, LinkWatch.class))
                .setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY)
                .setPeriodic(15 * 60000L)
                .setPersisted(true)
                .build());
    }

    /** Reads the shared sit and hands it to Engine. Blocking: call it off the main thread. */
    static void pull(Context c) {
        String k = key(c);
        if (k.isEmpty()) return;
        String body = http("GET", DB + "/live/" + k + "/state.json", null);
        if (body == null) return; // offline: try next time
        JSONObject st = null;
        try {
            String t = body.trim();
            if (!t.equals("null")) st = new JSONObject(t);
        } catch (Exception e) {
            return;
        }
        Engine.watch(c, st);
    }

    /** "Yes" pressed on the notification: tell the other devices, if the shared sit is this one. Blocking. */
    static void sendYes(Context c, long startAt, long ok) {
        String k = key(c);
        if (k.isEmpty()) return;
        String at = http("GET", DB + "/live/" + k + "/state/sit/startAt.json", null);
        if (at == null || !at.trim().equals(String.valueOf(startAt))) return;
        long now = System.currentTimeMillis();
        http("PATCH", DB + "/live/" + k + "/state.json",
                "{\"by\":" + JSONObject.quote(dev(c)) + ",\"at\":" + now + ",\"sit/ok\":" + ok + ",\"sit/okAt\":" + now + "}");
    }

    private static String http(String method, String url, String body) {
        HttpURLConnection h = null;
        try {
            h = (HttpURLConnection) new URL(url).openConnection();
            h.setConnectTimeout(10000);
            h.setReadTimeout(10000);
            if ("PATCH".equals(method)) { // HttpURLConnection has no PATCH: the database takes POST with this header
                h.setRequestMethod("POST");
                h.setRequestProperty("X-HTTP-Method-Override", "PATCH");
            } else {
                h.setRequestMethod(method);
            }
            if (body != null) {
                h.setDoOutput(true);
                h.setRequestProperty("Content-Type", "application/json");
                OutputStream o = h.getOutputStream();
                o.write(body.getBytes(StandardCharsets.UTF_8));
                o.close();
            }
            if (h.getResponseCode() / 100 != 2) return null;
            InputStream in = h.getInputStream();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                if (out.size() > 65536) break; // the shared sit is small; never read a huge answer
            }
            in.close();
            return out.toString("UTF-8");
        } catch (Exception e) {
            return null;
        } finally {
            if (h != null) h.disconnect();
        }
    }
}
