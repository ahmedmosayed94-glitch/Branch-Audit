package com.branchaudit.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    private WebView web;
    private String csv = "";

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(this, "Android");
        setContentView(web);
        web.loadUrl("file:///android_asset/index.html");
    }

    @JavascriptInterface public void saveCsv(String data) {
        csv = data;
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT)
            .addCategory(Intent.CATEGORY_OPENABLE)
            .setType("text/csv")
            .putExtra(Intent.EXTRA_TITLE, "branch-scores.csv");
        runOnUiThread(() -> startActivityForResult(i, 1));
    }

    @Override protected void onActivityResult(int request, int result, Intent data) {
        if (request != 1 || result != RESULT_OK || data == null) return;
        try (OutputStream out = getContentResolver().openOutputStream(data.getData())) {
            out.write(csv.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            Toast.makeText(this, "لم يتم حفظ الملف", Toast.LENGTH_LONG).show();
        }
    }

    @Override public void onBackPressed() {
        web.evaluateJavascript("(function(){var b=document.getElementById('back');if(b.hidden)return false;b.click();return true})()",
            handled -> { if (!"true".equals(handled)) finish(); });
    }
}
