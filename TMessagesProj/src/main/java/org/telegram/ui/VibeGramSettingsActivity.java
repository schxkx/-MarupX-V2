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
    private LocalSpeech activeSpeech;

    @Override
    protected boolean useSimpleActionBar() {
        return false;
    }

    @Override
    public View createView(Context context) {
        setHasOwnBackground(true);
        View view = super.createView(context);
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
        items.add(MenuRow.Factory.of(LARP_TOOLS, R.drawable.msg2_folder, "VibeGram Tools", "Profil, NFT und Automatisierung"));
        items.add(MenuRow.Factory.of(TEXT_AUDIO, R.drawable.msg_calls_regular, "Text zu Audio", "Text vorlesen und als Audiodatei teilen"));
        items.add(MenuRow.Factory.of(ADVANCED, R.drawable.msg_permissions, "Advanced Features", "Chat, Medien und Übertragungen"));
        items.add(MenuRow.Factory.of(SPECIALS, R.drawable.msg_gallery, "VibeGram Specials", "Profil, Musik, Medien und Themes"));
        items.add(UItem.asShadow("Developed by @marup\nTelegram base " + BuildVars.BUILD_VERSION_STRING));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        if (item.id == TEXT_AUDIO) {
            showLocalSpeech();
            return;
        }
        final BaseFragment destination;
        switch (item.id) {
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
            listView.adapter.update(true);
        }
        @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
    }

    public static final class LarpToolsActivity extends UniversalFragment {
        private static final int OWN = 1, CONTACT = 2, ACTION_BASE = 100;
        private static final int[] ACTIONS = {0, 1, 11, 2, 3, 12, 4, 5, 6, 9, 10, 7, 8};
        private static final String[] LABELS = {
                "Premium-Vorschau", "Verifizierungsvorschau", "Major-Abzeichen (Vorschau)", "Organisationsabzeichen (Vorschau)",
                "NFT-Geschenke und Links", "Animierte NFT-Galerie", "NFT-Benutzernamen (Vorschau)",
                "Sammlernummer +888 (Vorschau)", "Manuelle Schnellantworten", "Simulationsregeln",
                "Original-NFT öffnen", "Profilvorschau anzeigen", "Lokale Vorschau zurücksetzen"
        };
        private static final int[] ICONS = {
                R.drawable.msg_premium_liststar, R.drawable.verified_profile, R.drawable.filled_rating_crown, R.drawable.msg_admins,
                R.drawable.msg_input_gift, R.drawable.msg_gallery, R.drawable.filled_username,
                R.drawable.msg_calls_regular, R.drawable.msg2_discussion, R.drawable.msg_mini_autodelete_timer,
                R.drawable.msg_link2, R.drawable.msg_openprofile, R.drawable.msg_retry
        };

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
            items.add(UItem.asHeader("Profil auswählen"));
            items.add(MenuRow.Factory.of(OWN, R.drawable.msg_openprofile, "Eigenes Profil bearbeiten", null));
            items.add(MenuRow.Factory.of(CONTACT, R.drawable.msg_addcontact, "Anderes Profil auswählen", null));
            items.add(UItem.asShadow("Lokale Vorschau · keine offiziellen Kontodaten oder Transaktionen."));
            items.add(UItem.asHeader("Profil und Abzeichen"));
            addAction(items, 0);
            addAction(items, 1);
            addAction(items, 2);
            addAction(items, 3);
            addAction(items, 6);
            addAction(items, 7);
            items.add(UItem.asShadow(null));
            items.add(UItem.asHeader("NFT und Geschenke"));
            addAction(items, 4);
            addAction(items, 5);
            addAction(items, 10);
            items.add(UItem.asShadow(null));
            items.add(UItem.asHeader("Automatisierung"));
            addAction(items, 8);
            addAction(items, 9);
            items.add(UItem.asShadow(null));
            items.add(UItem.asHeader("Vorschau und Verwaltung"));
            addAction(items, 11);
            addAction(items, 12);
            items.add(UItem.asShadow("Änderungen werden lokal pro Konto und Profil gespeichert."));
        }
        private void addAction(ArrayList<UItem> items, int index) {
            items.add(MenuRow.Factory.of(ACTION_BASE + index, ICONS[index], LABELS[index], null));
        }
        private ProfileActivity profile(long userId, int action) {
            Bundle args = new Bundle();
            args.putLong("user_id", userId);
            args.putBoolean("my_profile", userId == getUserConfig().getClientUserId());
            args.putInt("vibegram_tools_action", action);
            ProfileActivity fragment = new ProfileActivity(args);
            fragment.setCurrentAccount(currentAccount);
            return fragment;
        }
        @Override protected void onClick(UItem item, View view, int position, float x, float y) {
            long ownId = getUserConfig().getClientUserId();
            if (item.id == OWN) {
                if (ownId != 0) presentFragment(profile(ownId, -1));
            } else if (item.id == CONTACT) {
                Bundle args = new Bundle();
                args.putBoolean("onlyUsers", true);
                args.putBoolean("returnAsResult", true);
                args.putBoolean("needFinishFragment", false);
                args.putBoolean("resetDelegate", true);
                args.putBoolean("allowUsernameSearch", true);
                ContactsActivity picker = new ContactsActivity(args);
                picker.setCurrentAccount(currentAccount);
                picker.setDelegate((user, param, activity) -> {
                    if (user != null && user.id != 0) activity.presentFragment(profile(user.id, -1), true);
                });
                presentFragment(picker);
            } else {
                int index = item.id - ACTION_BASE;
                if (ownId != 0 && index >= 0 && index < ACTIONS.length)
                    presentFragment(profile(ownId, ACTIONS[index]));
            }
        }
        @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) {
            return false;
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

        public MenuRow(Context context, Theme.ResourcesProvider resourcesProvider) {
            super(context);
            this.resourcesProvider = resourcesProvider;
            setOrientation(HORIZONTAL);
            setLayoutParams(new androidx.recyclerview.widget.RecyclerView.LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            setGravity(Gravity.CENTER_VERTICAL);
            setLayoutDirection(LocaleController.isRTL ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            setPaddingRelative(dp(18), dp(10), dp(16), dp(10));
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
            setMinimumHeight(dp(TextUtils.isEmpty(item.subtext) ? 52 : 64));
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
            int accent = Theme.getColor(Theme.key_windowBackgroundWhiteBlueIcon, resourcesProvider);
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
            super.onDraw(canvas);
            if (divider) {
                float start = LocaleController.isRTL ? 0 : dp(60);
                float end = LocaleController.isRTL ? getWidth() - dp(60) : getWidth();
                if (end > start) canvas.drawRect(start, getHeight() - 1, end, getHeight(), dividerPaint);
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
