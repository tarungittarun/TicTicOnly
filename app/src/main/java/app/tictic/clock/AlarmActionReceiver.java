package app.tictic.clock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.net.Uri;
import android.os.Build;
import org.json.JSONArray;
import org.json.JSONObject;

/** Handles notification buttons and keeps the ringing surface in sync. */
public final class AlarmActionReceiver extends BroadcastReceiver {
    static final String ACTION_SNOOZE="app.tictic.clock.action.SNOOZE";
    static final String ACTION_DISMISS="app.tictic.clock.action.DISMISS";
    static final String ACTION_DISMISS_PRE="app.tictic.clock.action.DISMISS_PRE";
    static final String ACTION_HIDE_PRE="app.tictic.clock.action.HIDE_PRE";
    static final String ACTION_DISABLE="app.tictic.clock.action.DISABLE";
    static final String ACTION_FINISH="app.tictic.clock.action.FINISH_RINGING_UI";
    private static final String SNOOZE_PREFIX="alarm_snooze_";

    static PendingIntent pending(Context context,String action,long id,int offset){
        Intent intent=new Intent(context,AlarmActionReceiver.class).setAction(action)
                .setData(Uri.parse("tictic://alarm-action/"+id+"/"+offset)).putExtra("alarm_id",id);
        int flags=PendingIntent.FLAG_UPDATE_CURRENT;
        if(Build.VERSION.SDK_INT>=23)flags|=PendingIntent.FLAG_IMMUTABLE;
        return PendingIntent.getBroadcast(context,510000+(int)(id%40000)*4+offset,intent,flags);
    }

    static long snoozeUntil(Context c,long id){return DataStore.prefs(c).getLong(SNOOZE_PREFIX+id,0);}
    static void clearSnooze(Context c,long id){DataStore.prefs(c).edit().remove(SNOOZE_PREFIX+id).apply();}

    @Override public void onReceive(Context context,Intent intent){
        if(intent==null)return;
        long id=intent.getLongExtra("alarm_id",0);
        if(ACTION_SNOOZE.equals(intent.getAction()))snooze(context,id);
        else if(ACTION_DISABLE.equals(intent.getAction()))disable(context,id);
        else if(ACTION_DISMISS.equals(intent.getAction()))dismiss(context,id);
        else if(ACTION_DISMISS_PRE.equals(intent.getAction()))skipOccurrence(context,id);
        else if(ACTION_HIDE_PRE.equals(intent.getAction()))PreAlarmReceiver.cancelNotification(context,id);
    }

    static void snooze(Context c,long id){
        JSONObject alarm=DataStore.find(c,"alarms",id);
        int minutes=alarm==null?9:Math.max(1,alarm.optInt("snooze",9));
        long until=System.currentTimeMillis()+minutes*60_000L;
        DataStore.prefs(c).edit().putLong(SNOOZE_PREFIX+id,until).apply();
        AlarmScheduler.scheduleSnooze(c,id,until);
        String label=alarm==null?"Alarm":alarm.optString("label","Alarm");
        stopAndNotify(c,id);
        DataStore.log(c,"Alarm","Snoozed",label+" · "+minutes+" min");
        finishRingingUi(c,id);
    }

    static void dismiss(Context c,long id){
        JSONObject alarm=DataStore.find(c,"alarms",id);
        clearSnooze(c,id);
        String label=alarm==null?"Alarm":alarm.optString("label","Alarm");
        stopAndNotify(c,id);
        DataStore.log(c,"Alarm","Stopped",label);
        finishRingingUi(c,id);
    }

    static String skipOccurrence(Context c,long id){
        JSONArray alarms=DataStore.array(c,"alarms");
        JSONObject selected=null;
        String skippedKey=null;
        long now=System.currentTimeMillis();
        for(int i=0;i<alarms.length();i++){
            JSONObject alarm=alarms.optJSONObject(i);
            if(alarm==null||alarm.optLong("id")!=id)continue;
            selected=alarm;
            int days=alarm.optInt("days",0);
            if(days==0){
                try{alarm.put("enabled",false);}catch(Exception ignored){}
            }else{
                long nextAt=DataStore.nextOccurrence(alarm,now);
                skippedKey=DataStore.dateKey(nextAt);
                JSONArray cleaned=DataStore.activeSkippedDates(alarm,now);
                if(!DataStore.isDateSkipped(alarm,skippedKey)) cleaned.put(skippedKey);
                try{alarm.put("skipped",cleaned);}catch(Exception ignored){}
            }
            try{alarms.put(i,alarm);}catch(Exception ignored){}
            break;
        }
        DataStore.putArray(c,"alarms",alarms);
        clearSnooze(c,id);
        AlarmScheduler.cancel(c,id);
        if(selected!=null&&selected.optBoolean("enabled",true)) AlarmScheduler.schedule(c,selected);
        stopAndNotify(c,id);
        PreAlarmReceiver.cancelNotification(c,id);
        if(selected!=null) DataStore.log(c,"Alarm","Skipped occurrence",selected.optString("label","Alarm")+(skippedKey==null?"":" · "+DataStore.formatDateKey(skippedKey)));
        WidgetEngine.refreshAll(c);
        finishRingingUi(c,id);
        return skippedKey;
    }

