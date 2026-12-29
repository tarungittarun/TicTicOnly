package app.tictic.clock;

import android.app.Activity;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** In-app picker for the 20 curated, resizable home-screen widget identities with live artwork previews. */
public final class WidgetCatalogActivity extends Activity {
    private static final String[] NAMES={"Clock","Date","Alarm","Analog","World","Day Arc","Focus","Timers","Stopwatch","Bedside","Mono","Week","Date Stamp","Orbit","Routine","Quiet","Prism","Flip","Console","Halo"};
    private static final String[] LAYOUTS={"widget_clock","widget_date","widget_alarm","widget_analog","widget_world","widget_timeline","widget_focus","widget_timer","widget_stopwatch","widget_bedside","widget_mono","widget_calendar","widget_stacked","widget_orbit","widget_routine","widget_quiet","widget_prism","widget_flip","widget_command","widget_halo"};
    private static final String[] WHAT={
            "Bare glass seconds over your wallpaper; expands with date & alarm.",
            "Editorial tear-off paper calendar header with crisp date-first hierarchy.",
            "Golden sunrise horizon with next alarm time & dawn rays.",
            "Precision chronograph dial ticks paired with a digital readout.",
            "Deep meridian wireframe globe with dual time-zone pins.",
            "Live solar day-arc curve tracking sun position across the day.",
            "Calm zen concentric ripple rings for one-tap focus sessions.",
            "Kinetic diagonal countdown ribbon with quick preset starts.",
            "Track chrono bezel marks with coral split stripe and saved laps.",
            "True-dark OLED nightstand with warm amber bedside lamp glow.",
            "Swiss architectural dot-grid with crisp monospace digits.",
            "Desk folio card with metallic binder rings and week number.",
            "Vintage postage-stamp double border with bold stacked date.",
            "Tilted planetary orbit ring with live orbiting moon progress.",
            "Habit milestone ribbon showing your next scheduled routine.",
            "Asymmetric stone-minimal card for distraction-free mornings.",
            "Cyber neon prism beam with HUD corner viewfinder brackets.",
            "Retro mechanical split-flap tiles with center hinge & rivets.",
            "Dark cockpit console with live status dots & quick shortcuts.",
            "Luminous halo sweep ring showing today's progress at a glance."};
    private static final int[] PROVIDER_INDEX={0,1,2,3,4,5,6,7,8,9,10,11,15,16,17,19,20,21,22,23};
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
    private GradientDrawable shape(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),0x33808080);return d;}
    private LinearLayout v(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        boolean dark=DataStore.dark(this);
        int page=dark?0xff0c1514:0xffedf2ef,surface=dark?0xff162320:0xffffffff,ink=dark?Color.WHITE:0xff18312f,mut=dark?0xffa0b2ac:0xff5d7069;
        int accent=DataStore.accent(this);
        getWindow().setStatusBarColor(page);
        getWindow().setNavigationBarColor(page);
        if(Build.VERSION.SDK_INT>=23){
            int flags=dark?0:View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if(Build.VERSION.SDK_INT>=26&&!dark)flags|=View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            getWindow().getDecorView().setSystemUiVisibility(flags);
        }

        LinearLayout container=v();
        container.setBackground(AppSurfaceStyle.pageBackground(this));
        container.setOnApplyWindowInsetsListener((view,insets)->{
            view.setPadding(insets.getSystemWindowInsetLeft(),insets.getSystemWindowInsetTop(),insets.getSystemWindowInsetRight(),insets.getSystemWindowInsetBottom());
            return insets.consumeSystemWindowInsets();
        });

        LinearLayout topBar=new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setPadding(dp(10),dp(8),dp(16),dp(6));
        TextView back=new TextView(this);
        back.setText("‹");back.setTextSize(32);back.setTextColor(accent);back.setTypeface(null,Typeface.BOLD);
        back.setGravity(Gravity.CENTER);back.setContentDescription("Back to Settings");
        back.setOnClickListener(vw->finish());
        topBar.addView(back,new LinearLayout.LayoutParams(dp(44),dp(44)));
        TextView title=new TextView(this);
        title.setText("TicTic Widgets");title.setTextSize(22);title.setTextColor(ink);title.setTypeface(null,Typeface.BOLD);
        LinearLayout.LayoutParams titleP=new LinearLayout.LayoutParams(0,-2,1);titleP.leftMargin=dp(6);
        topBar.addView(title,titleP);
        container.addView(topBar,new LinearLayout.LayoutParams(-1,-2));

        ScrollView scroll=new AliveScrollView(this);
        scroll.setClipChildren(true);
        scroll.setClipToPadding(false);
        LinearLayout root=v();
        root.setPadding(dp(18),dp(4),dp(18),dp(28));
        scroll.addView(root,new ScrollView.LayoutParams(-1,-2));
        container.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(container);

        TextView intro=new TextView(this);
        intro.setText("Five core designs plus fifteen signature visual styles. Tap any card to pin it to your home screen.");
        intro.setTextSize(13);intro.setTextColor(mut);
        LinearLayout.LayoutParams introP=new LinearLayout.LayoutParams(-1,-2);introP.topMargin=dp(2);
        root.addView(intro,introP);
        addCatalogSection(root,"CORE · 5","Clock essentials");

        String[] previews={"10:08","Sat 10","07:30","◷ 10:08","NYC·LON","63%","25:00","1·5·25","00:42","10:08","10:08:24","WK 42","10 OCT","ORBIT","09:30","07:30","10:58","10 | 58","DECK","63%"};
        int[] previewFonts={0,2,4,0,5,1,6,5,3,1,3,2,4,5,0,5,4,3,5,1};
        String[] captions={"GLASS","PAPER","SUNRISE","CHRONO","MERIDIAN","DAY ARC","ZEN","KINETIC","TRACK","NOCTURNE","SWISS","FOLIO","STAMP","PLANET","HABITS","STONE","PRISM","FLIP","COCKPIT","HALO"};

        for(int i=0;i<NAMES.length;i++){
            if(i==5)addCatalogSection(root,"MORE · 15","Expressive visual editions & utilities");
            final int ix=i;
            String layoutName=LAYOUTS[i];
            boolean artDark=WidgetArtRenderer.isDarkArt(layoutName);
            int artInk=layoutName.equals("widget_prism")?0xff38f2f5:(artDark?Color.WHITE:0xff18312f);
            int artAccent=WidgetArtRenderer.accentFor(layoutName);

            LinearLayout card=new LinearLayout(this);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            card.setPadding(dp(12),dp(12),dp(12),dp(12));
            card.setMinimumHeight(dp(98));
            card.setBackground(shape(surface,22));
            card.setElevation(dp(3));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.topMargin=dp(11);
            root.addView(card,cp);

            // Live miniature creative artwork preview tile
            FrameLayout tile=new FrameLayout(this);
            Bitmap art=WidgetArtRenderer.renderBackdrop(this,layoutName,240,148,0,255,63);
            tile.setBackground(new BitmapDrawable(getResources(),art));
            tile.setElevation(dp(2));
            LinearLayout sample=v();
            sample.setGravity(Gravity.CENTER);
            sample.setPadding(dp(8),dp(6),dp(8),dp(6));
            TextView capBadge=new TextView(this);
            capBadge.setText(captions[i]);
            capBadge.setTextSize(8);
            capBadge.setLetterSpacing(.1f);
            capBadge.setTypeface(null,Typeface.BOLD);
            capBadge.setTextColor(artAccent);
            capBadge.setGravity(Gravity.CENTER);
            sample.addView(capBadge);

            TextView clock=new TextView(this);
            clock.setText(previews[i]);
            clock.setTextSize(i==10?13:(i==7?12:17));
            clock.setTextColor(artInk);
            clock.setTypeface(previewTypeface(previewFonts[i]));
            clock.setGravity(Gravity.CENTER);
            clock.setMaxLines(1);
            LinearLayout.LayoutParams clkP=new LinearLayout.LayoutParams(-1,-2);clkP.topMargin=dp(2);
            sample.addView(clock,clkP);

            tile.addView(sample,new FrameLayout.LayoutParams(-1,-1));
            card.addView(tile,new LinearLayout.LayoutParams(dp(116),dp(74)));

            LinearLayout copy=v();
            TextView name=new TextView(this);
            name.setText(NAMES[i]);name.setTextSize(15);name.setTextColor(ink);name.setTypeface(null,Typeface.BOLD);
            copy.addView(name);
            TextView desc=new TextView(this);
            desc.setText(WHAT[i]);desc.setTextSize(11);desc.setTextColor(mut);
            LinearLayout.LayoutParams dpP=new LinearLayout.LayoutParams(-1,-2);dpP.topMargin=dp(3);
            copy.addView(desc,dpP);
            LinearLayout.LayoutParams cp2=new LinearLayout.LayoutParams(0,-2,1);cp2.leftMargin=dp(12);
            card.addView(copy,cp2);

            TextView add=new TextView(this);
            add.setText(Build.VERSION.SDK_INT>=26?"＋":"Add");
            add.setTextSize(18);add.setTextColor(accent);add.setTypeface(null,Typeface.BOLD);
            add.setGravity(Gravity.CENTER);
            add.setBackground(shape(dark?0xff21332e:0xffe9f2ee,14));
            add.setContentDescription("Add "+NAMES[i]+" widget");
            card.addView(add,new LinearLayout.LayoutParams(dp(40),dp(40)));
            add.setOnClickListener(vw->pin(ix));
            card.setOnClickListener(vw->pin(ix));
        }
        GelMotion.apply(scroll,accent);
    }

    private Typeface previewTypeface(int i){switch(i){case 1:case 11:case 14:return Typeface.SERIF;case 2:case 12:case 15:return Typeface.create("sans-serif-black",Typeface.NORMAL);case 3:return Typeface.create("sans-serif-medium",Typeface.NORMAL);case 4:case 7:case 16:case 19:return Typeface.create("sans-serif-condensed",Typeface.NORMAL);case 6:return Typeface.create("sans-serif-rounded",Typeface.NORMAL);case 8:case 10:return Typeface.MONOSPACE;case 9:case 13:case 18:return Typeface.create("sans-serif-light",Typeface.NORMAL);default:return Typeface.create("sans-serif-medium",Typeface.NORMAL);}}
    private void addCatalogSection(LinearLayout root,String title,String detail){TextView heading=new TextView(this);heading.setText(title);heading.setTextSize(11);heading.setTextColor(DataStore.accent(this));heading.setLetterSpacing(.13f);heading.setTypeface(null,Typeface.BOLD);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(16);root.addView(heading,hp);TextView sub=new TextView(this);sub.setText(detail);sub.setTextSize(12);sub.setTextColor(DataStore.dark(this)?0xffa0b2ac:0xff5d7069);LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(-1,-2);sp.topMargin=dp(2);root.addView(sub,sp);}
    private void pin(int i){Class<?>[] extra=WidgetVariants.extras();Class<?>[] providers=new Class<?>[3+extra.length];providers[0]=ClockWidgetProvider.class;providers[1]=DateWidgetProvider.class;providers[2]=NextAlarmWidgetProvider.class;for(int n=0;n<extra.length;n++)providers[n+3]=extra[n];if(Build.VERSION.SDK_INT>=26){AppWidgetManager manager=AppWidgetManager.getInstance(this);if(manager.isRequestPinAppWidgetSupported()){try{manager.requestPinAppWidget(new ComponentName(this,providers[PROVIDER_INDEX[i]]),null,null);return;}catch(Exception ignored){}}}ToastHelper.show(this,"On your launcher, long-press an empty home-screen area → Widgets → TicTic.",Toast.LENGTH_LONG);}
}
