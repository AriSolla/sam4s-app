package com.example.registradora;

import android.alx.PtUtil;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class DrawerActivity extends AppCompatActivity {

    private static final int CASHDRAWER_OPEN_PORT = 110;
    private static final int CASHDRAWER_STATUS_PORT = 109;
    private static final int CASHDRAWER_SIGNAL_HIGH = 1;
    private static final int CASHDRAWER_SIGNAL_LOW = 0;
    private static final int CASHDRAWER_PULSE_WIDTH_MS = 80;

    private TextView txtStatus;
    private Button btnOpen;

    private volatile boolean isRunning = false;
    private Thread statusThread;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_drawer);

        PtUtil.init();

        txtStatus = findViewById(R.id.status_text);
        btnOpen = findViewById(R.id.btn_open);

        btnOpen.setOnClickListener(v -> openCashDrawer());
    }

    private void openCashDrawer() {
        PtUtil.setGpio(CASHDRAWER_OPEN_PORT, CASHDRAWER_SIGNAL_HIGH);
        try {
            Thread.sleep(CASHDRAWER_PULSE_WIDTH_MS);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
        PtUtil.setGpio(CASHDRAWER_OPEN_PORT, CASHDRAWER_SIGNAL_LOW);
    }

    @Override
    protected void onResume() {
        super.onResume();
        isRunning = true;
        startStatusThread();
    }

    @Override
    protected void onPause() {
        super.onPause();
        isRunning = false;
        if (statusThread != null) {
            statusThread.interrupt();
            statusThread = null;
        }
    }

    private void startStatusThread() {
        statusThread = new Thread(() -> {
            while (isRunning) {
                int gpioValue = PtUtil.getGpioIn(CASHDRAWER_STATUS_PORT);
                if (gpioValue == CASHDRAWER_SIGNAL_HIGH) {
                    updateStatusText("closed", Color.RED);
                } else if (gpioValue == CASHDRAWER_SIGNAL_LOW) {
                    updateStatusText("opened", Color.GREEN);
                } else {
                    updateStatusText("not found cashdrawer", Color.RED);
                }

                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    // Si interrumpen el hilo, salimos del ciclo
                    break;
                }
            }
        });
        statusThread.start();
    }

    private void updateStatusText(String status, int color) {
        runOnUiThread(() -> {
            txtStatus.setText(status);
            txtStatus.setTextColor(color);
        });
    }
}
