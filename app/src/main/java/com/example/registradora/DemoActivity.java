package com.example.registradora;

import android.alx.PtUtil;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DemoActivity extends AppCompatActivity {
    private int printStatus = -1;
    private static final int PRINT_SIZE = 20;
    public static final String PRINT_FONT = "DroidSansMono.ttf";


    private TextView txtLastItemLabel;
    private TextView txtLastItemPrice;
    private TextView txtSubtotal;
    private LinearLayout itemsContainer;
    private ScrollView scrollView;

    private final List<Item> items = new ArrayList<>();
    private int scanCount = 0;
    private final StringBuilder scanBuffer = new StringBuilder();


    private static final int CASHDRAWER_OPEN_PORT = 110;
    private static final int CASHDRAWER_STATUS_PORT = 109;
    private static final int CASHDRAWER_SIGNAL_HIGH = 1;
    private static final int CASHDRAWER_SIGNAL_LOW = 0;
    private static final int CASHDRAWER_PULSE_WIDTH_MS = 80;

    static class Item {
        String label;
        int price;
        String code;

        Item(String code, String label, int price) {
            this.code = code;
            this.label = label;
            this.price = price;
        }
    }
    private int subTotal = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_demo);

        txtLastItemLabel = findViewById(R.id.txt_last_item_label);
        txtLastItemPrice = findViewById(R.id.txt_last_item_price);
        txtSubtotal = findViewById(R.id.txt_subtotal);
        itemsContainer = findViewById(R.id.items_container);
        scrollView = findViewById(R.id.scrollView);
        PtUtil.init();

        // Al iniciar mostramos todo vacío
        refreshUI();
    }
    private void showToast(String message) {
        runOnUiThread(() -> Toast.makeText(DemoActivity.this, message, Toast.LENGTH_SHORT).show());
    }
    @Override
    protected void onResume() {
        super.onResume();

        PtUtil.setScanListener((res, result) -> {
            if (result.length() == 0) return;

            try {
                JSONArray jsonArray = new JSONArray(result);

                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    int keyVal = jsonObject.getInt("code");
                    int action = jsonObject.getInt("action");

                    // Detectamos solo key down para evitar múltiples toques

                    if (action == 0) {
                        if(keyVal == 9){//9 = BOTON CASH
                            runOnUiThread(() -> endBuy());
                        }
                    }
                }

            } catch (JSONException e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        PtUtil.setScanListener(null);
    }


    // Captura global del teclado (el escáner actúa como teclado)
    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (event.getAction() == KeyEvent.ACTION_DOWN) {
            char pressedKey = (char) event.getUnicodeChar();

            if (event.getKeyCode() == KeyEvent.KEYCODE_ENTER) {
                String scannedCode = scanBuffer.toString().trim();
                if (!scannedCode.isEmpty()) {
                    Toast.makeText(this, "Escaneado: " + scannedCode, Toast.LENGTH_SHORT).show();
                    agregarProductoDesdeScan(scannedCode);
                    scanBuffer.setLength(0); // limpiar buffer
                }
            } else {
                scanBuffer.append(pressedKey);
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void agregarProductoDesdeScan(String plu) {
        scanCount++;
        String label = "Prod " + scanCount;
        int price = scanCount * 100;

        Item item = new Item(plu, label, price);
        items.add(item);

        // Actualizar vista del último item
        txtLastItemLabel.setText(plu + " - " + label);
        txtLastItemPrice.setText("$" + price);

        // Redibujar lista
        refreshUI();
    }

    private void refreshUI() {
        itemsContainer.removeAllViews();

        for (Item item : items) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            row.setPadding(0, 8, 0, 8);

            TextView tvLabel = new TextView(this);
            tvLabel.setText(item.code + " - " + item.label);
            tvLabel.setTextSize(18f);
            tvLabel.setLayoutParams(new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvPrice = new TextView(this);
            tvPrice.setText("$" + item.price);
            tvPrice.setTextSize(18f);
            tvPrice.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            tvPrice.setGravity(Gravity.END);

            row.addView(tvLabel);
            row.addView(tvPrice);
            itemsContainer.addView(row);

            subTotal += item.price;
        }

        txtSubtotal.setText("Subtotal: $" + subTotal);
        PtUtil.digitalInteger(subTotal);

        //PtUtil.digitalClean();


        // HACER SCROLL AUTOMÁTICO AL FINAL
        scrollView.post(() -> scrollView.fullScroll(View.FOCUS_DOWN));
    }

    private void endBuy(){
        //Limpiar display
        PtUtil.digitalClean();
        //Abrir gabeta
        openCashDrawer();
        //Imprimir
        printTicket();
        //Borrar prods
        items.clear();
        subTotal=0;
        //Limpiar pantalla
        refreshUI();
        txtLastItemLabel.setText("Bienvenidos...");
        txtLastItemPrice.setText("");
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

    private void printTicket(){

        int ret = queState();
        if (ret != 0) return;

        PtUtil.setPrinterAlignType(1); // Centrado

        /*
        // Imprimir imagen
        Bitmap bm = BitmapFactory.decodeResource(getResources(), R.drawable.print2);
        if (bm.getWidth() > 384) {
            bm = scaleBitmap(bm, 384, (int) ((float) bm.getHeight() / bm.getWidth() * 384));
        }
        */

        // Imprimir texto con fuente y tamaño
        StringBuilder contents = new StringBuilder();
        SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd", Locale.getDefault());
        SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm:ss", Locale.getDefault());

        String currentDate = dateFormat.format(new Date());
        String currentTime = timeFormat.format(new Date());

        // Encabezado fijo
        contents.append("Date : " + currentDate + "          \n");
        contents.append("Time : " + currentTime + "            \n");


        // Supongamos que tenés esto:

        // Recorremos el array y armamos las líneas
                for (int i = 0; i < items.size(); i++) {
                    Item item = items.get(i);
                    String line = String.format("%d.%-15s x1  $%5.2f\n", i + 1, item.label, (float)item.price);
                    contents.append(line);
                }

        // Línea separadora
                contents.append("---------------------------\n");

        // Total
                contents.append(String.format("CASH                $%.2f\n", (float)subTotal));


        String contents2 = " \n\n";
        //String contents_barcode = "880923114135";
        PtUtil.printerString(contents.toString(), PRINT_SIZE, getTtfPath(PRINT_FONT));
        //PtUtil.printerEAN13(contents_barcode);
        PtUtil.printerString(contents2, PRINT_SIZE, getTtfPath(PRINT_FONT));
        //PtUtil.printerPicture(bm, -1, -1);
    }

    private static Bitmap scaleBitmap(Bitmap origin, int newWidth, int newHeight) {
        if (origin == null) return null;
        int width = origin.getWidth();
        int height = origin.getHeight();
        float scaleWidth = ((float) newWidth) / width;
        float scaleHeight = ((float) newHeight) / height;
        Matrix matrix = new Matrix();
        matrix.postScale(scaleWidth, scaleHeight);
        Bitmap newBM = Bitmap.createBitmap(origin, 0, 0, width, height, matrix, false);
        if (!origin.isRecycled()) {
            origin.recycle();
        }
        return newBM;
    }
    public int queState() {
        printStatus = PtUtil.quePrinterState();
        myHandle.sendEmptyMessage(0);
        return printStatus;
    }

    private DemoActivity.MyHandle myHandle = new DemoActivity.MyHandle();
    private class MyHandle extends Handler {
        @Override
        public void handleMessage(Message message) {
            if (message.what == 0) showState();
        }
    }

    private void showState() {
        String printStatusStr;
        switch (printStatus) {
            case -2:
                printStatusStr = "time out";
                break;
            case -1:
                printStatusStr = "not found";
                break;
            case 0:
                printStatusStr = "normal";
                break;
            case 1:
                printStatusStr = "no paper";
                break;
            case 2:
                printStatusStr = "over heat";
                break;
            case 3:
                printStatusStr = "over heat or no paper";
                break;
            default:
                printStatusStr = "Not available";
                break;
        }

        if (printStatus != 0) {
            Toast.makeText(DemoActivity.this, printStatusStr, Toast.LENGTH_SHORT).show();
        }
    }
    private String getTtfPath(String name) {
        return getFilesDir() + File.separator + "ttf" + File.separator + name;
    }

}
