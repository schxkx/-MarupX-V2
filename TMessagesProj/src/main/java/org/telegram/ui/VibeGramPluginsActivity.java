package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.View;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CodingErrorAction;
import java.util.ArrayList;
import java.util.List;

/** Native Telegram-style local plugin manager. JavaScript and remote installs are not supported. */
public final class VibeGramPluginsActivity extends UniversalFragment {
    private static final int SAFE = 1, IMPORT = 2, EXAMPLE = 3, LOGS = 4, CLEAR = 5, INFO = 6;
    private static final int FIRST_PLUGIN = 100;
    private static final int PICK = 6503;
    private VibeGramPluginStore store;
    private boolean destroyed;
    private boolean importing;
    private List<VibeGramPluginStore.Plugin> displayed = new ArrayList<>();

    @Override protected boolean useSimpleActionBar() { return false; }
    @Override protected CharSequence getTitle() { return "VibeGram Plugins"; }

    @Override public View createView(Context context) {
        store = new VibeGramPluginStore(context);
        setHasOwnBackground(true);
        View view = super.createView(context);
        listView.setSections();
        listView.setSectionsDrawBackground(true);
        return view;
    }

    @Override public void onFragmentDestroy() {
        destroyed = true;
        super.onFragmentDestroy();
    }

    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (store == null) return;
        displayed = store.list();
        items.add(UItem.asHeader("Plugin management"));
        items.add(UItem.asCheck(SAFE, "Safe mode").setChecked(store.safeMode()));
        items.add(UItem.asShadow("Safe mode prevents all local plugin actions without changing saved switches."));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(IMPORT, R.drawable.msg_view_file, "Load from file (.json)"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(EXAMPLE, R.drawable.msg_addcontact, "Install example plugin"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(INFO, R.drawable.msg_permissions, "Compatibility and permissions"));
        items.add(UItem.asShadow("API v1: local data-only manifests. No JavaScript, JVM bridge, network, messages or account data."));
        items.add(UItem.asHeader("Installed plugins"));
        if (displayed.isEmpty()) items.add(UItem.asShadow("No plugins installed."));
        for (int i = 0; i < displayed.size(); i++) {
            VibeGramPluginStore.Plugin p = displayed.get(i);
            String state = !p.enabled ? "Disabled" : store.safeMode() ? "Paused" : "Enabled";
            items.add(VibeGramSettingsActivity.MenuRow.Factory.of(FIRST_PLUGIN + i, R.drawable.msg_permissions, p.name, null, state));
        }
        items.add(UItem.asShadow(null));
        items.add(UItem.asHeader("Diagnostics"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(LOGS, R.drawable.msg_view_file, "Plugin logs"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(CLEAR, R.drawable.msg_delete, "Clear logs"));
        items.add(UItem.asShadow("Developed by @marup"));
    }

    private void refresh() {
        if (!destroyed && listView != null && listView.adapter != null) listView.adapter.update(false);
    }

    private void message(String title, String detail) {
        if (destroyed || getParentActivity() == null) return;
        showDialog(new AlertDialog.Builder(getParentActivity()).setTitle(title).setMessage(detail)
                .setPositiveButton("OK", null).create());
    }

    private void error(String detail) {
        store.log("Operation failed: " + detail);
        message("Plugin error", detail);
    }

    private void confirmInstall(VibeGramPluginStore.Plugin p) {
        if (destroyed || getParentActivity() == null) return;
        showDialog(new AlertDialog.Builder(getParentActivity()).setTitle("Install plugin?")
                .setMessage(p.name + "\nVersion: " + p.version + "\nAuthor: " + p.author
                        + "\nAction: " + p.action + "\nPermissions: local settings navigation only.\nInstalled disabled.")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Install", (d, w) -> {
                    try { store.install(p); refresh(); }
                    catch (Exception e) { error("Installation refused (duplicate ID or plugin limit)."); }
                }).create());
    }

    private void showPlugin(VibeGramPluginStore.Plugin p) {
        if (getParentActivity() == null) return;
        AlertDialog.Builder builder = new AlertDialog.Builder(getParentActivity())
                .setTitle(p.name)
                .setMessage("ID: " + p.id + "\nVersion: " + p.version + "\nAuthor: " + p.author
                        + "\nAction: " + p.action + "\nPermissions: local settings navigation only."
                        + "\nStatus: " + (p.enabled ? store.safeMode() ? "Paused by safe mode" : "Enabled" : "Disabled"))
                .setNegativeButton("Remove", (d, w) -> confirmRemove(p.id))
                .setPositiveButton(p.enabled ? "Disable" : "Enable", (d, w) -> {
                    try {
                        VibeGramPluginStore.Plugin fresh = store.find(p.id);
                        if (fresh != null) store.setEnabled(p.id, !fresh.enabled);
                        refresh();
                    } catch (Exception e) { error("Could not save plugin state."); }
                });
        if (p.enabled && !store.safeMode()) {
            builder.setNeutralButton("Open", (d, w) -> execute(p.id));
        }
        showDialog(builder.create());
    }

