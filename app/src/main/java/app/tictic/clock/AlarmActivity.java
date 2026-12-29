package app.tictic.clock;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Large, unambiguous full-screen ringing UI with safe Snooze/Stop actions and responsive Android fit. */
public final class AlarmActivity extends Activity {
    private long id;
    private String alarmLabel;
    private TextView clock;
    private final Handler handler=new Handler();
    private final Runnable ticker=new Runnable(){@Override public void run(){if(!isFinishing()){updateClock();handler.postDelayed(this,1000);}}};
    private boolean finishReceiverRegistered;
    private final BroadcastReceiver finishReceiver=new BroadcastReceiver(){
        @Override public void onReceive(Context context,Intent intent){if(intent!=null&&intent.getLongExtra("alarm_id",Long.MIN_VALUE)==id)finish();}
    };

    private int background(){return DataStore.dark(this)?0xff102321:0xff183b39;}
    private int blend(int from,int to,float amount){return Color.rgb(Math.round(Color.red(from)+(Color.red(to)-Color.red(from))*amount),Math.round(Color.green(from)+(Color.green(to)-Color.green(from))*amount),Math.round(Color.blue(from)+(Color.blue(to)-Color.blue(from))*amount));}
    private android.graphics.drawable.Drawable ringingBackground(){int base=background();if(!AppSurfaceStyle.enabled(this))return new android.graphics.drawable.ColorDrawable(base);return new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{base,blend(base,DataStore.accent(this),.20f),base});}
    private int dp(float value){return (int)(value*getResources().getDisplayMetrics().density+.5f);}

    @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);recreate();}

    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON|WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED|WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON);
        if(Build.VERSION.SDK_INT>=27){setShowWhenLocked(true);setTurnScreenOn(true);}
        id=getIntent().getLongExtra("alarm_id",0);
        alarmLabel=getIntent().getStringExtra("label");if(alarmLabel==null||alarmLabel.trim().isEmpty())alarmLabel="Time to wake up";
        getWindow().setStatusBarColor(background());getWindow().setNavigationBarColor(background());

        int screenWidthDp=getResources().getConfiguration().screenWidthDp;
        int screenHeightDp=getResources().getConfiguration().screenHeightDp;
        boolean compactHeight=screenHeightDp<560;

        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(ringingBackground());
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);

        LinearLayout root=new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        final int basePadH=dp(24), basePadTop=dp(compactHeight?12:18), basePadBottom=dp(compactHeight?16:24);
        root.setPadding(basePadH,basePadTop,basePadH,basePadBottom);
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            int top=insets.getSystemWindowInsetTop();
            int bottom=insets.getSystemWindowInsetBottom();
            int left=insets.getSystemWindowInsetLeft();
            int right=insets.getSystemWindowInsetRight();
            root.setPadding(basePadH+left,basePadTop+top,basePadH+right,basePadBottom+bottom);
            return insets.consumeSystemWindowInsets();
        });

        TextView brand=new TextView(this);brand.setText("TICTIC  ·  ALARM");brand.setTextColor(0xffa9dccc);brand.setTextSize(12);brand.setLetterSpacing(.16f);brand.setGravity(Gravity.CENTER);
        root.addView(brand,new LinearLayout.LayoutParams(-1,-2));

        View topSpace=new View(this);
        LinearLayout.LayoutParams topSpaceP=new LinearLayout.LayoutParams(1,0,compactHeight?.35f:1f);
        topSpaceP.topMargin=dp(8);
        root.addView(topSpace,topSpaceP);

        clock=new TextView(this);clock.setTextColor(Color.WHITE);
        clock.setTextSize(screenWidthDp<360||compactHeight?52:64);
        clock.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        clock.setGravity(Gravity.CENTER);clock.setSingleLine(true);clock.setIncludeFontPadding(false);
        root.addView(clock,new LinearLayout.LayoutParams(-1,-2));updateClock();

        TextView title=new TextView(this);title.setText(alarmLabel);title.setTextColor(Color.WHITE);title.setTextSize(compactHeight?20:24);title.setGravity(Gravity.CENTER);title.setMaxLines(3);title.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        LinearLayout.LayoutParams titleP=new LinearLayout.LayoutParams(-1,-2);titleP.topMargin=dp(12);root.addView(title,titleP);

        TextView subtitle=new TextView(this);subtitle.setText("Your alarm is ringing");subtitle.setTextColor(0xffbfd4cd);subtitle.setTextSize(15);subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subP=new LinearLayout.LayoutParams(-1,-2);subP.topMargin=dp(6);root.addView(subtitle,subP);

        View middleSpace=new View(this);
        LinearLayout.LayoutParams midSpaceP=new LinearLayout.LayoutParams(1,0,compactHeight?.35f:1f);
        midSpaceP.topMargin=dp(14);
        root.addView(middleSpace,midSpaceP);

        int maxActionWidth=Math.min(getResources().getDisplayMetrics().widthPixels-dp(48),dp(420));
        LinearLayout actionBox=new LinearLayout(this);actionBox.setOrientation(LinearLayout.VERTICAL);actionBox.setGravity(Gravity.CENTER_HORIZONTAL);
        root.addView(actionBox,new LinearLayout.LayoutParams(maxActionWidth,-2));

        JSONObject alarm=DataStore.find(this,"alarms",id);int minutes=alarm==null?9:Math.max(1,alarm.optInt("snooze",9));
        if(DataStore.showRingingSnoozeAction(this)){
            TextView snooze=action("Snooze  ·  "+minutes+" min",0xfff3ca72,0xff173b38,20);
            LinearLayout.LayoutParams snoozeP=new LinearLayout.LayoutParams(-1,-2);
            snooze.setMinHeight(dp(64));
            actionBox.addView(snooze,snoozeP);
            snooze.setOnClickListener(v->AlarmActionReceiver.snooze(this,id));
        }
        TextView stop=action("Stop",0xffdbeae5,0xff183b39,18);
        stop.setMinHeight(dp(58));
        LinearLayout.LayoutParams stopP=new LinearLayout.LayoutParams(-1,-2);stopP.topMargin=dp(12);
        actionBox.addView(stop,stopP);
        stop.setOnClickListener(v->AlarmActionReceiver.dismiss(this,id));

        int volumeUp=DataStore.alarmVolumeAction(this,true),volumeDown=DataStore.alarmVolumeAction(this,false);
        String keys="Volume Up: "+(volumeUp==1?"Snooze":"Stop")+"  ·  Volume Down: "+(volumeDown==1?"Snooze":"Stop");
        TextView hint=new TextView(this);hint.setText(keys+" while this screen is open. Power is controlled by Android; use lock-screen notification actions if notifications are allowed.");
        hint.setTextColor(0xffb7ccc5);hint.setTextSize(12);hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hintP=new LinearLayout.LayoutParams(-1,-2);hintP.topMargin=dp(12);actionBox.addView(hint,hintP);

        View bottomSpace=new View(this);root.addView(bottomSpace,new LinearLayout.LayoutParams(1,0,.25f));
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2));
        setContentView(scroll);
        GelMotion.apply(root,DataStore.accent(this));
    }

    private TextView action(String text,int fill,int ink,int size){TextView view=new TextView(this);view.setText(text);view.setTextColor(ink);view.setTextSize(size);view.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));view.setGravity(Gravity.CENTER);view.setMinHeight(dp(54));view.setPadding(dp(16),dp(12),dp(16),dp(12));android.graphics.drawable.Drawable surface=AppSurfaceStyle.enabled(this)?AppSurfaceStyle.criticalGlass(this,fill,17):rounded(fill,0);view.setBackground(new RippleDrawable(ColorStateList.valueOf((ink&0x00ffffff)|0x28000000),surface,null));view.setClickable(true);view.setFocusable(true);view.setContentDescription(text);view.setElevation(dp(2));return view;}
    private GradientDrawable rounded(int fill,int stroke){GradientDrawable shape=new GradientDrawable();shape.setColor(fill);shape.setCornerRadius(dp(17));if(stroke!=0)shape.setStroke(dp(1.5f),stroke);return shape;}
    private void updateClock(){if(clock!=null){String format=android.text.format.DateFormat.is24HourFormat(this)?"HH:mm":"h:mm";clock.setText(new SimpleDateFormat(format,Locale.getDefault()).format(new Date()));}}

    @Override protected void onStart(){super.onStart();if(!finishReceiverRegistered){IntentFilter filter=new IntentFilter(AlarmActionReceiver.ACTION_FINISH);if(Build.VERSION.SDK_INT>=33)registerReceiver(finishReceiver,filter,Context.RECEIVER_NOT_EXPORTED);else registerReceiver(finishReceiver,filter);finishReceiverRegistered=true;}}
    @Override protected void onResume(){super.onResume();handler.removeCallbacks(ticker);handler.post(ticker);}
    @Override protected void onPause(){handler.removeCallbacks(ticker);super.onPause();}
    @Override protected void onStop(){if(finishReceiverRegistered){unregisterReceiver(finishReceiver);finishReceiverRegistered=false;}super.onStop();}

    @Override public boolean dispatchKeyEvent(KeyEvent event){
        int code=event.getKeyCode();
        if(code==KeyEvent.KEYCODE_VOLUME_DOWN||code==KeyEvent.KEYCODE_VOLUME_UP){
            int mode=DataStore.alarmVolumeAction(this,code==KeyEvent.KEYCODE_VOLUME_UP);
            if(event.getAction()==KeyEvent.ACTION_DOWN&&event.getRepeatCount()==0){if(mode==1)AlarmActionReceiver.snooze(this,id);else AlarmActionReceiver.dismiss(this,id);}
            return true;
        }
        return super.dispatchKeyEvent(event);
    }
    @Override public void onBackPressed(){AlarmActionReceiver.dismiss(this,id);}
}
