package org.telegram.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import android.text.InputFilter;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MessagesController;
import org.telegram.messenger.NotificationCenter;
import org.telegram.messenger.R;
import org.telegram.messenger.SharedConfig;
import org.telegram.messenger.VibeGramAdvanced;
import org.telegram.messenger.browser.Browser;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.util.ArrayList;

/** Independent native implementations inspired by UzbekGram/Nagram's settings. */
public final class VibeGramUzbekExtrasActivity extends UniversalFragment {
    private static final int SORT = 1, EMOJI = 2, REAR = 3, WAVES = 4, POWER = 5,
            PROXY = 6, WEB_EDIT = 7, WEB_OPEN = 8, REGEX = 9, GHOST = 10, MUSIC = 11;

    @Override protected CharSequence getTitle() { return "UzbekGram Extras"; }

    @Override public void onResume() {
        super.onResume();
        if (listView != null && listView.adapter != null) listView.adapter.update(false);
    }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Chat & Darstellung"));
        items.add(UItem.asCheck(SORT, "Ungelesene Chats zuerst").setChecked(VibeGramAdvanced.enabled("unread_first")));
        items.add(UItem.asCheck(EMOJI, "Android-System-Emojis").setChecked(SharedConfig.useSystemEmoji));
        items.add(UItem.asCheck(REAR, "Videonachrichten mit Rückkamera starten").setChecked(VibeGramAdvanced.enabled("rear_round_camera")));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(REGEX, R.drawable.msg_search, "Regex-Vorschaufilter", VibeGramAdvanced.previewRule().isEmpty() ? "Keine Regel" : "Regel aktiv"));
        items.add(UItem.asShadow("Angeheftete Chats behalten ihre Reihenfolge. Der Regex-Filter blendet passende Textvorschauen lokal aus, nicht die Nachrichten im Chat. Emoji-Änderungen werden bei neu aufgebauten Ansichten sichtbar."));
        items.add(UItem.asHeader("Energie & Verbindung"));
        items.add(UItem.asCheck(WAVES, "Liquid Waves statisch (Energiesparen)").setChecked(VibeGramAdvanced.enabled("static_waves")));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(POWER, R.drawable.msg2_battery, "Telegram-Energiesparmodus", "Native Leistungsoptionen"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(PROXY, R.drawable.msg_permissions, "Proxy-Verwaltung", "Eigene MTProto- oder SOCKS5-Proxys"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(GHOST, R.drawable.msg_permissions, "Ghost Mode", "Vorhandene VibeGram-Privatsphäre"));
        items.add(UItem.asHeader("Schnellzugriff"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(WEB_EDIT, R.drawable.msg_edit, "Web-Schnellzugriff bearbeiten", VibeGramAdvanced.webShortcut().isEmpty() ? "Eigene HTTPS-Adresse eingeben" : VibeGramAdvanced.webShortcut()));
        if (!VibeGramAdvanced.webShortcut().isEmpty()) {
            items.add(VibeGramSettingsActivity.MenuRow.Factory.of(WEB_OPEN, R.drawable.msg_search, "Web-Schnellzugriff öffnen", "Telegram-Browser, sofern verfügbar"));
        }
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(MUSIC, R.drawable.msg_gallery, "Musik & Profil", "Vorhandene Musikfunktionen in VibeGram Specials"));
        items.add(UItem.asShadow("Inspiriert von lutit/uzbekgram (GPL-3.0). Keine fremden Proxy-Server, keine Werbung und keine automatischen Webanfragen."));
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (getParentActivity() == null) return;
        BaseFragment destination = null;
        switch (item.id) {
            case SORT:
                toggle("unread_first");
                getMessagesController().sortDialogs(null);
                getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload, true);
                break;
            case EMOJI:
                SharedConfig.useSystemEmoji = !SharedConfig.useSystemEmoji;
                ApplicationLoader.applicationContext.getSharedPreferences("mainconfig", Context.MODE_PRIVATE)
                        .edit().putBoolean("useSystemEmoji", SharedConfig.useSystemEmoji).apply();
                Toast.makeText(getParentActivity(), "Gilt für neu aufgebaute Ansichten.", Toast.LENGTH_SHORT).show();
                break;
            case REAR: toggle("rear_round_camera"); break;
            case WAVES:
                toggle("static_waves");
                if (fragmentView != null) fragmentView.invalidate();
                break;
            case POWER: destination = new LiteModeSettingsActivity(); break;
            case PROXY: destination = new ProxyListActivity(); break;
            case GHOST: destination = new VibeGramSettingsActivity.GhostActivity(); break;
            case MUSIC: destination = new VibeGramSpecialsActivity(); break;
            case WEB_EDIT: edit(false); return;
            case WEB_OPEN: openShortcut(getParentActivity()); return;
            case REGEX: edit(true); return;
            default: return;
        }
        if (destination != null) {
            destination.setCurrentAccount(currentAccount);
            presentFragment(destination);
        } else if (listView != null && listView.adapter != null) {
            listView.adapter.update(false);
        }
    }

    private void toggle(String key) {
        VibeGramAdvanced.set(key, !VibeGramAdvanced.enabled(key));
    }

    public static void openShortcut(Context context) {
        String url = VibeGramAdvanced.webShortcut();
        if (context == null || !VibeGramAdvanced.validWebShortcut(url)) return;
        Browser.openUrl(context, url);
    }

    private void edit(boolean regex) {
        if (getParentActivity() == null) return;
        Context c = getParentActivity();
        EditText input = new EditText(c);
        input.setSingleLine(true);
        input.setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
        input.setTextSize(15);
        input.setFilters(new InputFilter[] { new InputFilter.LengthFilter(regex ? 80 : 2048) });
        input.setHint(regex ? "spam|werbung" : "https://example.org");
        input.setText(regex ? VibeGramAdvanced.previewRule() : VibeGramAdvanced.webShortcut());
        input.setSelection(input.length());
        LinearLayout holder = new LinearLayout(c);
        holder.setOrientation(LinearLayout.VERTICAL);
        holder.setPadding(AndroidUtilities.dp(24), AndroidUtilities.dp(8), AndroidUtilities.dp(24), AndroidUtilities.dp(8));
        holder.addView(input, new LinearLayout.LayoutParams(-1, -2));
        showDialog(new AlertDialog.Builder(c)
                .setTitle(regex ? "Regex-Vorschaufilter" : "Web-Schnellzugriff")
                .setMessage(regex ? "Lokale Vorschauen filtern, ohne Nachrichten zu ändern. Keine Gruppen oder verschachtelten Wiederholungen. Leer = aus." : "Die Adresse wird erst beim Antippen geöffnet. Leer = entfernen. Nur HTTPS.")
                .setView(holder)
                .setNegativeButton("Abbrechen", null)
                .setPositiveButton("Speichern", (d, w) -> {
                    String value = input.getText().toString().trim();
                    try {
                        if (regex) {
                            VibeGramAdvanced.setPreviewRule(value);
                            getNotificationCenter().postNotificationName(NotificationCenter.dialogsNeedReload, true);
                        } else {
                            if (!value.isEmpty() && !VibeGramAdvanced.validWebShortcut(value)) {
                                throw new IllegalArgumentException("Gültige HTTPS-Adresse eingeben");
                            }
                            VibeGramAdvanced.setWebShortcut(value);
                        }
                        if (listView != null && listView.adapter != null) listView.adapter.update(false);
                    } catch (IllegalArgumentException ex) {
                        Toast.makeText(c, "Ungültige Eingabe: " + ex.getMessage(), Toast.LENGTH_LONG).show();
                    }
                }).create());
    }
}
