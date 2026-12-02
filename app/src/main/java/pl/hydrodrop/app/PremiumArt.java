package pl.hydrodrop.app;
import android.content.Context;
import android.graphics.*;
import java.util.regex.*;
import java.io.*;
public final class PremiumArt {
 static Bitmap[] frames;
 static Bitmap softGlass;
 static synchronized Bitmap softGlass(){if(softGlass!=null)return softGlass;if(frames==null)return null;Bitmap b=Bitmap.createBitmap(494,383,Bitmap.Config.ARGB_8888);Canvas a=new Canvas(b);Paint p=new Paint(3);a.drawBitmap(frames[0],new Rect(0,0,494,383),new RectF(0,0,494,383),p);p.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.DST_IN));p.setShader(new LinearGradient(0,0,494,0,new int[]{-1,-1,0,0},new float[]{0,215f/494,250f/494,1},Shader.TileMode.CLAMP));a.drawRect(0,0,494,383,p);p.setShader(new LinearGradient(0,0,0,383,new int[]{0,0,-1,-1,0,0},new float[]{0,57f/383,74f/383,325f/383,344f/383,1},Shader.TileMode.CLAMP));a.drawRect(0,0,494,383,p);p.setXfermode(null);softGlass=b;return b;}
 static synchronized void load(Context c){if(frames!=null)return;try(InputStream in=c.getAssets().open("hydro.html")){ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] chunk=new byte[16384];int count;while((count=in.read(chunk))!=-1)out.write(chunk,0,count);String s=out.toString("UTF-8");Matcher m=Pattern.compile("data:image/png;base64,([A-Za-z0-9+/=]+)").matcher(s);Bitmap[] temp=new Bitmap[6];for(int i=0;i<6;i++){if(!m.find())return;byte[] data=android.util.Base64.decode(m.group(1),android.util.Base64.DEFAULT);temp[i]=BitmapFactory.decodeByteArray(data,0,data.length);if(temp[i]==null)return;}frames=temp;}catch(Exception e){android.util.Log.e("HydroDrop","Artwork",e);}}
 static void text(Canvas c,Paint p,String s,float x,float y,float size){p.setShader(null);p.setColor(0xFFE5F7FF);p.setTextSize(size);p.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));p.setTextAlign(Paint.Align.CENTER);c.drawText(s,x,y,p);}
 static Bitmap draw(Context c,float level,int total,int goal,float phase,boolean blink,int theme){return draw(c,level,total,goal,phase,blink,theme,0);}
 static Bitmap draw(Context c,float level,int total,int goal,float phase,boolean blink,int theme,int reaction){load(c);if(frames==null)return WidgetArt.draw(level,false,phase,blink,theme);
 float q=Math.max(0,Math.min(1,level));int n=q>=1?5:q>=.9?4:q>=.75?3:q>=.5?2:q>=.25?1:0;
 Bitmap b=Bitmap.createBitmap(370,287,Bitmap.Config.ARGB_8888);Canvas a=new Canvas(b);a.scale(370f/494,287f/383);Paint p=new Paint(3);a.drawBitmap(frames[n],new Rect(0,0,494,383),new RectF(0,0,494,383),p);
 Bitmap glassBase=softGlass();if(glassBase!=null)a.drawBitmap(glassBase,0,0,p);
 Path glass=new Path();glass.moveTo(46,94);glass.lineTo(211,94);glass.lineTo(187,307);glass.quadTo(129,329,67,307);glass.close();a.save();a.clipPath(glass);
 Path inside=new Path();inside.moveTo(48,103);inside.lineTo(209,103);inside.lineTo(185,299);inside.quadTo(129,312,69,299);inside.close();
 p.setShader(new LinearGradient(46,0,211,0,new int[]{0xFF487995,0xFFB4D2DA,0xFF345773,0xFF0B2B43,0xFF102E46,0xFF416C89,0xFF36BCE7},new float[]{0,.1f,.2f,.39f,.65f,.87f,1},Shader.TileMode.CLAMP));a.drawPath(inside,p);
 if(q>0){float y=300-202*q,amp=(float)Math.sin(phase*Math.PI)*7+0.7f;Path w=new Path();w.moveTo(44,y);w.cubicTo(95,y-amp,154,y+amp,214,y);w.lineTo(214,305);w.lineTo(44,305);w.close();int[][] colors={{0xFF6BF4FF,0xFF08A5E8,0xFF0756AD},{0xFFB1FFE5,0xFF0BBFA5,0xFF086780},{0xFFD7C3FF,0xFF8665EF,0xFF263D9D}};p.setShader(new LinearGradient(0,y,0,309,colors[Math.max(0,Math.min(2,theme))],null,Shader.TileMode.CLAMP));p.setAlpha(222);a.drawPath(w,p);p.setAlpha(255);p.setShader(null);p.setColor(0xFFD2FAFF);p.setStrokeWidth(2);Path line=new Path();line.moveTo(44,y);line.cubicTo(95,y-amp,154,y+amp,214,y);p.setStyle(Paint.Style.STROKE);a.drawPath(line,p);p.setStyle(Paint.Style.FILL);}
 a.restore();p.setShader(null);p.setColor(0xFF06192C);a.drawRect(319,17,475,44,p);a.drawRect(222,245,478,283,p);a.drawRect(219,283,478,320,p);
 text(a,p,total+" / "+goal+" ml",350,270,24);p.setColor(0xFF0B3049);a.drawRoundRect(229,291,467,312,11,11,p);if(q>0){p.setShader(new LinearGradient(0,291,0,312,0xFF68EFFF,0xFF0789CF,Shader.TileMode.CLAMP));a.drawRoundRect(232,294,232+232*q,309,7,7,p);}text(a,p,Math.round(q*100)+"%",437,306,16);
 if(reaction>0&&phase>0&&phase<1){p.setShader(null);p.setAlpha(255);float fade=(float)Math.sin(phase*Math.PI);p.setStrokeWidth(1.7f);
  if(reaction==1){for(int i=0;i<5;i++){float x=211+phase*25,y=145; p.setStyle(Paint.Style.STROKE);p.setColor(0x99C8F8FF);a.drawArc(x-9-i*5,y-9-i*5,x+9+i*5,y+9+i*5,-65,130,false,p);}p.setStyle(Paint.Style.FILL);}
  if(reaction==2){p.setStyle(Paint.Style.FILL);for(int i=0;i<20;i++){float x=18+(i*83)%450,y=30+((phase+i*.035f)%1)*300;p.setColor(new int[]{0xFF85FFFF,0xFFFFDC70,0xFF45B8FF,0xFF93F786}[i%4]);p.setAlpha((int)(220*fade));a.drawRect(x,y,x+5,y+8,p);}p.setAlpha(255);}
  if(reaction==3){for(int i=0;i<20;i++){float angle=i*2.4f,rad=(18+(i*41)%185)*phase,x=128+(float)Math.cos(angle)*rad,y=137+(float)Math.sin(angle)*rad+70*phase*phase,r=2+i%5;p.setColor(0x88A8EFFF);p.setStyle(Paint.Style.FILL);a.drawOval(x-r,y-r,x+r,y+r*1.5f,p);p.setColor(0xAADDFFFF);p.setStyle(Paint.Style.STROKE);a.drawOval(x-r,y-r,x+r,y+r*1.5f,p);}p.setStyle(Paint.Style.FILL);}
  if(reaction==4){p.setColor(0xBBD8F8FF);p.setStyle(Paint.Style.STROKE);for(int i=0;i<10;i++){float angle=i*2.4f;Path crack=new Path();crack.moveTo(170,153);for(int j=1;j<=4;j++){float radius=j*(14+i%3*8)*Math.min(1,phase*5);crack.lineTo(170+(float)Math.cos(angle+j*.08)*radius,153+(float)Math.sin(angle+j*.08)*radius);}a.drawPath(crack,p);}p.setStyle(Paint.Style.FILL);}
 }
 return b;}
 // Overlay contains only bubbles; all static artwork remains in one sharp bitmap.
 static Bitmap bubbles(float level,float phase){
  Bitmap b=Bitmap.createBitmap(247,192,Bitmap.Config.ARGB_8888);if(level<=0)return b;
  Canvas a=new Canvas(b);a.scale(247f/494,192f/383);Paint p=new Paint(3);
  float q=Math.max(0,Math.min(1,level)),y=300-202*q;
  Path glass=new Path();glass.moveTo(46,94);glass.lineTo(211,94);glass.lineTo(187,307);glass.quadTo(129,329,67,307);glass.close();a.clipPath(glass);a.clipRect(44,y+2,214,304);
  for(int i=0;i<19;i++){float f=(i*.137f+phase)%1f;float yy=302-f*Math.max(1,300-y);float xx=128+(((i*37+19)%100)/100f-.5f)*(100+(300-yy)*.18f)+(float)Math.sin((f+i*.4)*6.283)*3;float r=1.8f+(i%4)*.8f;float fade=Math.min(1f,Math.min(f*9,(1-f)*10));p.setStyle(Paint.Style.FILL);p.setShader(new RadialGradient(xx,yy,r,new int[]{0x22C5F6FF,0x88BCF4FF},null,Shader.TileMode.CLAMP));p.setAlpha((int)(220*fade));a.drawCircle(xx,yy,r,p);p.setShader(null);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(.8f);p.setColor(0xFFBDF5FF);p.setAlpha((int)(200*fade));a.drawCircle(xx,yy,r,p);p.setStyle(Paint.Style.FILL);p.setColor(0xFFFFFFFF);p.setAlpha((int)(220*fade));a.drawCircle(xx-r*.3f,yy-r*.35f,Math.max(.7f,r*.25f),p);}
  return b;
 }
}