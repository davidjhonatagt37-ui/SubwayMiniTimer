package com.david.subwayminitimer;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private TextView info;

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 32, 24, 24);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.rgb(8, 12, 7));

        TextView title = new TextView(this);
        title.setText("SUBWAY MINI TIMER");
        title.setTextColor(0xff7cff00);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        info = new TextView(this);
        info.setText("Timer flutuante compacto para suas partidas.");
        info.setTextColor(Color.WHITE);
        info.setTextSize(14);
        info.setGravity(Gravity.CENTER);
        info.setPadding(0, 18, 0, 18);
        root.addView(info);

        Button permission = new Button(this);
        permission.setText("1. Permitir sobreposição");
        permission.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                info.setText("Permissão já liberada. Agora abra a janela.");
            }
        });
        root.addView(permission);

        Button launch = new Button(this);
        launch.setText("2. Abrir janela flutuante");
        launch.setOnClickListener(v -> {
            if (Settings.canDrawOverlays(this)) {
                startService(new Intent(this, OverlayService.class));
                info.setText("Janela aberta. Você pode voltar ao Subway Surfers.");
            } else {
                info.setText("Primeiro libere a permissão de sobreposição.");
            }
        });
        root.addView(launch);

        TextView note = new TextView(this);
        note.setText("Protótipo manual: não detecta moedas automaticamente. Arraste pela barra superior.");
        note.setTextColor(0xffb8b8b8);
        note.setTextSize(12);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, 22, 0, 0);
        root.addView(note);
        setContentView(root);
    }
}
