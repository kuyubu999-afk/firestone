package com.firestone.volcanolab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.Context;
import java.util.Locale;

public class MainActivity extends Activity {
    private VolcanoView volcanoView;
    private TextView status;
    private SeekBar heat, gas, cooling;
    private String rock = "玄武岩";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(20, 25, 34));
        getWindow().setNavigationBarColor(Color.rgb(20, 25, 34));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(20, 25, 34));
        TextView title = new TextView(this);
        title.setText("VOLCANO LAB  ·  火山成岩实验室");
        title.setTextColor(Color.WHITE);
        title.setTextSize(20);
        title.setPadding(18, 18, 12, 12);
        root.addView(title);

        volcanoView = new VolcanoView(this);
        root.addView(volcanoView, new LinearLayout.LayoutParams(-1, 0, 1));

        HorizontalScrollView choices = new HorizontalScrollView(this);
        LinearLayout row = new LinearLayout(this);
        row.setPadding(8, 8, 8, 8);
        String[] rocks = {"玄武岩", "浮岩", "黑曜岩", "流纹岩", "安山岩", "火山渣"};
        for (String item : rocks) {
            Button b = new Button(this);
            b.setText(item);
            b.setTextSize(12);
            b.setOnClickListener(v -> { rock = item; volcanoView.invalidate(); updateStatus(); });
            row.addView(b);
        }
        choices.addView(row);
        root.addView(choices);

        status = new TextView(this);
        status.setTextColor(Color.rgb(220, 228, 238));
        status.setTextSize(13);
        status.setPadding(16, 8, 16, 8);
        root.addView(status);

        heat = addSlider(root, "岩浆温度", 0, 100, 78);
        gas = addSlider(root, "挥发分含量", 0, 100, 45);
        cooling = addSlider(root, "冷却速率", 0, 100, 55);

        Button reset = new Button(this);
        reset.setText("重置模拟参数");
        reset.setOnClickListener(v -> {
            heat.setProgress(78); gas.setProgress(45); cooling.setProgress(55);
            volcanoView.invalidate(); updateStatus();
        });
        root.addView(reset);
        setContentView(root);
        updateStatus();
    }

    private SeekBar addSlider(LinearLayout root, String label, int min, int max, int value) {
        TextView t = new TextView(this);
        t.setTextColor(Color.LTGRAY); t.setText(label); t.setPadding(16, 2, 8, 0);
        root.addView(t);
        SeekBar s = new SeekBar(this); s.setMax(max); s.setProgress(value);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean u) { volcanoView.invalidate(); updateStatus(); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        root.addView(s);
        return s;
    }

    private void updateStatus() {
        if (status == null || heat == null) return;
        int h=heat.getProgress(), g=gas.getProgress(), c=cooling.getProgress();
        String texture;
        if ("浮岩".equals(rock)) texture = "高孔隙泡沫状结构（示意）";
        else if ("黑曜岩".equals(rock)) texture = "玻璃质结构（示意）";
        else if ("流纹岩".equals(rock)) texture = "流纹构造与斑状结构（示意）";
        else if ("安山岩".equals(rock)) texture = "斑状结构（示意）";
        else if ("火山渣".equals(rock)) texture = "不规则气孔结构（示意）";
        else texture = "微晶/隐晶质结构，可伴气孔（示意）";
        status.setText(String.format(Locale.CHINA,
            "%s  |  温度参数 %d%%  ·  挥发分 %d%%  ·  冷却速率 %d%%\n结构观察：%s",
            rock,h,g,c,texture));
    }

    class VolcanoView extends View {
        Paint p = new Paint(3);
        float phase = 0;
        VolcanoView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w=getWidth(), h=getHeight();
            canvas.drawColor(Color.rgb(12,18,27));
            p.setShader(new LinearGradient(0,0,0,h,Color.rgb(27,39,52),Color.rgb(9,13,20),Shader.TileMode.CLAMP));
            canvas.drawRect(0,0,w,h,p); p.setShader(null);
            float ground=h*.70f;
            p.setColor(Color.rgb(77,65,58));
            Path land=new Path(); land.moveTo(0,ground); land.lineTo(w*.18f,ground*.94f);
            land.lineTo(w*.36f,ground*.35f); land.lineTo(w*.48f,ground*.25f);
            land.lineTo(w*.61f,ground*.43f); land.lineTo(w*.78f,ground*.98f);
            land.lineTo(w,ground); land.lineTo(w,h); land.lineTo(0,h); land.close();
            canvas.drawPath(land,p);
            p.setColor(Color.rgb(35,28,27)); canvas.drawOval(w*.34f,ground*.19f,w*.62f,ground*.39f,p);
            p.setColor(Color.rgb(255,111,35)); canvas.drawOval(w*.405f,ground*.25f,w*.56f,ground*.34f,p);
            p.setColor(Color.rgb(110,47,35)); canvas.drawRoundRect(w*.43f,ground*.31f,w*.53f,h*.83f,18,18,p);
            p.setColor(Color.rgb(255,93,26)); canvas.drawRoundRect(w*.455f,ground*.33f,w*.505f,h*.82f,12,12,p);
            p.setColor(Color.rgb(255,151,47)); canvas.drawOval(w*.35f,h*.79f,w*.65f,h*.94f,p);
            p.setColor(Color.WHITE); p.setTextSize(15);
            canvas.drawText("地表喷发与地下岩浆系统 · 概念示意",18,26,p);
            p.setTextSize(12); p.setColor(Color.LTGRAY);
            canvas.drawText("岩浆房",w*.66f,h*.89f,p);
            canvas.drawText("火山通道",w*.54f,h*.57f,p);
            drawRockTexture(canvas,w,h);
        }
        void drawRockTexture(Canvas c,float w,float h) {
            p.setColor(Color.rgb(255,190,105));
            p.setTextSize(13);
            String label = "微观结构预览：" + rock;
            c.drawText(label,18,h-20,p);
            p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(1.5f);
            p.setColor(Color.rgb(226,154,100));
            float cx=w*.82f, cy=h*.34f, r=Math.min(w,h)*.105f;
            c.drawCircle(cx,cy,r,p);
            p.setStyle(Paint.Style.FILL);
            if ("浮岩".equals(rock) || "火山渣".equals(rock)) {
                p.setColor(Color.rgb(225,205,177));
                for(int i=0;i<9;i++) {
                    double a=i*2.399;
                    float x=cx+(float)Math.cos(a)*r*.62f;
                    float y=cy+(float)Math.sin(a)*r*.62f;
                    c.drawCircle(x,y,r*(.10f+(i%3)*.035f),p);
                }
            } else if ("黑曜岩".equals(rock)) {
                p.setColor(Color.rgb(35,39,47));
                c.drawCircle(cx,cy,r*.78f,p);
                p.setColor(Color.rgb(135,151,164));
                c.drawArc(cx-r*.65f,cy-r*.4f,cx+r*.5f,cy+r*.45f,205,95,false,p);
            } else {
                p.setColor(Color.rgb(180,164,132));
                for(int i=0;i<6;i++) c.drawCircle(cx+(i%3-1)*r*.38f,cy+(i/3-1)*r*.42f,r*.13f,p);
            }
        }
    }
}
