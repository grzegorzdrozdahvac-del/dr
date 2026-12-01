package pl.hydrodrop.app;

import android.app.*;
import android.content.*;
import android.media.AudioAttributes;
import android.media.RingtoneManager;
import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Build;
import java.util.Calendar;

public class ReminderReceiver extends BroadcastReceiver {
    
    private static final String ALARM="pl.hydrodrop.app.REMIND";
    private static SharedPreferences prefs(Context c) { return c.getSharedPreferences("hydro",Context.MODE_PRIVATE); }
    private static PendingIntent alarm(Context c) { return PendingIntent.getBroadcast(c,10,new Intent(c,ReminderReceiver.class).setAction(ALARM),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE); }
    static boolean quiet(Context c,Calendar t) {
        int a=prefs(c).getInt("start",1320),b=prefs(c).getInt("end",420),m=t.get(Calendar.HOUR_OF_DAY)*60+t.get(Calendar.MINUTE);
        return a!=b && (a<b ? m>=a&&m<b : m>=a||m<b);
    }
    static String day() { return new java.text.SimpleDateFormat("yyyy-MM-dd",java.util.Locale.ROOT).format(new java.util.Date()); }
    static int total(Context c) { return day().equals(prefs(c).getString("day","")) ? prefs(c).getInt("total",0) : 0; }
    static int goal(Context c) { return Math.max(100,prefs(c).getInt("goal",2000)); }
    static void drink(Context c) { drink(c,250); }
    static void drink(Context c,int ml) { record(c,ml); WaterWidget.refresh(c); }
    static void record(Context c,int ml){prefs(c).edit().putString("day",day()).putInt("total",Math.max(0,total(c)+ml)).apply();}
    static void snooze(Context c,int minutes) { schedule(c,minutes); }
    static void schedule(Context c) { schedule(c,prefs(c).getInt("interval",120)); }
    static void schedule(Context c,int minutes) {
        AlarmManager am=c.getSystemService(AlarmManager.class); PendingIntent pi=alarm(c); am.cancel(pi);
        if(!prefs(c).getBoolean("enabled",false)) return;
        Calendar next=Calendar.getInstance(); next.add(Calendar.MINUTE,minutes);
        if(quiet(c,next)) {
            int b=prefs(c).getInt("end",420);
            long original=next.getTimeInMillis();
            next.set(Calendar.HOUR_OF_DAY,b/60); next.set(Calendar.MINUTE,b%60); next.set(Calendar.SECOND,0); next.set(Calendar.MILLISECOND,0);
            if(next.getTimeInMillis()<original) next.add(Calendar.DAY_OF_YEAR,1);
        }
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP,next.getTimeInMillis(),pi);
    }
    static void channel(Context c) {
        NotificationChannel n=new NotificationChannel(SoundProfiles.channel(c),"HydroDrop • "+SoundProfiles.NAMES[SoundProfiles.selected(c)]+(SoundProfiles.vibrate(c)?" • wibracje":""),NotificationManager.IMPORTANCE_HIGH);
        n.setSound(SoundProfiles.uri(c,SoundProfiles.selected(c)),new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).build());
        if(SoundProfiles.vibrate(c)) n.setVibrationPattern(new long[]{0,90,80,90}); n.enableVibration(SoundProfiles.vibrate(c));
        c.getSystemService(NotificationManager.class).createNotificationChannel(n);
    }
    static void notifyWater(Context c) {
        if(Build.VERSION.SDK_INT>=33 && c.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) return;
        channel(c);
        PendingIntent open=PendingIntent.getActivity(c,11,new Intent(c,MainActivity.class),PendingIntent.FLAG_UPDATE_CURRENT|PendingIntent.FLAG_IMMUTABLE);
        Notification n=new Notification.Builder(c,SoundProfiles.channel(c)).setSmallIcon(android.R.drawable.ic_dialog_info).setContentTitle("💧 Czas na wodę!").setContentText("Twój wewnętrzny kaktus prosi o łyk.").setContentIntent(open).setAutoCancel(true)
            .addAction(new Notification.Action.Builder(null,"Wypiłem 250 ml",PendingIntent.getBroadcast(c,12,new Intent(c,ReminderReceiver.class).setAction("pl.hydrodrop.app.DRINK"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).build())
            .addAction(new Notification.Action.Builder(null,"Za 15 min",PendingIntent.getBroadcast(c,13,new Intent(c,ReminderReceiver.class).setAction("pl.hydrodrop.app.SNOOZE"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT)).build()).build();
        c.getSystemService(NotificationManager.class).notify(100,n);
    }
    @Override public void onReceive(Context c,Intent i) {
        if("pl.hydrodrop.app.DRINK".equals(i.getAction())) { drink(c); c.getSystemService(NotificationManager.class).cancel(100); return; }
        if("pl.hydrodrop.app.SNOOZE".equals(i.getAction())) { snooze(c,15); c.getSystemService(NotificationManager.class).cancel(100); return; }
        if(ALARM.equals(i.getAction()) && prefs(c).getBoolean("enabled",false) && !quiet(c,Calendar.getInstance())) notifyWater(c);
        schedule(c);
        WaterWidget.refresh(c);
    }
}
