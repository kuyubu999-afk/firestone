package com.firestone.volcanolab;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import java.io.InputStream;
import java.util.Locale;

public class MainActivity extends Activity {
    private VolcanoView volcanoView;
    private TextView status, metrics, stageText, rockProfile, compareText, photoCredit;
    private ImageView rockPhoto;
    private Button photoSourceButton;
    private String loadedPhotoRock = "";
    private String compareRock = "浮岩";
    private JointStructureView jointView;
    private ImageView jointPhoto;
    private TextView jointInfo, jointPhotoCredit;
    private String jointType = "柱状节理";
    private SeekBar heat, gas, cooling, timeline;
    private Button playButton;
    private boolean playing = false;
    private int progress = 42;
    private final Handler handler = new Handler();
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (!playing) return;
            progress = (progress + 1) % 101;
            if (timeline != null) timeline.setProgress(progress);
            refresh();
            handler.postDelayed(this, 90);
        }
    };
    private String rock = "玄武岩";

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(17, 24, 34));
        getWindow().setNavigationBarColor(Color.rgb(17, 24, 34));

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(12, 8, 12, 16);
        root.setBackgroundColor(Color.rgb(20, 27, 38));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("VOLCANO LAB  |  火山成岩实验室");
        title.setTextColor(Color.WHITE);
        title.setTextSize(21);
        title.setTypeface(null, Typeface.BOLD);
        title.setPadding(6, 12, 6, 3);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("喷发过程 · 岩浆演化 · 火山岩结构观察");
        subtitle.setTextColor(Color.rgb(155, 177, 198));
        subtitle.setTextSize(12);
        subtitle.setPadding(6, 0, 6, 10);
        root.addView(subtitle);

        volcanoView = new VolcanoView(this);
        LinearLayout.LayoutParams vp = new LinearLayout.LayoutParams(-1, dp(360));
        root.addView(volcanoView, vp);

        stageText = new TextView(this);
        stageText.setTextColor(Color.rgb(255, 202, 132));
        stageText.setTextSize(14);
        stageText.setTypeface(null, Typeface.BOLD);
        stageText.setPadding(6, 10, 6, 2);
        root.addView(stageText);

        LinearLayout playback = new LinearLayout(this);
        playback.setGravity(Gravity.CENTER_VERTICAL);
        playButton = new Button(this);
        playButton.setText("▶ 播放喷发过程");
        playButton.setOnClickListener(v -> togglePlayback());
        playback.addView(playButton, new LinearLayout.LayoutParams(0, dp(48), 1));
        Button restart = new Button(this);
        restart.setText("↺ 重置");
        restart.setOnClickListener(v -> {
            pausePlayback();
            progress = 0;
            timeline.setProgress(0);
            refresh();
        });
        playback.addView(restart, new LinearLayout.LayoutParams(0, dp(48), 1));
        root.addView(playback);

        TextView timeLabel = label("模拟过程进度");
        root.addView(timeLabel);
        timeline = new SeekBar(this);
        timeline.setMax(100);
        timeline.setProgress(progress);
        timeline.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean user) {
                progress = p;
                refresh();
            }
            public void onStartTrackingTouch(SeekBar s) { pausePlayback(); }
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(timeline);

        TextView rockTitle = label("典型火山岩类型");
        root.addView(rockTitle);
        HorizontalScrollView choices = new HorizontalScrollView(this);
        LinearLayout row = new LinearLayout(this);
        String[] rocks = {"玄武岩", "浮岩", "黑曜岩", "流纹岩", "安山岩", "火山渣"};
        for (String item : rocks) {
            Button b = new Button(this);
            b.setText(item);
            b.setTextSize(11);
            b.setOnClickListener(v -> { rock = item; refresh(); });
            row.addView(b);
        }
        choices.addView(row);
        root.addView(choices);

        TextView specimenTitle = label("真实岩石标本照片");
        root.addView(specimenTitle);
        rockPhoto = new ImageView(this);
        rockPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        rockPhoto.setBackgroundColor(Color.rgb(12, 18, 26));
        rockPhoto.setContentDescription("当前火山岩真实标本照片");
        root.addView(rockPhoto, new LinearLayout.LayoutParams(-1, dp(220)));

        photoCredit = new TextView(this);
        photoCredit.setTextColor(Color.rgb(174, 197, 216));
        photoCredit.setTextSize(11);
        photoCredit.setPadding(dp(6), dp(6), dp(6), dp(2));
        root.addView(photoCredit);

        photoSourceButton = new Button(this);
        photoSourceButton.setText("查看照片来源与授权");
        photoSourceButton.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(photoSourceUrl())));
            } catch (Exception ignored) {
                Toast.makeText(this, "暂时无法打开照片来源页面", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(photoSourceButton, new LinearLayout.LayoutParams(-1, dp(44)));

        TextView conceptTitle = label("内部结构纹理模拟 · 程序生成示意（非实物照片）");
        root.addView(conceptTitle);
        root.addView(new RockSpecimenView(this), new LinearLayout.LayoutParams(-1, dp(174)));

        status = new TextView(this);
        status.setTextColor(Color.rgb(226, 234, 243));
        status.setTextSize(13);
        status.setPadding(6, 8, 6, 4);
        root.addView(status);

        metrics = new TextView(this);
        metrics.setTextColor(Color.rgb(174, 197, 216));
        metrics.setTextSize(12);
        metrics.setPadding(6, 2, 6, 10);
        root.addView(metrics);

        TextView profileTitle = label("岩石识别档案 · 典型产地");
        root.addView(profileTitle);
        rockProfile = new TextView(this);
        rockProfile.setTextColor(Color.rgb(226, 232, 238));
        rockProfile.setTextSize(13);
        rockProfile.setLineSpacing(dp(3), 1.0f);
        rockProfile.setPadding(dp(14), dp(12), dp(14), dp(14));
        android.graphics.drawable.GradientDrawable profileBg = new android.graphics.drawable.GradientDrawable();
        profileBg.setColor(Color.rgb(34, 45, 59));
        profileBg.setCornerRadius(dp(12));
        profileBg.setStroke(dp(1), Color.rgb(75, 91, 108));
        rockProfile.setBackground(profileBg);
        root.addView(rockProfile, new LinearLayout.LayoutParams(-1, -2));

        root.addView(label("岩石对照分析"));
        Spinner comparePicker = new Spinner(this);
        String[] compareOptions = {"玄武岩", "浮岩", "黑曜岩", "流纹岩", "安山岩", "火山渣"};
        ArrayAdapter<String> compareAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, compareOptions);
        compareAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        comparePicker.setAdapter(compareAdapter);
        comparePicker.setSelection(1);
        comparePicker.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                compareRock = compareOptions[position];
                if (compareText != null) compareText.setText(comparisonText());
            }
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });
        root.addView(comparePicker, new LinearLayout.LayoutParams(-1, dp(48)));
        compareText = new TextView(this);
        compareText.setTextColor(Color.rgb(218, 228, 238));
        compareText.setTextSize(12);
        compareText.setPadding(dp(12), dp(10), dp(12), dp(12));
        android.graphics.drawable.GradientDrawable compareBg = new android.graphics.drawable.GradientDrawable();
        compareBg.setColor(Color.rgb(29, 39, 52));
        compareBg.setCornerRadius(dp(10));
        compareText.setBackground(compareBg);
        root.addView(compareText, new LinearLayout.LayoutParams(-1, -2));

        root.addView(label("岩体节理与构造图谱"));
        TextView jointIntro = new TextView(this);
        jointIntro.setText("观察火山岩冷却收缩与岩体破裂形成的典型几何形态。下方三维结构为原创概念模型，可单指拖动旋转、双指缩放。");
        jointIntro.setTextColor(Color.rgb(174, 197, 216));
        jointIntro.setTextSize(12);
        jointIntro.setPadding(dp(6), dp(2), dp(6), dp(8));
        root.addView(jointIntro);

        HorizontalScrollView jointChoices = new HorizontalScrollView(this);
        LinearLayout jointChoiceRow = new LinearLayout(this);
        String[] jointTypes = {"柱状节理", "板状节理", "块状节理", "放射状节理"};
        for (String item : jointTypes) {
            Button b = new Button(this);
            b.setText(item);
            b.setTextSize(11);
            b.setOnClickListener(v -> {
                jointType = item;
                refreshJointPanel();
            });
            jointChoiceRow.addView(b);
        }
        jointChoices.addView(jointChoiceRow);
        root.addView(jointChoices);

        TextView jointPhotoTitle = label("典型野外照片 · 柱状节理实例");
        root.addView(jointPhotoTitle);
        jointPhoto = new ImageView(this);
        jointPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        jointPhoto.setBackgroundColor(Color.rgb(12, 18, 26));
        root.addView(jointPhoto, new LinearLayout.LayoutParams(-1, dp(210)));
        jointPhotoCredit = new TextView(this);
        jointPhotoCredit.setTextColor(Color.rgb(174, 197, 216));
        jointPhotoCredit.setTextSize(11);
        jointPhotoCredit.setPadding(dp(6), dp(5), dp(6), dp(3));
        root.addView(jointPhotoCredit);
        Button jointSource = new Button(this);
        jointSource.setText("查看节理照片来源与授权");
        jointSource.setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://commons.wikimedia.org/wiki/File:Columnar_joints.jpg")));
            } catch (Exception ignored) {
                Toast.makeText(this, "暂时无法打开照片来源页面", Toast.LENGTH_SHORT).show();
            }
        });
        root.addView(jointSource, new LinearLayout.LayoutParams(-1, dp(42)));

        root.addView(label("三维节理结构模型 · 可交互"));
        jointView = new JointStructureView(this);
        root.addView(jointView, new LinearLayout.LayoutParams(-1, dp(310)));
        jointInfo = new TextView(this);
        jointInfo.setTextColor(Color.rgb(226, 232, 238));
        jointInfo.setTextSize(12);
        jointInfo.setLineSpacing(dp(3), 1f);
        jointInfo.setPadding(dp(12), dp(10), dp(12), dp(12));
        android.graphics.drawable.GradientDrawable jointBg = new android.graphics.drawable.GradientDrawable();
        jointBg.setColor(Color.rgb(34, 45, 59));
        jointBg.setCornerRadius(dp(10));
        jointBg.setStroke(dp(1), Color.rgb(75, 91, 108));
        jointInfo.setBackground(jointBg);
        root.addView(jointInfo, new LinearLayout.LayoutParams(-1, -2));

        heat = addSlider(root, "岩浆温度参数", 78);
        gas = addSlider(root, "挥发分含量", 45);
        cooling = addSlider(root, "冷却速率", 55);

        TextView note = new TextView(this);
        note.setText("科学说明：当前为参数驱动的教学概念模型。孔隙率、晶粒尺度等为模型估算/示意指标，不代表真实样品检测值，也不是经验证的流体动力学或结晶数值求解结果。");
        note.setTextColor(Color.rgb(145, 161, 177));
        note.setTextSize(11);
        note.setPadding(6, 12, 6, 4);
        root.addView(note);

        setContentView(scroll);
        refresh();
        refreshJointPanel();
    }

    private void refreshJointPanel() {
        if (jointInfo == null || jointView == null) return;
        jointView.invalidate();
        if ("柱状节理".equals(jointType)) {
            jointPhoto.setVisibility(View.VISIBLE);
            jointPhotoCredit.setText("照片：Columnar joints near Naches, Washington；作者 Boomersooner6553；CC0 1.0（公共领域奉献）。");
            if (jointPhoto.getDrawable() == null) {
                try (InputStream input = getAssets().open("joints/columnar-joints.jpg")) {
                    Bitmap bitmap = BitmapFactory.decodeStream(input);
                    if (bitmap != null) jointPhoto.setImageBitmap(bitmap);
                } catch (Exception ignored) {
                    jointPhotoCredit.setText("真实照片未能载入；请检查 APK 是否包含节理照片资源。");
                }
            }
            jointInfo.setText("柱状节理\n常见于厚层熔岩流或浅成岩体冷却收缩过程中。裂隙向岩体内部延伸，形成近似柱体；横截面常呈五边形、六边形或不规则多边形，并非全部都是规则六边形。\n观察要点：柱体长轴方向、横截面多边形、柱间裂隙、节理间距及局部弯曲。");
        } else {
            jointPhoto.setVisibility(View.GONE);
            jointPhotoCredit.setText("当前类型显示原创结构示意；本版本暂未配置对应实地照片。");
            if ("板状节理".equals(jointType)) {
                jointInfo.setText("板状节理\n岩体沿近似平行的裂隙面分割为板片状或层片状单元。节理面间距、倾角与岩体冷却/卸荷条件有关，需结合现场产状判断。");
            } else if ("块状节理".equals(jointType)) {
                jointInfo.setText("块状节理\n两组或多组节理相交，将岩体分割成块状、棱柱状或不规则多面体。块体形状取决于节理组数、交角、间距和连续性。");
            } else {
                jointInfo.setText("放射状节理\n裂隙从局部中心向外呈扇形或放射状展开，可见于局部冷却收缩或特定岩体构造中。实际产状可能叠加环状、弧形及其他节理组。");
            }
        }
    }

    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }

    private TextView label(String value) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextColor(Color.WHITE);
        t.setTextSize(14);
        t.setTypeface(null, Typeface.BOLD);
        t.setPadding(6, 10, 6, 2);
        return t;
    }

    private SeekBar addSlider(LinearLayout root, String name, int value) {
        TextView t = label(name);
        root.addView(t);
        SeekBar s = new SeekBar(this);
        s.setMax(100);
        s.setProgress(value);
        s.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar b, int p, boolean user) { refresh(); }
            public void onStartTrackingTouch(SeekBar b) {}
            public void onStopTrackingTouch(SeekBar b) {}
        });
        root.addView(s);
        return s;
    }

    private void togglePlayback() {
        playing = !playing;
        if (playing) {
            playButton.setText("Ⅱ 暂停模拟");
            handler.post(ticker);
        } else {
            pausePlayback();
        }
    }

    private void pausePlayback() {
        playing = false;
        handler.removeCallbacks(ticker);
        if (playButton != null) playButton.setText("▶ 继续模拟");
    }

    private void refresh() {
        if (volcanoView == null || heat == null || gas == null || cooling == null) return;
        int h = heat.getProgress(), g = gas.getProgress(), c = cooling.getProgress();
        String stage = progress < 18 ? "阶段 1：岩浆房蓄积与升温"
                : progress < 42 ? "阶段 2：岩浆沿通道上升"
                : progress < 68 ? "阶段 3：喷发与熔岩释放"
                : progress < 86 ? "阶段 4：熔岩流动、脱气与降温"
                : "阶段 5：冷却结晶与岩石固结";
        stageText.setText(stage + "   |   " + progress + "%");
        String texture = textureName();
        updateRockPhoto();
        status.setText("当前样本：" + rock + "   ·   典型结构：" + texture);
        int porosity = estimatedPorosity(g);
        int grain = Math.max(1, (100 - c) * (h + 20) / 120);
        String poreText = "模型孔隙倾向：" + porosity + "%（估算）";
        String grainText = "相对晶粒尺度指数：" + grain + "（示意）";
        String gasText = g > 70 ? "脱气倾向：较强" : g > 35 ? "脱气倾向：中等" : "脱气倾向：较弱";
        metrics.setText(poreText + "    |    " + grainText + "\n" + gasText + "    |    冷却参数：" + c + "%");
        volcanoView.invalidate();
    }

    private void updateRockPhoto() {
        if (rockPhoto == null || rock.equals(loadedPhotoRock)) return;
        String file = photoAssetName();
        try (InputStream input = getAssets().open("rocks/" + file)) {
            Bitmap bitmap = BitmapFactory.decodeStream(input);
            if (bitmap != null) {
                rockPhoto.setImageBitmap(bitmap);
                rockPhoto.setContentDescription(rock + "真实标本照片");
                photoCredit.setText(photoCreditText());
                loadedPhotoRock = rock;
            } else {
                rockPhoto.setImageDrawable(null);
                photoCredit.setText("照片暂不可用；下方为程序生成的结构示意图。");
            }
        } catch (Exception e) {
            rockPhoto.setImageDrawable(null);
            photoCredit.setText("照片资源未能载入；请检查本次 APK 构建是否包含标本照片。");
        }
    }

    private String photoAssetName() {
        if ("浮岩".equals(rock)) return "pumice.jpg";
        if ("黑曜岩".equals(rock)) return "obsidian.jpg";
        if ("流纹岩".equals(rock)) return "rhyolite.jpg";
        if ("安山岩".equals(rock)) return "andesite.jpg";
        if ("火山渣".equals(rock)) return "scoria.jpg";
        return "basalt.jpg";
    }

    private String photoCreditText() {
        if ("浮岩".equals(rock)) return "标本：美国加利福尼亚州 Mono County；摄影：Mike Davis / GeoDIL；CC0 1.0。";
        if ("黑曜岩".equals(rock)) return "标本照片：Obsidian stone；作者：Ziongarage；CC0 1.0。";
        if ("流纹岩".equals(rock)) return "标本照片：Rhyolite Sample；作者：Natalie Winsor；CC BY-SA 4.0。";
        if ("安山岩".equals(rock)) return "标本照片：Andesite 手标本近照；作者：Andrea R Bair；CC BY-SA 4.0。";
        if ("火山渣".equals(rock)) return "标本：美国 Idaho 州 Martin；作者：B. Domangue；CC BY-SA 4.0。";
        return "标本照片：Lotterberg basalt；作者：Tecty；CC BY-SA 3.0。";
    }

    private String photoSourceUrl() {
        if ("浮岩".equals(rock)) return "https://commons.wikimedia.org/wiki/File:Pumice_(GeoDIL_number_-_415).jpg";
        if ("黑曜岩".equals(rock)) return "https://commons.wikimedia.org/wiki/File:Obsidian_stone.jpg";
        if ("流纹岩".equals(rock)) return "https://commons.wikimedia.org/wiki/File:Rhyolite_Sample.jpg";
        if ("安山岩".equals(rock)) return "https://commons.wikimedia.org/wiki/File:Andesite.jpg";
        if ("火山渣".equals(rock)) return "https://commons.wikimedia.org/wiki/File:Scoria_-_Igneous_Rock.jpg";
        return "https://commons.wikimedia.org/wiki/File:Lotterberg_basalt.jpg";
    }

    private String rockProfileText() {
        if ("玄武岩".equals(rock)) return "外观与结构：通常深灰至黑色，细粒或隐晶质；常见气孔、杏仁构造，厚层熔岩流可形成柱状节理。\n\n野外辨识：颜色偏深、整体致密，斑晶可能为橄榄石或辉石；气孔大小和多少变化很大。\n\n典型分布：夏威夷盾状火山、冰岛裂隙喷发区、中国峨眉山大火成岩省等。\n\n形成提示：多与低黏度玄武质熔岩流有关；具体矿物组成和构造仍需薄片或实验分析确认。";
        if ("浮岩".equals(rock)) return "外观与结构：浅灰、米白或淡褐色，泡沫状玻璃质结构，孔洞密集，常有极低体积密度。\n\n野外辨识：孔隙丰富、质轻，孔壁多为玻璃质；并非所有浅色多孔火山岩都是浮岩。\n\n典型分布：意大利利帕里群岛、希腊圣托里尼，以及世界各地富硅质爆炸式喷发沉积区。\n\n形成提示：富挥发分岩浆快速减压，气泡大量膨胀并被淬冷保存。";
        if ("黑曜岩".equals(rock)) return "外观与结构：黑色或深褐色，玻璃光泽明显，常见贝壳状断口；可见流纹、条带或少量晶体。\n\n野外辨识：断口锐利且呈弧形贝壳状，整体玻璃质；风化表面可能失去光泽。\n\n典型分布：美国黄石火山地区、墨西哥中部火山带、土耳其及亚美尼亚部分火山地带。\n\n形成提示：富硅熔岩快速冷却，晶体来不及充分生长而形成天然火山玻璃。";
        if ("流纹岩".equals(rock)) return "外观与结构：常见浅灰、粉红、淡褐色；细粒基质中可含石英、长石斑晶，常见流纹构造。\n\n野外辨识：观察浅色基调、石英/长石斑晶及熔岩流动形成的条带；与凝灰岩等需结合结构区分。\n\n典型分布：美国黄石地区、新西兰陶波火山带、意大利及其他大陆弧和大陆内部硅质火山区。\n\n形成提示：富硅、黏度较高的岩浆，常形成穹丘、熔岩流或爆发碎屑沉积。";
        if ("安山岩".equals(rock)) return "外观与结构：中性火山岩，灰色至暗灰色常见；斑状结构较典型，斑晶常见斜长石，也可含辉石或角闪石。\n\n野外辨识：留意浅色长石斑晶与较暗细粒基质的对比；仅凭颜色不能可靠定名。\n\n典型分布：安第斯山脉、日本岛弧、印度尼西亚及环太平洋火山带。\n\n形成提示：常见于俯冲带相关火山作用，岩浆演化程度和含水条件差异较大。";
        return "外观与结构：通常暗红、褐色或黑色，表面粗糙，含较多不规则气孔；常呈火山渣锥或熔渣状堆积。\n\n野外辨识：多孔但孔洞通常较浮岩粗大、不规则，常见氧化形成的红褐色表面。\n\n典型分布：夏威夷火山渣锥、墨西哥帕里库廷火山及全球玄武质/安山质火山渣锥。\n\n形成提示：富气泡熔岩喷出后破碎、飞溅并快速冷却，形成多孔火山碎屑。";
    }

    private String comparisonText() {
        if (rock.equals(compareRock)) return "当前样本与对照样本相同。请选择另一种岩石，比较结构、成因与产地。";
        return "当前样本：" + rock + "\n对照样本：" + compareRock + "\n\n" +
                "结构差异：" + textureFor(rock) + "；对照为" + textureFor(compareRock) + "。\n" +
                "成因差异：" + originFor(rock) + "；对照为" + originFor(compareRock) + "。\n" +
                "辨识提醒：颜色和单一外观特征不能独立定名，应综合观察颗粒、气孔、玻璃质、斑晶及产状；必要时结合薄片、矿物学或地球化学分析。";
    }

    private String textureFor(String name) {
        if ("浮岩".equals(name)) return "密集细小气孔、泡沫状玻璃质";
        if ("黑曜岩".equals(name)) return "玻璃质、贝壳状断口";
        if ("流纹岩".equals(name)) return "细粒基质、石英/长石斑晶及流纹";
        if ("安山岩".equals(name)) return "常见斜长石斑晶与细粒基质";
        if ("火山渣".equals(name)) return "粗大不规则气孔、粗糙熔渣状";
        return "细粒至隐晶质，局部气孔或杏仁构造";
    }

    private String originFor(String name) {
        if ("浮岩".equals(name)) return "富气泡的富硅岩浆快速减压淬冷";
        if ("黑曜岩".equals(name)) return "富硅熔岩快速冷却形成天然火山玻璃";
        if ("流纹岩".equals(name)) return "富硅、高黏度岩浆喷出或浅部侵位";
        if ("安山岩".equals(name)) return "常见于俯冲带岩浆作用";
        if ("火山渣".equals(name)) return "富气泡熔岩飞溅、破碎并快速固结";
        return "低硅、相对低黏度玄武质熔岩喷出冷却";
    }

    private int estimatedPorosity(int g) {
        int base = "浮岩".equals(rock) ? 55 : "火山渣".equals(rock) ? 38 : "黑曜岩".equals(rock) ? 2 : 12;
        return Math.min(85, Math.max(1, base + (g - 45) / 3));
    }

    private String textureName() {
        if ("浮岩".equals(rock)) return "泡沫状、高孔隙玻璃质";
        if ("黑曜岩".equals(rock)) return "火山玻璃质、贝壳状断口";
        if ("流纹岩".equals(rock)) return "流纹构造、常见斑状结构";
        if ("安山岩".equals(rock)) return "斑状结构、斜长石斑晶";
        if ("火山渣".equals(rock)) return "不规则气孔、粗糙多孔";
        return "隐晶质/微晶质，可见气孔或杏仁构造";
    }

    @Override protected void onPause() {
        super.onPause();
        pausePlayback();
    }


    class JointStructureView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float rotation = -0.35f, scale = 1f, lastX, lastY, lastDistance;
        private boolean pinching = false;
        JointStructureView(Context c) { super(c); setLayerType(View.LAYER_TYPE_SOFTWARE, null); }
        private void color(Canvas c, int col) { paint.setColor(col); paint.setStyle(Paint.Style.FILL); paint.setShader(null); }
        private void polygon(Canvas c, float cx, float cy, float radius, int sides, float angle, int fill, int edge) {
            Path path = new Path();
            for (int i=0;i<sides;i++) {
                double a = angle + Math.PI*2*i/sides;
                float x = cx + (float)Math.cos(a)*radius;
                float y = cy + (float)Math.sin(a)*radius;
                if (i==0) path.moveTo(x,y); else path.lineTo(x,y);
            }
            path.close();
            color(c, fill); c.drawPath(path, paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(1.2f)); paint.setColor(edge);
            c.drawPath(path, paint); paint.setStyle(Paint.Style.FILL);
        }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            paint.setShader(new LinearGradient(0,0,0,h,Color.rgb(37,53,70),Color.rgb(12,19,29),Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(12),dp(12),paint); paint.setShader(null);
            c.save();
            c.translate(w*.5f,h*.54f);
            c.scale(scale,scale);
            if ("柱状节理".equals(jointType)) drawColumns(c);
            else if ("板状节理".equals(jointType)) drawPlaty(c);
            else if ("块状节理".equals(jointType)) drawBlocky(c);
            else drawRadial(c);
            c.restore();
            color(c,Color.rgb(224,233,241)); paint.setTextSize(dp(11));
            c.drawText("拖动旋转  ·  双指缩放  ·  双击复位",dp(10),h-dp(12),paint);
        }
        private void drawColumns(Canvas c) {
            int rows=4, cols=5; float r=dp(23), dx=dp(43), dy=dp(34);
            for(int row=rows-1;row>=0;row--) for(int col=0;col<cols;col++) {
                float x=(col-(cols-1)*.5f)*dx + (row%2)*dx*.5f;
                float y=(row-(rows-1)*.5f)*dy;
                float depth=(float)Math.sin(rotation)*dp(7);
                float topY=y-dp(40)+depth;
                float bottomY=y+dp(28);
                float shade= (float)Math.cos(rotation);
                int top=Color.rgb(132,139,139), side=Color.rgb(71,83,87), front=Color.rgb(96,108,109);
                Path sidePath=new Path(); sidePath.moveTo(x-r*.82f,topY); sidePath.lineTo(x+r*.75f,topY); sidePath.lineTo(x+r*.75f,bottomY); sidePath.lineTo(x-r*.82f,bottomY); sidePath.close();
                color(c,side); c.drawPath(sidePath,paint);
                polygon(c,x,topY,r,6,rotation*.18f,top,Color.rgb(194,199,190));
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(1.2f)); paint.setColor(Color.rgb(35,44,49));
                c.drawLine(x-r*.82f,topY,x-r*.82f,bottomY,paint);
                c.drawLine(x+r*.75f,topY,x+r*.75f,bottomY,paint); paint.setStyle(Paint.Style.FILL);
            }
            // Hexagonal joint map inset
            color(c,Color.rgb(14,22,31)); c.drawRoundRect(-wInset(),-dp(122),-dp(63),-dp(54),dp(6),dp(6),paint);
            for(int y=0;y<3;y++) for(int x=0;x<3;x++) polygon(c,-wInset()+dp(14)+x*dp(17)+(y%2)*dp(8),-dp(106)+y*dp(17),dp(9),6,0,Color.rgb(112,126,126),Color.rgb(216,218,206));
        }
        private float wInset(){ return dp(112); }
        private void drawPlaty(Canvas c) {
            for(int i=5;i>=0;i--) {
                float off=i*dp(13);
                Path slab=new Path(); slab.moveTo(-dp(105)+off,-dp(45)+off*.25f); slab.lineTo(dp(93)+off,-dp(45)+off*.25f);
                slab.lineTo(dp(105)+off,dp(12)+off*.25f); slab.lineTo(-dp(93)+off,dp(12)+off*.25f); slab.close();
                color(c,Color.rgb(83+i*7,98+i*6,105+i*5)); c.drawPath(slab,paint);
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(1.4f)); paint.setColor(Color.rgb(205,196,171)); c.drawPath(slab,paint); paint.setStyle(Paint.Style.FILL);
            }
        }
        private void drawBlocky(Canvas c) {
            for(int y=0;y<3;y++) for(int x=0;x<4;x++) {
                float px=(x-1.5f)*dp(49), py=(y-1)*dp(52);
                float skew=(float)Math.sin(rotation+ x*.7f+y)*dp(7);
                Path block=new Path(); block.moveTo(px-dp(20),py-dp(17)); block.lineTo(px+dp(17),py-dp(21)+skew);
                block.lineTo(px+dp(22),py+dp(14)); block.lineTo(px-dp(14),py+dp(20)); block.close();
                color(c,Color.rgb(91+x*8+y*4,102+x*5,103+y*6)); c.drawPath(block,paint);
                paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); paint.setColor(Color.rgb(25,34,41)); c.drawPath(block,paint); paint.setStyle(Paint.Style.FILL);
            }
        }
        private void drawRadial(Canvas c) {
            float radius=dp(96);
            color(c,Color.rgb(104,111,105)); c.drawCircle(0,0,dp(20),paint);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(5)); paint.setColor(Color.rgb(202,190,159));
            for(int i=0;i<12;i++) {
                float a=(float)(i*Math.PI/6)+rotation;
                c.drawLine((float)Math.cos(a)*dp(18),(float)Math.sin(a)*dp(18),(float)Math.cos(a)*radius,(float)Math.sin(a)*radius,paint);
            }
            paint.setStyle(Paint.Style.FILL);
            for(int i=0;i<12;i++) {
                float a=(float)(i*Math.PI/6)+rotation;
                polygon(c,(float)Math.cos(a)*dp(65),(float)Math.sin(a)*dp(65),dp(19),5,a,Color.rgb(105,119,116),Color.rgb(213,204,177));
            }
        }
        @Override public boolean onTouchEvent(android.view.MotionEvent e) {
            int action=e.getActionMasked();
            if(action==MotionEvent.ACTION_POINTER_DOWN) { pinching=true; lastDistance=distance(e); return true; }
            if(action==MotionEvent.ACTION_MOVE) {
                if(e.getPointerCount()>=2) {
                    float d=distance(e); if(lastDistance>0) scale=Math.max(.65f,Math.min(1.8f,scale*d/lastDistance)); lastDistance=d; pinching=true;
                } else if(!pinching) {
                    rotation += (e.getX()-lastX)/dp(180);
                }
                lastX=e.getX(); lastY=e.getY(); invalidate(); return true;
            }
            if(action==MotionEvent.ACTION_DOWN) { lastX=e.getX(); lastY=e.getY(); pinching=false; return true; }
            if(action==MotionEvent.ACTION_UP) { performClick(); pinching=false; lastDistance=0; return true; }
            if(action==MotionEvent.ACTION_POINTER_UP) { pinching=false; lastDistance=0; return true; }
            return true;
        }
        private float distance(MotionEvent e) {
            if(e.getPointerCount()<2) return 0;
            float dx=e.getX(0)-e.getX(1), dy=e.getY(0)-e.getY(1);
            return (float)Math.sqrt(dx*dx+dy*dy);
        }
        @Override public boolean performClick() { super.performClick(); return true; }
    }

    class RockSpecimenView extends View {
        private final Paint q = new Paint(Paint.ANTI_ALIAS_FLAG);
        RockSpecimenView(Context c) { super(c); }
        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w=getWidth(), h=getHeight();
            q.setShader(new LinearGradient(0,0,0,h,Color.rgb(37,48,61),Color.rgb(15,21,30),Shader.TileMode.CLAMP));
            c.drawRoundRect(0,0,w,h,dp(12),dp(12),q); q.setShader(null);
            float cx=w*.50f, cy=h*.52f, rx=Math.min(w*.31f,h*.38f), ry=h*.34f;
            int base=Color.rgb(70,75,78), hi=Color.rgb(130,135,133);
            if ("浮岩".equals(rock)) { base=Color.rgb(185,174,151); hi=Color.rgb(235,225,202); }
            else if ("黑曜岩".equals(rock)) { base=Color.rgb(17,22,29); hi=Color.rgb(88,100,111); }
            else if ("流纹岩".equals(rock)) { base=Color.rgb(151,126,108); hi=Color.rgb(211,190,166); }
            else if ("安山岩".equals(rock)) { base=Color.rgb(77,81,79); hi=Color.rgb(145,145,132); }
            else if ("火山渣".equals(rock)) { base=Color.rgb(87,48,38); hi=Color.rgb(151,91,62); }
            Path stone=new Path();
            for(int i=0;i<18;i++) {
                double a=Math.PI*2*i/18.0;
                float wobble=.84f+(float)((i*37%11)/45.0);
                float x=cx+(float)Math.cos(a)*rx*wobble;
                float y=cy+(float)Math.sin(a)*ry*wobble;
                if(i==0) stone.moveTo(x,y); else stone.lineTo(x,y);
            }
            stone.close();
            q.setShader(new LinearGradient(cx-rx,cy-ry,cx+rx,cy+ry,hi,base,Shader.TileMode.CLAMP));
            c.drawPath(stone,q); q.setShader(null);
            q.setColor(Color.argb(65,0,0,0)); q.setStyle(Paint.Style.STROKE); q.setStrokeWidth(dp(2));
            c.drawPath(stone,q); q.setStyle(Paint.Style.FILL);
            if ("浮岩".equals(rock) || "火山渣".equals(rock)) {
                for(int i=0;i<34;i++) {
                    float x=cx+(float)Math.sin(i*12.7)*rx*.78f;
                    float y=cy+(float)Math.cos(i*8.3)*ry*.76f;
                    float r=dp(2)+(i%5)*dp(1.2f);
                    q.setColor(Color.argb(100,20,20,20)); c.drawCircle(x,y,r,q);
                    q.setColor(Color.argb(80,245,220,180)); c.drawCircle(x-r*.25f,y-r*.25f,r*.48f,q);
                }
            } else if ("黑曜岩".equals(rock)) {
                q.setColor(Color.argb(150,205,220,230)); q.setStrokeWidth(dp(3));
                c.drawArc(cx-rx*.8f,cy-ry*.55f,cx+rx*.25f,cy+ry*.35f,205,78,false,q);
                q.setStrokeWidth(dp(1)); c.drawLine(cx-rx*.35f,cy+ry*.48f,cx+rx*.65f,cy+ry*.05f,q);
            } else if ("流纹岩".equals(rock)) {
                for(int i=0;i<7;i++) {
                    q.setColor(Color.argb(95,i%2==0?240:35,i%2==0?218:35,i%2==0?184:35));
                    q.setStrokeWidth(dp(3));
                    c.drawLine(cx-rx*.8f,cy-ry*.55f+i*ry*.16f,cx+rx*.8f,cy-ry*.43f+i*ry*.16f,q);
                }
            } else {
                for(int i=0;i<28;i++) {
                    float x=cx+(float)Math.sin(i*4.1)*rx*.72f;
                    float y=cy+(float)Math.cos(i*2.7)*ry*.70f;
                    q.setColor(i%4==0?Color.rgb(205,190,158):Color.rgb(48,52,52));
                    c.drawCircle(x,y,dp(1.5f+i%3),q);
                }
            }
            q.setColor(Color.rgb(218,226,234)); q.setTextSize(dp(11));
            c.drawText(rock+" · 纹理概念图（非实物照片）",dp(12),h-dp(12),q);
        }
    }

    class VolcanoView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        VolcanoView(Context c) { super(c); }
        private void fill(Paint paint, int color) { paint.setStyle(Paint.Style.FILL); paint.setColor(color); paint.setShader(null); }
        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth(), h = getHeight();
            canvas.drawColor(Color.rgb(10, 16, 25));
            p.setShader(new LinearGradient(0, 0, 0, h, Color.rgb(29, 48, 65), Color.rgb(9, 14, 22), Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, p);
            p.setShader(null);

            float ground = h * .59f;
            fill(p, Color.rgb(82, 72, 65));
            Path land = new Path();
            land.moveTo(0, ground);
            land.lineTo(w*.18f, ground*.98f);
            land.lineTo(w*.34f, ground*.46f);
            land.lineTo(w*.46f, ground*.30f);
            land.lineTo(w*.55f, ground*.34f);
            land.lineTo(w*.69f, ground*.90f);
            land.lineTo(w, ground);
            land.lineTo(w, h);
            land.lineTo(0, h);
            land.close();
            canvas.drawPath(land, p);

            // magma chamber and conduit
            fill(p, Color.rgb(87, 42, 34));
            canvas.drawOval(w*.30f, h*.76f, w*.70f, h*.96f, p);
            fill(p, Color.rgb(244, 83, 28));
            canvas.drawOval(w*.34f, h*.79f, w*.66f, h*.93f, p);
            fill(p, Color.rgb(105, 47, 36));
            canvas.drawRoundRect(w*.445f, h*.39f, w*.555f, h*.83f, 18, 18, p);
            fill(p, Color.rgb(255, 103, 30));
            canvas.drawRoundRect(w*.468f, h*.41f, w*.532f, h*.83f, 12, 12, p);

            // lava at the vent expands as eruption progresses
            float eruption = Math.max(0, Math.min(1, (progress - 35) / 32f));
            fill(p, Color.rgb(255, 111, 30));
            canvas.drawOval(w*(.43f - .15f*eruption), h*.285f,
                    w*(.57f + .15f*eruption), h*.34f, p);

            // animated plume and ejecta: deterministic positions, progress-driven
            if (progress >= 38 && progress < 88) {
                for (int i = 0; i < 16; i++) {
                    float seed = i * 17.31f;
                    float x = w*.5f + (float)Math.sin(seed + progress*.13f) * (10 + i*2.2f);
                    float y = h*.30f - ((progress*2.3f + i*23) % (h*.25f));
                    float r = 2.5f + (i % 4);
                    fill(p, i % 3 == 0 ? Color.rgb(255, 211, 123) : Color.rgb(255, 119, 48));
                    canvas.drawCircle(x, y, r, p);
                }
                p.setColor(Color.argb(90, 190, 190, 185));
                for (int i=0;i<5;i++) {
                    float x=w*.5f+(i-2)*19+(float)Math.sin(progress*.06f+i)*8;
                    float y=h*.20f-i*17;
                    canvas.drawCircle(x,y,13+i*3,p);
                }
            }

            // cooling lava flow becomes visible late in the sequence
            if (progress > 58) {
                float cool = (progress - 58) / 42f;
                p.setColor(Color.rgb(105, 47, 35));
                Path flow = new Path();
                flow.moveTo(w*.47f, ground*.98f);
                flow.quadTo(w*.30f, ground*1.08f, w*.08f, ground*1.12f);
                flow.lineTo(w*.04f, ground*1.18f);
                flow.quadTo(w*.34f, ground*1.14f, w*.50f, ground*1.05f);
                flow.close();
                canvas.drawPath(flow, p);
                p.setColor(Color.rgb(255, (int)(105 + 70*cool), 35));
                canvas.drawOval(w*.10f, ground*1.08f, w*.47f, ground*1.13f, p);
            }

            p.setColor(Color.WHITE);
            p.setTextSize(13);
            canvas.drawText("火山剖面 · 概念过程模型", 12, 20, p);
            p.setTextSize(11);
            p.setColor(Color.rgb(220, 228, 236));
            canvas.drawText("火山口", w*.58f, h*.27f, p);
            canvas.drawText("岩浆通道", w*.57f, h*.54f, p);
            canvas.drawText("岩浆房", w*.70f, h*.88f, p);

            drawMicroTexture(canvas, w, h);
        }

        private void drawMicroTexture(Canvas canvas, float w, float h) {
            float cx = w*.82f, cy = h*.47f, r = Math.min(w,h)*.105f;
            p.setStyle(Paint.Style.STROKE);
            p.setStrokeWidth(1.5f);
            p.setColor(Color.rgb(232, 179, 126));
            canvas.drawCircle(cx, cy, r, p);
            p.setStyle(Paint.Style.FILL);
            if ("浮岩".equals(rock) || "火山渣".equals(rock)) {
                p.setColor(Color.rgb(226, 207, 176));
                for (int i=0;i<13;i++) {
                    double a = i*2.399;
                    float x = cx + (float)Math.cos(a)*r*(.18f + (i%4)*.17f);
                    float y = cy + (float)Math.sin(a)*r*(.18f + (i%4)*.17f);
                    float pore = r*(.07f + (gas.getProgress()/100f)*.10f);
                    canvas.drawCircle(x,y,pore*(.65f+(i%3)*.2f),p);
                }
            } else if ("黑曜岩".equals(rock)) {
                p.setColor(Color.rgb(31, 37, 46));
                canvas.drawCircle(cx,cy,r*.82f,p);
                p.setColor(Color.rgb(143, 159, 173));
                p.setStyle(Paint.Style.STROKE);
                p.setStrokeWidth(2);
                canvas.drawArc(cx-r*.65f,cy-r*.42f,cx+r*.48f,cy+r*.44f,205,95,false,p);
                p.setStyle(Paint.Style.FILL);
            } else if ("流纹岩".equals(rock)) {
                for(int i=0;i<5;i++) {
                    p.setColor(i%2==0?Color.rgb(190,157,127):Color.rgb(105,92,84));
                    p.setStrokeWidth(3);
                    canvas.drawLine(cx-r*.75f,cy-r*.55f+i*r*.28f,cx+r*.72f,cy-r*.40f+i*r*.28f,p);
                }
                p.setColor(Color.rgb(225,205,166));
                canvas.drawCircle(cx-r*.22f,cy-r*.12f,r*.16f,p);
                canvas.drawCircle(cx+r*.28f,cy+r*.22f,r*.11f,p);
            } else {
                p.setColor(Color.rgb(185, 171, 143));
                int count = 5 + cooling.getProgress()/12;
                for(int i=0;i<count;i++) {
                    float x=cx+(float)Math.sin(i*2.1)*r*.58f;
                    float y=cy+(float)Math.cos(i*1.7)*r*.58f;
                    canvas.drawCircle(x,y,r*(.07f + (100-cooling.getProgress())/900f),p);
                }
            }
        }
    }
}
