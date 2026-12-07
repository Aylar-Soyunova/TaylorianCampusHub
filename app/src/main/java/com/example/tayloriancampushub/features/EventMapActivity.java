package com.example.tayloriancampushub.features;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.example.tayloriancampushub.R;

public class EventMapActivity extends AppCompatActivity implements LocationListener {

    private LocationManager locManager;
    private TextView txtCoords;
    private Button btnOpenMap;

    // Taylor's Lakeside Campus Coordinates (Grand Hall)
    private final double TAYLORS_LAT = 3.0628;
    private final double TAYLORS_LNG = 101.6169;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_event_map);

        txtCoords = findViewById(R.id.txtCoords);
        btnOpenMap = findViewById(R.id.btnOpenMap);
        locManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        btnOpenMap.setOnClickListener(v -> launchGoogleMaps(TAYLORS_LAT, TAYLORS_LNG, "Taylor's Grand Hall"));

        checkLocationPermission();
    }

    private void checkLocationPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            try {
                if (locManager != null && locManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
                    locManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 10000, 5, this);
                }
            } catch (SecurityException | IllegalArgumentException e) {
                e.printStackTrace();
            }
        } else {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 100 && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            checkLocationPermission();
        } else {
            Toast.makeText(this, "Location permission required for venue navigation", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onLocationChanged(@NonNull Location location) {
        if (txtCoords != null) {
            txtCoords.setText(String.format("Current Coordinates:\nLat: %.4f | Lng: %.4f", location.getLatitude(), location.getLongitude()));
        }
    }

    private void launchGoogleMaps(double lat, double lng, String label) {
        // Fallback Tier 1: Try Native Google Maps App
        try {
            Uri geoUri = Uri.parse(String.format("geo:%.4f,%.4f?q=%.4f,%.4f(%s)", lat, lng, lat, lng, Uri.encode(label)));
            Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
            mapIntent.setPackage("com.google.android.apps.maps");
            startActivity(mapIntent);
        } catch (Exception e1) {
            // Fallback Tier 2: Generic Geo URI
            try {
                Uri geoUri = Uri.parse(String.format("geo:%.4f,%.4f?q=%.4f,%.4f(%s)", lat, lng, lat, lng, Uri.encode(label)));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, geoUri);
                startActivity(mapIntent);
            } catch (Exception e2) {
                // Fallback Tier 3: Web Browser Maps Link (Guaranteed to work on all emulators)
                try {
                    String webUrl = String.format("[suspicious link removed]", lat, lng);
                    Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
                    startActivity(webIntent);
                } catch (Exception e3) {
                    Toast.makeText(this, "Unable to launch map on this emulator", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}