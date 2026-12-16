package com.example.myscanner;

import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class ApiClient {

    // IMPORTANT:
    // This address depends on where your backend is running.

    private static final String SERVER_URL = "http://192.168.1.175:3000/analyze";


    public interface ApiCallback {

        void onSuccess(JSONObject result);

        void onError(String error);
    }


    public static void analyzeImage(
            String base64Image,
            ApiCallback callback
    ) {

        new Thread(() -> {

            HttpURLConnection connection = null;

            try {

                URL url = new URL(SERVER_URL);
                System.out.println("ScanInfo: Sending request to " + SERVER_URL);
                System.out.println("ScanInfo: Image is null: " + (base64Image == null));
                System.out.println("ScanInfo: Image length: " +
                        (base64Image == null ? 0 : base64Image.length()));

                connection = (HttpURLConnection) url.openConnection();


                // --------------------------------
                // REQUEST SETTINGS
                // --------------------------------

                connection.setRequestMethod("POST");

                connection.setRequestProperty(
                        "Content-Type",
                        "application/json"
                );

                connection.setDoOutput(true);

                connection.setConnectTimeout(
                        30000
                );

                connection.setReadTimeout(
                        60000
                );


                // --------------------------------
                // CREATE JSON
                // --------------------------------

                JSONObject request =
                        new JSONObject();

                request.put(
                        "image",
                        base64Image
                );


                // --------------------------------
                // SEND REQUEST
                // --------------------------------

                OutputStream outputStream =
                        connection.getOutputStream();

                outputStream.write(
                        request.toString()
                                .getBytes(
                                        StandardCharsets.UTF_8
                                )
                );

                outputStream.flush();
                outputStream.close();


                // --------------------------------
                // GET RESPONSE
                // --------------------------------

                int responseCode = connection.getResponseCode();
                System.out.println("ScanInfo: HTTP response code: " + responseCode);


                InputStream inputStream;


                if (responseCode >= 200 &&
                        responseCode < 300) {

                    inputStream =
                            connection.getInputStream();

                } else {

                    inputStream =
                            connection.getErrorStream();
                }


                BufferedReader reader =
                        new BufferedReader(
                                new InputStreamReader(
                                        inputStream
                                )
                        );


                StringBuilder response =
                        new StringBuilder();


                String line;

                while ((line = reader.readLine()) != null) {

                    response.append(line);

                }


                reader.close();


                // --------------------------------
                // HANDLE RESULT
                // --------------------------------

                if (responseCode >= 200 &&
                        responseCode < 300) {

                    JSONObject result =
                            new JSONObject(
                                    response.toString()
                            );

                    callback.onSuccess(result);

                } else {

                    callback.onError(
                            response.toString()
                    );
                }


            } catch (Exception e) {
                System.out.println("ScanInfo: Request failed: " + e.getMessage());
                e.printStackTrace();

                callback.onError(e.getMessage());


            } finally {

                if (connection != null) {

                    connection.disconnect();

                }
            }

        }).start();
    }
}
