package pl.hydrodrop.app;

import android.Manifest;
import android.app.Activity;
import android.os.Bundle;
import android.os.Build;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.text.InputType;
import android.widget.*;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {
    private EditText interval, start, end, goal;
    private Switch enabled;
    private TextView status, count;
    private ImageView hero;
    private ProgressBar progress;
    private android.animation.ValueAnimator waterAnimator;
    private float displayedLevel=0f;
    private Spinner sound, theme;
    private Switch vibrations;
    private android.media.MediaPlayer previewPlayer;
    private SharedPreferences prefs;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("hydro", MODE_PRIVATE);
        ReminderReceiver.channel(this);
        ScrollView scroll = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = (int)(24 * getResources().getDisplayMetrics().density);
        layout.setPadding(pad,pad*2,pad,pad);
        layout.setBackground(new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{0xFF142E49,0xFF07111F}));
        scroll.setFillViewport(true); scroll.addView(layout);
        setContentView(scroll);
        TextView title = new TextView(this);
        title.setText("💧 HydroDrop"); title.setTextSize(32);
        title.setTextColor(Color.WHITE); layout.addView(title);
        label(layout,"Mały łyk. Wielka sprawa."); title.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        LinearLayout dashboard=panel(layout,"DZISIAJ • TWOJA SZKLANKA");
        hero=new ImageView(this); hero.setScaleType(ImageView.ScaleType.FIT_CENTER);
        dashboard.addView(hero,new LinearLayout.LayoutParams(-1,dp(210)));
        count=new TextView(this); count.setTextColor(0xFF75D9FF); count.setTextSize(25); count.setGravity(17); dashboard.addView(count);
        progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal); progress.setMax(100);
        progress.setProgressTintList(android.content.res.ColorStateList.valueOf(0xFF36E4F2)); dashboard.addView(progress,new LinearLayout.LayoutParams(-1,dp(12)));
        LinearLayout doses=new LinearLayout(this); dashboard.addView(doses);
        for(int ml:new int[]{100,250,500}){Button b=button("+"+ml+" ml"); doses.addView(b,new LinearLayout.LayoutParams(0,dp(48),1)); b.setOnClickListener(v->{ReminderReceiver.drink(this,ml); refreshDashboard(true);});}
        refreshDashboard();
        LinearLayout settings=panel(layout,"◷  PRZYPOMNIENIA");
        interval = field(settings,"Interwał (minuty)",String.valueOf(prefs.getInt("interval",120)));
        interval.setInputType(InputType.TYPE_CLASS_NUMBER);
        goal = field(settings,"Twój cel dzienny (ml)",String.valueOf(ReminderReceiver.goal(this))); goal.setInputType(InputType.TYPE_CLASS_NUMBER);
        LinearLayout night=panel(layout,"☾  CISZA NOCNA");
        start = field(night,"Cisza od (HH:mm)",format(prefs.getInt("start",1320)));
        end = field(night,"Cisza do (HH:mm)",format(prefs.getInt("end",420)));
        enabled = new Switch(this); enabled.setText("Przypomnienia aktywne");
        enabled.setTextColor(Color.WHITE); enabled.setChecked(prefs.getBoolean("enabled",false)); settings.addView(enabled); enabled.setThumbTintList(android.content.res.ColorStateList.valueOf(0xFF6CEBFF));
        Button save = button("Zapisz ustawienia"); layout.addView(save);
        LinearLayout tools=panel(layout,"♫  WIDGET I DŹWIĘK");
        Button widget = button("Dodaj widget do pulpitu"); tools.addView(widget);
        widget.setOnClickListener(v -> { android.appwidget.AppWidgetManager manager=android.appwidget.AppWidgetManager.getInstance(this); if(manager.isRequestPinAppWidgetSupported()) manager.requestPinAppWidget(new android.content.ComponentName(this,WaterWidget.class),null,null); else Toast.makeText(this,"Przytrzymaj pulpit i wybierz Widgety → HydroDrop",Toast.LENGTH_LONG).show(); });
        LinearLayout audio=panel(layout,"♫  STUDIO DŹWIĘKU");
        label(audio,"Wybierz brzmienie przypomnień");
        sound=choice(audio,SoundProfiles.NAMES,SoundProfiles.selected(this));
        vibrations=new Switch(this); vibrations.setText("Wibracje"); vibrations.setTextColor(Color.WHITE); vibrations.setChecked(SoundProfiles.vibrate(this)); audio.addView(vibrations);
        Button preview=button("▶  Odsłuchaj wybrany dźwięk");audio.addView(preview);preview.setOnClickListener(v->previewSound());
        Button applySound=button("Zastosuj dźwięk");audio.addView(applySound);applySound.setOnClickListener(v->{saveSound();Toast.makeText(this,"Zapisano dźwięk",Toast.LENGTH_SHORT).show();});
        Button test = button("Test powiadomienia"); audio.addView(test);
        LinearLayout appearance=panel(layout,"WYGLĄD • STYL WIDŻETU");
        theme=choice(appearance,new String[]{"Ocean • błękit i granat","Lagoon • turkus i zieleń","Galaxy • fiolet i błękit"},SoundProfiles.theme(this));
        theme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){prefs.edit().putInt("art_theme",pos).apply();refreshDashboard();WaterWidget.refresh(MainActivity.this);}public void onNothingSelected(AdapterView<?> p){}});
        Button undo=button("Cofnij 100 ml");appearance.addView(undo);undo.setOnClickListener(v->{ReminderReceiver.drink(this,-100);refreshDashboard(true);});
        LinearLayout snoozes=panel(layout,"ODŁÓŻ PRZYPOMNIENIE");
        for(int minutes : new int[]{5,15,30}) {
            Button snooze=button("Odłóż o "+minutes+" min"); snoozes.addView(snooze);
            snooze.setOnClickListener(v -> { ReminderReceiver.snooze(this,minutes); Toast.makeText(this,"Odroczono (jeśli aktywne)",Toast.LENGTH_SHORT).show(); });
        }
        status = new TextView(this); status.setTextColor(0xFF75D9FF); layout.addView(status);
        save.setOnClickListener(v -> save());
        test.setOnClickListener(v -> { saveSound(); if (permission()) ReminderReceiver.notifyWater(this); });
        status.setText("Zapisz ustawienia, aby rozpocząć.");
    }
    private Spinner choice(LinearLayout l,String[] labels,int selected){Spinner s=new Spinner(this);ArrayAdapter<String> a=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,labels);a.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);s.setAdapter(a);s.setSelection(selected);s.setBackground(rounded(0xFF112D43,0xFF092035,0xFF399AB3));s.setPadding(dp(12),0,dp(8),0);l.addView(s,new LinearLayout.LayoutParams(-1,dp(52)));return s;}
    private void saveSound(){if(sound==null)return;prefs.edit().putInt("sound",sound.getSelectedItemPosition()).putBoolean("vibrate",vibrations.isChecked()).apply();ReminderReceiver.channel(this);}
    private void stopPreview(){if(previewPlayer!=null){previewPlayer.release();previewPlayer=null;}}
    private void previewSound(){stopPreview();int i=sound.getSelectedItemPosition();if(i==7){android.os.Vibrator v=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator())v.vibrate(android.os.VibrationEffect.createOneShot(180,android.os.VibrationEffect.DEFAULT_AMPLITUDE));return;}try{previewPlayer=android.media.MediaPlayer.create(this,SoundProfiles.uri(this,i));if(previewPlayer!=null){previewPlayer.setOnCompletionListener(p->stopPreview());previewPlayer.start();}}catch(Exception e){stopPreview();Toast.makeText(this,"Nie można odtworzyć dźwięku",Toast.LENGTH_SHORT).show();}}
    @Override protected void onStop(){super.onStop();stopPreview();}
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private android.graphics.drawable.GradientDrawable rounded(int a,int b,int stroke){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{a,b}); d.setCornerRadius(dp(18)); d.setStroke(dp(1),stroke); return d;}
    private LinearLayout panel(LinearLayout parent,String name){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(14),dp(14),dp(14),dp(14));l.setBackground(rounded(0xFF173650,0xFF0B1C30,0xFF315F80)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(14),0,0);parent.addView(l,lp);label(l,name);return l;}
    private Button button(String text){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(0xFFBDF5FF);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x6655DFFF),rounded(0xFF285878,0xFF10283E,0xFF3B86A8),null));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(dp(2),dp(5),dp(2),dp(5));b.setLayoutParams(lp);return b;}
    private void refreshDashboard(){refreshDashboard(false);}
    private void refreshDashboard(boolean animate){if(hero==null)return;int ml=ReminderReceiver.total(this),g=ReminderReceiver.goal(this);float target=Math.min(1f,ml/(float)g);
        count.setText(ml+" / "+g+" ml  ·  "+Math.round(target*100)+"%");
        if(waterAnimator!=null)waterAnimator.cancel();
        if(!animate){displayedLevel=target;hero.setImageBitmap(WidgetArt.draw(target,false,1f,false,SoundProfiles.theme(this)));progress.setProgress(Math.round(target*100));return;}
        waterAnimator=android.animation.ValueAnimator.ofFloat(displayedLevel,target);waterAnimator.setDuration(650);
        waterAnimator.addUpdateListener(v->{displayedLevel=(float)v.getAnimatedValue();hero.setImageBitmap(WidgetArt.draw(displayedLevel,false,v.getAnimatedFraction(),false,SoundProfiles.theme(this)));progress.setProgress(Math.round(displayedLevel*100));});waterAnimator.start();
    }
    @Override protected void onResume(){super.onResume();refreshDashboard();}
    private void label(LinearLayout l,String s) { TextView t=new TextView(this); t.setText(s); t.setTextColor(0xFFB4DBF4); t.setTextSize(16); l.addView(t); }
    private EditText field(LinearLayout l,String label,String value) { label(l,label); EditText e=new EditText(this); e.setSingleLine(true); e.setTextColor(Color.WHITE); e.setText(value); e.setPadding(dp(12),dp(9),dp(12),dp(9)); e.setBackground(rounded(0xFF071828,0xFF122C40,0xFF37617A)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(0,dp(4),0,dp(12));l.addView(e,lp); return e; }
    private String format(int m) { return String.format(Locale.ROOT,"%02d:%02d",m/60,m%60); }
    private int parse(String s) { if(!s.matches("[0-9]{2}:[0-9]{2}")) throw new IllegalArgumentException(); int h=Integer.parseInt(s.substring(0,2)),m=Integer.parseInt(s.substring(3)); if(h>23||m>59) throw new IllegalArgumentException(); return h*60+m; }
    private boolean permission() { if(Build.VERSION.SDK_INT>=33 && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED) { requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS},1); return false; } return true; }
    private void save() { try {
        int n=Integer.parseInt(interval.getText().toString().trim()); if(n<1||n>1440) throw new IllegalArgumentException();
        int g=Integer.parseInt(goal.getText().toString().trim()); if(g<100||g>10000) throw new IllegalArgumentException();
        int a=parse(start.getText().toString().trim()),b=parse(end.getText().toString().trim());
        prefs.edit().putInt("goal",g).putInt("interval",n).putInt("start",a).putInt("end",b).putBoolean("enabled",enabled.isChecked()).apply();
        saveSound(); ReminderReceiver.schedule(this); WaterWidget.refresh(this); refreshDashboard(); status.setText(enabled.isChecked()?"Aktywne: co "+n+" min":"Przypomnienia wyłączone");
        if(enabled.isChecked()) permission();
    } catch(IllegalArgumentException ex) { status.setText("Podaj 1–1440 minut, cel 100–10000 ml i poprawne godziny HH:mm."); } }
    @Override public void onRequestPermissionsResult(int r,String[] p,int[] g) { super.onRequestPermissionsResult(r,p,g); if(r==1) status.setText(g.length>0&&g[0]==PackageManager.PERMISSION_GRANTED?"Powiadomienia dozwolone. Możesz wykonać test.":"Brak zgody na powiadomienia. Zmień ją w ustawieniach Androida."); }
}
