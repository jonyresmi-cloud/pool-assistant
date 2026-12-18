package com.pool.assistant;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.*;
import android.view.*;
import android.widget.*;

public class MainActivity extends Activity {

    LinearLayout root;
    TextView status;
    PoolView pool;
    String mode = "Aim Visualizer";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUI();
    }

    void buildUI() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(18, 22, 18, 22);
        root.setBackgroundColor(Color.rgb(7, 16, 12));
        scroll.addView(root);

        TextView title = new TextView(this);
        title.setText("POOL ASSISTANT");
        title.setTextColor(Color.rgb(40, 255, 120));
        title.setTextSize(29);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("SMART BILLIARDS SYSTEM");
        subtitle.setTextColor(Color.LTGRAY);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 5, 0, 20);
        root.addView(subtitle);

        String[] modules = {
            "Aim Visualizer",
            "Bank Shot",
            "Physics Lab",
            "Shot Calculator"
        };

        for (String item : modules) {
            Button b = new Button(this);
            b.setText(item);
            b.setTextColor(Color.WHITE);
            b.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                    Color.rgb(20, 85, 48)));
            LinearLayout.LayoutParams bp =
                new LinearLayout.LayoutParams(-1, -2);
            bp.setMargins(0, 5, 0, 5);
            root.addView(b, bp);
            b.setOnClickListener(v -> showModule(item));
        }

        pool = new PoolView();
        LinearLayout.LayoutParams pp =
            new LinearLayout.LayoutParams(-1, 260);
        pp.setMargins(0, 18, 0, 8);
        root.addView(pool, pp);

        status = new TextView(this);
        status.setTextColor(Color.rgb(70, 255, 140));
        status.setTextSize(17);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 12, 0, 12);
        root.addView(status);

        showModule("Aim Visualizer");
        setContentView(scroll);
    }

    void showModule(String name) {
        mode = name;
        if (status == null) return;

        if (name.equals("Aim Visualizer")) {
            status.setText("AIM VISUALIZER\nTouch the table to aim.");
        } else if (name.equals("Bank Shot")) {
            status.setText("BANK SHOT\nWall reflection training mode.");
        } else if (name.equals("Physics Lab")) {
            status.setText("PHYSICS LAB\nOffline billiards simulation.");
        } else {
            status.setText("SHOT CALCULATOR\nTouch the table to change direction.");
        }
        if (pool != null) pool.invalidate();
    }

    class PoolView extends View {
        Paint p = new Paint(3);
        float ballX = 0.35f, ballY = 0.5f;
        float targetX = 0.72f, targetY = 0.5f;

        PoolView() { super(MainActivity.this); }

        @Override
        protected void onDraw(Canvas c) {
            super.onDraw(c);
            float w = getWidth(), h = getHeight();

            p.setColor(Color.rgb(105, 62, 30));
            c.drawRoundRect(0, 0, w, h, 18, 18, p);

            p.setColor(Color.rgb(12, 105, 65));
            c.drawRoundRect(12, 12, w-12, h-12, 12, 12, p);

            p.setColor(Color.BLACK);
            float r = 13;
            c.drawCircle(15, 15, r, p);
            c.drawCircle(w-15, 15, r, p);
            c.drawCircle(15, h-15, r, p);
            c.drawCircle(w-15, h-15, r, p);

            float x1 = ballX*w, y1 = ballY*h;
            float x2 = targetX*w, y2 = targetY*h;

            p.setColor(Color.WHITE);
            c.drawLine(x1, y1, x2, y2, p);

            p.setColor(Color.YELLOW);
            p.setStrokeWidth(3);
            c.drawLine(x1, y1, x1+(x2-x1)*1.5f,
                       y1+(y2-y1)*1.5f, p);

            p.setColor(Color.WHITE);
            c.drawCircle(x1, y1, 10, p);

            p.setColor(Color.RED);
            c.drawCircle(x2, y2, 10, p);

            p.setColor(Color.WHITE);
            p.setTextSize(13);
            c.drawText("Tap table to move target ball", 20, h-22, p);
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent e) {
            if (e.getAction() == MotionEvent.ACTION_DOWN ||
                e.getAction() == MotionEvent.ACTION_MOVE) {
                targetX = Math.max(0.08f,
                    Math.min(0.92f, e.getX()/getWidth()));
                targetY = Math.max(0.12f,
                    Math.min(0.88f, e.getY()/getHeight()));
                invalidate();
                return true;
            }
            return true;
        }
    }
}
