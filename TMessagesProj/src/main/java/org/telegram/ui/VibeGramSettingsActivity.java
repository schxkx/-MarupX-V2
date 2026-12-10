package org.telegram.ui;

import static org.telegram.messenger.LocaleController.getString;

import android.content.Context;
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
}