    private void confirmRemove(String id) {
        if (getParentActivity() == null) return;
        showDialog(new AlertDialog.Builder(getParentActivity()).setTitle("Remove plugin?")
                .setMessage("The local manifest and its enabled state will be deleted.")
                .setNegativeButton("Cancel", null).setPositiveButton("Remove", (d, w) -> {
                    try { store.remove(id); refresh(); }
                    catch (Exception e) { error("Could not remove plugin."); }
                }).create());
    }

    private void execute(String id) {
        VibeGramPluginStore.Plugin p = store.find(id);
        if (p == null || !p.enabled || store.safeMode()) return;
        final BaseFragment destination;
        switch (p.action) {
            case "chat_settings": destination = new ThemeActivity(ThemeActivity.THEME_TYPE_BASIC); break;
            case "privacy_settings": destination = new PrivacySettingsActivity(); break;
            case "power_settings": destination = new LiteModeSettingsActivity(); break;
            default: error("Unsupported action."); return;
        }
        destination.setCurrentAccount(currentAccount);
        if (presentFragment(destination)) store.log("Opened " + id);
    }

    @Override protected void onClick(UItem item, View view, int position, float x, float y) {
        if (store == null || destroyed) return;
        switch (item.id) {
            case SAFE: store.setSafeMode(!store.safeMode()); refresh(); return;
            case IMPORT:
                if (importing) return;
                try {
                    Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                    intent.addCategory(Intent.CATEGORY_OPENABLE);
                    intent.setType("*/*");
                    startActivityForResult(intent, PICK);
                } catch (Exception e) { error("File picker unavailable."); }
                return;
            case EXAMPLE:
                try { confirmInstall(VibeGramPluginStore.parse(VibeGramPluginStore.example())); }
                catch (Exception e) { error("Invalid example manifest."); }
                return;
            case LOGS: message("Plugin logs", store.logs().isEmpty() ? "No events recorded." : store.logs()); return;
            case CLEAR: store.clearLogs(); message("Plugin logs", "Logs cleared."); return;
            case INFO:
                message("Plugin API v1", "Local JSON manifests can open chat, privacy or power settings on request. "
                        + "Original entinyGram/Inugram .inu.js and Python plugins, remote repositories, updates and marketplace "
                        + "are not supported in this version. No scripts are executed.");
                return;
            default:
                int index = item.id - FIRST_PLUGIN;
                if (index >= 0 && index < displayed.size()) showPlugin(displayed.get(index));
        }
    }

    @Override public void onActivityResultFragment(int requestCode, int resultCode, Intent data) {
        super.onActivityResultFragment(requestCode, resultCode, data);
        if (requestCode != PICK || resultCode != Activity.RESULT_OK || data == null || importing || destroyed) return;
        Uri uri = data.getData();
        Context context = getParentActivity();
        if (uri == null || context == null || !"content".equals(uri.getScheme())) return;
        importing = true;
        final Context app = context.getApplicationContext();
        new Thread(() -> {
            VibeGramPluginStore.Plugin candidate = null;
            try (InputStream input = app.getContentResolver().openInputStream(uri);
                 ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                if (input == null) throw new java.io.IOException();
                byte[] buffer = new byte[4096];
                int n;
                while ((n = input.read(buffer)) != -1) {
                    if (output.size() + n > VibeGramPluginStore.MAX_BYTES) throw new java.io.IOException();
                    output.write(buffer, 0, n);
                }
                String source = StandardCharsets.UTF_8.newDecoder()
                        .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                        .decode(ByteBuffer.wrap(output.toByteArray())).toString();
                candidate = VibeGramPluginStore.parse(source);
            } catch (Exception ignored) {
                // Do not retain source, URI, or arbitrary exception content in the log.
            }
            final VibeGramPluginStore.Plugin parsed = candidate;
            AndroidUtilities.runOnUIThread(() -> {
                importing = false;
                if (destroyed) return;
                if (parsed == null) error("Expected a valid API v1 JSON manifest, up to 16 KiB.");
                else confirmInstall(parsed);
            });
        }, "VibeGramPluginImport").start();
    }

    @Override protected boolean onLongClick(UItem item, View view, int position, float x, float y) { return false; }
}
