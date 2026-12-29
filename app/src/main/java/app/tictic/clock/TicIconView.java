package app.tictic.clock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.view.View;

/** Dual-tone organic rounded icons matching TicTic's floating glass and capsule design language. */
public final class TicIconView extends View {
    public static final int CLOCK=0,TIMER=1,STOPWATCH=2,ROUTINE=3,ACTIVITY=4,SETTINGS=5,ALARM=6,WORLD=7,REMINDER=8;
    private final Paint strokePaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int kind,color;
    private final float den;

    public TicIconView(Context c,int kind,int color){
        super(c);
        this.kind=kind;
        this.color=color;
        den=getResources().getDisplayMetrics().density;
        setContentDescription(kind==CLOCK?"Clock":kind==TIMER?"Timer":kind==STOPWATCH?"Stopwatch":kind==ROUTINE?"Routines":kind==ACTIVITY?"Usage":kind==SETTINGS?"Settings":kind==ALARM?"Alarm":kind==REMINDER?"Reminders":"World time");
    }

    private void prepStroke(float w){
        strokePaint.setColor(color);
        strokePaint.setStyle(Paint.Style.STROKE);
        strokePaint.setStrokeWidth(w);
        strokePaint.setStrokeCap(Paint.Cap.ROUND);
        strokePaint.setStrokeJoin(Paint.Join.ROUND);
    }

    private void prepSoftFill(int alpha){
        fillPaint.setColor(Color.argb(alpha,Color.red(color),Color.green(color),Color.blue(color)));
        fillPaint.setStyle(Paint.Style.FILL);
    }