    static boolean skipDate(Context c,long id,String dateKey){
        if(dateKey==null||dateKey.isEmpty()) return false;
        JSONArray alarms=DataStore.array(c,"alarms");
        JSONObject selected=null;
        long now=System.currentTimeMillis();
        for(int i=0;i<alarms.length();i++){
            JSONObject alarm=alarms.optJSONObject(i);
            if(alarm==null||alarm.optLong("id")!=id)continue;
            selected=alarm;
            JSONArray cleaned=DataStore.activeSkippedDates(alarm,now);
            boolean exists=false;
            for(int s=0;s<cleaned.length();s++) if(dateKey.equals(cleaned.optString(s))){exists=true;break;}
            if(!exists) cleaned.put(dateKey);
            try{alarm.put("skipped",cleaned);alarms.put(i,alarm);}catch(Exception ignored){}
            break;
        }
        if(selected==null) return false;
        DataStore.putArray(c,"alarms",alarms);
        AlarmScheduler.cancel(c,id);
        if(selected.optBoolean("enabled",true)) AlarmScheduler.schedule(c,selected);
        PreAlarmReceiver.cancelNotification(c,id);
        DataStore.log(c,"Alarm","Skipped date",selected.optString("label","Alarm")+" · "+DataStore.formatDateKey(dateKey));
        WidgetEngine.refreshAll(c);
        return true;
    }

    static boolean unskipDate(Context c,long id,String dateKey){
        if(dateKey==null||dateKey.isEmpty()) return false;
        JSONArray alarms=DataStore.array(c,"alarms");
        JSONObject selected=null;
        long now=System.currentTimeMillis();
        for(int i=0;i<alarms.length();i++){
            JSONObject alarm=alarms.optJSONObject(i);
            if(alarm==null||alarm.optLong("id")!=id)continue;
            selected=alarm;
            JSONArray active=DataStore.activeSkippedDates(alarm,now),kept=new JSONArray();
            for(int s=0;s<active.length();s++){String k=active.optString(s,"");if(!dateKey.equals(k))kept.put(k);}
            try{alarm.put("skipped",kept);alarms.put(i,alarm);}catch(Exception ignored){}
            break;
        }
        if(selected==null) return false;
        DataStore.putArray(c,"alarms",alarms);
        AlarmScheduler.cancel(c,id);
        if(selected.optBoolean("enabled",true)) AlarmScheduler.schedule(c,selected);
        DataStore.log(c,"Alarm","Restored skipped date",selected.optString("label","Alarm")+" · "+DataStore.formatDateKey(dateKey));
        WidgetEngine.refreshAll(c);
        return true;
    }

    static void disable(Context c,long id){
        JSONArray alarms=DataStore.array(c,"alarms"),updated=new JSONArray();
        JSONObject selected=null;
        for(int i=0;i<alarms.length();i++){
            JSONObject alarm=alarms.optJSONObject(i);
            if(alarm==null)continue;
            if(alarm.optLong("id")==id){selected=alarm;try{alarm.put("enabled",false);}catch(Exception ignored){}}
            updated.put(alarm);
        }
        DataStore.putArray(c,"alarms",updated);
        clearSnooze(c,id);
        AlarmScheduler.cancel(c,id);
        stopAndNotify(c,id);
        DataStore.log(c,"Alarm","Alarm disabled",selected==null?"Upcoming alarm":"Upcoming · "+selected.optString("label","Alarm"));
        WidgetEngine.refreshAll(c);
        finishRingingUi(c,id);
    }

    private static void stopAndNotify(Context c,long id){
        AlarmSoundService.stop(c);
        NotificationManager manager=(NotificationManager)c.getSystemService(Context.NOTIFICATION_SERVICE);
        if(manager!=null){manager.cancel(AlarmSoundService.NOTIFICATION);manager.cancel(PreAlarmReceiver.notificationId(id));}
    }

    private static void finishRingingUi(Context c,long id){
        try{c.sendBroadcast(new Intent(ACTION_FINISH).putExtra("alarm_id",id).setPackage(c.getPackageName()));}catch(Exception ignored){}
    }
}
