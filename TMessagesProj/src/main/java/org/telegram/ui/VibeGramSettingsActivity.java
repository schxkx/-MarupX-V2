package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
import android.os.Bundle;
import android.view.View;

import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.util.ArrayList;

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
        items.add(UItem.asShadow("Developed by @marup\nTelegram base " + BuildVars.BUILD_VERSION_STRING));
        items.add(SettingsActivity.SettingCell.Factory.of(CHAT, 0xFFF9AB33, 0xFFF28A10,
                R.drawable.settings_chat, getString(R.string.SettingsChat), getString(R.string.SettingsChatInfo)));
        items.add(SettingsActivity.SettingCell.Factory.of(PRIVACY, 0xFF55CA47, 0xFF27B434,
                R.drawable.settings_privacy, getString(R.string.SettingsPrivacySecurity), getString(R.string.SettingsPrivacySecurityInfo)));
        items.add(SettingsActivity.SettingCell.Factory.of(POWER, 0xFFF38B31, 0xFFE26314,
                R.drawable.settings_power, getString(R.string.SettingsPowerSaving), getString(R.string.SettingsPowerSavingInfo)));
        items.add(UItem.asShadow(null));
        items.add(SettingsActivity.SettingCell.Factory.of(PLUGINS, 0xFF527FFF, 0xFF3764D9,
                R.drawable.settings_features, "Plugins", "Local plugins, permissions and safe mode"));
        items.add(SettingsActivity.SettingCell.Factory.of(LARP_TOOLS, 0xFF32C8BA, 0xFF159A91,
                R.drawable.settings_features, "LarpGram Tools", "Local profile previews, collectibles and rules"));
        items.add(UItem.asShadow(null));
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
                "Premium preview", "Verification preview", "Major badge preview", "Organization preview",
                "Profile gifts and NFT links", "Animated collectible gallery", "Username preview",
                "Collectible number preview (+888)", "Manual quick replies", "Simulation rules",
                "Open original collectible", "Show local profile preview", "Reset local preview"
        };

        @Override protected boolean useSimpleActionBar() { return true; }
        @Override protected CharSequence getTitle() { return "LarpGram Tools"; }
        @Override public View createView(Context context) {
            setHasOwnBackground(true);
            View view = super.createView(context);
            listView.setSections();
            listView.setSectionsDrawBackground(true);
            return view;
        }
        @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
            items.add(UItem.asHeader("Profile selection"));
            items.add(UItem.asButton(OWN, "My profile editor"));
            items.add(UItem.asButton(CONTACT, "Choose another profile"));
            items.add(UItem.asShadow("All modifications are labeled local previews, not official Telegram data or transactions."));
            items.add(UItem.asHeader("My profile tools"));
            for (int i = 0; i < ACTIONS.length; i++) items.add(UItem.asButton(ACTION_BASE + i, LABELS[i]));
            items.add(UItem.asShadow("Existing per-account and per-profile settings are reused."));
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
}
