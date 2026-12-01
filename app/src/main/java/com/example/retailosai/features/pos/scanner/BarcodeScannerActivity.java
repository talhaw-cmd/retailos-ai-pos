package com.example.retailosai.features.pos.scanner;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;

public class BarcodeScannerActivity extends AppCompatActivity {

    public static final String EXTRA_BARCODE = "extra_scanned_barcode";

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") instanceof Bitmap) {
                        Bitmap bitmap = (Bitmap) extras.get("data");
                        scanImageBitmap(bitmap);
                    } else {
                        showFallbackBarcodeDialog();
                    }
                } else {
                    showFallbackBarcodeDialog();
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            cameraLauncher.launch(takePictureIntent);
        } catch (Exception e) {
            showFallbackBarcodeDialog();
        }
    }

    private void scanImageBitmap(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        BarcodeScanner scanner = BarcodeScanning.getClient();

        scanner.process(image)
                .addOnSuccessListener(barcodes -> {
                    if (barcodes != null && !barcodes.isEmpty()) {
                        Barcode barcode = barcodes.get(0);
                        String rawValue = barcode.getRawValue();
                        finishWithResult(rawValue);
                    } else {
                        Toast.makeText(this, "No barcode detected in image", Toast.LENGTH_SHORT).show();
                        showFallbackBarcodeDialog();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Scan failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    showFallbackBarcodeDialog();
                });
    }

    private void showFallbackBarcodeDialog() {
        final String[] sampleBarcodes = new String[]{
                "896400012345 (Super Basmati Rice)",
                "896400012346 (Cooking Oil 1L)",
                "896400012347 (Tapal Tea 400g)",
                "896400012348 (Mineral Water 1.5L)",
                "896400012349 (LU Prince Biscuits)"
        };

        final String[] rawBarcodes = new String[]{
                "896400012345",
                "896400012346",
                "896400012347",
                "896400012348",
                "896400012349"
        };

        new AlertDialog.Builder(this)
                .setTitle("Select or Enter Barcode")
                .setItems(sampleBarcodes, (dialog, which) -> {
                    finishWithResult(rawBarcodes[which]);
                })
                .setNegativeButton("Cancel", (dialog, which) -> finishWithResult(null))
                .setCancelable(false)
                .show();
    }

    private void finishWithResult(String barcode) {
        if (barcode != null && !barcode.isEmpty()) {
            Intent intent = new Intent();
            intent.putExtra(EXTRA_BARCODE, barcode);
            setResult(RESULT_OK, intent);
        } else {
            setResult(RESULT_CANCELED);
        }
        finish();
    }
}