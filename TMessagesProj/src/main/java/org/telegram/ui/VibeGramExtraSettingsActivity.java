package org.telegram.ui;

import android.content.Context;
import android.net.TrafficStats;
import android.os.Build;
import android.os.SystemClock;
import android.view.View;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Locale;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.BuildVars;
import org.telegram.messenger.R;
import org.telegram.messenger.VibeGramAdvanced;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.Theme;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;

/** Independent Android implementations of documented Forkgram/Goldgram and Mikogram ideas. */
public final class VibeGramExtraSettingsActivity extends UniversalFragment {
    @Override public void onResume() {
        super.onResume();
        if (listView != null && listView.adapter != null) listView.adapter.update(false);
    }
    private final int page;
    public VibeGramExtraSettingsActivity(int page) { this.page = page; }
    private static final String[] KEYS = {
        "disable_quick_reaction", "compact_timestamp", "compact_seconds", "no_link_preview_send",
        "hide_chat_thumbs", "hide_chat_hints", "hide_greeting_stickers", "hide_compose_button", "hide_story_button"
    };
    private static final String[] LABELS = {
        "Doppeltipp-Reaktionen deaktivieren", "Kompakte Uhrzeit statt Datum", "Sekunden in kompakter Uhrzeit", "Text ohne Linkvorschau senden",
        "Medienvorschauen in Chatliste ausblenden", "Chatlisten-Hinweise ausblenden", "Begrüßungssticker ausblenden", "Neue Nachricht: Button ausblenden", "Story erstellen: Button ausblenden"
    };
    @Override protected CharSequence getTitle() {
        return page == 0 ? "Chat & Nachrichten" : page == 1 ? "Design & Chatliste" : "Developer & Diagnose";
    }
    private void add(ArrayList<UItem> items, int i) {
        items.add(UItem.asCheck(100+i, LABELS[i]).setChecked(VibeGramAdvanced.enabled(KEYS[i])));
    }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        if (page == 0) {
            items.add(UItem.asHeader("Nachrichten"));
            add(items,0);
            add(items,1);
            if (VibeGramAdvanced.enabled(KEYS[1])) add(items,2);
            add(items,3);
            items.add(UItem.asShadow("Doppeltipp zum Bearbeiten bleibt separat aktivierbar. Ohne Linkvorschau werden neue Textnachrichten ohne Webvorschau versendet. Andere Sendewege bleiben unverändert."));
        } else if (page == 1) {
            items.add(UItem.asHeader("Chatliste"));
            add(items,4); add(items,5);
            items.add(UItem.asHeader("Bedienung"));
            add(items,6); add(items,7); add(items,8);
            items.add(UItem.asShadow("Änderungen an bereits geöffneten Ansichten werden ggf. erst nach erneutem Öffnen der App sichtbar. Die Story- und Nachrichtenfunktionen bleiben über andere native Menüs erreichbar."));
        } else {
            items.add(UItem.asHeader("Systemdiagnose"));
            items.add(VibeGramSettingsActivity.MenuRow.Factory.of(1,R.drawable.msg_search,"Live-Netzwerkmonitor","Tatsächlicher Datenverkehr dieser App"));
            items.add(VibeGramSettingsActivity.MenuRow.Factory.of(2,R.drawable.msg_search,"App-Informationen","Version, Android-API und Java-Speicher"));
            items.add(VibeGramSettingsActivity.MenuRow.Factory.of(3,R.drawable.msg_copy,"Diagnose kopieren","Keine Accountdaten, Tokens oder Gerätekennungen"));
            items.add(UItem.asShadow("Netzwerkwerte stammen aus Androids UID-Statistiken. Kein Speedtest; es werden keine Testdaten übertragen."));
        }
    }
    @Override protected void onClick(UItem item, View view,int position,float x,float y) {
        int i=item.id-100;
        if (page < 2 && i>=0 && i<KEYS.length && (page==0?i<4:i>=4)) {
            VibeGramAdvanced.set(KEYS[i],!VibeGramAdvanced.enabled(KEYS[i]));
            listView.adapter.update(false);
            return;
        }
        if(page!=2 || getParentActivity()==null) return;
        if(item.id==1) {
            showDialog(new AlertDialog.Builder(getParentActivity())
                .setTitle("Live-Netzwerkmonitor").setView(new NetworkView(getParentActivity()))
                .setPositiveButton("Schließen",null).create());
        } else if(item.id==2) {
            showDialog(new AlertDialog.Builder(getParentActivity())
                .setTitle("App-Informationen").setMessage(diagnostics())
                .setPositiveButton("OK",null).create());
        } else if(item.id==3) {
            AndroidUtilities.addToClipboard(diagnostics());
            android.widget.Toast.makeText(getParentActivity(),"Diagnose kopiert",android.widget.Toast.LENGTH_SHORT).show();
        }
    }
    @Override protected boolean onLongClick(UItem item,View v,int position,float x,float y){return false;}
    private String diagnostics(){
        Runtime runtime=Runtime.getRuntime();
        long used=runtime.totalMemory()-runtime.freeMemory();
        long mib=1024L*1024L;
        String version=BuildVars.BUILD_VERSION_STRING;
        try {
            Context c=getParentActivity();
            if(c!=null)version=c.getPackageManager().getPackageInfo(c.getPackageName(),0).versionName;
        }catch(Exception ignored){}
        return "VibeGram "+version+"\nTelegram-Basis: "+BuildVars.BUILD_VERSION_STRING+
            "\nAndroid "+Build.VERSION.RELEASE+" (API "+Build.VERSION.SDK_INT+")"+
            "\nJava-Heap: "+used/mib+" MiB belegt / "+runtime.maxMemory()/mib+" MiB maximal"+
            "\nCPU-Kerne verfügbar: "+runtime.availableProcessors();
    }
    private static final class NetworkView extends TextView {
        private long lastRx=-1,lastTx=-1,lastTime=0;
        private final Runnable tick=new Runnable(){
            @Override public void run(){
                if(!isAttachedToWindow())return;
                int uid=android.os.Process.myUid();
                long rx=TrafficStats.getUidRxBytes(uid),tx=TrafficStats.getUidTxBytes(uid);
                long now=SystemClock.elapsedRealtime();
                if(rx<0||tx<0){
                    setText("Android stellt für diese App keine Datenverkehrsstatistik bereit.");
                }else if(lastRx>=0&&lastTx>=0&&now>lastTime&&rx>=lastRx&&tx>=lastTx){
                    double elapsed=(now-lastTime)/1000.0;
                    setText("Download: "+rate((rx-lastRx)/elapsed)+"\nUpload: "+rate((tx-lastTx)/elapsed)+
                        "\n\nEmpfangen seit Statistikbeginn: "+size(rx)+"\nGesendet seit Statistikbeginn: "+size(tx));
                }else{
                    setText("Messung wird initialisiert …");
                }
                lastRx=rx;lastTx=tx;lastTime=now;postDelayed(this,1000);
            }
        };
        NetworkView(Context context){
            super(context);
            setTextColor(Theme.getColor(Theme.key_dialogTextBlack));
            setTextSize(15);
            setPadding(AndroidUtilities.dp(24),AndroidUtilities.dp(16),AndroidUtilities.dp(24),AndroidUtilities.dp(16));
            setText("Messung wird initialisiert …");
        }
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();lastRx=lastTx=-1;lastTime=0;removeCallbacks(tick);post(tick);}
        @Override protected void onDetachedFromWindow(){removeCallbacks(tick);super.onDetachedFromWindow();}
        private static String rate(double bytes){return bytes>=1048576?String.format(Locale.getDefault(),"%.2f MiB/s",bytes/1048576):String.format(Locale.getDefault(),"%.1f KiB/s",bytes/1024);}
        private static String size(long bytes){return String.format(Locale.getDefault(),"%.2f MiB",bytes/1048576.0);}
    }
}
