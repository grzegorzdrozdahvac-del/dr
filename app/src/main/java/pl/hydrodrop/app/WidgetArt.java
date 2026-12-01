package pl.hydrodrop.app;
import android.graphics.*;
public class WidgetArt {
    static Paint p=new Paint(3);
    static int c(String s){return Color.parseColor(s);}
    static void color(int c){p.setShader(null);p.setColor(c);p.setStyle(Paint.Style.FILL);}
    static void oval(Canvas a,float x,float y,float w,float h,int col){color(col);a.drawOval(x,y,x+w,y+h,p);}
    static void line(Canvas a,float x,float y,float x2,float y2,int col,float size){color(col);p.setStrokeWidth(size);p.setStrokeCap(Paint.Cap.ROUND);a.drawLine(x,y,x2,y2,p);}
    static Bitmap draw(float level,boolean small,float frame,boolean blink){
        Bitmap b=Bitmap.createBitmap(small?240:440,260,Bitmap.Config.ARGB_8888);
        Canvas a=new Canvas(b); if(small)a.translate(40,0);
        Path glass=new Path();glass.moveTo(20,30);glass.lineTo(175,30);glass.lineTo(155,225);glass.quadTo(100,250,40,225);glass.close();
        oval(a,25,228,145,20,0x5529AFFF);
        color(0x302E9CD9);a.drawPath(glass,p);
        a.save();a.clipPath(glass);
        float y=230-level*195;
        if(level>0){
            Path water=new Path();water.moveTo(10,y);
            float wave=(float)Math.sin(frame*6.28)*9;
            water.cubicTo(50,y-10-wave,110,y+10+wave,185,y-2);water.lineTo(190,245);water.lineTo(10,245);water.close();
            color(Color.WHITE);p.setShader(new LinearGradient(0,y,0,240,new int[]{c("#75F6F1"),c("#1498EC"),c("#1644AC")},null,Shader.TileMode.CLAMP));a.drawPath(water,p);p.setShader(null);
            for(int j=0;j<12;j++){float bx=49+(j*37)%95,by=224-((j*23+frame*28)%Math.max(1,230-y));if(by>y+8){color(0xAABDFBFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);a.drawCircle(bx,by,2+j%4,p);}}
            p.setStyle(Paint.Style.FILL);
        }
        color(0x90FFFFFF);p.setShader(new LinearGradient(25,0,65,0,0x88FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));a.drawRect(25,35,65,227,p);p.setShader(null);a.restore();
        color(0xBBD8F8FF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);a.drawPath(glass,p);a.drawOval(20,17,175,44,p);p.setStyle(Paint.Style.FILL);
        if(!small){
            a.save();a.translate(260,30+(1-frame)*4);
            oval(a,-34,153,155,68,c("#155591"));
            color(Color.WHITE);p.setShader(new RadialGradient(25,35,110,new int[]{c("#FFE1A2"),c("#E9AA5E"),c("#A66532")},null,Shader.TileMode.CLAMP));a.drawRoundRect(-8,12,100,158,30,30,p);p.setShader(null);
            oval(a,-16,75,15,28,c("#D89850"));oval(a,94,75,15,28,c("#BD783B"));
            Path hair=new Path();hair.moveTo(-14,58);hair.cubicTo(-30,-20,74,-25,107,20);hair.lineTo(104,58);hair.quadTo(80,40,76,15);hair.quadTo(44,55,18,30);hair.close();
            color(Color.WHITE);p.setShader(new LinearGradient(0,0,40,65,c("#9D7146"),c("#39251D"),Shader.TileMode.CLAMP));a.drawPath(hair,p);p.setShader(null);
            line(a,5,55,29,level<.25?48:53,c("#6D472D"),5);line(a,65,53,88,level<.25?55:48,c("#6D472D"),5);
            if(blink){line(a,7,76,31,76,c("#382B24"),4);line(a,65,76,89,76,c("#382B24"),4);}
            else {for(int x:new int[]{7,65}){oval(a,x,63,27,29,c("#FFF8EA"));oval(a,x+8,67,13,21,c("#26394B"));oval(a,x+11,69,4,5,Color.WHITE);}}
            oval(a,37,80,17,15,c("#D79A58"));
            oval(a,1,100,23,11,0x55ED735F);oval(a,75,100,23,11,0x55ED735F);
            Path mouth=new Path();mouth.moveTo(24,118);
            if(level<.25){mouth.quadTo(48,96,72,118);mouth.quadTo(48,109,24,118);}
            else if(level<.5){mouth.quadTo(48,135,72,118);mouth.quadTo(48,145,24,118);}
            else{mouth.quadTo(48,132,72,118);mouth.quadTo(48,159,24,118);}
            color(c("#532A22"));a.drawPath(mouth,p);
            if(level>=.5){color(c("#FFF6E0"));a.drawRoundRect(34,124,62,130,3,3,p);}
            if(level>=1&&!blink){color(c("#102637"));a.drawRoundRect(1,60,44,89,8,8,p);a.drawRoundRect(54,60,97,89,8,8,p);line(a,44,68,54,68,c("#102637"),5);}
            a.restore();
        }
        return b;
    }
}