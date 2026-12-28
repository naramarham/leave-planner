package com.naramarham.leaveplanner;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/** Shows the Leave Planner website, and gives it the few things a web page cannot do inside an app: save, share and copy. */
public class MainActivity extends Activity {
    private static final String HOST = "naramarham.github.io", PATH = "/leave-planner/";
    private static final String HOME = "https://" + HOST + PATH;
    private static final int SAVE = 1, PICK = 2, NOTIFY = 3;
    private WebView web;
    private byte[] toSave;
    private ValueCallback<Uri[]> picker;

    private static boolean ours(Uri u) {
        return "https".equals(u.getScheme()) && HOST.equals(u.getHost()) && u.getPath() != null && u.getPath().startsWith(PATH);
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setBackgroundColor(Color.TRANSPARENT); // no white flash in dark mode
        setContentView(web);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(false);
        s.setAllowContentAccess(false);
        web.addJavascriptInterface(new Bridge(), "LPApp"); // only our own pages are ever loaded, see shouldOverrideUrlLoading
        web.setWebViewClient(new WebViewClient() {
            @SuppressWarnings("deprecation")
            @Override public boolean shouldOverrideUrlLoading(WebView v, String url) {
                Uri u = Uri.parse(url);
                if (ours(u)) return false;
                String sch = u.getScheme();
                if ("https".equals(sch) || "mailto".equals(sch)) open(new Intent(Intent.ACTION_VIEW, u)); // GitHub and other sites open in the browser
                return true;
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadDataWithBaseURL(null, OFFLINE, "text/html", "utf-8", null);
            }
        });
        web.setWebChromeClient(new WebChromeClient() {
            @Override public boolean onShowFileChooser(WebView v, ValueCallback<Uri[]> cb, FileChooserParams p) {
                if (picker != null) picker.onReceiveValue(null);
                picker = cb;
                Intent i = new Intent(Intent.ACTION_GET_CONTENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*");
                try { startActivityForResult(i, PICK); } catch (ActivityNotFoundException e) { picker = null; return false; }
                return true;
            }
        });
        if (state == null || web.restoreState(state) == null) {
            boolean again = (getIntent().getFlags() & Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY) != 0; // don't replay an old link
            String link = again ? null : linkIn(getIntent());
            web.loadUrl(link == null ? HOME : link);
        }
    }

    /** The app is already open and a Leave Planner link was tapped. */
    @Override protected void onNewIntent(Intent i) {
        super.onNewIntent(i);
        String link = linkIn(i);
        if (link != null) web.loadUrl(link);
    }

    /** Only the plan, request or reply inside a link is used, never the address itself. */
    private static String linkIn(Intent i) {
        if (i != null && "tracker".equals(i.getStringExtra("go"))) return HOME + "#/tracker"; // a reminder was tapped
        Uri u = i == null ? null : i.getData();
        if (u == null || !(ours(u) || "leaveplanner".equals(u.getScheme()))) return null;
        String f = u.getEncodedFragment();
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(?:^|&)([pqr]=[A-Za-z0-9_-]+)").matcher(f == null ? "" : f);
        return m.find() ? HOME + "#" + m.group(1) : null;
    }

    private static final String OFFLINE = "<!DOCTYPE html><meta name=viewport content='width=device-width'>"
        + "<style>body{font-family:sans-serif;background:#F7F8FA;color:#0F172A;text-align:center;padding:30vh 24px 0}"
        + "a{display:inline-block;margin-top:20px;padding:14px 26px;border-radius:12px;background:#2563EB;color:#fff;font-weight:bold;text-decoration:none}"
        + "@media(prefers-color-scheme:dark){body{background:#0B1120;color:#E2E8F0}}</style>"
        + "<h2>No connection</h2><p>Leave Planner needs the internet the first time you open it. After that it works offline.</p>"
        + "<a href='" + HOME + "'>Try again</a>";

    private void open(Intent i) {
        try { startActivity(i); } catch (ActivityNotFoundException e) { /* nothing installed that can open it */ }
    }

    private void saved(boolean ok) { web.evaluateJavascript("window.lpSaved&&lpSaved(" + ok + ")", null); }

    @Override protected void onActivityResult(int req, int res, Intent data) {
        Uri u = res == RESULT_OK && data != null ? data.getData() : null;
        if (req == PICK && picker != null) {
            picker.onReceiveValue(u == null ? null : new Uri[] { u });
            picker = null;
        } else if (req == SAVE) {
            byte[] b = toSave;
            toSave = null;
            if (u == null) return; // cancelled
            boolean ok = false;
            if (b != null) {
                try {
                    OutputStream o = getContentResolver().openOutputStream(u);
                    try { o.write(b); ok = true; } finally { o.close(); }
                } catch (Exception e) { ok = false; }
            }
            saved(ok);
        }
    }

    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); web.saveState(b); }
    @SuppressWarnings("deprecation")
    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }
    @Override protected void onPause() { web.onPause(); super.onPause(); }
    @Override protected void onResume() { super.onResume(); web.onResume(); notifyPage(); }

    private void notifyPage() { // the permission may have changed, here or in the phone's settings
        web.evaluateJavascript("window.lpNotify&&lpNotify()", null);
    }
    /** Android 13 and newer ask once or twice. After that, and on older phones, only the phone's settings can turn it on. */
    private void allowNotifications() {
        String p = "android.permission.POST_NOTIFICATIONS";
        SharedPreferences s = getSharedPreferences("app", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission(p) != PackageManager.PERMISSION_GRANTED
                && (!s.getBoolean("asked", false) || shouldShowRequestPermissionRationale(p))) {
            s.edit().putBoolean("asked", true).apply();
            requestPermissions(new String[] { p }, NOTIFY);
            return;
        }
        if (Build.VERSION.SDK_INT >= 26) open(new Intent("android.settings.APP_NOTIFICATION_SETTINGS").putExtra("android.provider.extra.APP_PACKAGE", getPackageName()));
        else open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
    }
    @Override public void onRequestPermissionsResult(int req, String[] p, int[] r) {
        if (req != NOTIFY) return;
        Reminders.run(getApplicationContext());
        notifyPage();
    }
    @Override protected void onDestroy() { web.destroy(); super.onDestroy(); }

    /** Called by the page as LPApp.save(...) and so on. These run on a background thread. */
    private class Bridge {
        @JavascriptInterface public void save(final String name, final String mime, final String b64) {
            runOnUiThread(new Runnable() { public void run() {
                toSave = Base64.decode(b64, Base64.DEFAULT);
                Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE)
                    .setType(mime).putExtra(Intent.EXTRA_TITLE, name);
                try { startActivityForResult(i, SAVE); } catch (ActivityNotFoundException e) { toSave = null; saved(false); }
            } });
        }
        @JavascriptInterface public void shareFile(String name, final String mime, String b64, final String text) {
            try {
                File dir = new File(getCacheDir(), "share");
                dir.mkdirs();
                File[] old = dir.listFiles();
                if (old != null) for (File f : old) f.delete();
                final String safe = name.replaceAll("[^A-Za-z0-9._-]", "-");
                FileOutputStream o = new FileOutputStream(new File(dir, safe));
                try { o.write(Base64.decode(b64, Base64.DEFAULT)); } finally { o.close(); }
                final Uri u = new Uri.Builder().scheme("content").authority(getPackageName() + ".files").appendPath(safe).build();
                Intent i = new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM, u).putExtra(Intent.EXTRA_TEXT, text)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                i.setClipData(ClipData.newRawUri(null, u));
                send(i);
            } catch (java.io.IOException e) {
                runOnUiThread(new Runnable() { public void run() { saved(false); } });
            }
        }
        @JavascriptInterface public void shareText(String text) {
            send(new Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text));
        }
        private void send(final Intent i) {
            runOnUiThread(new Runnable() { public void run() {
                open(Intent.createChooser(i, null).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION));
            } });
        }
        /** Version of this shell, so the website can tell when a new APK is needed. */
        @JavascriptInterface public int shell() { return 4; }
        /** The page's list of reminders, see Reminders. */
        @JavascriptInterface public void remind(String json) { Reminders.set(getApplicationContext(), json); }
        @JavascriptInterface public boolean canNotify() { return Reminders.allowed(getApplicationContext()); }
        @JavascriptInterface public void askNotify() {
            runOnUiThread(new Runnable() { public void run() { allowNotifications(); } });
        }
        @JavascriptInterface public void copy(final String text) {
            runOnUiThread(new Runnable() { public void run() {
                ((ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE)).setPrimaryClip(ClipData.newPlainText("Leave Planner", text));
            } });
        }
        /** Battery and autostart settings of this app. Many brands stop apps in the background unless the person allows it there. */
        @JavascriptInterface public void phoneSettings() {
            runOnUiThread(new Runnable() { public void run() {
                open(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", getPackageName(), null)));
            } });
        }
        @JavascriptInterface public void theme(boolean dark) { bars(dark ? "#0B1120" : "#F7F8FA", dark); }
        @JavascriptInterface public void bars(final String color, final boolean dark) { // match the bars to the colors chosen in the app
            if (!color.matches("#[0-9A-Fa-f]{6}")) return;
            runOnUiThread(new Runnable() { public void run() {
                int c = Color.parseColor(color);
                getWindow().setStatusBarColor(c);
                getWindow().getDecorView().setBackgroundColor(c);
                getWindow().getDecorView().setSystemUiVisibility(dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            } });
        }
    }
}
