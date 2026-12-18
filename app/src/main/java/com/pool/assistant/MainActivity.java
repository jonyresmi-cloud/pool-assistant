package com.pool.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView status;

    int green = Color.rgb(0,255,110);
    int dark = Color.rgb(13,18,15);

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        root = new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(24,35,24,24);
        root.setBackgroundColor(dark);

        TextView title = new TextView(this);
        title.setText("POOL ASSISTANT");
        title.setTextColor(green);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0,25,0,8);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SMART BILLIARDS SYSTEM");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setTextSize(12);
        root.addView(subtitle);

        addButton("AIM VISUALIZER", "Aim Visualizer açıldı");
        addButton("BANK SHOT", "Bank Shot hesablayıcısı seçildi");
        addButton("PHYSICS LAB", "Fizika laboratoriyası seçildi");
        addButton("SHOT CALCULATOR", "Zərbə hesablayıcısı seçildi");

        status = new TextView(this);
        status.setText("\nSYSTEM READY\nOffline mode");
        status.setTextColor(green);
        status.setTextSize(15);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0,35,0,0);
        root.addView(status);

        setContentView(root);
    }

    void addButton(String name, String message) {
        Button btn = new Button(this);
        btn.setText(name);
        btn.setTextColor(green);
        btn.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.rgb(28,45,34)
            )
        );
        btn.setOnClickListener(v -> status.setText(
            "\n" + message + "\n"
        ));
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(-1,65);
        p.setMargins(0,18,0,0);
        root.addView(btn,p);
    }
}
