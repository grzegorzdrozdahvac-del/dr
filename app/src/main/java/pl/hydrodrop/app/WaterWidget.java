package pl.hydrodrop.app;
import android.app.*;
import android.appwidget.*;
import android.content.*;
import android.widget.RemoteViews;
public class WaterWidget extends AppWidgetProvider {
    static void refresh(Context c) { AppWidgetManager m=AppWidgetManager.getInstance(c); for(int id:m.getAppWidgetIds(new ComponentName(c,WaterWidget.class))) update(c,m,id); }
    static void update(Context c,AppWidgetManager m,int id) {
        RemoteViews v=new RemoteViews(c.getPackageName(),R.layout.water_widget);
        int ml=ReminderReceiver.total(c);
        v.setTextViewText(R.id.amount,ml+" ml");
        v.setTextViewText(R.id.mood,ml==0?"💧 Kaktus czeka!":ml<1000?"💧 Łyk po łyku!":"💧 Dobra robota!");
        v.setOnClickPendingIntent(R.id.snooze,PendingIntent.getBroadcast(c,16,new Intent(c,ReminderReceiver.class).setAction("pl.hydrodrop.app.SNOOZE"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        v.setOnClickPendingIntent(R.id.add,PendingIntent.getBroadcast(c,14,new Intent(c,ReminderReceiver.class).setAction("pl.hydrodrop.app.DRINK"),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        v.setOnClickPendingIntent(R.id.amount,PendingIntent.getActivity(c,15,new Intent(c,MainActivity.class),PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_UPDATE_CURRENT));
        m.updateAppWidget(id,v);
    }
    @Override public void onUpdate(Context c,AppWidgetManager m,int[] ids) { for(int id:ids) update(c,m,id); }
}