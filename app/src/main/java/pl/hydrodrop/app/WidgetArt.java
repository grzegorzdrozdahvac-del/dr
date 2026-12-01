package pl.hydrodrop.app;
import android.graphics.*;
public class WidgetArt {
    static Paint p=new Paint(3);
    static int c(String s){return Color.parseColor(s);}
    static void color(int c){p.setShader(null);p.setColor(c);p.setStyle(Paint.Style.FILL);}
    static void oval(Canvas a,float x,float y,float w,float h,int col){color(col);a.drawOval(x,y,x+w,y+h,p);}
    static void line(Canvas a,float x,float y,float x2,float y2,int col,float size){color(col);p.setStrokeWidth(size);p.setStrokeCap(Paint.Cap.ROUND);a.drawLine(x,y,x2,y2,p);}
    static Bitmap draw(float level,boolean small,float frame,boolean blink,int theme){
        level=Math.max(0f,Math.min(1f,level));
        int[][] palettes={{0xFF75F6F1,0xFF1498EC,0xFF1644AC},{0xFFB3FFE1,0xFF13C8A6,0xFF075C82},{0xFFE0BFFF,0xFF8A6CFF,0xFF263DAB}}; int[] waterColors=palettes[Math.max(0,Math.min(2,theme))];
        Bitmap b=Bitmap.createBitmap(small?240:440,260,Bitmap.Config.ARGB_8888);
        Canvas a=new Canvas(b); if(small)a.translate(40,0);
        Path glass=new Path();glass.moveTo(20,30);glass.lineTo(175,30);glass.lineTo(155,225);glass.quadTo(100,250,40,225);glass.close();
        oval(a,25,228,145,20,0x5529AFFF);
        color(Color.WHITE);p.setShader(new LinearGradient(20,0,175,0,new int[]{0xA67AC7E8,0x153A80A8,0x123A80A8,0x995DDFFF},new float[]{0f,.19f,.72f,1f},Shader.TileMode.CLAMP));a.drawPath(glass,p);p.setShader(null);
        a.save();a.clipPath(glass);
        float y=230-level*195;
        if(level>0){
            Path water=new Path();water.moveTo(10,y);
            float wave=(float)Math.sin(frame*6.28)*9*(1-frame*.7f);
            water.cubicTo(50,y-10-wave,110,y+10+wave,185,y-2);water.lineTo(190,245);water.lineTo(10,245);water.close();
            color(Color.WHITE);p.setShader(new LinearGradient(0,y,0,240,waterColors,null,Shader.TileMode.CLAMP));a.drawPath(water,p);p.setShader(null);
            color(0x995DEFFF);a.drawOval(29,y-8,168,y+9,p);color(0xCCBDFEFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(2);a.drawArc(29,y-8,168,y+9,0,180,false,p);p.setStyle(Paint.Style.FILL);
            for(int j=0;j<12;j++){float bx=49+(j*37)%95,by=224-((j*23+frame*28)%Math.max(1,230-y));if(by>y+8){color(0xAABDFBFF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(1.7f);a.drawCircle(bx,by,2+j%4,p);}}
            p.setStyle(Paint.Style.FILL);
        }
        color(0x90FFFFFF);p.setShader(new LinearGradient(25,0,65,0,0x88FFFFFF,0x00FFFFFF,Shader.TileMode.CLAMP));a.drawRect(25,35,65,227,p);p.setShader(null);a.restore();
        color(0xBBD8F8FF);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);a.drawPath(glass,p);a.drawOval(20,17,175,44,p);p.setStyle(Paint.Style.FILL);
        color(0xCCDCF6FF);p.setShader(new LinearGradient(0,224,0,248,0x44FFFFFF,0xBB80BCD5,Shader.TileMode.CLAMP));a.drawRoundRect(40,224,155,241,7,7,p);p.setShader(null);line(a,29,43,47,218,0x88E6FCFF,3);line(a,165,44,149,218,0x66D9F9FF,2);
        if(!small){
            a.save();a.translate(250,30+(1-frame)*4); a.scale(1.13f,1f);
            color(Color.WHITE);p.setShader(new LinearGradient(-20,150,100,225,c("#218DD0"),c("#071B36"),Shader.TileMode.CLAMP));a.drawRoundRect(-34,145,121,221,35,35,p);p.setShader(null); color(0xFF102E52);a.drawRoundRect(-34,166,-10,223,12,12,p);a.drawRoundRect(97,166,121,223,12,12,p);color(0x5538B8FF);a.drawRoundRect(-16,153,104,161,4,4,p);color(0xFFCC941D);a.drawRoundRect(31,143,63,164,9,9,p);line(a,20,165,32,191,0xFF69C7F5,2);line(a,75,165,63,191,0xFF69C7F5,2);
            color(Color.WHITE);p.setShader(new RadialGradient(25,35,110,new int[]{c("#FFF09A"),c("#F5C13D"),c("#B9790E")},null,Shader.TileMode.CLAMP));a.drawRoundRect(-8,12,100,158,23,23,p);p.setShader(null); color(0x55FFF6BC);a.drawRoundRect(0,40,9,119,5,5,p); color(0x55B77710);a.drawRoundRect(91,44,98,133,4,4,p);
            oval(a,-16,75,15,28,c("#D89850"));oval(a,94,75,15,28,c("#BD783B"));
            Path hair=new Path();hair.moveTo(-14,58);hair.cubicTo(-27,37,-20,4,8,-2);hair.cubicTo(5,-16,27,-22,43,-11);hair.cubicTo(50,-28,78,-22,86,-6);hair.cubicTo(108,-10,122,10,110,30);hair.quadTo(119,49,104,61);hair.quadTo(92,45,82,28);hair.quadTo(56,44,27,24);hair.quadTo(23,49,-14,58);hair.close();
            color(Color.WHITE);p.setShader(new LinearGradient(0,0,40,65,c("#AD7546"),c("#2A1812"),Shader.TileMode.CLAMP));a.drawPath(hair,p);p.setShader(null);
            for(int k=0;k<5;k++){color(0x99D9A575);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3);a.drawArc(-6+k*14,-4+k%2*4,40+k*14,43+k%2*4,205,105,false,p);p.setStyle(Paint.Style.FILL);}
            line(a,5,55,29,level<.25?48:53,c("#6D472D"),5);line(a,65,53,88,level<.25?55:48,c("#6D472D"),5);
            if(blink){line(a,7,76,31,76,c("#382B24"),4);line(a,65,76,89,76,c("#382B24"),4);}
            else {for(int x:new int[]{7,65}){if(level>=1f&&x==65){line(a,68,76,87,72,c("#382B24"),4);line(a,68,76,87,82,c("#382B24"),4);}else if(level<.25f){oval(a,x+3,68,20,19,c("#FFF6DD"));oval(a,x+8,71,12,14,c("#252A32"));oval(a,x+11,72,4,4,Color.WHITE);line(a,x+3,68,x+23,70,c("#B47D1D"),4);}else{oval(a,x+3,65,21,26,c("#30241F"));oval(a,x+7,68,7,8,Color.WHITE);oval(a,x+17,80,3,3,0x88FFFFFF);}}}
            oval(a,37,80,17,15,c("#D79A58"));
            oval(a,1,100,23,11,0x55ED735F);oval(a,75,100,23,11,0x55ED735F);
            Path mouth=new Path();mouth.moveTo(24,118);
            if(level<.25){mouth.quadTo(48,96,72,118);mouth.quadTo(48,109,24,118);}
            else if(level<.5){mouth.quadTo(48,123,72,118);mouth.quadTo(48,136,24,118);}
            else if(level<.75){mouth.quadTo(48,133,72,118);mouth.quadTo(48,147,24,118);}else if(level<.9){mouth.quadTo(48,127,72,118);mouth.quadTo(48,161,24,118);}else{mouth.lineTo(72,118);mouth.quadTo(48,165,24,118);}
            color(c("#532A22"));a.drawPath(mouth,p);
            if(level>=.5){color(c("#FFF6E0"));Path teeth=new Path();teeth.moveTo(29,120);teeth.quadTo(48,132,67,120);teeth.quadTo(48,138,29,120);a.drawPath(teeth,p); if(level>=.9){oval(a,42,137,16,5,c("#E87D69"));}}
            if(level>=.75){for(int j=0;j<3;j++){line(a,116+j*6,39-j*7,122+j*7,32-j*9,0xBB57E9F9,3);}} if(level<.25){Path drop=new Path();drop.moveTo(98,49);drop.quadTo(82,73,98,76);drop.quadTo(113,73,98,49);color(0xFF60DBFF);a.drawPath(drop,p);} if(level>=1&&!blink){ color(Color.WHITE);p.setShader(new LinearGradient(104,92,139,145,c("#FFE98A"),c("#D89B14"),Shader.TileMode.CLAMP));a.drawRoundRect(105,111,139,147,10,10,p);a.drawRoundRect(109,89,123,128,7,7,p);p.setShader(null);line(a,113,97,113,111,0x77FFFFFF,3);}
            a.restore();
        }
        return b;
    }
}