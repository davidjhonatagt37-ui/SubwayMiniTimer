package com.david.subwayminitimer;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View panel;
    private TextView clock, state;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long startedAt = 0L, elapsed = 0L;
    private boolean running = false;

    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            if (running) {
                clock.setText(format(elapsed + System.currentTimeMillis() - startedAt));
                handler.postDelayed(this, 50);
            }
        }
    };

    private String format(long ms) {
        long cs = (ms / 10) % 100;
        long sec = (ms / 1000) % 60;
        long min = ms / 60000;
        return String.format(Locale.US, "%02d:%02d.%02d", min, sec, cs);
    }

    private TextView makeButton(String label, LinearLayout row, Runnable action) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setTextSize(11);
        b.setGravity(Gravity.CENTER);
        b.setPadding(9, 10, 9, 10);
        b.setBackgroundColor(0xff243916);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        p.setMargins(3, 3, 3, 3);
        row.addView(b, p);
        b.setOnClickListener(v -> action.run());
        return b;
    }

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(8, 5, 8, 5);
        box.setBackgroundColor(Color.BLACK);

        TextView drag = new TextView(this);
        drag.setText("SUBWAY TIMER  •  ARRASTE AQUI");
        drag.setTextColor(0xffcccccc);
        drag.setTextSize(9);
        drag.setPadding(4, 3, 4, 5);
        box.addView(drag);

        clock = new TextView(this);
        clock.setText("00:00.00");
        clock.setTextColor(0xff7cff00);
        clock.setTextSize(25);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(5, 2, 5, 4);
        box.addView(clock);

        state = new TextView(this);
        state.setText("Pronto");
        state.setTextColor(0xffdddddd);
        state.setTextSize(9);
        state.setGravity(Gravity.CENTER);
        box.addView(state);

        LinearLayout row1 = new LinearLayout(this);
        box.addView(row1);
        makeButton("START", row1, () -> {
            if (!running) {
                running = true;
                startedAt = System.currentTimeMillis();
                state.setText("Rodando");
                handler.removeCallbacks(ticker);
                handler.post(ticker);
            }
        });
        makeButton("STOP", row1, () -> pauseTimer("Parado"));

        LinearLayout row2 = new LinearLayout(this);
        box.addView(row2);
        makeButton("RESET", row2, () -> {
            running = false;
            handler.removeCallbacks(ticker);
            elapsed = 0L;
            clock.setText("00:00.00");
            state.setText("Pronto");
        });
        makeButton("MOEDA", row2, () -> pauseTimer("Moeda!"));

        panel = box;
        int type = android.os.Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.RIGHT;
        params.x = 12;
        params.y = 130;
        windowManager.addView(panel, params);

        drag.setOnTouchListener(new View.OnTouchListener() {
            float downX, downY;
            int startX, startY;
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    downX = event.getRawX();
                    downY = event.getRawY();
                    WindowManager.LayoutParams lp =
                        (WindowManager.LayoutParams) panel.getLayoutParams();
                    startX = lp.x;
                    startY = lp.y;
                    return true;
                } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    WindowManager.LayoutParams lp =
                        (WindowManager.LayoutParams) panel.getLayoutParams();
                    lp.x = startX + (int)(downX - event.getRawX());
                    lp.y = startY + (int)(event.getRawY() - downY);
                    windowManager.updateViewLayout(panel, lp);
                    return true;
                }
                return true;
            }
        });
    }

    private void pauseTimer(String label) {
        if (running) {
            elapsed += System.currentTimeMillis() - startedAt;
            running = false;
            handler.removeCallbacks(ticker);
            clock.setText(format(elapsed));
            state.setText(label);
        }
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(ticker);
        if (panel != null && windowManager != null) windowManager.removeView(panel);
        super.onDestroy();
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_NOT_STICKY;
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
