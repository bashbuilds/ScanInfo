package com.example.myscanner;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.util.Base64;
import android.util.Log;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class ResultActivity extends AppCompatActivity {

    private ImageView imgResult;
    private ImageButton btnBack;

    private TextView tvObjectName;
    private TextView tvCategory;
    private TextView tvDescription;
    private TextView tvUses;
    private TextView tvFacts;


    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_result);


        // ==========================================
        // INITIALIZE VIEWS
        // ==========================================

        imgResult =
                findViewById(R.id.imgResult);

        btnBack =
                findViewById(R.id.btnBack);

        tvObjectName =
                findViewById(R.id.tvObjectName);

        tvCategory =
                findViewById(R.id.tvCategory);

        tvDescription =
                findViewById(R.id.tvDescription);

        tvUses =
                findViewById(R.id.tvUses);

        tvFacts =
                findViewById(R.id.tvFacts);


        // ==========================================
        // BACK BUTTON
        // ==========================================

        btnBack.setOnClickListener(v -> {

            finish();

        });


        // ==========================================
        // GET IMAGE URI
        // ==========================================

        String imageUriString =
                getIntent()
                        .getStringExtra("image_uri");


        if (imageUriString == null ||
                imageUriString.isEmpty()) {

            tvObjectName.setText(
                    "No image selected"
            );

            return;
        }


        Uri imageUri =
                Uri.parse(imageUriString);


        // ==========================================
        // DISPLAY IMAGE
        // ==========================================

        imgResult.setImageURI(
                imageUri
        );


        // ==========================================
        // START AI ANALYSIS
        // ==========================================

        analyzeWithAI(imageUri);
    }


    // =================================================
    // AI ANALYSIS
    // =================================================

    private void analyzeWithAI(Uri imageUri) {

        tvObjectName.setText(
                "Analyzing..."
        );

        tvCategory.setText(
                "Please wait"
        );

        tvDescription.setText(
                "ScanInfo is examining your image..."
        );

        tvUses.setText(
                "Loading..."
        );

        tvFacts.setText(
                "Loading..."
        );


        // ==========================================
        // CONVERT IMAGE
        // ==========================================

        new Thread(() -> {

            String base64 =
                    convertImageToBase64(
                            imageUri
                    );


            if (base64 == null) {

                runOnUiThread(() -> {

                    tvObjectName.setText(
                            "Image error"
                    );

                    tvDescription.setText(
                            "Unable to read this image."
                    );

                });

                return;
            }


            // ==========================================
            // CREATE DATA URL
            // ==========================================

            String imageDataUrl = "data:image/jpeg;base64," + base64;

            Log.d("ScanInfo", "Image converted successfully");
            Log.d("ScanInfo", "Base64 length: " + base64.length());
            Log.d("ScanInfo", "Calling ApiClient.analyzeImage()");


            // ==========================================
            // SEND TO BACKEND
            // ==========================================
            Log.d("ScanInfo", "Sending request to backend now");

            ApiClient.analyzeImage(imageDataUrl, new ApiClient.ApiCallback() {
                @Override
                public void onSuccess(JSONObject result) {
                    Log.d("ScanInfo", "Backend success: " + result);
                    runOnUiThread(() -> {

                        displayAIResult(
                                result
                        );

                    });
                }


                @Override
                public void onError(String error) {
                    Log.e("ScanInfo", "Backend request failed: " + error);

                    runOnUiThread(() -> {

                        tvObjectName.setText(
                                "Analysis failed"
                        );

                        tvCategory.setText(
                                ""
                        );

                        tvDescription.setText(
                                error
                        );

                        tvUses.setText(
                                ""
                        );

                        tvFacts.setText(
                                ""
                        );

                        Toast.makeText(
                                ResultActivity.this,
                                "Unable to analyze image",
                                Toast.LENGTH_LONG
                        ).show();

                    });
                }
            });

        }).start();
    }


    // =================================================
    // DISPLAY AI RESULT
    // =================================================

    private void displayAIResult(
            JSONObject result
    ) {

        try {

            // ==========================================
            // NAME
            // ==========================================

            String name =
                    result.getString(
                            "name"
                    );


            // ==========================================
            // CATEGORY
            // ==========================================

            String category =
                    result.getString(
                            "category"
                    );


            // ==========================================
            // DESCRIPTION
            // ==========================================

            String description =
                    result.getString(
                            "description"
                    );


            // ==========================================
            // USES
            // ==========================================

            JSONArray uses =
                    result.getJSONArray(
                            "uses"
                    );


            // ==========================================
            // FACTS
            // ==========================================

            JSONArray facts =
                    result.getJSONArray(
                            "facts"
                    );


            // ==========================================
            // DISPLAY NAME
            // ==========================================

            tvObjectName.setText(
                    name
            );


            // ==========================================
            // DISPLAY CATEGORY
            // ==========================================

            tvCategory.setText(
                    category
            );


            // ==========================================
            // DISPLAY DESCRIPTION
            // ==========================================

            tvDescription.setText(
                    description
            );


            // ==========================================
            // DISPLAY USES
            // ==========================================

            StringBuilder usesText =
                    new StringBuilder();


            for (int i = 0;
                 i < uses.length();
                 i++) {

                usesText
                        .append("• ")
                        .append(
                                uses.getString(i)
                        )
                        .append("\n");
            }


            tvUses.setText(
                    usesText.toString()
            );


            // ==========================================
            // DISPLAY FACTS
            // ==========================================

            StringBuilder factsText =
                    new StringBuilder();


            for (int i = 0;
                 i < facts.length();
                 i++) {

                factsText
                        .append("• ")
                        .append(
                                facts.getString(i)
                        )
                        .append("\n");
            }


            tvFacts.setText(
                    factsText.toString()
            );


        } catch (Exception e) {

            e.printStackTrace();

            tvObjectName.setText(
                    "Result error"
            );

            tvDescription.setText(
                    "The AI returned an unexpected result."
            );
        }
    }


    // =================================================
    // CONVERT IMAGE TO BASE64
    // =================================================

    private String convertImageToBase64(
            Uri imageUri
    ) {

        try {

            InputStream inputStream =
                    getContentResolver()
                            .openInputStream(
                                    imageUri
                            );


            if (inputStream == null) {

                return null;
            }


            Bitmap bitmap =
                    BitmapFactory.decodeStream(
                            inputStream
                    );


            inputStream.close();


            if (bitmap == null) {

                return null;
            }


            // ==========================================
            // COMPRESS IMAGE
            // ==========================================

            ByteArrayOutputStream outputStream =
                    new ByteArrayOutputStream();


            bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    80,
                    outputStream
            );


            byte[] imageBytes =
                    outputStream.toByteArray();


            // ==========================================
            // CONVERT TO BASE64
            // ==========================================

            return Base64.encodeToString(
                    imageBytes,
                    Base64.NO_WRAP
            );


        } catch (Exception e) {

            e.printStackTrace();

            return null;
        }
    }
}