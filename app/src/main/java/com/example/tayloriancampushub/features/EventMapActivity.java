package com.example.tayloriancampushub.features;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.location.LocationManagerCompat;
import com.example.tayloriancampushub.R;
import com.google.android.material.appbar.MaterialToolbar;
import java.util.Locale;

/** Campus Venue Location: shows the user's GPS position and opens the Grand Hall pin in Google Maps. */
public class EventMapActivity extends AppCompatActivity implements LocationListener {

 // "Taylor's Grand Hall" pin opened in Google Maps.
 private static final double GRAND_HALL_LAT = 3.0628;
 private static final double GRAND_HALL_LNG = 101.6169;
 private static final String GRAND_HALL_LABEL = "Taylor's Grand Hall";

 private LocationManager locationManager;
 private ActivityResultLauncher<String[]> permissionLauncher;
 private TextView txtGpsStatus, txtCoords;
 private Button btnLocationAction;
 private boolean listening = false;

 @Override protected void onCreate(Bundle state) {
  super.onCreate(state);
  setContentView(R.layout.activity_event_map);

  MaterialToolbar toolbar = findViewById(R.id.mapToolbar);
  toolbar.setNavigationOnClickListener(v -> finish()); // back to the previous screen

  txtGpsStatus = findViewById(R.id.txtGpsStatus);
  txtCoords = findViewById(R.id.txtCoords);
  btnLocationAction = findViewById(R.id.btnLocationAction);
  findViewById(R.id.btnOpenMap).setOnClickListener(v -> openGoogleMaps());
  findViewById(R.id.btnOpenMap).setOnClickListener(v -> openGoogleMaps());
  findViewById(R.id.btnBackToEvent).setOnClickListener(v -> finish()); // back to Event Details

  locationManager = (LocationManager) getSystemService(LOCATION_SERVICE);
  permissionLauncher = registerForActivityResult(
          new ActivityResultContracts.RequestMultiplePermissions(), result -> startLocation());

  if (!hasLocationPermission()) requestLocationPermission();
 }

 @Override protected void onStart() {
  super.onStart();
  startLocation(); // also re-checks after returning from Settings
 }

 @Override protected void onStop() {
  stopLocation(); // saves battery while the screen isn't visible
  super.onStop();
 }

 // ---- Location ----------------------------------------------------------------------------

 private boolean hasLocationPermission() {
  return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
          == PackageManager.PERMISSION_GRANTED
          || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
          == PackageManager.PERMISSION_GRANTED;
 }

 private void requestLocationPermission() {
  permissionLauncher.launch(new String[]{
          Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION});
 }

 private void startLocation() {
  if (listening) return;

  if (!hasLocationPermission()) {
   showStatus("Location permission is needed to show your position.",
           "Allow location", v -> requestLocationPermission());
   return;
  }
  if (!LocationManagerCompat.isLocationEnabled(locationManager)) {
   showStatus("Location is turned off on this device.", "Turn on location",
           v -> startActivity(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)));
   return;
  }

  showStatus("Acquiring GPS signal…", null, null);
  boolean precise = ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
          == PackageManager.PERMISSION_GRANTED;
  try {
   for (String provider : new String[]{LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER}) {
    if (provider.equals(LocationManager.GPS_PROVIDER) && !precise) continue; // GPS needs precise
    if (locationManager.isProviderEnabled(provider)) {
     locationManager.requestLocationUpdates(provider, 5000, 5, this);
     listening = true;
    }
   }
  } catch (SecurityException ignored) { }
  if (!listening) showStatus("Location is unavailable on this device.", null, null);
 }

 private void stopLocation() {
  if (!listening) return;
  locationManager.removeUpdates(this);
  listening = false;
 }

 private void showStatus(String message, String actionLabel, View.OnClickListener action) {
  txtGpsStatus.setText(message);
  btnLocationAction.setVisibility(actionLabel == null ? View.GONE : View.VISIBLE);
  btnLocationAction.setText(actionLabel);
  btnLocationAction.setOnClickListener(action);
 }

 @Override public void onLocationChanged(@NonNull Location location) {
  txtGpsStatus.setText("Current coordinates:");
  txtCoords.setText(String.format(Locale.ROOT, "Lat: %.4f  |  Lng: %.4f",
          location.getLatitude(), location.getLongitude()));
 }

 @Override public void onProviderEnabled(@NonNull String provider) { }
 @Override public void onProviderDisabled(@NonNull String provider) { }
 @SuppressWarnings("deprecation")
 @Override public void onStatusChanged(String provider, int status, Bundle extras) { }

 // ---- Google Maps -------------------------------------------------------------------------

 private void openGoogleMaps() {
  Uri pin = Uri.parse(String.format(Locale.ROOT, "geo:%.4f,%.4f?q=%.4f,%.4f(%s)",
          GRAND_HALL_LAT, GRAND_HALL_LNG, GRAND_HALL_LAT, GRAND_HALL_LNG, Uri.encode(GRAND_HALL_LABEL)));
  Intent maps = new Intent(Intent.ACTION_VIEW, pin).setPackage("com.google.android.apps.maps");
  try {
   startActivity(maps);
  } catch (ActivityNotFoundException noGoogleMaps) {
   // No Google Maps app: open the same pin in the browser.
   Uri web = Uri.parse(String.format(Locale.ROOT,
           "https://www.google.com/maps/search/?api=1&query=%.4f,%.4f", GRAND_HALL_LAT, GRAND_HALL_LNG));
   try { startActivity(new Intent(Intent.ACTION_VIEW, web)); }
   catch (ActivityNotFoundException none) { UiMessages.showError(this, "Unable to open a map."); }
  }
 }
}