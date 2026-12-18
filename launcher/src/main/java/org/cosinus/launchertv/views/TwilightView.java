package org.cosinus.launchertv.views;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;
import java.util.Random;

/** Original dusk landscape. Geometry is recorded once per size, with no frame loop. */
public final class TwilightView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path[] ranges = new Path[4];
    private final int[] ink = {0xff996484, 0xff594e79, 0xff263558, 0xff121f3c};
    private final Shader sky = new LinearGradient(0,0,0,400,
            new int[]{0xff122449,0xff62588d,0xffff9777,0xffffcf8e},
            new float[]{0,.54f,.9f,1},Shader.TileMode.CLAMP);
    private final Shader glow = new RadialGradient(852,301,340,0xaaffb673,0x00ff9660,Shader.TileMode.CLAMP);
    private final Shader lake = new LinearGradient(0,392,0,720,0xffad7282,0xff132745,Shader.TileMode.CLAMP);
    private final Random random = new Random(19);

    public TwilightView(Context context, AttributeSet attrs) {
        super(context, attrs);
        for (int i=0; i<ranges.length; i++) {
            Path p = ranges[i] = new Path();
            p.moveTo(0,720);
            for (int x=0; x<=1280; x+=4) {
                double d = Math.abs(x-850)/850.0;
                double ridge = 368 + i*49 - d*(130+i*36)
                        + Math.sin(x*.012+i*3)*35 + Math.cos(x*.028+i)*13;
                p.lineTo(x,(float)ridge + random.nextFloat()*5);
            }
            p.lineTo(1280,720);
            p.close();
        }
    }

    @Override protected void onDraw(Canvas c) {
        c.save();
        c.scale(getWidth()/1280f,getHeight()/720f);
        random.setSeed(73);
        paint.setShader(sky);
        c.drawRect(0,0,1280,720,paint);
        paint.setShader(glow);
        c.drawRect(0,0,1280,640,paint);
        paint.setShader(null);
        paint.setColor(0x88ffffff);
        for (int i=0;i<82;i++)
            c.drawCircle(random.nextFloat()*1280,random.nextFloat()*210,random.nextFloat()+.3f,paint);
        paint.setColor(0xffffedbd);
        c.drawCircle(852,301,49,paint);
        for (int i=0;i<4;i++) {
            if (i==2) {
                paint.setShader(lake);
                c.drawRect(0,392,1280,720,paint);
                paint.setShader(null);
                paint.setColor(0x66ffcf99);
                for (int y=393;y<540;y+=3) {
                    float x=852+random.nextFloat()*64-32;
                    float w=random.nextFloat()*45;
                    c.drawRect(x-w,y,x+w,y+1,paint);
                }
            }
            paint.setColor(ink[i]);
            c.drawPath(ranges[i],paint);
        }
        c.restore();
    }
}