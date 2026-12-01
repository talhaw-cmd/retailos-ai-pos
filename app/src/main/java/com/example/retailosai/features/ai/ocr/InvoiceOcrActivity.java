package com.example.retailosai.features.ai.ocr;

import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.example.retailosai.features.ai.dialogs.OcrReviewDialogFragment;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class InvoiceOcrActivity extends AppCompatActivity {

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Bundle extras = result.getData().getExtras();
                    if (extras != null && extras.get("data") instanceof Bitmap) {
                        Bitmap bitmap = (Bitmap) extras.get("data");
                        processInvoiceBitmap(bitmap);
                    } else {
                        finish();
                    }
                } else {
                    finish();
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
            Toast.makeText(this, "Camera unavailable", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void processInvoiceBitmap(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        recognizer.process(image)
                .addOnSuccessListener(visionText -> {
                    String extractedText = visionText.getText();
                    if (extractedText == null || extractedText.trim().isEmpty()) {
                        extractedText = "No readable invoice text extracted. Sample Invoice Item: 50x basmati rice @ 1200 PKR";
                    }

                    OcrReviewDialogFragment dialog = OcrReviewDialogFragment.newInstance(extractedText);
                    dialog.show(getSupportFragmentManager(), "ocr_review_dialog");
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "OCR processing failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    finish();
                });
    }
}