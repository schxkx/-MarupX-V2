package org.telegram.messenger;
import android.content.Context;
import android.graphics.*;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Build;
import java.io.*;
public final class VibeGramGifEncoder {
    private static final int SIZE=180, FRAMES=24;
    private VibeGramGifEncoder(){}
    public static void encode(Context c,Uri uri,boolean video,OutputStream out)throws IOException{
        Bitmap image=null, frame=Bitmap.createBitmap(SIZE,SIZE,Bitmap.Config.ARGB_8888);
        MediaMetadataRetriever retriever=null;
        try{
            long duration=0;
            if(video){
                if(Build.VERSION.SDK_INT<27)throw new IOException("Video requires Android 8.1");
                retriever=new MediaMetadataRetriever();retriever.setDataSource(c,uri);
                String d=retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
                if(d==null)throw new IOException("No duration");duration=Math.min(4000,Long.parseLong(d));if(duration<=0)throw new IOException("Empty video");
            }else{
                BitmapFactory.Options op=new BitmapFactory.Options();op.inJustDecodeBounds=true;
                try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();BitmapFactory.decodeStream(in,null,op);}
                if(op.outWidth<=0||op.outHeight<=0)throw new IOException("Invalid image");
                op.inJustDecodeBounds=false;op.inSampleSize=1;while(Math.max(op.outWidth,op.outHeight)/op.inSampleSize>768)op.inSampleSize*=2;
                try(InputStream in=c.getContentResolver().openInputStream(uri)){if(in==null)throw new IOException();image=BitmapFactory.decodeStream(in,null,op);}
                if(image==null)throw new IOException("Image decode failed");
            }
            header(out);Canvas canvas=new Canvas(frame);Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
            int[] pixels=new int[SIZE*SIZE];
            for(int i=0;i<FRAMES;i++){
                Bitmap src=video?retriever.getScaledFrameAtTime(duration*1000*i/FRAMES,MediaMetadataRetriever.OPTION_CLOSEST,SIZE,SIZE):image;
                if(src==null)throw new IOException("Frame unavailable");
                try{
                    canvas.drawColor(Color.BLACK);
                    float scale=Math.max((float)SIZE/src.getWidth(),(float)SIZE/src.getHeight());
                    if(!video)scale*=1f+.12f*(1-(float)Math.cos(i*2*Math.PI/FRAMES))/2f;
                    float w=src.getWidth()*scale,h=src.getHeight()*scale;
                    canvas.drawBitmap(src,null,new RectF((SIZE-w)/2,(SIZE-h)/2,(SIZE+w)/2,(SIZE+h)/2),paint);
                    frame.getPixels(pixels,0,SIZE,0,0,SIZE,SIZE);
                    frame(out,pixels,video?(int)Math.max(2,duration/FRAMES/10):8);
                }finally{if(video)src.recycle();}
            }
            out.write(0x3b);
        }catch(RuntimeException e){throw new IOException(e);}
        finally{if(image!=null)image.recycle();frame.recycle();if(retriever!=null)try{retriever.release();}catch(Exception ignored){}}
    }
    private static void word(OutputStream o,int n)throws IOException{o.write(n&255);o.write(n>>>8&255);}
    private static void header(OutputStream o)throws IOException{
        o.write(new byte[]{'G','I','F','8','9','a'});word(o,SIZE);word(o,SIZE);o.write(0xf7);o.write(0);o.write(0);
        for(int i=0;i<256;i++){o.write((i>>5&7)*255/7);o.write((i>>2&7)*255/7);o.write((i&3)*255/3);}
        o.write(new byte[]{0x21,(byte)255,11,'N','E','T','S','C','A','P','E','2','.','0',3,1,0,0,0});
    }
    private static void frame(OutputStream o,int[] pixels,int delay)throws IOException{
        o.write(new byte[]{0x21,(byte)0xf9,4,4,(byte)delay,(byte)(delay>>>8),0,0,0x2c});
        word(o,0);word(o,0);word(o,SIZE);word(o,SIZE);o.write(0);o.write(8);
        ByteArrayOutputStream data=new ByteArrayOutputStream();int acc=0,bits=0;
        for(int i=0;i<=pixels.length;i++){
            if(i%200==0){acc|=256<<bits;bits+=9;while(bits>=8){data.write(acc&255);acc>>>=8;bits-=8;}}
            int code=i==pixels.length?257:((pixels[i]>>16&0xe0)|(pixels[i]>>11&0x1c)|(pixels[i]>>6&3));
            acc|=code<<bits;bits+=9;while(bits>=8){data.write(acc&255);acc>>>=8;bits-=8;}
        }
        if(bits>0)data.write(acc&255);byte[] bytes=data.toByteArray();
        for(int i=0;i<bytes.length;i+=255){int n=Math.min(255,bytes.length-i);o.write(n);o.write(bytes,i,n);}o.write(0);
    }
}
