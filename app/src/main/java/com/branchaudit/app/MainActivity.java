package com.branchaudit.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import android.content.ClipData;
import android.net.Uri;
import androidx.core.content.FileProvider;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import android.util.Base64;

public class MainActivity extends Activity {
    private WebView web;
    private byte[] pending;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.setWebChromeClient(new android.webkit.WebChromeClient());
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(this, "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    private static final String XLSX = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    @JavascriptInterface public void saveFile(String base64, String name) {
        pending = Base64.decode(base64, Base64.DEFAULT);
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType(XLSX)
            .putExtra(Intent.EXTRA_TITLE, name);
        runOnUiThread(() -> startActivityForResult(i, 1));
    }

    @JavascriptInterface public void shareFile(String base64, String name) {
        try {
            File dir = new File(getCacheDir(), "share");
            dir.mkdirs();
            File file = new File(dir, name);
            try (OutputStream out = new FileOutputStream(file)) {
                out.write(Base64.decode(base64, Base64.DEFAULT));
            }
            Uri uri = FileProvider.getUriForFile(this, getPackageName() + ".files", file);
            Intent send = new Intent(Intent.ACTION_SEND)
                .setType(XLSX)
                .putExtra(Intent.EXTRA_STREAM, uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            send.setClipData(ClipData.newRawUri("", uri));
            runOnUiThread(() -> startActivity(Intent.createChooser(send, "إرسال التقييم")));
        } catch (Exception e) {
            runOnUiThread(() -> Toast.makeText(this, "تعذر الإرسال", Toast.LENGTH_LONG).show());
        }
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (request != 1 || result != RESULT_OK || data == null || pending == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
            out.write(pending);
        } catch (Exception e) {
            Toast.makeText(this, "لم يتم حفظ الملف", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(function(){var b=document.getElementById('back');if(b.hidden)return false;b.click();return true})()",
            handled -> { if (!"true".equals(handled)) finish(); });
    }
}
