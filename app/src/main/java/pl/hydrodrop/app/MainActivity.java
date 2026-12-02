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
    private android.webkit.WebView scene;
    private Switch effects;
    private static final int PICK_AUDIO=160;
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
        scene=new android.webkit.WebView(this);
        scene.setBackgroundColor(0xFF08182C);scene.setVerticalScrollBarEnabled(false);scene.setHorizontalScrollBarEnabled(false);
        android.webkit.WebSettings web=scene.getSettings();web.setJavaScriptEnabled(true);web.setAllowFileAccess(false);web.setAllowContentAccess(false);web.setBlockNetworkLoads(true);
        scene.addJavascriptInterface(new HydroBridge(),"NativeHydro");
        scene.setWebViewClient(new android.webkit.WebViewClient(){@Override public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest req){return true;}});
        int sceneWidth=getResources().getDisplayMetrics().widthPixels-pad*2;
        layout.addView(scene,new LinearLayout.LayoutParams(-1,Math.round(sceneWidth*503f/494f)));
        scene.loadUrl("file:///android_asset/hydro.html");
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
        Button importSound=button("Wgraj własny dźwięk (MP3 / WAV / OGG)");audio.addView(importSound);importSound.setOnClickListener(v->{android.content.Intent i=new android.content.Intent(android.content.Intent.ACTION_OPEN_DOCUMENT);i.setType("audio/*");i.addCategory(android.content.Intent.CATEGORY_OPENABLE);i.addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION|android.content.Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_AUDIO);});
        Button applySound=button("Zastosuj dźwięk");audio.addView(applySound);applySound.setOnClickListener(v->{saveSound();Toast.makeText(this,"Zapisano dźwięk",Toast.LENGTH_SHORT).show();});
        Button test = button("Test powiadomienia"); audio.addView(test);
        LinearLayout appearance=panel(layout,"WYGLĄD • STYL WIDŻETU");
        theme=choice(appearance,new String[]{"Ocean • błękit i granat","Lagoon • turkus i zieleń","Galaxy • fiolet i błękit"},SoundProfiles.theme(this));
        theme.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){prefs.edit().putInt("art_theme",pos).apply();refreshDashboard();WaterWidget.refresh(MainActivity.this);}public void onNothingSelected(AdapterView<?> p){}});
        effects=new Switch(this);effects.setText("Dźwięk picia po dolewce");effects.setTextColor(Color.WHITE);effects.setChecked(prefs.getBoolean("drink_fx",true));appearance.addView(effects);effects.setOnCheckedChangeListener((b,on)->{prefs.edit().putBoolean("drink_fx",on).apply();refreshDashboard();});
        LinearLayout animations=panel(layout,"✦  ANIMACJE POSTACI");
        label(animations,"Tryb zabawy");
        label(animations,"Fun i Crazy uruchamiają krótkie reakcje losowo. Na widżecie efekty są uproszczone.");
        Spinner mode=choice(animations,new String[]{"Minimal • spokojnie","Fun • zabawne reakcje","Crazy • niespodzianki"},prefs.getInt("fun_mode",1));
        label(animations,"Częstotliwość");
        Spinner frequency=choice(animations,new String[]{"Rzadko","Normalnie","Często"},prefs.getInt("fun_frequency",1));
        for(String[] pair:new String[][]{{"fx_splash","Zachlapanie ekranu"},{"fx_crack","Symulowane pęknięcie"},{"fx_dive","Nurkowanie"}}){Switch sw=new Switch(this);sw.setText(pair[1]);sw.setTextColor(Color.WHITE);sw.setChecked(prefs.getBoolean(pair[0],true));animations.addView(sw);sw.setOnCheckedChangeListener((btn,on)->{prefs.edit().putBoolean(pair[0],on).apply();refreshDashboard();});}
        mode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){prefs.edit().putInt("fun_mode",pos).apply();refreshDashboard();}public void onNothingSelected(AdapterView<?> p){}});
        frequency.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> p,View v,int pos,long id){prefs.edit().putInt("fun_frequency",pos).apply();refreshDashboard();}public void onNothingSelected(AdapterView<?> p){}});
        Button demo=button("▶  Losuj animację – test bez dolewki");animations.addView(demo);demo.setOnClickListener(v->{scroll.smoothScrollTo(0,0);if(scene!=null)scene.postDelayed(()->{if(scene!=null)scene.evaluateJavascript("if(typeof previewReaction==='function')previewReaction()",null);},350);});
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
    private void saveSound(){if(sound==null)return;if(sound.getSelectedItemPosition()==8&&prefs.getString("custom_sound","").isEmpty()){Toast.makeText(this,"Najpierw wybierz plik audio",Toast.LENGTH_SHORT).show();return;}prefs.edit().putInt("sound",sound.getSelectedItemPosition()).putBoolean("vibrate",vibrations.isChecked()).apply();ReminderReceiver.channel(this);}
    private void stopPreview(){if(previewPlayer!=null){previewPlayer.release();previewPlayer=null;}}
    private void previewSound(){stopPreview();int i=sound.getSelectedItemPosition();if(i==8&&prefs.getString("custom_sound","").isEmpty()){Toast.makeText(this,"Najpierw wybierz plik audio",Toast.LENGTH_SHORT).show();return;}if(i==7){android.os.Vibrator v=(android.os.Vibrator)getSystemService(VIBRATOR_SERVICE);if(v!=null&&v.hasVibrator())v.vibrate(android.os.VibrationEffect.createOneShot(180,android.os.VibrationEffect.DEFAULT_AMPLITUDE));return;}try{previewPlayer=android.media.MediaPlayer.create(this,SoundProfiles.uri(this,i));if(previewPlayer!=null){previewPlayer.setOnCompletionListener(p->stopPreview());previewPlayer.start();}}catch(Exception e){stopPreview();Toast.makeText(this,"Nie można odtworzyć dźwięku",Toast.LENGTH_SHORT).show();}}
    @Override protected void onStop(){super.onStop();stopPreview();}
    private int dp(float x){return (int)(x*getResources().getDisplayMetrics().density+.5f);}
    private android.graphics.drawable.GradientDrawable rounded(int a,int b,int stroke){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable(android.graphics.drawable.GradientDrawable.Orientation.TL_BR,new int[]{a,b}); d.setCornerRadius(dp(18)); d.setStroke(dp(1),stroke); return d;}
    private LinearLayout panel(LinearLayout parent,String name){LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(14),dp(14),dp(14),dp(14));l.setBackground(rounded(0xFF173650,0xFF0B1C30,0xFF315F80)); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMargins(0,dp(14),0,0);parent.addView(l,lp);label(l,name);return l;}
    private Button button(String text){Button b=new Button(this);b.setText(text);b.setAllCaps(false);b.setTextColor(0xFFBDF5FF);b.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(0x6655DFFF),rounded(0xFF285878,0xFF10283E,0xFF3B86A8),null));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(48));lp.setMargins(dp(2),dp(5),dp(2),dp(5));b.setLayoutParams(lp);return b;}
    private void refreshDashboard(){refreshDashboard(false);}
    private void refreshDashboard(boolean animate){if(scene!=null)scene.evaluateJavascript("if(typeof syncNative==='function')syncNative()",null);}
    private final class HydroBridge {
        @android.webkit.JavascriptInterface public String state(){try{org.json.JSONObject j=new org.json.JSONObject();j.put("total",ReminderReceiver.total(MainActivity.this));j.put("goal",ReminderReceiver.goal(MainActivity.this));j.put("theme",SoundProfiles.theme(MainActivity.this));j.put("effects",prefs.getBoolean("drink_fx",true));j.put("mode",prefs.getInt("fun_mode",1));j.put("frequency",prefs.getInt("fun_frequency",1));j.put("splash",prefs.getBoolean("fx_splash",true));j.put("crack",prefs.getBoolean("fx_crack",true));j.put("dive",prefs.getBoolean("fx_dive",true));j.put("night",ReminderReceiver.quiet(MainActivity.this,java.util.Calendar.getInstance()));return j.toString();}catch(Exception e){return "{}";}}
        @android.webkit.JavascriptInterface public int drink(int ml){if(ml!=100&&ml!=250)return ReminderReceiver.total(MainActivity.this);ReminderReceiver.record(MainActivity.this,ml);runOnUiThread(()->WaterWidget.refresh(MainActivity.this));return ReminderReceiver.total(MainActivity.this);}
        @android.webkit.JavascriptInterface public void setGoal(int g){if(g<100||g>10000)return;prefs.edit().putInt("goal",g).apply();runOnUiThread(()->{if(goal!=null)goal.setText(String.valueOf(g));WaterWidget.refresh(MainActivity.this);});}
        @android.webkit.JavascriptInterface public void snooze(){runOnUiThread(()->{ReminderReceiver.snooze(MainActivity.this,15);Toast.makeText(MainActivity.this,"Odroczono o 15 min (jeśli aktywne)",Toast.LENGTH_SHORT).show();});}
    }
    @Override protected void onResume(){super.onResume();if(scene!=null)scene.onResume();refreshDashboard();}
    @Override protected void onPause(){if(scene!=null)scene.onPause();super.onPause();}
    @Override protected void onDestroy(){if(scene!=null){scene.removeJavascriptInterface("NativeHydro");scene.destroy();scene=null;}super.onDestroy();}
    @Override protected void onActivityResult(int request,int result,android.content.Intent data){super.onActivityResult(request,result,data);if(request!=PICK_AUDIO||result!=RESULT_OK||data==null||data.getData()==null)return;try{android.net.Uri uri=data.getData();getContentResolver().takePersistableUriPermission(uri,android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION);android.media.MediaPlayer check=android.media.MediaPlayer.create(this,uri);if(check==null)throw new IllegalArgumentException();check.release();prefs.edit().putString("custom_sound",uri.toString()).putLong("custom_revision",System.currentTimeMillis()).putInt("sound",8).apply();sound.setSelection(8);ReminderReceiver.channel(this);Toast.makeText(this,"Własny dźwięk zapisany",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"Nie można zaimportować tego pliku",Toast.LENGTH_LONG).show();}}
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
