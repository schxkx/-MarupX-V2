package org.telegram.messenger;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.*;
import android.net.Uri;
import android.os.Build;
import android.provider.MediaStore;
import android.text.Layout;
import android.text.StaticLayout;
import android.text.TextPaint;
import android.widget.Toast;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public final class VibeGramAdvanced {
    private VibeGramAdvanced() {}
    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("vibegram_advanced", Context.MODE_PRIVATE);
    }
    public static boolean enabled(String key) {
        return ApplicationLoader.applicationContext != null && prefs().getBoolean(key, false);
    }
    public static void set(String key, boolean value) {
        if (ApplicationLoader.applicationContext != null) prefs().edit().putBoolean(key, value).apply();
    }

    public static String webShortcut() {
        return ApplicationLoader.applicationContext == null ? "" : prefs().getString("web_shortcut", "");
    }

    public static boolean validWebShortcut(String value) {
        if (value == null || value.length() > 2048) return false;
        try {
            java.net.URI uri = new java.net.URI(value);
            return "https".equalsIgnoreCase(uri.getScheme()) && uri.getHost() != null
                    && uri.getUserInfo() == null && (uri.getPort() == -1 || uri.getPort() == 443);
        } catch (Exception e) {
            return false;
        }
    }

    public static void setWebShortcut(String value) {
        if (ApplicationLoader.applicationContext != null && (value.isEmpty() || validWebShortcut(value))) {
            prefs().edit().putString("web_shortcut", value).apply();
        }
    }

    // Limited regular-expression grammar: no groups, braces, escapes or nested quantifiers.
    // Preview input is bounded, so matching cannot stall the UI with untrusted messages.
    public static java.util.regex.Pattern compilePreviewPattern(String value) {
        if (value == null || value.isEmpty()) return null;
        if (value.length() > 80) throw new IllegalArgumentException("Maximal 80 Zeichen");
        int quantifiers = 0;
        boolean inClass = false;
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (c == '\\' || c == '(' || c == ')' || c == '{' || c == '}') {
                throw new IllegalArgumentException("Gruppen, Escape-Sequenzen und Mengenangaben werden nicht unterstützt");
            }
            if (c == '[') {
                if (inClass) throw new IllegalArgumentException("Keine verschachtelten Zeichenklassen");
                inClass = true;
            } else if (c == ']') {
                inClass = false;
            } else if (!inClass && (c == '*' || c == '+' || c == '?') && ++quantifiers > 1) {
                throw new IllegalArgumentException("Nur ein Wiederholungszeichen pro Regel");
            }
        }
        return java.util.regex.Pattern.compile(value, java.util.regex.Pattern.CASE_INSENSITIVE | java.util.regex.Pattern.UNICODE_CASE);
    }

    private static volatile String cachedPreviewRule;
    private static volatile java.util.regex.Pattern cachedPreviewPattern;

    public static String previewRule() {
        return ApplicationLoader.applicationContext == null ? "" : prefs().getString("preview_regex", "");
    }

    public static void setPreviewRule(String value) {
        compilePreviewPattern(value);
        prefs().edit().putString("preview_regex", value).apply();
    }

    public static boolean hidePreview(CharSequence text) {
        if (text == null || text.length() == 0) return false;
        String rule = previewRule();
        if (rule.isEmpty()) return false;
        if (!rule.equals(cachedPreviewRule)) {
            synchronized (VibeGramAdvanced.class) {
                if (!rule.equals(cachedPreviewRule)) {
                    try {
                        cachedPreviewPattern = compilePreviewPattern(rule);
                    } catch (IllegalArgumentException ex) {
                        cachedPreviewPattern = null;
                    }
                    cachedPreviewRule = rule;
                }
            }
        }
        java.util.regex.Pattern pattern = cachedPreviewPattern;
        return pattern != null && pattern.matcher(text.subSequence(0, Math.min(256, text.length())).toString()).find();
    }
    public static void exportText(Context context, String text, boolean png) {
        if (Build.VERSION.SDK_INT < 29 || text == null || text.isEmpty()) return;
        final Context app = context.getApplicationContext();
        Utilities.globalQueue.postRunnable(() -> {
            Uri uri = null;
            Bitmap bitmap = null;
            try {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, "VibeGram-message-" + System.currentTimeMillis() + (png ? ".png" : ".txt"));
                values.put(MediaStore.MediaColumns.MIME_TYPE, png ? "image/png" : "text/plain");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, png ? "Pictures/VibeGram" : "Download/VibeGram");
                values.put(MediaStore.MediaColumns.IS_PENDING, 1);
                uri = app.getContentResolver().insert(png ? MediaStore.Images.Media.EXTERNAL_CONTENT_URI : MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                if (uri == null) throw new java.io.IOException();
                try (OutputStream out = app.getContentResolver().openOutputStream(uri)) {
                    if (out == null) throw new java.io.IOException();
                    if (png) {
                        TextPaint paint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
                        paint.setColor(Color.WHITE);
                        paint.setTextSize(34);
                        StaticLayout layout = StaticLayout.Builder.obtain(text, 0, text.length(), paint, 880)
                                .setAlignment(Layout.Alignment.ALIGN_NORMAL).setIncludePad(true).build();
                        if (layout.getHeight() > 12000) throw new java.io.IOException("Text too long");
                        bitmap = Bitmap.createBitmap(960, layout.getHeight() + 80, Bitmap.Config.ARGB_8888);
                        Canvas canvas = new Canvas(bitmap);
                        canvas.drawColor(0xFF171B20);
                        Paint bubble = new Paint(Paint.ANTI_ALIAS_FLAG);
                        bubble.setColor(0xFF29474C);
                        canvas.drawRoundRect(new RectF(16, 16, 944, bitmap.getHeight() - 16), 24, 24, bubble);
                        canvas.translate(40, 40);
                        layout.draw(canvas);
                        if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) throw new java.io.IOException();
                    } else out.write(text.getBytes(StandardCharsets.UTF_8));
                }
                ContentValues done = new ContentValues();
                done.put(MediaStore.MediaColumns.IS_PENDING, 0);
                app.getContentResolver().update(uri, done, null, null);
                AndroidUtilities.runOnUIThread(() -> Toast.makeText(app, png ? "PNG in Pictures/VibeGram gespeichert" : "TXT in Download/VibeGram gespeichert", Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                if (uri != null) try { app.getContentResolver().delete(uri, null, null); } catch (Exception ignored) {}
                AndroidUtilities.runOnUIThread(() -> Toast.makeText(app, "Export fehlgeschlagen", Toast.LENGTH_LONG).show());
            } finally { if (bitmap != null) bitmap.recycle(); }
        });
    }
}
