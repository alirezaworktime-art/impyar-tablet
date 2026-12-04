package ir.impyar.app;

import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.StrictMode;
import android.provider.MediaStore;
import android.util.Base64;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

/** A thin WebView shell around the clinic's IMPYar site (BuildConfig.HOME, set per build). */
public class MainActivity extends Activity {
    private WebView web;
    private String host;

    @Override protected void onCreate(Bundle saved) {
        super.onCreate(saved);
        host = Uri.parse(BuildConfig.HOME).getHost();
        web = new WebView(this);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(false);
        s.setMediaPlaybackRequiresUserGesture(false);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (host != null && host.equals(u.getHost()) && "https".equals(u.getScheme())) return false; // stays in the app
                try { startActivity(new Intent(Intent.ACTION_VIEW, u)); } catch (Exception e) { }
                return true;                                                                               // other links: browser
            }
            @Override public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) v.loadDataWithBaseURL(null, OFFLINE, "text/html", "utf-8", null);
            }
        });
        web.addJavascriptInterface(new Bridge(), "ImplantApp"); // name used by the page (IN_APP check, saveFile)
        setContentView(web);
        if (Build.VERSION.SDK_INT >= 23 && Build.VERSION.SDK_INT < 29) requestPermissions(new String[] { android.Manifest.permission.WRITE_EXTERNAL_STORAGE }, 1); // saving PDFs on Android 6-9
        if (saved != null) web.restoreState(saved); else web.loadUrl(BuildConfig.HOME);
    }

    @Override protected void onSaveInstanceState(Bundle out) { super.onSaveInstanceState(out); web.saveState(out); }

    @Override public void onBackPressed() { if (web.canGoBack()) web.goBack(); else super.onBackPressed(); }

    private static final String OFFLINE = "<html dir=rtl><body style='font-family:sans-serif;text-align:center;padding-top:30vh'>"
        + "<p>اتصال برقرار نیست.</p><button style='font-size:1.2em;padding:.5em 2em' onclick=\"location.href='" + BuildConfig.HOME + "'\">دوباره</button></body></html>";

    /** Called by the page: save a file (PDF) into Download and open it. */
    public class Bridge {
        @JavascriptInterface public void saveFile(String base64, String name, String mime) {
            final String safe = name == null ? "file.pdf" : name.replaceAll("[\\\\/:*?\"<>|]", "_");
            final String type = mime == null || mime.isEmpty() ? "application/pdf" : mime;
            try {
                byte[] data = Base64.decode(base64, Base64.DEFAULT);
                Uri uri;
                if (Build.VERSION.SDK_INT >= 29) {
                    ContentValues v = new ContentValues();
                    v.put(MediaStore.MediaColumns.DISPLAY_NAME, safe);
                    v.put(MediaStore.MediaColumns.MIME_TYPE, type);
                    v.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, v);
                    try (OutputStream o = getContentResolver().openOutputStream(uri)) { o.write(data); }
                } else {
                    File dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS); dir.mkdirs();
                    File f = new File(dir, safe);
                    try (FileOutputStream o = new FileOutputStream(f)) { o.write(data); }
                    StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder().build()); // allow file:// for the viewer (old Android only)
                    uri = Uri.fromFile(f);
                }
                final Uri open = uri;
                runOnUiThread(() -> {
                    Toast.makeText(MainActivity.this, "ذخیره شد: Download/" + safe, Toast.LENGTH_SHORT).show();
                    try { startActivity(new Intent(Intent.ACTION_VIEW).setDataAndType(open, type).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)); } catch (Exception e) { }
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "ذخیره نشد", Toast.LENGTH_LONG).show());
            }
        }
    }
}
