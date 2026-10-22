package com.example.collegebustracking;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationCallback;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import org.json.JSONObject;

import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private FusedLocationProviderClient locationClient;
    private TextView locationText;
    private LocationCallback locationCallback;

    private static final int LOCATION_PERMISSION_CODE = 100;
    private final String busId = "BUS001";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        locationText = findViewById(R.id.locationText);
        Button startButton = findViewById(R.id.startButton);

        locationClient =
                LocationServices.getFusedLocationProviderClient(this);

        startButton.setOnClickListener(v -> checkPermission());
    }

    private void checkPermission() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_CODE
            );
        } else {
            startTracking();
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_CODE
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startTracking();
        } else {
            Toast.makeText(this,
                    "Location permission required",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void startTracking() {
        if (ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(
                this, Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        LocationRequest request =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY, 5000)
                        .setMinUpdateIntervalMillis(3000)
                        .build();

        locationCallback = new LocationCallback() {
            @Override
            public void onLocationResult(
                    @NonNull LocationResult result) {

                Location location = result.getLastLocation();

                if (location != null) {
                    double lat = location.getLatitude();
                    double lon = location.getLongitude();

                    locationText.setText(
                            "Latitude: " + lat
                                    + "\nLongitude: " + lon
                                    + "\nSending location...");

                    sendLocation(lat, lon);
                }
            }
        };

        locationClient.requestLocationUpdates(
                request,
                locationCallback,
                getMainLooper()
        );

        Toast.makeText(this,
                "Live location started",
                Toast.LENGTH_SHORT).show();
    }

    private void sendLocation(double lat, double lon) {
        new Thread(() -> {
            HttpURLConnection connection = null;

            try {
                URL url = new URL(
                        "https://college-bus-tracking-5gyv.onrender.com/api/location");

                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);
                connection.setDoOutput(true);
                connection.setRequestProperty(
                        "Content-Type", "application/json");

                JSONObject data = new JSONObject();
                data.put("bus_id", busId);
                data.put("latitude", lat);
                data.put("longitude", lon);

                byte[] bytes = data.toString()
                        .getBytes(StandardCharsets.UTF_8);

                try (OutputStream output = connection.getOutputStream()) {
                    output.write(bytes);
                }

                int responseCode = connection.getResponseCode();

                runOnUiThread(() -> {
                    if (responseCode >= 200 && responseCode < 300) {
                        locationText.setText(
                                "Bus: " + busId
                                        + "\nLatitude: " + lat
                                        + "\nLongitude: " + lon
                                        + "\nLocation sent successfully");
                    } else {
                        locationText.append(
                                "\nServer error: " + responseCode);
                    }
                });

            } catch (Exception e) {
                runOnUiThread(() ->
                        locationText.append(
                                "\nCould not connect to server"));
            } finally {
                if (connection != null) {
                    connection.disconnect();
                }
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        if (locationClient != null && locationCallback != null) {
            locationClient.removeLocationUpdates(locationCallback);
        }
        super.onDestroy();
    }
}