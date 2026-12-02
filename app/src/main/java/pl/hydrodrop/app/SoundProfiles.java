package pl.hydrodrop.app;
import android.content.Context;
import android.net.Uri;
import android.media.RingtoneManager;
public final class SoundProfiles {
    static final String[] NAMES={"Chat Ping (retro)","Water Drop","Funny Slurp","Soft Bell","Arcade Level Up","Classic HydroDrop","Systemowy","Tylko wibracje","Własny dźwięk"};
    static final String[] RAW={"chat_ping","drop_bubble","slurp","soft_bell","arcade","water_pop","",""};
    static int selected(Context c){return Math.max(0,Math.min(NAMES.length-1,c.getSharedPreferences("hydro",0).getInt("sound",0)));}
    static Uri uri(Context c,int i){if(i==8){String s=c.getSharedPreferences("hydro",0).getString("custom_sound","");return s.isEmpty()?RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION):Uri.parse(s);}if(i==7)return null;if(i==6)return RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);return Uri.parse("android.resource://"+c.getPackageName()+"/raw/"+RAW[i]);}
    static String channel(Context c){return "hydro_sound_v15_"+selected(c)+(selected(c)==8?"_"+c.getSharedPreferences("hydro",0).getLong("custom_revision",0):"")+(vibrate(c)?"_v":"_n");}
    static boolean vibrate(Context c){return c.getSharedPreferences("hydro",0).getBoolean("vibrate",true);}
    static int theme(Context c){return Math.max(0,Math.min(2,c.getSharedPreferences("hydro",0).getInt("art_theme",0)));}
}