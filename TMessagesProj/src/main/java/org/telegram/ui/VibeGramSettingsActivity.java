package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.LocaleController;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.RecyclerListView;
import org.telegram.ui.Components.UniversalRecyclerView;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;
import java.util.HashSet;

/** Native entry point for VibeGram's own settings. */
public final class VibeGramSettingsActivity extends UniversalFragment {
    private static final int PLUGINS = 4;
    private static final int LARP_TOOLS = 5;
    private static final int TEXT_AUDIO = 6;
    private static final int ADVANCED = 7;
    private static final int SPECIALS = 8;
    private static final int GHOST = 9;
    private static final int CHAT_EXTRAS = 10, APPEARANCE_EXTRAS = 11, DIAGNOSTICS = 12;
    private static final int UZBEK_EXTRAS = 13, WEB_SHORTCUT = 14;
    private LocalSpeech activeSpeech;

    @Override
    protected boolean useSimpleActionBar() {
        return false;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        View view = super.createView(context);
        org.telegram.ui.Components.VibeGramWaves.install(view);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return view;
    }

    @Override
    protected CharSequence getTitle() {
        return "VibeGram Settings";
    }

    @Override
    protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Erweiterungen"));
        items.add(MenuRow.Factory.of(PLUGINS, R.drawable.msg_permissions, "Plugins", "Lokale Plugins und Berechtigungen"));
        items.add(MenuRow.Factory.of(LARP_TOOLS, R.drawable.msg2_folder, "VibeGram Tools", "Fake User, Fake Nummer, Add NFT"));
        items.add(MenuRow.Factory.of(TEXT_AUDIO, R.drawable.msg_calls_regular, "Text zu Audio", "Text vorlesen und als Audiodatei teilen"));
        items.add(MenuRow.Factory.of(ADVANCED, R.drawable.msg_permissions, "Advanced Features", "Chat, Medien und Übertragungen"));
        items.add(MenuRow.Factory.of(SPECIALS, R.drawable.msg_gallery, "VibeGram Specials", "Profil, Musik, Medien und Themes"));
        items.add(MenuRow.Factory.of(GHOST, R.drawable.msg_permissions, "Ghost Mode", "Privatsphäre und Sichtbarkeit"));
        items.add(MenuRow.Factory.of(CHAT_EXTRAS, R.drawable.msg_edit, "Chat & Nachrichten", "Reaktionen, Uhrzeit und Links"));
        items.add(MenuRow.Factory.of(APPEARANCE_EXTRAS, R.drawable.msg_gallery, "Design & Chatliste", "Vorschauen, Hinweise und Schaltflächen"));
        items.add(MenuRow.Factory.of(DIAGNOSTICS, R.drawable.msg_search, "Developer & Diagnose", "Netzwerk, Speicher und App-Informationen"));
        items.add(MenuRow.Factory.of(UZBEK_EXTRAS, R.drawable.msg_customize, "UzbekGram Extras", "Sortierung, Kamera, Emojis, Web und Energiesparen"));
        if (!org.telegram.messenger.VibeGramAdvanced.webShortcut().isEmpty()) {
            items.add(MenuRow.Factory.of(WEB_SHORTCUT, R.drawable.msg_search, "Mein Web-Schnellzugriff", "Gespeicherte HTTPS-Seite öffnen"));
        }
        items.add(UItem.asShadow("Developed by @marup\nTelegram base " + BuildVars.BUILD_VERSION_STRING));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == TEXT_AUDIO) {
            showLocalSpeech();
            return;
        }
        if (item.id == WEB_SHORTCUT) {
            VibeGramUzbekExtrasActivity.openShortcut(getParentActivity());
            return;
        }
        final BaseFragment destination;
        switch (item.id) {
            case UZBEK_EXTRAS:
                destination = new VibeGramUzbekExtrasActivity();
                break;
            case CHAT_EXTRAS:
                destination = new VibeGramExtraSettingsActivity(0);
                break;
            case APPEARANCE_EXTRAS:
                destination = new VibeGramExtraSettingsActivity(1);
                break;
            case DIAGNOSTICS:
                destination = new VibeGramExtraSettingsActivity(2);
                break;
            case GHOST:
                destination = new GhostActivity();
                break;
            case SPECIALS:
                destination = new VibeGramSpecialsActivity();
                break;
            case ADVANCED:
                destination = new AdvancedActivity();
                break;
            case PLUGINS:
                destination = new VibeGramPluginsActivity();
                break;
            case LARP_TOOLS:
                destination = new LarpToolsActivity();
                break;
            default:
                return;
        }
        destination.setCurrentAccount(currentAccount);
        presentFragment(destination);
    }

    @Override
    protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
        return false;
    }

    @Override public void onResume() {
        super.onResume();
        if (listView != null && listView.adapter != null) listView.adapter.update(false);
    }

    @Override public void onFragmentDestroy() {
        if (activeSpeech != null) activeSpeech.close();
        activeSpeech = null;
        super.onFragmentDestroy();
    }

    private void showLocalSpeech() {
        if (getParentActivity() == null) return;
        if (activeSpeech != null) activeSpeech.close();
        final LocalSpeech speech = new LocalSpeech(getParentActivity());
        activeSpeech = speech;
        org.telegram.ui.ActionBar.AlertDialog dialog = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity())
                .setTitle("Text zu Audio")
                .setView(speech.layout)
                .setNegativeButton("Schließen", null)
                .create();
        if (showDialog(dialog, d -> {
            speech.close();
            if (activeSpeech == speech) activeSpeech = null;
        }) == null) {
            speech.close();
            activeSpeech = null;
        } else {
            speech.init();
        }
    }

    private final class LocalSpeech {
        final Context context;
        final LinearLayout layout;
        final android.widget.EditText input;
        final TextView status;
        final android.widget.Button play, stop, export;
        android.speech.tts.TextToSpeech engine;
        final android.os.Handler handler = new android.os.Handler(android.os.Looper.getMainLooper());
        boolean ready, closed;
        String utterance;
        java.io.File pendingFile;

        LocalSpeech(Context context) {
            this.context = context;
            layout = new LinearLayout(context);
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(dp(20), dp(12), dp(20), dp(8));
            input = new android.widget.EditText(context);
            input.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            input.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
            input.setHint("Text eingeben");
            input.setContentDescription("Text eingeben");
            input.setMinLines(3);
            input.setMaxLines(5);
            input.setGravity(Gravity.TOP | Gravity.START);
            input.setFilters(new android.text.InputFilter[] {
                new android.text.InputFilter.LengthFilter(android.speech.tts.TextToSpeech.getMaxSpeechInputLength())
            });
            layout.addView(input, new LinearLayout.LayoutParams(-1, -2));
            status = new TextView(context);
            status.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
            status.setText("Sprachdienst wird geladen …");
            status.setPadding(0, dp(8), 0, dp(8));
            layout.addView(status);
            play = button("Vorlesen");
            stop = button("Stopp");
            export = button("Audio erstellen und teilen");
            play.setOnClickListener(v -> start(false));
            stop.setOnClickListener(v -> stop());
            export.setOnClickListener(v -> start(true));
            controls();
        }

        android.widget.Button button(String label) {
            android.widget.Button button = new android.widget.Button(context);
            button.setText(label);
            button.setMinHeight(dp(48));
            layout.addView(button, new LinearLayout.LayoutParams(-1, -2));
            return button;
        }

        void controls() {
            play.setEnabled(ready && utterance == null);
            export.setEnabled(ready && utterance == null);
            stop.setEnabled(ready && utterance != null);
        }

        void init() {
            try {
                engine = new android.speech.tts.TextToSpeech(context.getApplicationContext(), result ->
                    handler.post(() -> {
                        if (closed || engine == null) return;
                        if (result != android.speech.tts.TextToSpeech.SUCCESS) {
                            status.setText("Kein Android-Sprachdienst verfügbar. Bitte Text-in-Sprache in den Systemeinstellungen aktivieren.");
                            return;
                        }
                        int language = engine.setLanguage(java.util.Locale.getDefault());
                        if (language < 0) {
                            status.setText("Sprachdaten fehlen. Bitte die Gerätesprache in den Android-Sprachausgabe-Einstellungen herunterladen.");
                            return;
                        }
                        engine.setOnUtteranceProgressListener(new android.speech.tts.UtteranceProgressListener() {
                            @Override public void onStart(String id) {}
                            @Override public void onDone(String id) {
                                handler.post(() -> finish(id, true));
                            }
                            @Override public void onError(String id) {
                                handler.post(() -> finish(id, false));
                            }
                        });
                        ready = true;
                        status.setText("Bereit · " + java.util.Locale.getDefault().getDisplayLanguage());
                        controls();
                    }));
            } catch (Exception e) {
                status.setText("Sprachdienst konnte nicht gestartet werden.");
            }
        }

        void start(boolean file) {
            if (closed || !ready || engine == null || utterance != null) return;
            String text = input.getText().toString().trim();
            if (text.isEmpty()) {
                status.setText("Bitte zuerst Text eingeben.");
                return;
            }
            String id = java.util.UUID.randomUUID().toString();
            utterance = id;
            controls();
            status.setText(file ? "Audiodatei wird erstellt …" : "Wird vorgelesen …");
            try {
                int result;
                if (file) {
                    java.io.File dir = new java.io.File(context.getFilesDir(), "cache/vibegram-tts");
                    if (!dir.isDirectory() && !dir.mkdirs()) throw new java.io.IOException();
                    java.io.File[] files = dir.listFiles();
                    if (files != null) for (java.io.File old : files) {
                        if (old.getName().endsWith(".wav") && System.currentTimeMillis() - old.lastModified() > 86400000L) old.delete();
                    }
                    pendingFile = new java.io.File(dir, "VibeGram-" + id + ".wav");
                    result = engine.synthesizeToFile(text, new Bundle(), pendingFile, id);
                } else {
                    result = engine.speak(text, android.speech.tts.TextToSpeech.QUEUE_FLUSH, new Bundle(), id);
                }
                if (result != android.speech.tts.TextToSpeech.SUCCESS) finish(id, false);
            } catch (Exception e) {
                finish(id, false);
            }
        }

        void finish(String id, boolean success) {
            if (closed || !id.equals(utterance)) return;
            java.io.File file = pendingFile;
            pendingFile = null;
            utterance = null;
            controls();
            if (!success || (file != null && (!file.isFile() || file.length() <= 44))) {
                if (file != null) file.delete();
                status.setText("Sprachausgabe fehlgeschlagen. Bitte Android-Sprachdienst prüfen.");
                return;
            }
            status.setText(file == null ? "Fertig." : "Audiodatei erstellt.");
            if (file == null) return;
            try {
                android.net.Uri uri = androidx.core.content.FileProvider.getUriForFile(context,
                        org.telegram.messenger.ApplicationLoader.getApplicationId() + ".provider", file);
                android.content.Intent share = new android.content.Intent(android.content.Intent.ACTION_SEND);
                share.setType("audio/wav");
                share.putExtra(android.content.Intent.EXTRA_STREAM, uri);
                share.setClipData(android.content.ClipData.newRawUri("Audio", uri));
                share.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);
                context.startActivity(android.content.Intent.createChooser(share, "Audio teilen"));
            } catch (Exception e) {
                status.setText("Audio erstellt, Teilen fehlgeschlagen.");
            }
        }

        void stop() {
            utterance = null;
            if (engine != null) engine.stop();
            if (pendingFile != null) pendingFile.delete();
            pendingFile = null;
            if (!closed) {
                status.setText("Gestoppt.");
                controls();
            }
        }

        void close() {
            if (closed) return;
            closed = true;
            stop();
            if (engine != null) engine.shutdown();
            engine = null;
            handler.removeCallbacksAndMessages(null);
        }
    }

    public static final class AdvancedActivity extends UniversalFragment {
        @Override public void onResume() {
            super.onResume();
            if (listView != null && listView.adapter != null) listView.adapter.update(false);
        }

        private static final String[] KEYS = {"download", "upload", "notes", "first", "double_edit", "dust", "message_menu", "sticker_confirm", "gif_confirm"};
        private static final String[] LABELS = {"Download-Boost (experimentell)", "Upload-Boost (experimentell)", "Chatnotizen", "Zur ältesten Nachricht springen", "Doppeltippen zum Bearbeiten", "Staubeffekt zusätzlich aktivieren", "Nachrichtenmenü: ID, TXT, PNG", "Sticker vor dem Senden bestätigen", "GIF vor dem Senden bestätigen"};
        @Override protected CharSequence getTitle() { return "Advanced Features"; }
        @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
            items.add(UItem.asHeader("SnowGram-inspirierte Erweiterungen"));
            for (int i = 0; i < KEYS.length; i++) items.add(UItem.asCheck(100+i, LABELS[i]).setChecked(org.telegram.messenger.VibeGramAdvanced.enabled(KEYS[i])));
            items.add(UItem.asShadow("Boosts gelten für neue Übertragungen. Serverlimits bleiben bestehen. Chatmenü beim erneuten Öffnen aktualisiert."));
        }
        @Override protected void onClick(UItem item, View view, int position, float x, float y) {
            int i = item.id - 100;
            if (i < 0 || i >= KEYS.length) return;
            org.telegram.messenger.VibeGramAdvanced.set(KEYS[i], !org.telegram.messenger.VibeGramAdvanced.enabled(KEYS[i]));
            listView.adapter.update(false);
        }
        @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
    }

    public static final class GhostActivity extends UniversalFragment {
        @Override public void onResume() {
            super.onResume();
            if (listView != null && listView.adapter != null) listView.adapter.update(false);
        }

        private static final String[] KEYS = {"online", "read", "typing", "record", "upload", "story", "read_reply", "read_send"};
        private static final String[] TITLES = {"Online-Status verbergen", "Lesebestätigungen verbergen", "Tippstatus verbergen", "Aufnahmestatus verbergen", "Uploadstatus verbergen", "Story-Aufrufe verbergen (experimentell)", "Beim Antworten als gelesen markieren", "Beim Senden als gelesen markieren"};
        @Override protected CharSequence getTitle() { return "Ghost Mode"; }
        @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
            items.add(UItem.asHeader("Ghost Mode"));
            boolean on = org.telegram.messenger.VibeGramGhost.get(currentAccount, "enabled");
            items.add(UItem.asCheck(1, "Ghost Mode aktivieren").setChecked(on));
            if (on) {
                for (int i = 0; i < KEYS.length; i++) {
                    if (i >= 6 && !org.telegram.messenger.VibeGramGhost.get(currentAccount, "read")) continue;
                    items.add(UItem.asCheck(100+i, TITLES[i]).setChecked(org.telegram.messenger.VibeGramGhost.get(currentAccount, KEYS[i])));
                }
            }
            items.add(UItem.asHeader("Online-Status"));
            items.add(UItem.asCheck(2, "Immer online (solange Prozess aktiv)").setChecked(org.telegram.messenger.VibeGramGhost.get(currentAccount, "always")));
            items.add(UItem.asCheck(3, "Wechselnder Online-Status (experimentell)").setChecked(org.telegram.messenger.VibeGramGhost.get(currentAccount, "random")));
            items.add(UItem.asCheck(4, "Ghost-Schnellschalter im Chatmenü").setChecked(org.telegram.messenger.VibeGramGhost.get(currentAccount, "button")));
            items.add(UItem.asShadow("Online verbergen und die beiden Online-Modi schließen sich aus. Nur diese App. Andere Geräte, Serververhalten und Medien-Lesestatus können Aktivität offenlegen. Leseregeln beim Senden gelten für normale Einzelchats, nicht Secret Chats. Ausstehende Bestätigungen nur im Arbeitsspeicher. Story-Schutz experimentell. Chatmenü nach erneutem Öffnen aktualisiert."));
        }
        @Override protected void onClick(UItem item, View view, int position, float x, float y) {
            String key = item.id == 1 ? "enabled" : item.id == 2 ? "always" : item.id == 3 ? "random" : item.id == 4 ? "button" : item.id >= 100 && item.id < 100+KEYS.length ? KEYS[item.id-100] : null;
            if (key == null) return;
            org.telegram.messenger.VibeGramGhost.set(currentAccount, key, !org.telegram.messenger.VibeGramGhost.get(currentAccount,key));
            listView.adapter.update(false);
        }
        @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
    }

    /** Menu-only editor. Never changes Telegram account data or gift ownership. */
    public static final class LarpToolsActivity extends UniversalFragment {
        private static final String[] FIELDS = {"usernames", "number", "gifts"};
        private static final String[] TITLES = {"Fake User", "Fake Nummer", "Add NFT"};

        @Override protected boolean useSimpleActionBar() { return false; }
        @Override protected CharSequence getTitle() { return "VibeGram Tools"; }
        @Override public View createView(Context context) {
            setHasOwnBackground(true);
            View view = super.createView(context);
            listView.setSections();
            listView.setSectionsDrawBackground(true);
            return view;
        }
        @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
            items.add(MenuRow.Factory.of(1, R.drawable.filled_username, TITLES[0], "Lokale Username-Vorschau"));
            items.add(MenuRow.Factory.of(2, R.drawable.msg_calls_regular, TITLES[1], "Lokale +888-Vorschau"));
            items.add(MenuRow.Factory.of(3, R.drawable.msg_input_gift, TITLES[2], "NFT-Link im normalen Gifts-Tab anzeigen"));
            items.add(UItem.asShadow("Nur lokale Vorschau · keine Übertragung oder Änderung offizieller Kontodaten."));
        }
        @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
        @Override protected void onClick(UItem item, View view, int position, float x, float y) {
            if (getParentActivity() == null || getUserConfig().getClientUserId() == 0) return;
            if (item.id < 1 || item.id > 3) return;
            edit(item.id - 1);
        }
        private void edit(int index) {
            final long user = getUserConfig().getClientUserId();
            if (getParentActivity() == null || user == 0) return;
            final android.content.SharedPreferences prefs = getParentActivity().getSharedPreferences(
                    "vibegram_profile_preview_" + user, Context.MODE_PRIVATE);
            final String key = user + "_" + FIELDS[index];
            final android.widget.EditText input = new android.widget.EditText(getParentActivity());
            input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            input.setSingleLine(index != 2);
            if (index == 2) input.setMaxLines(5);
            input.setFilters(new android.text.InputFilter[]{new android.text.InputFilter.LengthFilter(index == 0 ? 120 : index == 1 ? 40 : 1200)});
            input.setHint(index == 0 ? "@username" : index == 1 ? "+888 0000 0000" : "https://t.me/nft/Name-123");
            input.setText(prefs.getString(key, ""));
            input.setSelection(input.length());
            LinearLayout container = new LinearLayout(getParentActivity());
            container.setOrientation(LinearLayout.VERTICAL);
            container.setPadding(dp(24), dp(8), dp(24), dp(8));
            container.addView(input, new LinearLayout.LayoutParams(-1, -2));
            org.telegram.ui.ActionBar.AlertDialog.Builder builder = new org.telegram.ui.ActionBar.AlertDialog.Builder(getParentActivity());
            builder.setTitle(TITLES[index]);
            builder.setMessage(index == 2 ? "Bis zu 10 NFT-Links, jeweils durch Leerzeichen oder Zeilenumbruch getrennt. Nur lokale Karten; echte Gifts bleiben unverändert." : "Nur lokale Vorschau. Leer lassen, um die Vorschau zu entfernen.");
            builder.setView(container);
            builder.setNegativeButton("Abbrechen", null);
            builder.setPositiveButton("Speichern", (d, w) -> {
                if (getParentActivity() == null || getUserConfig().getClientUserId() != user) return;
                String value = input.getText().toString().trim();
                String normalized = normalize(index, value);
                if (normalized == null) {
                    android.widget.Toast.makeText(getParentActivity(), index == 0 ? "4–32 Zeichen pro Username: Buchstaben, Zahlen, Unterstriche" : index == 1 ? "Format: +888 0000 0000" : "Gültige t.me/nft/Name-123 Links (max. 10)", android.widget.Toast.LENGTH_LONG).show();
                    return;
                }
                android.content.SharedPreferences.Editor e = prefs.edit();
                if (normalized.isEmpty()) e.remove(key); else e.putString(key, normalized);
                e.apply();
                android.widget.Toast.makeText(getParentActivity(), "Lokale Vorschau gespeichert", android.widget.Toast.LENGTH_SHORT).show();
            });
            showDialog(builder.create());
        }
        private static String normalize(int index, String value) {
            if (value.isEmpty()) return "";
            if (index == 1) {
                String digits = value.replaceAll("[\\s()+-]", "");
                if (!digits.matches("888[0-9]{8}")) return null;
                return "+888 " + digits.substring(3, 7) + " " + digits.substring(7);
            }
            java.util.LinkedHashMap<String, String> values = new java.util.LinkedHashMap<>();
            for (String part : value.split("[\\s,;]+")) {
                if (index == 0) {
                    String name = part.replaceFirst("^@", "");
                    if (!name.matches("[A-Za-z0-9_]{4,32}")) return null;
                    values.put(name.toLowerCase(java.util.Locale.ROOT), "@" + name);
                } else {
                    if (!part.matches("(?i)(https://)?t\\.me/nft/[a-z0-9_]+-[0-9]+")) return null;
                    String slug = part.substring(part.lastIndexOf('/') + 1);
                    values.put(slug.toLowerCase(java.util.Locale.ROOT), "https://t.me/nft/" + slug);
                    if (values.size() > 10) return null;
                }
            }
            return TextUtils.join(index == 0 ? ", " : "\n", values.values());
        }
    }

    /** Lightweight theme-aware rows: consistent outline-style icons, real chevrons, no coloured tiles. */
    public static final class MenuRow extends LinearLayout implements Theme.Colorable {
        private final Theme.ResourcesProvider resourcesProvider;
        private final ImageView iconView;
        private final ImageView arrowView;
        private final TextView titleView;
        private final TextView subtitleView;
        private final TextView valueView;
        private final Paint dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean divider;
        private final boolean mainMenu;
        private final Paint cardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        public MenuRow(Context context, Theme.ResourcesProvider resourcesProvider) {
            this(context, resourcesProvider, false);
        }

        private MenuRow(Context context, Theme.ResourcesProvider resourcesProvider, boolean mainMenu) {
            super(context);
            this.mainMenu = mainMenu;
            this.resourcesProvider = resourcesProvider;
            setOrientation(HORIZONTAL);
            setLayoutParams(new androidx.recyclerview.widget.RecyclerView.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            setGravity(Gravity.CENTER_VERTICAL);
            setLayoutDirection(LocaleController.isRTL ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            setPaddingRelative(dp(mainMenu ? 30 : 18), dp(mainMenu ? 16 : 10), dp(mainMenu ? 26 : 16), dp(mainMenu ? 16 : 10));
            setMinimumHeight(dp(52));
            setWillNotDraw(false);

            iconView = new ImageView(context);
            iconView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iconView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(iconView, new LinearLayout.LayoutParams(dp(24), dp(24)));

            LinearLayout text = new LinearLayout(context);
            text.setOrientation(VERTICAL);
            text.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f);
            textParams.setMarginStart(dp(18));
            textParams.setMarginEnd(dp(10));
            addView(text, textParams);

            titleView = new TextView(context);
            titleView.setTextSize(16);
            titleView.setMaxLines(2);
            titleView.setEllipsize(TextUtils.TruncateAt.END);
            titleView.setGravity(Gravity.START);
            text.addView(titleView, new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

            subtitleView = new TextView(context);
            subtitleView.setTextSize(13);
            subtitleView.setMaxLines(2);
            subtitleView.setEllipsize(TextUtils.TruncateAt.END);
            subtitleView.setGravity(Gravity.START);
            LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT);
            subtitleParams.topMargin = dp(3);
            text.addView(subtitleView, subtitleParams);

            valueView = new TextView(context);
            valueView.setTextSize(13);
            valueView.setMaxLines(2);
            valueView.setMaxWidth(dp(104));
            valueView.setEllipsize(TextUtils.TruncateAt.END);
            valueView.setGravity(Gravity.END);
            valueView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            LinearLayout.LayoutParams valueParams = new LinearLayout.LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT);
            valueParams.setMarginEnd(dp(8));
            addView(valueView, valueParams);

            arrowView = new ImageView(context);
            arrowView.setImageResource(R.drawable.msg_arrowright);
            arrowView.setScaleType(ImageView.ScaleType.FIT_CENTER);
            arrowView.setRotation(LocaleController.isRTL ? 180f : 0f);
            arrowView.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(arrowView, new LinearLayout.LayoutParams(dp(18), dp(18)));
            updateColors();
        }

        private void bind(UItem item, boolean divider) {
            this.divider = divider;
            iconView.setImageResource(item.iconResId);
            titleView.setText(item.text);
            subtitleView.setText(item.subtext);
            subtitleView.setVisibility(TextUtils.isEmpty(item.subtext) ? GONE : VISIBLE);
            setMinimumHeight(dp(mainMenu ? (TextUtils.isEmpty(item.subtext) ? 66 : 78) : (TextUtils.isEmpty(item.subtext) ? 52 : 64)));
            valueView.setText(item.textValue);
            valueView.setVisibility(TextUtils.isEmpty(item.textValue) ? GONE : VISIBLE);
            StringBuilder description = new StringBuilder(item.text == null ? "" : item.text);
            if (!TextUtils.isEmpty(item.subtext)) description.append(", ").append(item.subtext);
            if (!TextUtils.isEmpty(item.textValue)) description.append(", ").append(item.textValue);
            setContentDescription(description.toString());
            updateColors();
            invalidate();
        }

        @Override public void updateColors() {
            int accent = mainMenu ? (Theme.isCurrentThemeDark() ? 0xFFFFAA98 : 0xFFBA4938) : Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon, resourcesProvider);
            iconView.setColorFilter(accent);
            valueView.setTextColor(accent);
            titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            subtitleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
            arrowView.setColorFilter(accent);
            dividerPaint.setColor(Theme.getColor(Theme.key_divider, resourcesProvider));
            invalidate();
        }

        @Override public void addColorKeys(HashSet<Integer> colors) {
            colors.add(Theme.key_windowBackgroundWhiteBlackText);
            colors.add(Theme.key_windowBackgroundWhiteGrayText);
            colors.add(Theme.key_windowBackgroundWhiteGrayIcon);
            colors.add(Theme.key_windowBackgroundWhiteBlueIcon);
            colors.add(Theme.key_divider);
        }

        @Override protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
            // Sectioned lists may supply AT_MOST; native SettingCell also forces the full row width.
            super.onMeasure(MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.EXACTLY),
                    heightMeasureSpec);
        }

        @Override protected void onDraw(Canvas canvas) {
            if (mainMenu) {
                cardPaint.setStyle(Paint.Style.FILL);
                cardPaint.setColor(Theme.isCurrentThemeDark() ? 0xF5262934 : 0xF5FFFDFC);
                canvas.drawRoundRect(dp(10), dp(4), getWidth() - dp(10), getHeight() - dp(4), dp(19), dp(19), cardPaint);
                cardPaint.setStyle(Paint.Style.STROKE);
                cardPaint.setStrokeWidth(dp(1));
                cardPaint.setColor(Theme.isCurrentThemeDark() ? 0xFF3A3C48 : 0xFFF0E1DB);
                canvas.drawRoundRect(dp(10), dp(4), getWidth() - dp(10), getHeight() - dp(4), dp(19), dp(19), cardPaint);
                cardPaint.setStyle(Paint.Style.FILL);
            }
            super.onDraw(canvas);
            if (divider && !mainMenu) {
                float start = LocaleController.isRTL ? 0 : dp(60);
                float end = LocaleController.isRTL ? getWidth() - dp(60) : getWidth();
                if (end > start) canvas.drawRect(start, getHeight() - 1, end, getHeight(), dividerPaint);
            }
        }

        public static final class MainFactory extends UItem.UItemFactory<MenuRow> {
            static { setup(new MainFactory()); }
            @Override public MenuRow createView(Context context, RecyclerListView listView, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) {
                return new MenuRow(context, resourcesProvider, true);
            }
            @Override public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView listView) {
                ((MenuRow) view).bind(item, false);
            }
            @Override public boolean contentsEquals(UItem a, UItem b) {
                return a.itemEquals(b) && a.enabled == b.enabled;
            }
            public static UItem of(int id, int icon, CharSequence title) { return of(id, icon, title, null, null); }
            public static UItem of(int id, int icon, CharSequence title, CharSequence subtitle) { return of(id, icon, title, subtitle, null); }
            public static UItem of(int id, int icon, CharSequence title, CharSequence subtitle, CharSequence value) {
                UItem item = UItem.ofFactory(MainFactory.class);
                item.id = id;
                item.iconResId = icon;
                item.text = title;
                item.subtext = subtitle;
                item.textValue = value;
                return item;
            }
        }

        public static final class Factory extends UItem.UItemFactory<MenuRow> {
            static { setup(new Factory()); }
            @Override public MenuRow createView(Context context, RecyclerListView listView, int currentAccount, int classGuid, Theme.ResourcesProvider resourcesProvider) {
                return new MenuRow(context, resourcesProvider);
            }
            @Override public void bindView(View view, UItem item, boolean divider, UniversalAdapter adapter, UniversalRecyclerView listView) {
                ((MenuRow) view).bind(item, divider);
            }
            @Override public boolean contentsEquals(UItem a, UItem b) {
                return a.itemEquals(b) && a.enabled == b.enabled;
            }
            public static UItem of(int id, int icon, CharSequence title) {
                return of(id, icon, title, null, null);
            }
            public static UItem of(int id, int icon, CharSequence title, CharSequence subtitle) {
                return of(id, icon, title, subtitle, null);
            }
            public static UItem of(int id, int icon, CharSequence title, CharSequence subtitle, CharSequence value) {
                UItem item = UItem.ofFactory(Factory.class);
                item.id = id;
                item.iconResId = icon;
                item.text = title;
                item.subtext = subtitle;
                item.textValue = value;
                return item;
            }
        }
    }
}
