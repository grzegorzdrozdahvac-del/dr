package pl.hydrodrop.app;
import android.content.Context;
import android.graphics.*;
import java.util.regex.*;
import java.io.*;
public final class PremiumArt {
 static Bitmap[] frames;
 static synchronized void load(Context c){if(frames!=null)return;try(InputStream in=c.getAssets().open("hydro.html")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] chunk=new byte[16384];int count;while((count=in.read(chunk))!=-1)out.write(chunk,0,count);String s=out.toString("UTF-8");Matcher m=Pattern.compile("data:image/png;base64,([A-Za-z0-9+/=]+)").matcher(s);Bitmap[] temp=new Bitmap[6];for(int i=0;i<6;i++){if(!m.find())return;byte[] data=android.util.Base64.decode(m.group(1),android.util.Base64.DEFAULT);temp[i]=BitmapFactory.decodeByteArray(data,0,data.length);if(temp[i]==null)return;}frames=temp;}catch(Exception e){android.util.Log.e("HydroDrop","Artwork",e);}}
 static void text(Canvas c,Paint p,String s,float x,float y,float size){p.setShader(null);p.setColor(0xFFE5F7FF);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
 static Bitmap draw(Context c,float level,int total,int goal,float phase,boolean blink,int theme){load(c);if(frames==null)return WidgetArt.draw(level,false,phase,blink,theme);
 float q=Math.max(0,Math.min(1,level));int n=q>=1?5:q>=.9?4:q>=.75?3:q>=.5?2:q>=.25?1:0;
 Bitmap b=Bitmap.createBitmap(370,287,Bitmap.Config.ARGB_8888);Canvas a=new Canvas(b);a.scale(370f/494,287f/383);Paint p=new Paint(3);a.drawBitmap(frames[n],new Rect(0,0,494,383),new RectF(0,0,494,383),p);
 a.drawBitmap(frames[0],new Rect(25,65,219,333),new RectF(25,65,219,333),p);
 Path glass=new Path();glass.moveTo(46,94);glass.lineTo(211,94);glass.lineTo(187,307);glass.quadTo(129,329,67,307);glass.close();a.save();a.clipPath(glass);
 Path inside=new Path();inside.moveTo(48,103);inside.lineTo(209,103);inside.lineTo(185,299);inside.quadTo(129,312,69,299);inside.close();
 p.setShader(new LinearGradient(46,0,211,0,new int[]{0xFF487995,0xFFB4D2DA,0xFF345773,0xFF0B2B43,0xFF102E46,0xFF416C89,0xFF36BCE7},new float[]{0,.1f,.2f,.39f,.65f,.87f,1},Shader.TileMode.CLAMP));a.drawPath(inside,p);
 if(q>0){float y=300-202*q,amp=(float)Math.sin(phase*Math.PI)*7+0.7f;Path w=new Path();w.moveTo(44,y);w.cubicTo(95,y-amp,154,y+amp,214,y);w.lineTo(214,305);w.lineTo(44,305);w.close();int[][] colors={{0xFF6BF4FF,0xFF08A5E8,0xFF0756AD},{0xFFB1FFE5,0xFF0BBFA5,0xFF086780},{0xFFD7C3FF,0xFF8665EF,0xFF263D9D}};p.setShader(new LinearGradient(0,y,0,309,colors[Math.max(0,Math.min(2,theme))],null,Shader.TileMode.CLAMP));p.setAlpha(222);a.drawPath(w,p);p.setAlpha(255);p.setShader(null);p.setColor(0xFFD2FAFF);p.setStrokeWidth(2);Path line=new Path();line.moveTo(44,y);line.cubicTo(95,y-amp,154,y+amp,214,y);p.setStyle(Paint.Style.STROKE);a.drawPath(line,p);for(int i=0;i<10;i++){float f=(i*.137f+phase*.18f)%1;float yy=298-f*Math.max(0,295-y);float xx=90+(i*29)%80;p.setColor(0x77D4FCFF);p.setStrokeWidth(1);a.drawCircle(xx,yy,1.5f+i%3,p);}p.setStyle(Paint.Style.FILL);}
 a.restore();p.setShader(null);p.setColor(0xFF06192C);a.drawRect(319,17,475,44,p);a.drawRect(222,245,478,283,p);a.drawRect(219,283,478,320,p);
 text(a,p,total+" / "+goal+" ml",350,270,24);p.setColor(0xFF0B3049);a.drawRoundRect(229,291,467,312,11,11,p);if(q>0){p.setShader(new LinearGradient(0,291,0,312,0xFF68EFFF,0xFF0789CF,Shader.TileMode.CLAMP));a.drawRoundRect(232,294,232+232*q,309,7,7,p);}text(a,p,Math.round(q*100)+"%",437,306,16);
 return b;}
}