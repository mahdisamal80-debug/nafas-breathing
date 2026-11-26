package com.example.nafas;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private TextView phase, seconds, cycles, status;
    private View orb;
    private Button start;
    private int step = 0, remaining = 5, count = 0;
    private boolean running = false;
    private final String[] names = {"دم", "نگه‌دار", "بازدم", "نگه‌دار"};
    private final String[] hints = {"آرام از بینی نفس بکش", "بدون فشار مکث کن", "آرام و کامل بازدم کن", "بدنت را رها کن"};
    private final int[] colors = {0xFF39A99A, 0xFF72B8AE, 0xFF4F9FBA, 0xFF72B8AE};

    private final Runnable tick = new Runnable() {
        @Override public void run() {
            if (!running) return;
            remaining--;
            if (remaining <= 0) {
                step = (step + 1) % 4;
                remaining = 5;
                if (step == 0) count++;
            }
            render();
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        getWindow().setStatusBarColor(0xFFF3F8F7);
        getWindow().setNavigationBarColor(0xFFF3F8F7);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        buildUi();
        render();
    }

    private TextView text(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private void buildUi() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 24, 28, 24);
        root.setBackgroundColor(0xFFF3F8F7);
        setContentView(root);

        TextView title = text("نَفَس", 30, 0xFF234B49);
        title.setTypeface(null, Typeface.BOLD);
        root.addView(title);
        TextView subtitle = text("یک مکث کوتاه برای آرام‌تر شدن", 15, 0xFF66817D);
        LinearLayout.LayoutParams sub = new LinearLayout.LayoutParams(-1, -2);
        sub.bottomMargin = 28; root.addView(subtitle, sub);

        orb = new View(this);
        orb.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF39A99A));
        android.graphics.drawable.GradientDrawable shape = new android.graphics.drawable.GradientDrawable();
        shape.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        shape.setColor(0xFF39A99A);
        orb.setBackground(shape);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(210, 210);
        op.bottomMargin = 26; root.addView(orb, op);

        phase = text("دم", 30, 0xFF234B49);
        phase.setTypeface(null, Typeface.BOLD);
        root.addView(phase);
        seconds = text("۵", 54, 0xFF234B49);
        seconds.setTypeface(null, Typeface.BOLD);
        root.addView(seconds);
        status = text("آرام از بینی نفس بکش", 16, 0xFF66817D);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.topMargin = 8; sp.bottomMargin = 24; root.addView(status, sp);

        cycles = text("چرخه‌های کامل: ۰", 15, 0xFF66817D);
        root.addView(cycles);

        start = new Button(this);
        start.setText("شروع تمرین");
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, 56);
        bp.topMargin = 24; root.addView(start, bp);
        start.setOnClickListener(v -> {
            if (!running) {
                running = true;
                start.setText("مکث");
                handler.removeCallbacks(tick);
                handler.postDelayed(tick, 1000);
            } else {
                running = false;
                handler.removeCallbacks(tick);
                start.setText("ادامه");
            }
        });

        Button reset = new Button(this);
        reset.setText("از نو");
        root.addView(reset, new LinearLayout.LayoutParams(-1, 48));
        reset.setOnClickListener(v -> {
            running = false; handler.removeCallbacks(tick);
            step = 0; remaining = 5; count = 0;
            start.setText("شروع تمرین"); render();
        });
        TextView footer = text("هر بخش ۵ ثانیه • چرخه کامل ۲۰ ثانیه", 13, 0xFF91A6A2);
        LinearLayout.LayoutParams fp = new LinearLayout.LayoutParams(-1, -2);
        fp.topMargin = 22; root.addView(footer, fp);
    }

    private String persian(int n) {
        String[] p = {"۰","۱","۲","۳","۴","۵","۶","۷","۸","۹"};
        return p[n];
    }

    private void render() {
        phase.setText(names[step]);
        seconds.setText(persian(remaining));
        status.setText(hints[step]);
        cycles.setText("چرخه‌های کامل: " + persian(count));
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        d.setColor(colors[step]);
        orb.setBackground(d);
        float scale = (step == 0 || step == 2) ? 1.0f : 0.82f;
        orb.animate().scaleX(scale).scaleY(scale).setDuration(4500).start();
        if (!running && start != null && start.getText().toString().equals("مکث")) start.setText("ادامه");
    }

    @Override protected void onPause() {
        super.onPause();
        if (running) {
            running = false;
            handler.removeCallbacks(tick);
            if (start != null) start.setText("ادامه");
        }
    }
}
