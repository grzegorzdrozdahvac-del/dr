package pl.hydrodrop.app;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.os.*;
import android.view.View;
import android.widget.RemoteViews;
public class WaterWidget extends AppWidgetProvider {
    static int activeReaction=0;
    static final int[] BUBBLES={R.id.bubble0,R.id.bubble1,R.id.bubble2,R.id.bubble3,R.id.bubble4,R.id.bubble5,R.id.bubble6,R.id.bubble7,R.id.bubble8,R.id.bubble9,R.id.bubble10,R.id.bubble11};
    static PendingIntent action(Context c,int id,String type) {
        return PendingIntent.getBroadcast(c,id,new Intent(c,WaterWidget.class).setAction("pl.hydrodrop.app."+type),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT);
    }
    static void refresh(Context c) { renderAll(c,1f,false); }
    static void renderAll(Context c,float frame,boolean blink) { renderAll(c,frame,blink,-1f); }
    static void renderAll(Context c,float frame,boolean blink,float start) {
        AppWidgetManager m=AppWidgetManager.getInstance(c);
        for(int id:m.getAppWidgetIds(new ComponentName(c,WaterWidget.class))) update(c,m,id,frame,blink,start);
    }
    static void update(Context c,AppWidgetManager m,int id,float frame,boolean blink) {update(c,m,id,frame,blink,-1f);}
    static void update(Context c,AppWidgetManager m,int id,float frame,boolean blink,float start) {
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.water_widget);
        Bundle o=m.getAppWidgetOptions(id);
        int width=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH,250), height=o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT,240);
        boolean small=width<170||height<150, large=width>=250&&height>=200;
        int ml=ReminderReceiver.total(c), goal=ReminderReceiver.goal(c);
        float p=Math.min(1f,ml/(float)goal);
        float displayed=start<0?p:start+(p-start)*frame;
        v.setImageViewBitmap(R.id.art,PremiumArt.draw(c,displayed,ml,goal,frame,blink,SoundProfiles.theme(c),start<0?0:activeReaction));
        boolean idle=start<0||frame>=1f;
        v.setViewVisibility(R.id.bubble_loop,idle&&displayed>0?View.VISIBLE:View.GONE);
        if(idle&&displayed>0){for(int j=0;j<BUBBLES.length;j++)v.setImageViewBitmap(BUBBLES[j],PremiumArt.bubbles(displayed,j/(float)BUBBLES.length));}
        v.setTextViewText(R.id.amount,small?ml+" ml":ml+" / "+goal+" ml  ·  "+Math.round(p*100)+"%");
        v.setTextViewText(R.id.mood,p>=1?"Cel osiągnięty!":p>=.9?"Jeszcze trochę!":p>=.75?"Już blisko celu!":p>=.5?"Coraz lepiej!":p>=.25?"Łyk po łyku!":"Ale tu sucho!");
        v.setProgressBar(R.id.widget_progress,100,Math.round(p*100),false);
        v.setViewVisibility(R.id.widget_progress,View.GONE);
        v.setViewVisibility(R.id.brand,View.GONE);
        v.setViewVisibility(R.id.mood,View.GONE);v.setViewVisibility(R.id.amount,View.GONE);
        v.setViewVisibility(R.id.add100,View.VISIBLE);
        v.setViewVisibility(R.id.add500,View.GONE);
        v.setViewVisibility(R.id.snooze,small?View.GONE:View.VISIBLE);
        v.setOnClickPendingIntent(R.id.art_container,PendingIntent.getActivity(c,15,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        v.setOnClickPendingIntent(R.id.add100,action(c,31,"W100"));
        v.setOnClickPendingIntent(R.id.add,action(c,32,"W250"));
        v.setOnClickPendingIntent(R.id.add500,action(c,33,"W500"));
        v.setOnClickPendingIntent(R.id.snooze,action(c,34,"WSNOOZE"));
        v.setOnClickPendingIntent(R.id.amount,PendingIntent.getActivity(c,15,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        m.updateAppWidget(id,v);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) { for(int id:ids) update(c,m,id,1f,false); }
    @Override public void onAppWidgetOptionsChanged(Context c,AppWidgetManager m,int id,Bundle options) { update(c,m,id,1f,false); }
    @Override public void onReceive(Context c,Intent i) {
        super.onReceive(c,i);
        String a=i.getAction();
        if(a==null||!a.startsWith("pl.hydrodrop.app.W")) return;
        if(a.endsWith("WSNOOZE")) { ReminderReceiver.snooze(c,15); return; }
        float start=Math.min(1f,ReminderReceiver.total(c)/(float)ReminderReceiver.goal(c));
        if(a.endsWith("W100")) ReminderReceiver.record(c,100);
        else if(a.endsWith("W250")) ReminderReceiver.record(c,250);
        else if(a.endsWith("W500")) ReminderReceiver.record(c,500);
        else if(!a.endsWith("WAKE")) return;
        if(!a.endsWith("WAKE")&&c.getSharedPreferences("hydro",0).getBoolean("drink_fx",true)){try{android.media.MediaPlayer player=android.media.MediaPlayer.create(c,R.raw.slurp);if(player!=null){player.setOnCompletionListener(mp->mp.release());player.start();}}catch(Exception ignored){}}
        android.content.SharedPreferences prefs=c.getSharedPreferences("hydro",0);
        int mode=prefs.getInt("fun_mode",1),freq=prefs.getInt("fun_frequency",1);java.util.Random rng=new java.util.Random();activeReaction=0;
        if(mode>0&&!a.endsWith("WAKE")){if(start<1&&ReminderReceiver.total(c)>=ReminderReceiver.goal(c))activeReaction=2;else if(rng.nextFloat()<new float[]{.22f,.43f,.70f}[Math.max(0,Math.min(2,freq))]){activeReaction=1;if(mode==2&&rng.nextFloat()<.35f){if(prefs.getBoolean("fx_splash",true))activeReaction=3;if(rng.nextBoolean()&&prefs.getBoolean("fx_crack",true))activeReaction=4;}}}
        final PendingResult result=goAsync();
        Handler h=new Handler(Looper.getMainLooper());
        Context app=c.getApplicationContext();
        renderAll(app,0f,true,start);
        for(int j=1;j<=7;j++){final float f=j/8f;h.postDelayed(()->renderAll(app,f,false,start),j*(activeReaction==0?85L:145L));}
        h.postDelayed(()->{try {activeReaction=0;renderAll(app,1f,false);} finally {result.finish();}},activeReaction==0?720:1200);
    }
}