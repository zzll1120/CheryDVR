package com.chery.dvr;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import android.graphics.Typeface;

public class MainActivity extends Activity {

    int bg = Color.rgb(12, 18, 29);
    int card = Color.rgb(25, 35, 50);
    int blue = Color.rgb(0, 180, 255);

    LinearLayout root;

    TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    void addButton(String name) {
        Button b = new Button(this);
        b.setText(name);
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(card));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1, 58);
        p.setMargins(0, 8, 0, 8);
        root.addView(b, p);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(22, 30, 22, 22);
        root.setBackgroundColor(bg);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = text("CHERY  行车记录仪 PRO", 23, Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);

        root.addView(text("智能行车记录 · 视频管理", 14, 0xFF91A4BB));

        TextView status = text("●  等待连接行车记录仪", 16, 0xFFFFC857);
        status.setPadding(0, 30, 0, 20);
        root.addView(status);

        TextView preview = text("摄像头实时画面\n\n等待设备连接", 18, Color.WHITE);
        preview.setBackgroundColor(Color.rgb(3, 8, 15));
        root.addView(preview, new LinearLayout.LayoutParams(-1, 230));

        TextView section = text("视频管理", 20, Color.WHITE);
        section.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
        section.setPadding(0, 28, 0, 10);
        root.addView(section);

        addButton("连接行车记录仪");
        addButton("实时视频预览");
        addButton("行车录像列表");
        addButton("本地视频播放");
        addButton("录像下载管理");

        TextView footer = text(
            "设备尚未连接 · 请先连接车辆 WiFi",
            13, 0xFF91A4BB
        );
        footer.setPadding(0, 30, 0, 0);
        root.addView(footer);
    }
}
