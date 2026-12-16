package com.example.myscanner;

import android.Manifest;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.Camera;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.myscanner.R;
import com.google.common.util.concurrent.ListenableFuture;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CameraActivity extends AppCompatActivity {

    private PreviewView cameraPreview;
    private ImageCapture imageCapture;
    private Camera camera;
    private ExecutorService cameraExecutor;

    // Gallery launcher
    private ActivityResultLauncher<String> galleryLauncher;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camera);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.camera), (v, insets) -> {
                    Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                    v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                    return insets;
                }
        );


        // Initialize views
        cameraPreview = findViewById(R.id.cameraPreview);
        ImageButton btnClose = findViewById(R.id.btnClose);
        ImageButton btnFlash = findViewById(R.id.btnFlash);
        ImageButton btnGallery = findViewById(R.id.btnGallery);
        ImageButton btnCapture = findViewById(R.id.btnCapture);


        // Camera executor
        cameraExecutor = Executors.newSingleThreadExecutor();


        // --------------------------------
        // CAMERA PERMISSION
        // --------------------------------

        // Camera permission launcher
        ActivityResultLauncher<String> cameraPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {

                    if (isGranted) {
                        startCamera();

                    } else {
                        Toast.makeText(this, "Camera permission is required", Toast.LENGTH_LONG).show();
                    }
                }
        );


        // --------------------------------
        // GALLERY PICKER
        // --------------------------------

        galleryLauncher = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {

                    // Send selected gallery image
                    // to ResultActivity
                    openResultActivity(uri);
                }
        });


        // --------------------------------
        // GALLERY BUTTON
        // --------------------------------

        btnGallery.setOnClickListener(v -> {

            galleryLauncher.launch("image/*");

        });


        // --------------------------------
        // CLOSE BUTTON
        // --------------------------------

        btnClose.setOnClickListener(v -> {

            finish();

        });


        // --------------------------------
        // CAPTURE BUTTON
        // --------------------------------

        btnCapture.setOnClickListener(v -> {

            takePhoto();

        });


        // --------------------------------
        // FLASH BUTTON
        // --------------------------------

        btnFlash.setOnClickListener(v -> {

            toggleFlash();

        });


        // --------------------------------
        // CHECK CAMERA PERMISSION
        // --------------------------------

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED) {

            startCamera();

        } else {

            cameraPermissionLauncher.launch(
                    Manifest.permission.CAMERA
            );
        }
    }


    // =========================================================
    // START CAMERA
    // =========================================================

    private void startCamera() {

        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {

            try {

                ProcessCameraProvider cameraProvider =
                        cameraProviderFuture.get();


                // Preview
                Preview preview = new Preview.Builder()
                        .build();

                preview.setSurfaceProvider(
                        cameraPreview.getSurfaceProvider()
                );


                // Image capture
                imageCapture =
                        new ImageCapture.Builder()
                                .setCaptureMode(
                                        ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY
                                )
                                .build();


                // Back camera
                CameraSelector cameraSelector =
                        CameraSelector.DEFAULT_BACK_CAMERA;


                // Remove previous camera bindings
                assert cameraProvider != null;
                cameraProvider.unbindAll();


                // Bind camera
                camera = cameraProvider.bindToLifecycle(
                        this,
                        cameraSelector,
                        preview,
                        imageCapture
                );


            } catch (Exception e) {

                e.printStackTrace();

                Toast.makeText(
                        this,
                        "Failed to start camera",
                        Toast.LENGTH_SHORT
                ).show();
            }

        }, ContextCompat.getMainExecutor(this));
    }


    // =========================================================
    // TAKE PHOTO
    // =========================================================

    private void takePhoto() {

        if (imageCapture == null) {

            Toast.makeText(
                    this,
                    "Camera is not ready",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // Create filename
        String fileName =
                "ScanInfo_" +
                        new SimpleDateFormat(
                                "yyyyMMdd_HHmmss",
                                Locale.US
                        ).format(new Date()) +
                        ".jpg";


        // MediaStore values
        ContentValues contentValues = new ContentValues();

        contentValues.put(
                MediaStore.Images.Media.DISPLAY_NAME,
                fileName
        );

        contentValues.put(
                MediaStore.Images.Media.MIME_TYPE,
                "image/jpeg"
        );

        contentValues.put(
                MediaStore.Images.Media.RELATIVE_PATH,
                Environment.DIRECTORY_PICTURES +
                        "/ScanInfo"
        );


        // Output options
        ImageCapture.OutputFileOptions outputFileOptions =
                new ImageCapture.OutputFileOptions.Builder(
                        getContentResolver(),
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        contentValues
                ).build();


        // Take picture
        imageCapture.takePicture(
                outputFileOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {

                    @Override
                    public void onImageSaved(
                            @NonNull ImageCapture.OutputFileResults outputFileResults
                    ) {

                        Uri savedUri =
                                outputFileResults.getSavedUri();


                        if (savedUri != null) {

                            // Open ResultActivity
                            openResultActivity(savedUri);

                        } else {

                            Toast.makeText(
                                    CameraActivity.this,
                                    "Unable to get image",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }


                    @Override
                    public void onError(
                            @NonNull ImageCaptureException exception
                    ) {

                        Toast.makeText(
                                CameraActivity.this,
                                "Failed to capture image",
                                Toast.LENGTH_SHORT
                        ).show();

                        exception.printStackTrace();
                    }
                }
        );
    }


    // =========================================================
    // OPEN RESULT ACTIVITY
    // =========================================================

    private void openResultActivity(Uri imageUri) {

        Intent intent =
                new Intent(
                        CameraActivity.this,
                        ResultActivity.class
                );

        // Pass image URI
        intent.putExtra(
                "image_uri",
                imageUri.toString()
        );

        startActivity(intent);
    }


    // =========================================================
    // FLASH
    // =========================================================

    private void toggleFlash() {

        if (camera == null) {

            return;
        }


        if (!camera.getCameraInfo().hasFlashUnit()) {

            Toast.makeText(
                    this,
                    "Flash is not available",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        boolean flashCurrentlyOn =
                camera.getCameraInfo()
                        .getTorchState()
                        .getValue() != null &&
                        camera.getCameraInfo()
                                .getTorchState()
                                .getValue() == 1;


        camera.getCameraControl()
                .enableTorch(!flashCurrentlyOn);
    }


    // =========================================================
    // DESTROY
    // =========================================================

    @Override
    protected void onDestroy() {

        super.onDestroy();

        if (cameraExecutor != null) {

            cameraExecutor.shutdown();

        }
    }
}