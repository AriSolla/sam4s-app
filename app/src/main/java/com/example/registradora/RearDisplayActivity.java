package com.example.registradora;

import android.alx.PtUtil;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;

public class RearDisplayActivity extends AppCompatActivity implements View.OnClickListener{


    private EditText etDisplay;
    private Button btnDisplay;
    private Button btnClean;

    private static final int MAX_DISPLAY_CHAR = 8; // máximo 8 caracteres

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reardisplay);

        etDisplay = findViewById(R.id.edit_display);
        btnDisplay = findViewById(R.id.btn_display);
        btnClean = findViewById(R.id.btn_clean);

        btnDisplay.setOnClickListener(this);
        btnClean.setOnClickListener(this);

        PtUtil.init();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();

        if (id == R.id.btn_display) {
            displayText();
        } else if (id == R.id.btn_clean) {
            PtUtil.digitalClean();
        }
    }

    private void displayText() {
        String content = etDisplay.getText().toString();

        if (content.isEmpty()) {
            PtUtil.digitalClean();
        } else {
            if (content.length() > MAX_DISPLAY_CHAR) {
                content = content.substring(0, MAX_DISPLAY_CHAR);
            }
            try {
                int num = Integer.parseInt(content);
                PtUtil.digitalInteger(num);
            } catch (NumberFormatException e) {
                // Si no es número, podrías mostrar un toast o limpiar pantalla
                PtUtil.digitalClean();
            }
        }
    }
}
