package org.telegram.ui;

import static org.telegram.messenger.AndroidUtilities.dp;

import android.content.Context;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.os.Bundle;

import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.R;
import org.telegram.tgnet.ConnectionsManager;
import org.telegram.tgnet.TLRPC;
import org.telegram.tgnet.VibeGramBotAuthorization;
import org.telegram.ui.ActionBar.ActionBar;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.ActionBar.Theme;

/** Experimental native bot authorization; normal login remains a separate screen. */
public final class VibeGramBotLoginActivity extends BaseFragment {
    private EditText token;
    private TextView submit;
    private TextView status;
    private int requestId;
    private boolean destroyed;
    private boolean secureAdded;
    private boolean authorized;

    @Override public boolean onFragmentCreate() {
        return !getUserConfig().isClientActivated() && super.onFragmentCreate();
    }

    @Override public View createView(Context context) {
        actionBar.setTitle("Bot Login");
        actionBar.setBackButtonImage(R.drawable.ic_ab_back);
        actionBar.setActionBarMenuOnItemClick(new ActionBar.ActionBarMenuOnItemClick() {
            @Override public void onItemClick(int id) {
                if (id == -1 && onBackPressed(true)) finishFragment();
            }
        });
        ScrollView scroll = new ScrollView(context);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Theme.getColor(Theme.key_windowBackgroundWhite));
        LinearLayout form = new LinearLayout(context);
        form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(24), dp(28), dp(24), dp(24));
        scroll.addView(form, new ScrollView.LayoutParams(-1, -2));
        TextView heading = new TextView(context);
        heading.setText("BotFather-Token");
        heading.setTextSize(24);
        heading.setTypeface(AndroidUtilities.bold());
        heading.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        form.addView(heading, new LinearLayout.LayoutParams(-1, -2));
        TextView hint = new TextView(context);
        hint.setText("Melde dich nur mit dem Token eines Bots an, den du selbst verwaltest. Bot-Funktionen sind eingeschränkt; diese Anmeldeart ist experimentell.");
        hint.setTextSize(15);
        hint.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(12);
        form.addView(hint, hintParams);
        token = new EditText(context);
        token.setSingleLine(true);
        token.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        token.setSaveEnabled(false);
        if (android.os.Build.VERSION.SDK_INT >= 26) token.setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO);
        token.setHint("Bot-Token");
        token.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteBlackText));
        token.setHintTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        token.setPadding(dp(14), 0, dp(14), 0);
        token.setBackground(Theme.createRoundRectDrawable(dp(14), Theme.getColor(Theme.key_dialogSearchBackground)));
        LinearLayout.LayoutParams input = new LinearLayout.LayoutParams(-1, dp(54));
        input.topMargin = dp(24);
        form.addView(token, input);
        submit = new TextView(context);
        submit.setText("Bot Login");
        submit.setTextColor(0xFFFFFFFF);
        submit.setTextSize(16);
        submit.setGravity(Gravity.CENTER);
        submit.setTypeface(AndroidUtilities.bold());
        submit.setBackground(Theme.createSimpleSelectorRoundRectDrawable(dp(16), 0xFF087F79, 0xFF06665F));
        LinearLayout.LayoutParams button = new LinearLayout.LayoutParams(-1, dp(50));
        button.topMargin = dp(16);
        form.addView(submit, button);
        submit.setOnClickListener(v -> authenticate());
        status = new TextView(context);
        status.setTextColor(Theme.getColor(Theme.key_windowBackgroundWhiteGrayText));
        status.setTextSize(14);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(-1, -2);
        statusParams.topMargin = dp(16);
        form.addView(status, statusParams);
        fragmentView = scroll;
        return fragmentView;
    }

    @Override public void onResume() {
        super.onResume();
        if (getParentActivity() != null && (getParentActivity().getWindow().getAttributes().flags & WindowManager.LayoutParams.FLAG_SECURE) == 0) {
            getParentActivity().getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
            secureAdded = true;
        }
    }

    @Override public void onPause() {
        super.onPause();
        if (secureAdded && getParentActivity() != null) {
            getParentActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            secureAdded = false;
        }
        if (token != null) token.setText("");
    }

    private void authenticate() {
        if (requestId != 0 || destroyed || getUserConfig().isClientActivated()) return;
        String secret = token.getText().toString().trim();
        if (!secret.matches("[0-9]{5,20}:[A-Za-z0-9_-]{20,128}")) {
            status.setText("Ungültiges Token-Format.");
            return;
        }
        AndroidUtilities.hideKeyboard(token);
        token.setText("");
        token.setEnabled(false);
        submit.setEnabled(false);
        submit.setAlpha(0.55f);
        status.setText("Verbindung zu Telegram …");
        getConnectionsManager().cleanup(false);
        requestId = getConnectionsManager().sendRequest(new VibeGramBotAuthorization(secret), (response, error) -> AndroidUtilities.runOnUIThread(() -> {
            if (destroyed || isFinished) return;
            requestId = 0;
            if (error == null && response instanceof TLRPC.TL_auth_authorization) {
                TLRPC.TL_auth_authorization result = (TLRPC.TL_auth_authorization) response;
                if (result.user != null && result.user.bot && !getUserConfig().isClientActivated()) {
                    authorized = true;
                    LoginActivity.initializeAuthorizedAccount(currentAccount, result, false, false);
                    MainTabsActivity main = new MainTabsActivity();
                    main.setCurrentAccount(currentAccount);
                    main.prepareDialogsActivity(new Bundle());
                    presentFragment(main, true);
                    return;
                }
            }
            if (!getUserConfig().isClientActivated()) getConnectionsManager().cleanup(true);
            token.setEnabled(true);
            submit.setEnabled(true);
            submit.setAlpha(1f);
            status.setText(error != null && error.text != null && (error.text.equals("ACCESS_TOKEN_INVALID") || error.text.equals("ACCESS_TOKEN_EXPIRED")) ? "Token ungültig oder abgelaufen." : "Bot-Anmeldung fehlgeschlagen. Bitte erneut versuchen.");
        }), ConnectionsManager.RequestFlagWithoutLogin | ConnectionsManager.RequestFlagFailOnServerErrors | ConnectionsManager.RequestFlagTryDifferentDc | ConnectionsManager.RequestFlagEnableUnauthorized);
    }

    @Override public boolean onBackPressed(boolean invoked) {
        if (requestId == 0) return true;
        if (invoked && getParentActivity() != null) {
            showDialog(new AlertDialog.Builder(getParentActivity())
                    .setTitle("Bot Login")
                    .setMessage("Anmeldung abbrechen?")
                    .setNegativeButton("Weiter warten", null)
                    .setPositiveButton("Abbrechen", (d, w) -> finishFragment())
                    .create());
        }
        return false;
    }

    @Override public void onFragmentDestroy() {
        destroyed = true;
        if (requestId != 0) {
            getConnectionsManager().cancelRequest(requestId, true);
            requestId = 0;
            if (!authorized && !getUserConfig().isClientActivated()) getConnectionsManager().cleanup(true);
        }
        if (token != null) token.setText("");
        if (secureAdded && getParentActivity() != null) {
            getParentActivity().getWindow().clearFlags(WindowManager.LayoutParams.FLAG_SECURE);
            secureAdded = false;
        }
        super.onFragmentDestroy();
    }
}
