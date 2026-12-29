package app.tictic.clock;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;

/** Creative procedural artwork renderer so each of the 24 TicTic widgets has a distinct visual identity. */
final class WidgetArtRenderer {
    private WidgetArtRenderer(){}

    static int accentFor(String layout){
        switch(layout){
            case "widget_clock": return 0xff8df0d4;
            case "widget_date": return 0xffc85a32;
            case "widget_alarm": return 0xffd97706;
            case "widget_analog": return 0xff1f7a6e;
            case "widget_world": return 0xff60a5fa;
            case "widget_timeline": return 0xff0d9488;
            case "widget_focus": return 0xff7c3aed;
            case "widget_timer": return 0xff0284c7;
            case "widget_stopwatch": return 0xffef4444;
            case "widget_bedside": return 0xfff59e0b;
            case "widget_mono": return 0xff34d399;
            case "widget_calendar": return 0xffe11d48;
            case "widget_coral": return 0xffbe123c;
            case "widget_sky": return 0xff0369a1;
            case "widget_lavender": return 0xff6d28d9;
            case "widget_stacked": return 0xffb45309;
            case "widget_orbit": return 0xff2dd4bf;
            case "widget_routine": return 0xff15803d;
            case "widget_aurora": return 0xff5eead4;
            case "widget_prism": return 0xff38f2f5;
            case "widget_flip": return 0xfffbbf24;
            case "widget_command": return 0xff34d399;
            case "widget_halo": return 0xff67e8f9;
            default: return 0xff4b6b63;
        }
    }

    static boolean isDarkArt(String layout){
        return "widget_clock".equals(layout)||"widget_world".equals(layout)||"widget_bedside".equals(layout)
                ||"widget_mono".equals(layout)||"widget_orbit".equals(layout)||"widget_aurora".equals(layout)
                ||"widget_prism".equals(layout)||"widget_flip".equals(layout)||"widget_command".equals(layout)
                ||"widget_halo".equals(layout);
    }

    static float cornerRadiusDp(String layout){
        switch(layout){
            case "widget_coral": return 38f;
            case "widget_orbit": case "widget_halo": return 30f;
            case "widget_mono": case "widget_calendar": case "widget_stacked": return 14f;
            case "widget_flip": case "widget_stopwatch": return 18f;
            default: return 24f;
        }
    }

    static Bitmap renderBackdrop(Context c,String layout,int widthPx,int heightPx,int customBaseColor,int alpha,int dayProgress){
        int w=Math.max(180,Math.min(420,widthPx));
        int h=Math.max(96,Math.min(240,heightPx));
        Bitmap bmp=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bmp);
        float r=Math.min(h*0.46f,cornerRadiusDp(layout)*(w/220f));
        RectF bounds=new RectF(1f,1f,w-1f,h-1f);

        Path clip=new Path();
        if("widget_stacked".equals(layout)){
            clip.addRoundRect(bounds,r,r,Path.Direction.CW);
        }else if("widget_quiet".equals(layout)){
            float[] radii={r*1.3f,r*1.3f,r*0.5f,r*0.5f,r*1.3f,r*1.3f,r*0.5f,r*0.5f};
            clip.addRoundRect(bounds,radii,Path.Direction.CW);
        }else{
            clip.addRoundRect(bounds,r,r,Path.Direction.CW);
        }
        cv.save();
        cv.clipPath(clip);

        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        int c1,c2;
        if(customBaseColor!=0){
            c1=shiftColor(customBaseColor,1.12f);
            c2=shiftColor(customBaseColor,0.78f);
        }else{
            int[] pair=paletteFor(layout);
            c1=pair[0];c2=pair[1];
        }
        p.setShader(new LinearGradient(0,0,w,h,c1,c2,Shader.TileMode.CLAMP));
        cv.drawRect(0,0,w,h,p);
        p.setShader(null);

        drawSignatureArt(cv,layout,w,h,dayProgress);

        // Soft top glass sheen for depth
        Paint sheen=new Paint(Paint.ANTI_ALIAS_FLAG);
        sheen.setShader(new LinearGradient(0,0,0,h*0.42f,isDarkArt(layout)?0x24ffffff:0x38ffffff,0x00ffffff,Shader.TileMode.CLAMP));
        cv.drawRect(0,0,w,h*0.42f,sheen);

        cv.restore();

        // Crisp rim border
        Paint rim=new Paint(Paint.ANTI_ALIAS_FLAG);
        rim.setStyle(Paint.Style.STROKE);
        rim.setStrokeWidth(Math.max(1.5f,w/180f));
        rim.setColor(isDarkArt(layout)?0x3dffffff:0x2a183a34);
        cv.drawPath(clip,rim);

