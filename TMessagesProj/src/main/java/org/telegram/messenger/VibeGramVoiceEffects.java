package org.telegram.messenger;
import android.content.Context;
import java.nio.ByteBuffer;
public final class VibeGramVoiceEffects {
    private VibeGramVoiceEffects(){}
    private static android.content.SharedPreferences prefs(){return ApplicationLoader.applicationContext.getSharedPreferences("vibegram_voice_effects",Context.MODE_PRIVATE);}
    public static int selected(long uid){return uid==0||ApplicationLoader.applicationContext==null?0:Math.max(0,Math.min(3,prefs().getInt(Long.toString(uid),0)));}
    public static void set(long uid,int mode){if(uid!=0)prefs().edit().putInt(Long.toString(uid),Math.max(0,Math.min(3,mode))).apply();}
    public static String title(int mode){return mode==1?"Roboter":mode==2?"Radio":mode==3?"Warm":"Original";}
    public static final class Processor{
        private final int mode;private final double step;private double phase,low,previous;
        public Processor(int mode,int rate){this.mode=mode;step=2*Math.PI*75/Math.max(8000,rate);}
        public void apply(ByteBuffer b,int bytes){
            if(mode==0||b==null)return;
            int n=Math.min(bytes,b.limit())&~1;
            for(int i=0;i<n;i+=2){
                double x=b.getShort(i),y=x;
                if(mode==1){y=x*Math.sin(phase);phase+=step;if(phase>=2*Math.PI)phase-=2*Math.PI;}
                else if(mode==2){low+=.11*(x-low);double high=low-previous;previous+=.025*(low-previous);y=high*2.4;}
                else if(mode==3){low+=.065*(x-low);y=.30*x+1.05*low;}
                b.putShort(i,(short)Math.max(-32768,Math.min(32767,Math.round(y))));
            }
        }
    }
}
