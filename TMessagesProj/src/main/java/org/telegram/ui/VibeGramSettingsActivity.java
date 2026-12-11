package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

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
    private static final int CHAT = 1;
    private static final int PRIVACY = 2;
    private static final int POWER = 3;
    private static final int PLUGINS = 4;
    private static final int LARP_TOOLS = 5;

    @Override
    protected boolean useSimpleActionBar() {
        return true;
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
        items.add(UItem.asHeader("VibeGram"));
        items.add(MenuRow.Factory.of(CHAT, R.drawable.msg_customize, getString(R.string.SettingsChat), getString(R.string.SettingsChatInfo)));
        items.add(MenuRow.Factory.of(PRIVACY, R.drawable.msg2_policy, getString(R.string.SettingsPrivacySecurity), getString(R.string.SettingsPrivacySecurityInfo)));
        items.add(MenuRow.Factory.of(POWER, R.drawable.msg2_battery, getString(R.string.SettingsPowerSaving), getString(R.string.SettingsPowerSavingInfo)));
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("Erweiterungen"));
        items.add(MenuRow.Factory.of(PLUGINS, R.drawable.msg_permissions, "Plugins", "Lokale Plugins und Berechtigungen"));
        items.add(MenuRow.Factory.of(LARP_TOOLS, R.drawable.msg2_folder, "VibeGram Tools", "Profil, NFT und Automatisierung"));
        items.add(UItem.asShadow("Developed by @marup\nTelegram base " + BuildVars.BUILD_VERSION_STRING));
    }

    @Override
    protected void onClick(UItem item, View view, int position, float x, float y) {
        final BaseFragment destination;
        switch (item.id) {
            case CHAT:
                destination = new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC);
                break;
            case PRIVACY:
                destination = new PrivacySettingsActivity();
                break;
            case POWER:
                destination = new LiteModeSettingsActivity();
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

        @Override protected boolean useSimpleActionBar() { return true; }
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
            boolean dark = resourcesProvider != null ? resourcesProvider.isDark() : Theme.isCurrentThemeDark();
            int accent = dark ? 0xFF63D6CC : 0xFF087F79;
            iconView.setColorFilter(accent);
            valueView.setTextColor(accent);
            titleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText, resourcesProvider));
            subtitleView.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText, resourcesProvider));
            arrowView.setColorFilter(Theme.getColor(Theme.key_windowBackgroundWhiteGrayIcon, resourcesProvider));
            dividerPaint.setColor(Theme.getColor(Theme.key_divider, resourcesProvider));
            invalidate();
        }

        @Override public void addColorKeys(HashSet<Integer> colors) {
            colors.add(Theme.key_windowBackgroundWhiteBlackText);
            colors.add(Theme.key_windowBackgroundWhiteGrayText);
            colors.add(Theme.key_windowBackgroundWhiteGrayIcon);
            colors.add(Theme.key_divider);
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