        if(alpha>=0&&alpha<255){
            Bitmap faded=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
            Canvas fc=new Canvas(faded);
            Paint ap=new Paint(Paint.ANTI_ALIAS_FLAG);
            ap.setAlpha(alpha);
            fc.drawBitmap(bmp,0,0,ap);
            bmp.recycle();
            return faded;
        }
        return bmp;
    }

    private static int[] paletteFor(String layout){
        switch(layout){
            case "widget_clock": return new int[]{0xff153f3a,0xff0b1f1e};
            case "widget_date": return new int[]{0xfffff8e7,0xfff7e4b5};
            case "widget_alarm": return new int[]{0xfffff0d1,0xfffbd38d};
            case "widget_analog": return new int[]{0xffe6f4ef,0xffcce6de};
            case "widget_world": return new int[]{0xff122442,0xff0a1326};
            case "widget_timeline": return new int[]{0xffd8f3ec,0xffe8eefc};
            case "widget_focus": return new int[]{0xffede7ff,0xffdad0fb};
            case "widget_timer": return new int[]{0xffdbf0ff,0xffc2e3fb};
            case "widget_stopwatch": return new int[]{0xffeceff3,0xffd7dde5};
            case "widget_bedside": return new int[]{0xff121c1b,0xff090e0e};
            case "widget_mono": return new int[]{0xff1d232a,0xff12161b};
            case "widget_calendar": return new int[]{0xfffcf9f2,0xffefe9da};
            case "widget_coral": return new int[]{0xffffe4de,0xfffbc7be};
            case "widget_sky": return new int[]{0xffcfeaff,0xffedf7ff};
            case "widget_lavender": return new int[]{0xfff1e8ff,0xffe0cffc};
            case "widget_stacked": return new int[]{0xfffef3d4,0xfff3deab};
            case "widget_orbit": return new int[]{0xff0e2a31,0xff08181d};
            case "widget_routine": return new int[]{0xffe4f5e6,0xffcde8d2};
            case "widget_aurora": return new int[]{0xff0d1d2e,0xff122a38};
            case "widget_prism": return new int[]{0xff0c151d,0xff161128};
            case "widget_flip": return new int[]{0xff1d2733,0xff111820};
            case "widget_command": return new int[]{0xff122926,0xff0b1918};
            case "widget_halo": return new int[]{0xff0b2530,0xff07151d};
            default: return new int[]{0xffeef2ed,0xffdce5de};
        }
    }

    private static void drawSignatureArt(Canvas cv,String layout,int w,int h,int dayProgress){
        Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
        float prog=Math.max(0f,Math.min(1f,dayProgress/100f));
        switch(layout){
            case "widget_clock": {
                p.setShader(new RadialGradient(w*0.82f,h*0.18f,w*0.55f,0x4439d3b8,0x00000000,Shader.TileMode.CLAMP));
                cv.drawCircle(w*0.82f,h*0.18f,w*0.55f,p);
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(0x28ffffff);
                cv.drawArc(new RectF(-w*0.15f,h*0.35f,w*0.65f,h*1.45f),200f,130f,false,p);
                break;
            }
            case "widget_date": {
                // Editorial tear-off calendar top bar + perforated dots
                p.setColor(0xffd45d36);
                cv.drawRect(0,0,w,h*0.17f,p);
                p.setColor(0x55d45d36);
                for(float x=w*0.08f;x<w*0.92f;x+=w*0.055f)cv.drawCircle(x,h*0.21f,1.6f,p);
                // Corner fold triangle
                Path fold=new Path();fold.moveTo(w-26f,h);fold.lineTo(w,h-26f);fold.lineTo(w,h);fold.close();
                p.setColor(0x289a4a24);cv.drawPath(fold,p);
                break;
            }
            case "widget_alarm": {
                // Glowing sunrise semicircle at bottom + dawn rays
                p.setShader(new RadialGradient(w*0.5f,h*1.05f,h*0.85f,0x66f59e0b,0x00f59e0b,Shader.TileMode.CLAMP));
                cv.drawCircle(w*0.5f,h*1.05f,h*0.85f,p);
                p.setShader(null);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);p.setColor(0x38d97706);
                for(int i=0;i<7;i++){
                    double a=Math.toRadians(200+i*23.3);
                    cv.drawLine(w*0.5f+(float)Math.cos(a)*h*0.36f,h+(float)Math.sin(a)*h*0.36f,w*0.5f+(float)Math.cos(a)*h*0.62f,h+(float)Math.sin(a)*h*0.62f,p);
                }
                break;
            }
            case "widget_analog": {
                // Precision chronograph perimeter ticks
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.4f);p.setColor(0x331f7a6e);
                float cx=w*0.84f,cy=h*0.5f,rad=h*0.44f;
                cv.drawCircle(cx,cy,rad,p);
                for(int i=0;i<24;i++){
                    double a=Math.PI*i/12.0;
                    float inner=i%6==0?rad*0.78f:rad*0.88f;
                    cv.drawLine(cx+(float)Math.cos(a)*inner,cy+(float)Math.sin(a)*inner,cx+(float)Math.cos(a)*rad,cy+(float)Math.sin(a)*rad,p);
                }
                break;
            }
            case "widget_world": {
                // Meridian wireframe globe on right + city pin glow
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.3f);p.setColor(0x3060a5fa);
                float cx=w*0.82f,cy=h*0.52f,rad=h*0.52f;
                cv.drawCircle(cx,cy,rad,p);
                cv.drawOval(new RectF(cx-rad*0.52f,cy-rad,cx+rad*0.52f,cy+rad),p);
                cv.drawLine(cx-rad,cy,cx+rad,cy,p);
                cv.drawArc(new RectF(cx-rad,cy-rad*0.55f,cx+rad,cy+rad*0.55f),0,180,false,p);
                cv.drawArc(new RectF(cx-rad,cy-rad*0.55f,cx+rad,cy+rad*0.55f),180,180,false,p);
                p.setStyle(Paint.Style.FILL);p.setColor(0xaa60a5fa);
                cv.drawCircle(cx-rad*0.35f,cy-rad*0.22f,3.2f,p);
                cv.drawCircle(cx+rad*0.28f,cy+rad*0.12f,2.6f,p);
                break;
            }
            case "widget_timeline": {
                // Solar day-arc path with live sun dot at dayProgress
                Path arc=new Path();
                arc.moveTo(w*0.06f,h*0.84f);
                arc.quadTo(w*0.5f,h*0.04f,w*0.94f,h*0.84f);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.4f);p.setColor(0x450d9488);
                cv.drawPath(arc,p);
                float t=prog;
                float sx=(1-t)*(1-t)*(w*0.06f)+2*(1-t)*t*(w*0.5f)+t*t*(w*0.94f);
                float sy=(1-t)*(1-t)*(h*0.84f)+2*(1-t)*t*(h*0.04f)+t*t*(h*0.84f);
                p.setStyle(Paint.Style.FILL);p.setColor(0x38f59e0b);cv.drawCircle(sx,sy,11f,p);
                p.setColor(0xfff59e0b);cv.drawCircle(sx,sy,5f,p);
                break;
            }
            case "widget_focus": {
                // Calm zen concentric ripple rings
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.6f);
                for(int i=1;i<=4;i++){
                    p.setColor(Color.argb(48-i*9,124,58,237));
                    cv.drawCircle(w*0.5f,h*0.5f,h*(0.22f+i*0.16f),p);
                }
                break;
            }
            case "widget_timer": {
                // Bold diagonal kinetic ribbon + segmented countdown arc
                Path slash=new Path();slash.moveTo(w*0.72f,0);slash.lineTo(w,0);slash.lineTo(w,h);slash.lineTo(w*0.56f,h);slash.close();
                p.setColor(0x1e0284c7);cv.drawPath(slash,p);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.5f);p.setColor(0x480284c7);
                cv.drawArc(new RectF(w*0.68f,h*0.14f,w*0.96f,h*0.86f),-90f,240f,false,p);
                break;
            }
            case "widget_stopwatch": {
                // Track chrono hash marks along top & bottom + coral racing stripe
                p.setColor(0xffef4444);
                cv.drawRect(0,0,w*0.025f,h,p);
                p.setStrokeWidth(1.4f);p.setColor(0x38334155);
                for(float x=w*0.08f;x<w*0.94f;x+=w*0.045f){
                    boolean major=((int)x)%2==0;
                    cv.drawLine(x,4f,x,major?13f:8f,p);
                    cv.drawLine(x,h-4f,x,h-(major?13f:8f),p);
                }
                break;
            }
            case "widget_bedside": {
                // Warm amber nightstand lamp glow from bottom
                p.setShader(new RadialGradient(w*0.5f,h*1.12f,h*0.95f,0x4cf59e0b,0x00000000,Shader.TileMode.CLAMP));
                cv.drawRect(0,0,w,h,p);
                break;
            }
            case "widget_mono": {
                // Swiss architectural dot-grid + emerald left rule
                p.setColor(0xff34d399);
                cv.drawRect(0,h*0.18f,5f,h*0.82f,p);
                p.setColor(0x2894a3b8);
                for(float x=18f;x<w-12f;x+=18f){
                    for(float y=16f;y<h-12f;y+=18f)cv.drawCircle(x,y,1.1f,p);
                }
                break;
            }
            case "widget_calendar": {
                // Desk folio binder rings across top edge
                p.setColor(0x22e11d48);
                cv.drawRect(0,0,w,h*0.19f,p);
                p.setColor(0xff334155);
                for(int i=1;i<=6;i++){
                    float x=w*(i/7f);
                    cv.drawCircle(x,h*0.13f,3.4f,p);
                    p.setStrokeWidth(2.2f);
                    cv.drawLine(x,0,x,h*0.12f,p);
                }
                break;
            }
            case "widget_coral": {
                // Sculpted organic liquid coral blobs
                p.setColor(0x38f43f5e);
                cv.drawCircle(w*0.14f,h*0.2f,h*0.48f,p);
                p.setColor(0x30fb923c);
                cv.drawCircle(w*0.88f,h*0.86f,h*0.56f,p);
                break;
            }
            case "widget_sky": {
                // Sun disc + soft translucent cloud puffs at bottom
                p.setColor(0x55facc15);cv.drawCircle(w*0.85f,h*0.22f,h*0.22f,p);
                p.setColor(0x70ffffff);
                cv.drawCircle(w*0.18f,h*0.92f,h*0.34f,p);
                cv.drawCircle(w*0.36f,h*0.98f,h*0.40f,p);
                cv.drawCircle(w*0.64f,h*0.96f,h*0.36f,p);
                cv.drawCircle(w*0.84f,h*0.92f,h*0.30f,p);
                break;
            }
            case "widget_lavender": {
                // Flowing botanical silk wave ribbons
                Path w1=new Path();w1.moveTo(0,h*0.72f);w1.cubicTo(w*0.3f,h*0.42f,w*0.65f,h*0.98f,w,h*0.62f);w1.lineTo(w,h);w1.lineTo(0,h);w1.close();
                p.setColor(0x287c3aed);cv.drawPath(w1,p);
                Path w2=new Path();w2.moveTo(0,h*0.86f);w2.cubicTo(w*0.35f,h*0.68f,w*0.7f,h*0.55f,w,h*0.82f);w2.lineTo(w,h);w2.lineTo(0,h);w2.close();
                p.setColor(0x24a855f7);cv.drawPath(w2,p);
                break;
            }
            case "widget_stacked": {
                // Vintage postage stamp double border + wax seal accent
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.5f);p.setColor(0x45b45309);
                cv.drawRoundRect(new RectF(10f,10f,w-10f,h-10f),8f,8f,p);
                p.setStyle(Paint.Style.FILL);p.setColor(0x30d97706);
                cv.drawCircle(w-26f,26f,10f,p);
                break;
            }
            case "widget_orbit": {
                // Tilted elliptical planetary orbit + orbiting luminous moon
                cv.save();
                cv.rotate(-14f,w*0.5f,h*0.5f);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.8f);p.setColor(0x452dd4bf);
                RectF orb=new RectF(w*0.08f,h*0.22f,w*0.92f,h*0.78f);
                cv.drawOval(orb,p);
                double ang=prog*Math.PI*2.0-Math.PI/2.0;
                float mx=w*0.5f+(float)Math.cos(ang)*(w*0.42f);
                float my=h*0.5f+(float)Math.sin(ang)*(h*0.28f);
                p.setStyle(Paint.Style.FILL);p.setColor(0x442dd4bf);cv.drawCircle(mx,my,10f,p);
                p.setColor(0xff5eead4);cv.drawCircle(mx,my,4.5f,p);
                cv.restore();
                break;
            }
            case "widget_routine": {
                // Stepped habit milestone ribbon along bottom
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(0x3815803d);
                cv.drawLine(w*0.1f,h*0.86f,w*0.9f,h*0.86f,p);
                p.setStyle(Paint.Style.FILL);
                for(int i=0;i<5;i++){
                    float x=w*(0.16f+i*0.17f);
                    p.setColor(i<3?0x8815803d:0x3015803d);
                    cv.drawCircle(x,h*0.86f,i<3?4.5f:3.2f,p);
                }
                break;
            }
            case "widget_aurora": {
                // Undulating northern lights emerald + violet curtains + stars
                p.setShader(new RadialGradient(w*0.25f,h*0.25f,w*0.55f,0x552dd4bf,0x00000000,Shader.TileMode.CLAMP));
                cv.drawCircle(w*0.25f,h*0.25f,w*0.55f,p);
                p.setShader(new RadialGradient(w*0.78f,h*0.32f,w*0.5f,0x4c8b5cf6,0x00000000,Shader.TileMode.CLAMP));
                cv.drawCircle(w*0.78f,h*0.32f,w*0.5f,p);
                p.setShader(null);p.setColor(0x99ffffff);
                float[][] stars={{0.12f,0.18f},{0.34f,0.14f},{0.62f,0.20f},{0.86f,0.16f},{0.74f,0.78f},{0.18f,0.82f}};
                for(float[] st:stars)cv.drawCircle(w*st[0],h*st[1],1.4f,p);
                break;
            }
            case "widget_prism": {
                // Cyber prism cyan/magenta diagonal light beam + HUD corner brackets
                p.setShader(new LinearGradient(0,0,w,h,0x3338f2f5,0x28e879f9,Shader.TileMode.CLAMP));
                Path beam=new Path();beam.moveTo(w*0.2f,0);beam.lineTo(w*0.55f,0);beam.lineTo(w*0.85f,h);beam.lineTo(w*0.5f,h);beam.close();
                cv.drawPath(beam,p);
                p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2.2f);p.setColor(0xaa38f2f5);
                float m=12f,l=16f;
                cv.drawLine(m,m,m+l,m,p);cv.drawLine(m,m,m,m+l,p);
                cv.drawLine(w-m,m,w-m-l,m,p);cv.drawLine(w-m,m,w-m,m+l,p);
                cv.drawLine(m,h-m,m+l,h-m,p);cv.drawLine(m,h-m,m,h-m-l,p);
                cv.drawLine(w-m,h-m,w-m-l,h-m,p);cv.drawLine(w-m,h-m,w-m,h-m-l,p);
                break;
            }
            case "widget_flip": {
                // Split-flap twin recessed plates + horizontal mechanical hinge seam
                p.setColor(0x40000000);
                cv.drawRoundRect(new RectF(14f,14f,w*0.485f,h-14f),10f,10f,p);
                cv.drawRoundRect(new RectF(w*0.515f,14f,w-14f,h-14f),10f,10f,p);
                p.setColor(0xaa090d12);
                cv.drawRect(10f,h*0.5f-1.5f,w-10f,h*0.5f+1.5f,p);
                p.setColor(0x66fbbf24);
                cv.drawCircle(10f,h*0.5f,3f,p);
                cv.drawCircle(w-10f,h*0.5f,3f,p);
                break;
            }
            case "widget_command": {
                // Cockpit deck with top telemetry strip + status dots
                p.setColor(0x2834d399);
                cv.drawRect(0,0,w,h*0.16f,p);
                p.setColor(0xff34d399);cv.drawCircle(w-20f,h*0.08f,3.2f,p);
                p.setColor(0x6634d399);cv.drawCircle(w-32f,h*0.08f,3.2f,p);
                break;
            }
            case "widget_halo": {
                // Luminous circular halo ring with live sweep progress
                float rad=Math.min(w,h)*0.42f;
                RectF halo=new RectF(w*0.5f-rad,h*0.5f-rad,w*0.5f+rad,h*0.5f+rad);
                p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(4.5f);p.setColor(0x2867e8f9);
                cv.drawOval(halo,p);
                p.setColor(0x9967e8f9);p.setStrokeCap(Paint.Cap.ROUND);
                cv.drawArc(halo,-90f,360f*prog,false,p);
                break;
            }
            default: {
                // Quiet stone organic pebble silhouette
                p.setColor(0x224b6b63);
                cv.drawOval(new RectF(w*0.55f,-h*0.2f,w*1.15f,h*0.85f),p);
                break;
            }
        }
    }

    private static int shiftColor(int color,float factor){
        int a=Color.alpha(color);
        int r=Math.max(0,Math.min(255,Math.round(Color.red(color)*factor)));
        int g=Math.max(0,Math.min(255,Math.round(Color.green(color)*factor)));
        int b=Math.max(0,Math.min(255,Math.round(Color.blue(color)*factor)));
        return Color.argb(a,r,g,b);
    }
}
