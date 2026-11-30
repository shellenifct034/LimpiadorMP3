package com.limpiadormp3.app;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(32, 32, 32, 32);

        TextView titulo = new TextView(this);
        titulo.setText("LimpiadorMP3");
        titulo.setTextSize(28);
        titulo.setGravity(Gravity.CENTER);

        TextView descripcion = new TextView(this);
        descripcion.setText(
            "Limpia los nombres de tus archivos musicales " +
            "y conviértelos a MP3."
        );
        descripcion.setTextSize(16);
        descripcion.setGravity(Gravity.CENTER);
        descripcion.setPadding(0, 24, 0, 0);

        layout.addView(titulo);
        layout.addView(descripcion);

        setContentView(layout);
    }
}
