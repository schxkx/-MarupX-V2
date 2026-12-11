package org.telegram.messenger;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaMetadata;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.*;
import javax.net.ssl.HttpsURLConnection;
import org.json.*;
public final class VibeGramMusicSources {
    public static final ExecutorService IO=Executors.newFixedThreadPool(2);
    private VibeGramMusicSources(){}
    private static SharedPreferences p(){return ApplicationLoader.applicationContext.getSharedPreferences("vibegram_music_sources",Context.MODE_PRIVATE);}
    public static int source(long uid){return Math.max(0,Math.min(2,p().getInt(uid+"_source",0)));}
    public static String sourceName(long uid){int s=source(uid);return s==1?"Spotify":s==2?"Last.fm":"Telegram";}
    public static void setSource(long uid,int s){if(uid!=0)p().edit().putInt(uid+"_source",s).apply();}
    public static String lastFmUser(long uid){return p().getString(uid+"_last_user","");}
    public static String lastFmKey(long uid){return p().getString(uid+"_last_key","");}
    public static void setLastFm(long uid,String user,String key){if(uid!=0)p().edit().putString(uid+"_last_user",user).putString(uid+"_last_key",key).putInt(uid+"_source",2).apply();}
    public static void clearLastFm(long uid){p().edit().remove(uid+"_last_user").remove(uid+"_last_key").putInt(uid+"_source",0).apply();}
    public static String spotify(Context context){
        try{
            MediaSessionManager manager=(MediaSessionManager)context.getSystemService(Context.MEDIA_SESSION_SERVICE);
            if(manager==null)return "Spotify nicht verfügbar";
            for(android.media.session.MediaController controller:manager.getActiveSessions(new ComponentName(context,VibeGramSpotifyAccess.class))){
                if(!"com.spotify.music".equals(controller.getPackageName()))continue;
                PlaybackState state=controller.getPlaybackState();MediaMetadata metadata=controller.getMetadata();
                if(state!=null&&state.getState()==PlaybackState.STATE_PLAYING&&metadata!=null){
                    String title=metadata.getString(MediaMetadata.METADATA_KEY_TITLE),artist=metadata.getString(MediaMetadata.METADATA_KEY_ARTIST);
                    if(title!=null&&!title.isEmpty())return "Spotify: "+title+(artist==null?"":" · "+artist);
                }
            }
            return "Spotify spielt gerade nichts";
        }catch(SecurityException e){return "Spotify: Android-Medienzugriff fehlt";}
        catch(Exception e){return "Spotify nicht verfügbar";}
    }
    public static String lastFm(long uid){
        try{
            String user=lastFmUser(uid),key=lastFmKey(uid);
            if(user.isEmpty()||key.isEmpty())return "Last.fm nicht eingerichtet";
            String url="https://ws.audioscrobbler.com/2.0/?method=user.getrecenttracks&limit=1&format=json&user="+URLEncoder.encode(user,"UTF-8")+"&api_key="+URLEncoder.encode(key,"UTF-8");
            JSONArray tracks=new JSONObject(readHttps(url,128*1024,"ws.audioscrobbler.com")).getJSONObject("recenttracks").getJSONArray("track");
            if(tracks.length()==0)return "Last.fm: keine aktive Musik";
            JSONObject track=tracks.getJSONObject(0),attr=track.optJSONObject("@attr");
            if(attr==null||!"true".equalsIgnoreCase(attr.optString("nowplaying")))return "Last.fm: keine aktive Musik";
            JSONObject artist=track.optJSONObject("artist");
            return "Last.fm: "+track.optString("name")+(artist==null?"":" · "+artist.optString("#text"));
        }catch(Exception e){return "Last.fm: Verbindung/API-Key prüfen";}
    }
    public static String readHttps(String address,int maxBytes,String host)throws IOException{
        URL url=new URL(address);
        if(!"https".equals(url.getProtocol())||!host.equalsIgnoreCase(url.getHost())||url.getUserInfo()!=null)throw new IOException("Invalid host");
        HttpsURLConnection c=(HttpsURLConnection)url.openConnection();
        c.setConnectTimeout(8000);c.setReadTimeout(8000);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent","VibeGram");
        try{
            if(c.getResponseCode()!=200)throw new IOException("HTTP error");
            try(InputStream in=c.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
                byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(data.size()+n>maxBytes)throw new IOException("Too large");data.write(b,0,n);}
                return new String(data.toByteArray(),StandardCharsets.UTF_8);
            }
        }finally{c.disconnect();}
    }
}
