package com.example.registradora;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {

    // Declaración de botones
    Button btnCashDrawer, btnKeyboard, btnPrinter, btnRearDisplay, btnSerial, btnSystem;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);


        btnCashDrawer = findViewById(R.id.btnCashDrawer);
        btnKeyboard = findViewById(R.id.btnKeyboard);
        btnPrinter = findViewById(R.id.btnPrinter);
        btnRearDisplay = findViewById(R.id.btnRearDisplay);
        btnSerial = findViewById(R.id.btnSerial);
        btnSystem = findViewById(R.id.btnSystem);


        btnPrinter.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, PrinterActivity.class);
            startActivity(intent);
        });
        btnCashDrawer.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DrawerActivity.class);
            startActivity(intent);
        });
        btnKeyboard.setOnClickListener(v -> showMessage("Keyboard"));
        btnRearDisplay.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, RearDisplayActivity.class);
            startActivity(intent);
        });
        btnSerial.setOnClickListener(v -> showMessage("Serial"));
        btnSystem.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, DemoActivity.class);
            startActivity(intent);
        });
    }

    private void showMessage(String title) {
        android.widget.Toast.makeText(this, "Botón: " + title, android.widget.Toast.LENGTH_SHORT).show();
    }
}