    @Override protected void onDraw(Canvas c){
        super.onDraw(c);
        c.save();
        float s=Math.min(getWidth(),getHeight())/24f;
        c.translate((getWidth()-24*s)/2f,(getHeight()-24*s)/2f);
        c.scale(s,s);
        prepStroke(1.85f);
        prepSoftFill(46);

        switch(kind){
            case CLOCK: {
                // Soft glass squircle-circle clock face with 4 cardinal ticks & crisp 10:10 hands
                c.drawCircle(12f,12f,9.2f,fillPaint);
                c.drawCircle(12f,12f,9.2f,strokePaint);
                prepStroke(1.45f);
                c.drawLine(12f,4.7f,12f,5.9f,strokePaint);
                c.drawLine(12f,18.1f,12f,19.3f,strokePaint);
                c.drawLine(4.7f,12f,5.9f,12f,strokePaint);
                c.drawLine(18.1f,12f,19.3f,12f,strokePaint);
                prepStroke(2.0f);
                c.drawLine(12f,12f,12f,7.8f,strokePaint);
                c.drawLine(12f,12f,15.8f,14.2f,strokePaint);
                prepSoftFill(255);
                c.drawCircle(12f,12f,1.45f,fillPaint);
                break;
            }
            case ALARM: {
                c.drawCircle(12f,13f,8.2f,fillPaint);
                c.drawCircle(12f,13f,8.2f,strokePaint);
                c.drawLine(12f,13f,12f,8.6f,strokePaint);
                c.drawLine(12f,13f,15.6f,14.9f,strokePaint);
                c.drawArc(new RectF(2.8f,2.6f,9.2f,9.0f),195f,105f,false,strokePaint);
                c.drawArc(new RectF(14.8f,2.6f,21.2f,9.0f),240f,105f,false,strokePaint);
                c.drawLine(7.6f,20.2f,5.8f,22.2f,strokePaint);
                c.drawLine(16.4f,20.2f,18.2f,22.2f,strokePaint);
                prepSoftFill(255);
                c.drawCircle(12f,13f,1.35f,fillPaint);
                break;
            }
            case REMINDER: {
                // Sculpted bell with translucent dome fill & floating alert dot
                Path bell=new Path();
                bell.moveTo(5.2f,17.2f);
                bell.cubicTo(6.6f,15.8f,6.8f,14.2f,6.8f,11.0f);
                bell.arcTo(new RectF(6.8f,5.0f,17.2f,15.6f),180f,180f,false);
                bell.cubicTo(17.2f,14.2f,17.4f,15.8f,18.8f,17.2f);
                bell.close();
                c.drawPath(bell,fillPaint);
                c.drawPath(bell,strokePaint);
                c.drawLine(12f,3.2f,12f,5.0f,strokePaint);
                c.drawArc(new RectF(9.4f,17.4f,14.6f,21.4f),10f,160f,false,strokePaint);
                prepSoftFill(255);
                c.drawCircle(18.6f,6.2f,2.0f,fillPaint);
                break;
            }
            case TIMER: {
                // Modern chrono arc with glowing end-node & top crown button (distinct from Clock)
                RectF ring=new RectF(3.6f,5.2f,20.4f,22.0f);
                c.drawCircle(12f,13.6f,8.4f,fillPaint);
                c.drawArc(ring,-90f,275f,false,strokePaint);
                c.drawLine(9.2f,2.6f,14.8f,2.6f,strokePaint);
                c.drawLine(12f,2.6f,12f,5.2f,strokePaint);
                c.drawLine(12f,13.6f,16.1f,9.9f,strokePaint);
                prepSoftFill(255);
                c.drawCircle(12f,13.6f,1.45f,fillPaint);
                c.drawCircle(4.4f,10.2f,1.5f,fillPaint);
                break;
            }
            case STOPWATCH: {
                c.drawCircle(12f,13.8f,8.0f,fillPaint);
                c.drawCircle(12f,13.8f,8.0f,strokePaint);
                c.drawLine(9.2f,2.8f,14.8f,2.8f,strokePaint);
                c.drawLine(12f,2.8f,12f,5.8f,strokePaint);
                c.drawLine(17.9f,6.6f,19.8f,4.7f,strokePaint);
                c.drawLine(12f,13.8f,12f,8.8f,strokePaint);
                c.drawLine(12f,13.8f,15.8f,16.0f,strokePaint);
                prepSoftFill(255);
                c.drawCircle(12f,13.8f,1.35f,fillPaint);
                break;
            }
            case ROUTINE: {
                Path star=new Path();
                star.moveTo(12f,2.4f);
                star.quadTo(13.2f,9.6f,20.6f,12f);
                star.quadTo(13.2f,14.4f,12f,21.6f);
                star.quadTo(10.8f,14.4f,3.4f,12f);
                star.quadTo(10.8f,9.6f,12f,2.4f);
                star.close();
                c.drawPath(star,fillPaint);
                c.drawPath(star,strokePaint);
                prepSoftFill(255);
                c.drawCircle(18.8f,5.2f,1.6f,fillPaint);
                break;
            }
            case ACTIVITY: {
                // Clean 3-capsule ascending bars + smooth sparkline wave
                RectF b1=new RectF(4.2f,13.8f,7.8f,20.4f);
                RectF b2=new RectF(10.2f,10.2f,13.8f,20.4f);
                RectF b3=new RectF(16.2f,6.6f,19.8f,20.4f);
                c.drawRoundRect(b1,1.8f,1.8f,fillPaint);
                c.drawRoundRect(b2,1.8f,1.8f,fillPaint);
                c.drawRoundRect(b3,1.8f,1.8f,fillPaint);
                c.drawRoundRect(b1,1.8f,1.8f,strokePaint);
                c.drawRoundRect(b2,1.8f,1.8f,strokePaint);
                c.drawRoundRect(b3,1.8f,1.8f,strokePaint);
                Path wave=new Path();
                wave.moveTo(4.6f,9.6f);
                wave.cubicTo(8.2f,5.4f,11.6f,7.4f,19.2f,3.4f);
                prepStroke(1.65f);
                c.drawPath(wave,strokePaint);
                prepSoftFill(255);
                c.drawCircle(19.2f,3.4f,1.45f,fillPaint);
                break;
            }
            case SETTINGS: {
                c.drawCircle(12f,12f,6.8f,fillPaint);
                c.drawCircle(12f,12f,6.8f,strokePaint);
                c.drawCircle(12f,12f,2.6f,strokePaint);
                for(int i=0;i<8;i++){
                    double a=Math.PI*i/4.0;
                    float x=(float)Math.cos(a),y=(float)Math.sin(a);
                    c.drawLine(12f+x*7.6f,12f+y*7.6f,12f+x*10.0f,12f+y*10.0f,strokePaint);
                }
                break;
            }
            case WORLD: {
                c.drawCircle(12f,12f,9.0f,fillPaint);
                c.drawCircle(12f,12f,9.0f,strokePaint);
                c.drawOval(new RectF(7.8f,3.0f,16.2f,21.0f),strokePaint);
                c.drawLine(3.2f,12f,20.8f,12f,strokePaint);
                c.drawArc(new RectF(4.4f,6.0f,19.6f,18.0f),0f,180f,false,strokePaint);
                c.drawArc(new RectF(4.4f,6.0f,19.6f,18.0f),180f,180f,false,strokePaint);
                break;
            }
            default:
                c.drawCircle(12f,12f,8.2f,fillPaint);
                c.drawCircle(12f,12f,8.2f,strokePaint);
        }
        c.restore();
    }
}
