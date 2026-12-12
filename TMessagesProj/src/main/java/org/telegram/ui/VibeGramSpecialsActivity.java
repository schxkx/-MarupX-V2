package org.telegram.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.content.FileProvider;
import org.telegram.messenger.AndroidUtilities;
import org.telegram.messenger.ApplicationLoader;
import org.telegram.messenger.MediaController;
import org.telegram.messenger.MessageObject;
import org.telegram.messenger.R;
import org.telegram.messenger.Utilities;
import org.telegram.ui.ActionBar.AlertDialog;
import org.telegram.ui.ActionBar.BaseFragment;
import org.telegram.ui.Components.UItem;
import org.telegram.ui.Components.UniversalAdapter;
import org.telegram.ui.Components.UniversalFragment;
import java.io.*;
import java.util.ArrayList;
import java.text.DateFormat;
import java.util.Date;

public final class VibeGramSpecialsActivity extends UniversalFragment {
    @Override public void onResume() {
        super.onResume();
        if (listView != null && listView.adapter != null) listView.adapter.update(false);
    }
    private static final int ANIMATION=1, MUSIC=2, ANALYTICS=3, VOICE=4, GIF=5, SHOWCASE=6, THEMES=7, EDIT_THEME=8;
    private static final int PICK_WAV=28740, PICK_IMAGE=28741, PICK_VIDEO=28742, LIVE_VOICE=9, MUSIC_SOURCE=10, MARKET=11;
    private int voiceEffect;
    private boolean closed;
    private static SharedPreferences prefs() {
        return ApplicationLoader.applicationContext.getSharedPreferences("vibegram_specials", Context.MODE_PRIVATE);
    }
    public static boolean enabled(long uid,String key) { return uid != 0 && prefs().getBoolean(uid+"_"+key,false); }
    public static int style(long uid) { return Math.max(0,Math.min(2,prefs().getInt(uid+"_style",0))); }
    private long uid() { return getUserConfig().getClientUserId(); }
    @Override protected CharSequence getTitle(){ return "VibeGram Specials"; }
    @Override protected void fillItems(ArrayList<UItem> items, UniversalAdapter adapter) {
        items.add(UItem.asHeader("Profil und Musik"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(ANIMATION,R.drawable.msg_gallery,"Animated Profile Studio",enabled(uid(),"animated")?"Aktiv · lokales Profilpanel":"Animation auswählen"));
        items.add(UItem.asCheck(MUSIC,"Live Music Profile · lokal").setChecked(enabled(uid(),"music")));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(MUSIC_SOURCE,R.drawable.msg_settings_old,"Musikquelle",org.telegram.messenger.VibeGramMusicSources.sourceName(uid())));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(SHOWCASE,R.drawable.msg_openprofile,"Profile Showcase","Vorhandene lokale Collectible-Galerie"));
        items.add(UItem.asHeader("Chat und Medien"));
        items.add(UItem.asCheck(ANALYTICS,"Chat Analytics im Chatmenü").setChecked(enabled(uid(),"analytics")));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(VOICE,R.drawable.msg_calls_regular,"Voice Changer","Eigene PCM-WAV-Datei umwandeln"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(LIVE_VOICE,R.drawable.msg_calls_regular,"Voice Changer · Mikrofon",org.telegram.messenger.VibeGramVoiceEffects.title(org.telegram.messenger.VibeGramVoiceEffects.selected(uid()))));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(GIF,R.drawable.msg_gallery,"GIF Studio","Bild, Video oder Orbit als GIF"));
        items.add(UItem.asHeader("Themes"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(MARKET,R.drawable.msg_background,"VibeGram Theme Marketplace","Online-Katalog · eigene VibeGram-Themes"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(THEMES,R.drawable.msg_background,"Theme Browser","Nativer Telegram-Theme-Katalog"));
        items.add(VibeGramSettingsActivity.MenuRow.Factory.of(EDIT_THEME,R.drawable.msg_edit,"Theme erstellen / bearbeiten","Native Telegram-Theme-Werkzeuge"));
        items.add(UItem.asShadow("Profilfunktionen sind nur auf diesem Gerät sichtbar. Last.fm und Spotify sind optionale Musikquellen; Theme-Katalog über GitHub."));
    }
    @Override protected void onClick(UItem item, View view,int position,float x,float y) {
        if(getParentActivity()==null) return;
        switch(item.id) {
            case ANIMATION: animation(); break;
            case MUSIC: toggle("music"); break;
            case MUSIC_SOURCE: chooseMusicSource(); break;
            case MARKET: openMarketplace(); break;
            case ANALYTICS: toggle("analytics"); break;
            case VOICE: chooseVoice(); break;
            case LIVE_VOICE: chooseLiveVoice(); break;
            case GIF: chooseGif(); break;
            case SHOWCASE: {
                Bundle b=new Bundle(); b.putLong("user_id",uid()); b.putBoolean("my_profile",true);
                ProfileActivity f=new ProfileActivity(b); f.setCurrentAccount(currentAccount); presentFragment(f); break;
            }
            case THEMES: case EDIT_THEME: {
                ThemeActivity f=new ThemeActivity(item.id==THEMES?ThemeActivity.THEME_TYPE_THEMES_BROWSER:ThemeActivity.THEME_TYPE_BASIC);
                f.setCurrentAccount(currentAccount); presentFragment(f); break;
            }
        }
    }
    @Override protected boolean onLongClick(UItem item,View v,int pos,float x,float y){return false;}
    @Override public void onFragmentDestroy(){closed=true;super.onFragmentDestroy();}
    private void toggle(String key) {
        if(uid()==0)return;
        prefs().edit().putBoolean(uid()+"_"+key,!enabled(uid(),key)).apply();listView.adapter.update(false);
    }
    private void animation() {
        if(uid()==0)return;
        new AlertDialog.Builder(getParentActivity()).setTitle("Animated Profile Studio")
            .setItems(new CharSequence[]{"Neon Türkis","Violett","Gold","Deaktivieren"},(d,i)->{
                SharedPreferences.Editor e=prefs().edit().putBoolean(uid()+"_animated",i<3);
                if(i<3)e.putInt(uid()+"_style",i);
                e.apply();listView.adapter.update(false);
            }).show();
    }
    private void chooseMusicSource() {
        if(uid()==0)return;
        final long accountId=uid();
        new AlertDialog.Builder(getParentActivity()).setTitle("Musikquelle")
            .setItems(new CharSequence[]{"Telegram","Spotify (Android-Mediensitzung)","Last.fm (API-Key)"},(d,i)->{
                if(i==2){configureLastFm(accountId);return;}
                org.telegram.messenger.VibeGramMusicSources.setSource(accountId,i);
                prefs().edit().putBoolean(accountId+"_music",true).apply();
                listView.adapter.update(false);
                if(i==1)new AlertDialog.Builder(getParentActivity()).setTitle("Spotify-Zugriff")
                    .setMessage("Android benötigt Zugriff auf aktive Mediensitzungen über den Benachrichtigungszugriff. VibeGram liest nur den Spotify-Titel und Künstler, keine Benachrichtigungstexte. Zugriff kann jederzeit entzogen werden.")
                    .setNegativeButton("Später",null).setPositiveButton("Android-Einstellungen",(a,b)->{
                        try{getParentActivity().startActivity(new Intent(android.provider.Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));}
                        catch(Exception e){toast("Android-Einstellungen nicht verfügbar");}
                    }).show();
            }).show();
    }
    private void configureLastFm(long accountId){
        Context c=getParentActivity();if(c==null)return;
        LinearLayout form=new LinearLayout(c);form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(AndroidUtilities.dp(20),0,AndroidUtilities.dp(20),0);
        android.widget.EditText user=new android.widget.EditText(c), key=new android.widget.EditText(c);
        user.setSingleLine(true);user.setHint("Last.fm-Benutzername");
        user.setText(org.telegram.messenger.VibeGramMusicSources.lastFmUser(accountId));
        key.setSingleLine(true);key.setHint("Last.fm API-Key");
        key.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        key.setText(org.telegram.messenger.VibeGramMusicSources.lastFmKey(accountId));
        form.addView(user,new LinearLayout.LayoutParams(-1,-2));form.addView(key,new LinearLayout.LayoutParams(-1,-2));
        new AlertDialog.Builder(c).setTitle("Last.fm").setMessage("Nur eigene oder ausdrücklich freigegebene Now-Playing-Daten. API-Key bleibt lokal.")
            .setView(form).setNegativeButton("Abbrechen",null).setNeutralButton("Daten entfernen",(d,w)->{
                org.telegram.messenger.VibeGramMusicSources.clearLastFm(accountId);listView.adapter.update(false);
            }).setPositiveButton("Verbinden",(d,w)->{
                String u=user.getText().toString().trim(),k=key.getText().toString().trim();
                if(!u.matches("[A-Za-z0-9_-]{1,64}")||!k.matches("[A-Fa-f0-9]{32}")){toast("Benutzername oder API-Key ungültig");return;}
                org.telegram.messenger.VibeGramMusicSources.setLastFm(accountId,u,k);
                prefs().edit().putBoolean(accountId+"_music",true).apply();listView.adapter.update(false);
            }).show();
    }
    private void openMarketplace(){
        final Context app=getParentActivity().getApplicationContext();
        toast("Online-Katalog wird geladen …");
        org.telegram.messenger.VibeGramMusicSources.IO.execute(()->{
            try{
                org.json.JSONArray catalog=new org.json.JSONObject(org.telegram.messenger.VibeGramMusicSources.readHttps("https://raw.githubusercontent.com/schxkx/VibeGram/master/marketplace/catalog.json",256*1024,"raw.githubusercontent.com")).getJSONArray("themes");
                java.util.ArrayList<String> names=new java.util.ArrayList<>(), paths=new java.util.ArrayList<>();
                for(int i=0;i<Math.min(100,catalog.length());i++){
                    org.json.JSONObject t=catalog.getJSONObject(i);
                    String name=t.getString("name"),path=t.getString("file");
                    if(!name.matches("[A-Za-z0-9 _-]{1,64}")||!path.matches("[A-Za-z0-9_-]{1,64}\\.attheme"))continue;
                    names.add(name);paths.add(path);
                }
                AndroidUtilities.runOnUIThread(()->{
                    if(closed||getParentActivity()==null)return;
                    if(names.isEmpty()){toast("Katalog ist leer");return;}
                    new AlertDialog.Builder(getParentActivity()).setTitle("VibeGram Theme Marketplace")
                        .setItems(names.toArray(new CharSequence[0]),(d,i)->downloadTheme(app,names.get(i),paths.get(i))).show();
                });
            }catch(Exception e){AndroidUtilities.runOnUIThread(()->toast("Online-Katalog nicht erreichbar"));}
        });
    }
    private void downloadTheme(Context app,String name,String path){
        org.telegram.messenger.VibeGramMusicSources.IO.execute(()->{
            File file=null;
            try{
                String data=org.telegram.messenger.VibeGramMusicSources.readHttps("https://raw.githubusercontent.com/schxkx/VibeGram/master/marketplace/themes/"+path,256*1024,"raw.githubusercontent.com");
                // Catalog entries contain plain theme colors only, never executable code or wallpaper payloads.
                if(data.isEmpty())throw new IOException();
                for(String line:data.split("\\r?\\n"))if(!line.isEmpty()&&!line.matches("[A-Za-z0-9_]+=(#[A-Fa-f0-9]{6,8}|-?[0-9]{1,11})"))throw new IOException("Invalid theme");
                file=new File(app.getCacheDir(),"market-"+System.currentTimeMillis()+".attheme");
                try(FileOutputStream stream=new FileOutputStream(file)){stream.write(data.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
                final File result=file;
                AndroidUtilities.runOnUIThread(()->{
                    if(closed||getParentActivity()==null){result.delete();return;}
                    org.telegram.ui.ActionBar.Theme.ThemeInfo info=org.telegram.ui.ActionBar.Theme.applyThemeFile(result,name,null,true);
                    if(info==null){result.delete();toast("Theme konnte nicht geladen werden");return;}
                    ThemePreviewActivity preview=new ThemePreviewActivity(info,true,ThemePreviewActivity.SCREEN_TYPE_PREVIEW,false,false);
                    preview.setCurrentAccount(currentAccount);presentFragment(preview);
                });
            }catch(Exception e){if(file!=null)file.delete();AndroidUtilities.runOnUIThread(()->toast("Theme konnte nicht geladen werden"));}
        });
    }
    private void chooseLiveVoice() {
        if(uid()==0)return;
        new AlertDialog.Builder(getParentActivity()).setTitle("Voice Changer · neue Sprachnachrichten")
                .setItems(new CharSequence[]{"Original","Roboter","Radio","Warm"},(d,i)->{
                    org.telegram.messenger.VibeGramVoiceEffects.set(uid(),i);
                    listView.adapter.update(false);
                }).show();
    }
    private void chooseVoice() {
        new AlertDialog.Builder(getParentActivity()).setTitle("Voice Changer · eigene WAV-Aufnahme")
            .setItems(new CharSequence[]{"Tief · langsamer","Hoch · schneller","Roboter"},(d,i)->{
                voiceEffect=i;
                Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT);
                in.addCategory(Intent.CATEGORY_OPENABLE);
                in.setType("audio/*");
                try{startActivityForResult(in,PICK_WAV);}catch(Exception e){toast("Dateiauswahl nicht verfügbar");}
            }).show();
    }
    @Override public void onActivityResultFragment(int requestCode,int resultCode,Intent data) {
        super.onActivityResultFragment(requestCode,resultCode,data);
        if((requestCode==PICK_IMAGE||requestCode==PICK_VIDEO)&&resultCode==Activity.RESULT_OK&&data!=null&&data.getData()!=null&&!closed&&getParentActivity()!=null){
            final Context app=getParentActivity().getApplicationContext();final Uri uri=data.getData();final boolean video=requestCode==PICK_VIDEO;
            Utilities.globalQueue.postRunnable(()->{
                File f=null;
                try{
                    f=new File(app.getCacheDir(),"vibegram-media-"+System.currentTimeMillis()+".gif");
                    try(OutputStream out=new BufferedOutputStream(new FileOutputStream(f))){org.telegram.messenger.VibeGramGifEncoder.encode(app,uri,video,out);}
                    final File result=f;AndroidUtilities.runOnUIThread(()->share(result,"image/gif"));
                }catch(Exception e){if(f!=null)f.delete();AndroidUtilities.runOnUIThread(()->toast("GIF aus Medium konnte nicht erstellt werden."));}
            });return;
        }
        if(requestCode!=PICK_WAV||resultCode!=Activity.RESULT_OK||data==null||data.getData()==null||closed||getParentActivity()==null)return;
        final Context app=getParentActivity().getApplicationContext();
        final Uri uri=data.getData();final int effect=voiceEffect;
        Utilities.globalQueue.postRunnable(()->{
            File out=null;
            try(InputStream in=app.getContentResolver().openInputStream(uri)){
                if(in==null)throw new IOException();
                ByteArrayOutputStream bytes=new ByteArrayOutputStream();byte[] buf=new byte[8192];int n;
                while((n=in.read(buf))!=-1){if(bytes.size()+n>16*1024*1024)throw new IOException("WAV zu groß (max. 16 MB)");bytes.write(buf,0,n);}
                byte[] wav=changeWav(bytes.toByteArray(),effect);
                out=new File(app.getCacheDir(),"vibegram-voice-"+System.currentTimeMillis()+".wav");
                try(FileOutputStream file=new FileOutputStream(out)){file.write(wav);}
                final File result=out;AndroidUtilities.runOnUIThread(()->share(result,"audio/wav"));
            }catch(Exception e){if(out!=null)out.delete();AndroidUtilities.runOnUIThread(()->toast("Nur PCM-WAV, 16 Bit, mono/stereo bis 16 MB. Verarbeitung fehlgeschlagen."));}
        });
    }
    private static int u16(byte[] b,int o){return (b[o]&255)|((b[o+1]&255)<<8);}
    private static int i32(byte[] b,int o){return u16(b,o)|(u16(b,o+2)<<16);}
    private static void put32(byte[] b,int o,int v){for(int i=0;i<4;i++)b[o+i]=(byte)(v>>>(8*i));}
    private static boolean tag(byte[] b,int o,String s){if(o<0||o+4>b.length)return false;for(int i=0;i<4;i++)if(b[o+i]!=(byte)s.charAt(i))return false;return true;}
    static byte[] changeWav(byte[] b,int effect)throws IOException{
        if(b.length<44||!tag(b,0,"RIFF")||!tag(b,8,"WAVE"))throw new IOException();
        int fmt=-1, data=-1,size=0;
        for(int p=12;p<=b.length-8;){
            int n=i32(b,p+4);if(n<0||n>b.length-p-8)throw new IOException();
            if(tag(b,p,"fmt ")&&n>=16)fmt=p+8;
            if(tag(b,p,"data")){data=p+8;size=n;break;}
            long next=(long)p+8+n+(n&1);if(next>b.length)break;p=(int)next;
        }
        if(fmt<0||data<0||u16(b,fmt)!=1||u16(b,fmt+14)!=16)throw new IOException();
        int channels=u16(b,fmt+2),rate=i32(b,fmt+4);
        if(channels<1||channels>2||rate<8000||rate>96000||size%(2*channels)!=0||u16(b,fmt+12)!=2*channels)throw new IOException();
        if(effect==2){
            for(int i=0;i<size/2;i++){
                double phase=2*Math.PI*75*(i/channels)/rate;
                int value=(short)u16(b,data+i*2);
                int sample=(int)(value*Math.sin(phase));
                b[data+i*2]=(byte)sample;b[data+i*2+1]=(byte)(sample>>8);
            }
        }else{
            int r=(int)(rate*(effect==0?0.80:1.25));r=Math.max(8000,Math.min(96000,r));
            put32(b,fmt+4,r);put32(b,fmt+8,r*channels*2);
        }
        return b;
    }
    private void chooseGif() {
        new AlertDialog.Builder(getParentActivity()).setTitle("GIF Studio")
                .setItems(new CharSequence[]{"Eigenes Bild animieren","Video (erste 4 Sekunden)","Orbit-Effekt"},(d,i)->{
                    if(i==2){chooseOrbitGif();return;}
                    Intent in=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType(i==0?"image/*":"video/*");
                    try{startActivityForResult(in,i==0?PICK_IMAGE:PICK_VIDEO);}catch(Exception e){toast("Dateiauswahl nicht verfügbar");}
                }).show();
    }
    private void chooseOrbitGif() {
        new AlertDialog.Builder(getParentActivity()).setTitle("GIF Studio · animierter Orbit")
            .setItems(new CharSequence[]{"Türkis","Violett","Gold"},(d,i)->{
                final Context app=getParentActivity().getApplicationContext();
                Utilities.globalQueue.postRunnable(()->{
                    File f=null;
                    try{
                        f=new File(app.getCacheDir(),"vibegram-orbit-"+System.currentTimeMillis()+".gif");
                        try(OutputStream out=new BufferedOutputStream(new FileOutputStream(f))){writeGif(out,i);}
                        final File result=f;AndroidUtilities.runOnUIThread(()->share(result,"image/gif"));
                    }catch(Exception e){if(f!=null)f.delete();AndroidUtilities.runOnUIThread(()->toast("GIF-Export fehlgeschlagen"));}
                });
            }).show();
    }
    // GIF89a with a 4-color global palette and 24 frames, LZW clear between pixels.
    // The small 96x96 canvas bounds memory and output size. Every frame is independently decodable.
    static void writeGif(OutputStream o,int style)throws IOException{
        int color=colors(style);
        o.write(new byte[]{'G','I','F','8','9','a'});word(o,96);word(o,96);
        o.write(new byte[]{(byte)0xF1,0,0,12,16,24,(byte)(color>>16),(byte)(color>>8),(byte)color, (byte)255,(byte)255,(byte)255,45,58,75});
        o.write(new byte[]{0x21,(byte)0xff,11,'N','E','T','S','C','A','P','E','2','.','0',3,1,0,0,0});
        for(int frame=0;frame<24;frame++){
            o.write(new byte[]{0x21,(byte)0xf9,4,4,8,0,0,0,0x2c});word(o,0);word(o,0);word(o,96);word(o,96);o.write(0);o.write(2);
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            int bits=0,acc=0;
            for(int y=0;y<96;y++)for(int x=0;x<96;x++){
                int dx=x-48,dy=y-48,r2=dx*dx+dy*dy;
                int idx=Math.abs(r2-31*31)<95?3:0;
                for(int p=0;p<5;p++){
                    double a=(frame/24.0+p/5.0)*2*Math.PI;
                    double px=x-(48+31*Math.cos(a)),py=y-(48+31*Math.sin(a));
                    if(px*px+py*py<16)idx=p==0?2:1;
                }
                // clear=4, pixel=0..3, end=5. Constant three-bit codes.
                acc|=4<<bits;bits+=3;acc|=idx<<bits;bits+=3;
                while(bits>=8){bytes.write(acc&255);acc>>>=8;bits-=8;}
            }
            acc|=5<<bits;bits+=3;while(bits>=8){bytes.write(acc&255);acc>>>=8;bits-=8;}if(bits>0)bytes.write(acc&255);
            byte[] data=bytes.toByteArray();
            for(int p=0;p<data.length;p+=255){int n=Math.min(255,data.length-p);o.write(n);o.write(data,p,n);}o.write(0);
        }o.write(0x3b);
    }
    private static void word(OutputStream o,int n)throws IOException{o.write(n&255);o.write((n>>>8)&255);}
    private void toast(String text){if(!closed&&getParentActivity()!=null)Toast.makeText(getParentActivity(),text,Toast.LENGTH_LONG).show();}
    private void share(File f,String mime){
        if(closed||getParentActivity()==null){f.delete();return;}
        try{
            Context c=getParentActivity();Uri uri=FileProvider.getUriForFile(c,ApplicationLoader.getApplicationId()+".provider",f);
            Intent share=new Intent(Intent.ACTION_SEND).setType(mime).putExtra(Intent.EXTRA_STREAM,uri);
            share.setClipData(android.content.ClipData.newRawUri("VibeGram",uri));share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            c.startActivity(Intent.createChooser(share,"VibeGram Export"));
        }catch(Exception e){f.delete();toast("Teilen nicht möglich");}
    }
    private static final Paint PROFILE_PARTICLES = new Paint(Paint.ANTI_ALIAS_FLAG);
    public static void drawProfileParticles(Canvas c,int w,int h,int style,float alpha){
        if(w<=0||h<=0||alpha<=0)return;
        Paint p=PROFILE_PARTICLES;double time=SystemClock.uptimeMillis()/1000.0;
        p.setColor(colors(style));p.setAlpha((int)(30*Math.min(1,alpha)));c.drawRect(0,0,w,h,p);
        for(int i=0;i<32;i++){
            double x=(i*.61803398875+0.011*time)%1.0, y=(i*.41421356237+0.018*time)%1.0;
            p.setAlpha((int)((35+25*(1+Math.sin(time+i)))*Math.min(1,alpha)));
            c.drawCircle((float)(x*w),(float)(y*h),AndroidUtilities.dp(2+i%3),p);
        }
        p.setAlpha(255);
    }
    private static int colors(int s){return s==1?0xffba85ff:s==2?0xffffc65b:0xff28f4de;}
    public static final class OrbitView extends View {
        private final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);private final int color;
        public OrbitView(Context c,int s){super(c);color=colors(s);setContentDescription("Animierte lokale Profilvorschau");}
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);float w=getWidth(),h=getHeight(),r=h*.31f; if(w<=0||h<=0)return;
            p.setShader(new LinearGradient(0,0,w,h,0xff111820,0xff26313c,Shader.TileMode.CLAMP));
            canvas.drawRoundRect(0,0,w,h,16,16,p);p.setShader(null);
            p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);canvas.drawCircle(w*.24f,h*.5f,r,p);p.setStyle(Paint.Style.FILL);
            double t=SystemClock.uptimeMillis()/1600.0;
            for(int i=0;i<7;i++){double a=t+i*2*Math.PI/7;canvas.drawCircle(w*.24f+(float)Math.cos(a)*r,h*.5f+(float)Math.sin(a)*r,3+i%3,p);}
            p.setColor(Color.WHITE);p.setTextSize(AndroidUtilities.dp(14));canvas.drawText("VibeGram",w*.46f,h*.47f,p);
            p.setTextSize(AndroidUtilities.dp(11));canvas.drawText("Lokale Vorschau",w*.46f,h*.67f,p);
            if(isShown())postInvalidateDelayed(33);
        }
    }
    public static final class NowPlayingView extends TextView{
        private final long uid;
        private long lastRequest;
        private boolean pending;
        private final Runnable tick=new Runnable(){@Override public void run(){
            if(!isAttachedToWindow())return;
            int source=org.telegram.messenger.VibeGramMusicSources.source(uid);
            if(source==1){
                setText("♫ "+org.telegram.messenger.VibeGramMusicSources.spotify(getContext())+" · nur lokal");
            }else if(source==2){
                if(!pending&&(lastRequest==0||SystemClock.elapsedRealtime()-lastRequest>=30000)){
                    pending=true;lastRequest=SystemClock.elapsedRealtime();setText("♫ Last.fm wird aktualisiert …");
                    org.telegram.messenger.VibeGramMusicSources.IO.execute(()->{
                        String title=org.telegram.messenger.VibeGramMusicSources.lastFm(uid);
                        AndroidUtilities.runOnUIThread(()->{
                            pending=false;if(isAttachedToWindow()&&org.telegram.messenger.VibeGramMusicSources.source(uid)==2)setText("♫ "+title+" · nur lokal");
                        });
                    });
                }
            }else{
                MessageObject m=MediaController.getInstance().getPlayingMessageObject();
                String info=m!=null&&m.isMusic()&&!MediaController.getInstance().isMessagePaused()?m.getMusicTitle()+" · "+m.getMusicAuthor():"Keine Musik in Telegram aktiv";
                setText("♫ "+info+" · nur lokal");
            }
            postDelayed(this,1500);
        }};
        public NowPlayingView(Context c,int color,long uid){super(c);this.uid=uid;setTextColor(color);setTextSize(14);setPadding(0,AndroidUtilities.dp(8),0,AndroidUtilities.dp(8));}
        @Override protected void onAttachedToWindow(){super.onAttachedToWindow();removeCallbacks(tick);post(tick);}
        @Override protected void onDetachedFromWindow(){removeCallbacks(tick);super.onDetachedFromWindow();}
    }
    public static void showAnalytics(BaseFragment f,int in,int out,int text,int media,int first,int last){
        if(f.getParentActivity()==null)return;
        int n=in+out;DateFormat df=DateFormat.getDateInstance(DateFormat.MEDIUM);
        String range=last>0?df.format(new Date(first*1000L))+" – "+df.format(new Date(last*1000L)):"Keine Daten";
        String stats="Geladene Nachrichten: "+n+"\nEingehend: "+in+"\nEigene: "+out+"\nText: "+text+"\nAndere Typen: "+media+"\nZeitraum: "+range+"\n\nNur aktuell geladene Nachrichten, keine vollständige Historie.";
        new AlertDialog.Builder(f.getParentActivity()).setTitle("Chat Analytics").setMessage(stats).setPositiveButton("OK",null).show();
    }
}
