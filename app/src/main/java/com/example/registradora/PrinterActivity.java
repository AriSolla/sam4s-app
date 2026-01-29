package com.example.registradora;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Matrix;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.alx.PtUtil;

import androidx.appcompat.app.AppCompatActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class PrinterActivity extends AppCompatActivity {

    public static final String PRINT_FONT = "DroidSansMono.ttf";
    private static final int PRINT_SIZE = 20;

    private RelativeLayout baseView;
    private TextView tvPrintStatus;
    private Button btnPrint;

    private int printStatus = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_printer);

        baseView = findViewById(R.id.base_view);
        tvPrintStatus = findViewById(R.id.tv_print_status);
        btnPrint = findViewById(R.id.btn_print);

        PtUtil.init(PrinterActivity.this);
        copy(PRINT_FONT);
        queState();

        baseView.setOnClickListener(v -> {
            View view = getCurrentFocus();
            if (view != null) {
                InputMethodManager imm = (InputMethodManager) getSystemService(Activity.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), InputMethodManager.HIDE_NOT_ALWAYS);
            }
        });

        btnPrint.setOnClickListener(v -> {
            int ret = queState();
            if (ret != 0) return;

            PtUtil.setPrinterAlignType(1); // Centrado

            // Imprimir imagen
            Bitmap bm = BitmapFactory.decodeResource(getResources(), R.drawable.print2);
            if (bm.getWidth() > 384) {
                bm = scaleBitmap(bm, 384, (int) ((float) bm.getHeight() / bm.getWidth() * 384));
            }

            // Imprimir texto con fuente y tamaño
            String contents = "";
            contents  = "Date : 2024/10/23          \n";
            contents += "Time : 11:23:35            \n";
            contents += "               TABLE NO. 21\n";
            contents += "1.Chicken salad x1   $21.00\n";
            contents += "2.Ice cream     x2    $7.00\n";
            contents += "3.Steak         x1   $32.00\n";
            contents += "4.Cappuccino    x1    $2.00\n";
            contents += "5.Coke          x1    $1.00\n";
            contents += "6.Apple Pie     x1    $3.00\n";
            contents += "7.Pork rib      x1   $25.00\n";
            contents += "8.Lunch Set     x1   $32.00\n";
            contents += "---------------------------\n";
            contents += "CASH                $123.00\n";

            String contents2 = " \n\n";
            String contents_barcode = "880923114135";
            PtUtil.printerString(contents, PRINT_SIZE, getTtfPath(PRINT_FONT));
            PtUtil.printerEAN13(contents_barcode);
            PtUtil.printerString(contents2, PRINT_SIZE, getTtfPath(PRINT_FONT));
            PtUtil.printerPicture(bm, -1, -1);

        });
    }

    private void copy(String name) {
        String ttfPath = getTtfPath(name);
        File ttfFile = new File(ttfPath);
        File dir = ttfFile.getParentFile();
        if (!dir.exists()) {
            dir.mkdir();
        }
        try {
            if (!ttfFile.exists()) {
                ttfFile.createNewFile();
                InputStream is = getResources().getAssets().open(name);
                FileOutputStream fos = new FileOutputStream(ttfFile);
                byte[] buffer = new byte[7168];
                int count;
                while ((count = is.read(buffer)) > 0) {
                    fos.write(buffer, 0, count);
                }
                fos.close();
                is.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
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

    private MyHandle myHandle = new MyHandle();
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
            Toast.makeText(PrinterActivity.this, printStatusStr, Toast.LENGTH_SHORT).show();
        }

        tvPrintStatus.setText(printStatusStr);
        tvPrintStatus.setTextColor(printStatus == 0 ? Color.GREEN : Color.RED);
    }

    private Context getContext() {
        return PrinterActivity.this;
    }

    private String getTtfPath(String name) {
        return getFilesDir() + File.separator + "ttf" + File.separator + name;
    }
}
