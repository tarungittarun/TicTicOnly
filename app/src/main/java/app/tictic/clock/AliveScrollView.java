package app.tictic.clock;

import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.os.Build;
import android.provider.Settings;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ScrollView;

/** Adds a restrained elastic pull at the edges and a subtle, jitter-free impulse during scrolling. */
final class AliveScrollView extends ScrollView {
    interface HorizontalSwipeListener { void onSwipeLeft(); void onSwipeRight(); }
    private float density,lastFingerY,startX,startY,edgePull,swipeDownX,swipeDownY;
    private int touchSlop;
    private boolean dragging,edgeDragging,swipeTracking;
    private HorizontalSwipeListener swipeListener;
    private final Runnable settleScroll=()->settle(false);
    void setHorizontalSwipeListener(HorizontalSwipeListener listener){this.swipeListener=listener;}

    AliveScrollView(Context context){super(context);init(context);}
    AliveScrollView(Context context,AttributeSet attrs){super(context,attrs);init(context);}
    AliveScrollView(Context context,AttributeSet attrs,int style){super(context,attrs,style);init(context);}

    private void init(Context context){
        density=context.getResources().getDisplayMetrics().density;
        touchSlop=ViewConfiguration.get(context).getScaledTouchSlop();
        setOverScrollMode(View.OVER_SCROLL_NEVER);
        setFillViewport(true);
        setClipChildren(true);
        setClipToPadding(false);
    }

    private boolean reducedMotion(){
        Context c=getContext();
        if(DataStore.prefs(c).getBoolean("app_reduce_motion",false))return true;
        try{
            if(Build.VERSION.SDK_INT>=26&&!ValueAnimator.areAnimatorsEnabled())return true;
            return Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)<=0f;
        }catch(RuntimeException ignored){return false;}
    }

    @Override public boolean dispatchTouchEvent(MotionEvent event){
        if(swipeListener!=null&&event!=null){
            int action=event.getActionMasked();
            if(action==MotionEvent.ACTION_DOWN){
                swipeDownX=event.getX();
                swipeDownY=event.getY();
                swipeTracking=true;
            }else if(action==MotionEvent.ACTION_UP&&swipeTracking){
                swipeTracking=false;
                float dx=event.getX()-swipeDownX;
                float dy=event.getY()-swipeDownY;
                if(Math.abs(dx)>=dp(56)&&Math.abs(dx)>Math.abs(dy)*1.6f){
                    MotionEvent cancel=MotionEvent.obtain(event);
                    cancel.setAction(MotionEvent.ACTION_CANCEL);
                    super.dispatchTouchEvent(cancel);
                    cancel.recycle();
                    if(dx<0)swipeListener.onSwipeLeft();
                    else swipeListener.onSwipeRight();
                    return true;
                }
            }else if(action==MotionEvent.ACTION_CANCEL){
                swipeTracking=false;
            }
        }
        return super.dispatchTouchEvent(event);
    }

    @Override public boolean onInterceptTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            startX=event.getX();
            startY=event.getY();
            lastFingerY=startY;
            dragging=false;
            edgePull=0f;
        }else if(action==MotionEvent.ACTION_MOVE){
            float dx=Math.abs(event.getX()-startX);
            float dy=Math.abs(event.getY()-startY);
            // Let horizontal carousels and SeekBars own horizontal gestures cleanly.
            if(dx>touchSlop&&dx>dy*1.15f)return false;
        }
        boolean intercept=super.onInterceptTouchEvent(event);
        if(intercept)dragging=true;
        return intercept;
    }

    @Override public boolean performClick(){return super.performClick();}

    // Drag gestures are owned by this scroll container; item taps stay with its child views.
    @SuppressLint("ClickableViewAccessibility")
    @Override public boolean onTouchEvent(MotionEvent event){
        int action=event.getActionMasked();
        if(action==MotionEvent.ACTION_DOWN){
            lastFingerY=event.getY();
            dragging=true;
            edgePull=0f;
        }else if(action==MotionEvent.ACTION_MOVE&&dragging){
            float fingerDelta=event.getY()-lastFingerY;
            lastFingerY=event.getY();
            View content=getChildAt(0);
            if(content!=null&&!reducedMotion()){
                int viewportHeight=Math.max(1,getHeight()-getPaddingTop()-getPaddingBottom());
                boolean atTop=getScrollY()<=0;
                boolean atBottom=getScrollY()+viewportHeight>=content.getHeight()-1;
                if((atTop&&fingerDelta>0f)||(atBottom&&fingerDelta<0f)){
                    edgeDragging=true;
                    edgePull=Math.max(-dp(22),Math.min(dp(22),edgePull+fingerDelta*.22f));
                    float pivot=edgePull>=0f?0f:content.getHeight();
                    content.setPivotY(pivot);
                    content.setTranslationY(edgePull);
                    content.setScaleY(1f+Math.min(.032f,Math.abs(edgePull)/Math.max(1f,content.getHeight())*.82f));
                }else if(edgeDragging){
                    edgeDragging=false;
                    edgePull=0f;
                    settle(true);
                }
            }
        }else if(action==MotionEvent.ACTION_UP||action==MotionEvent.ACTION_CANCEL){
            dragging=false;
            if(edgeDragging||edgePull!=0f){
                edgeDragging=false;
                edgePull=0f;
                settle(true);
            }
        }
        return super.onTouchEvent(event);
    }

    @Override protected void onScrollChanged(int x,int y,int oldX,int oldY){
        super.onScrollChanged(x,y,oldX,oldY);
        View content=getChildAt(0);
        if(content==null||edgeDragging||y==oldY||reducedMotion())return;
        content.removeCallbacks(settleScroll);
        // Anchor subtle impulse at viewport center so tall pages never jump or jitter mid-scroll.
        content.setPivotY(Math.max(0f,Math.min(content.getHeight(),y+getHeight()*.5f)));
        float impulse=Math.min(.004f,Math.abs(y-oldY)*.00012f);
        content.setScaleY(1f+impulse);
        content.postDelayed(settleScroll,72);
    }

    private int dp(float value){return (int)(value*density+.5f);}
    private void settle(boolean spring){
        View content=getChildAt(0);
        if(content==null)return;
        content.removeCallbacks(settleScroll);
        content.animate().cancel();
        content.animate().translationY(0f).scaleY(1f)
                .setDuration(spring?320:140)
                .setInterpolator(spring?new OvershootInterpolator(.72f):new DecelerateInterpolator(1.3f))
                .withEndAction(()->content.setLayerType(View.LAYER_TYPE_NONE,null)).start();
    }
}
