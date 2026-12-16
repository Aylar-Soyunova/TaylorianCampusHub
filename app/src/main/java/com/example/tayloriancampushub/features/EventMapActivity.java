package com.example.tayloriancampushub.features;

import android.Manifest;import android.content.Context;import android.content.Intent;import android.content.pm.PackageManager;import android.location.Location;import android.location.LocationListener;import android.location.LocationManager;import android.net.Uri;import android.os.Bundle;import android.widget.Button;import android.widget.TextView;import android.widget.Toast;
import androidx.annotation.NonNull;import androidx.appcompat.app.AppCompatActivity;import androidx.core.app.ActivityCompat;import androidx.core.content.ContextCompat;
import com.example.tayloriancampushub.R;

/** Existing GPS/map screen. Optional event extras select a named venue; no coordinates are invented. */
public class EventMapActivity extends AppCompatActivity implements LocationListener {
 private static final int REQUEST_LOCATION=100;private static final double TAYLORS_LAT=3.0628,TAYLORS_LNG=101.6169;
 private LocationManager locationManager;private TextView coordinates;private String eventLocation="",eventTitle="Taylor's Grand Hall";
 @Override protected void onCreate(Bundle state){super.onCreate(state);setContentView(R.layout.activity_event_map);coordinates=findViewById(R.id.txtCoords);Button open=findViewById(R.id.btnOpenMap);locationManager=(LocationManager)getSystemService(Context.LOCATION_SERVICE);String t=getIntent().getStringExtra("event_title"),l=getIntent().getStringExtra("event_location");if(t!=null&&!t.trim().isEmpty())eventTitle=t;if(l!=null)eventLocation=l.trim();TextView venue=findViewById(R.id.txtVenueTitle);if(venue!=null&&!eventLocation.isEmpty())venue.setText(eventTitle+"\n"+eventLocation);open.setOnClickListener(v->{if(eventLocation.isEmpty())launchGoogleMaps(TAYLORS_LAT,TAYLORS_LNG,eventTitle);else launchGoogleMaps(eventLocation);});checkLocationPermission();}
 private void checkLocationPermission(){if(ContextCompat.checkSelfPermission(this,Manifest.permission.ACCESS_FINE_LOCATION)==PackageManager.PERMISSION_GRANTED){try{if(locationManager!=null&&locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER))locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER,10000,5,this);}catch(SecurityException|IllegalArgumentException ex){if(coordinates!=null)coordinates.setText("Location is unavailable on this device.");}}else ActivityCompat.requestPermissions(this,new String[]{Manifest.permission.ACCESS_FINE_LOCATION},REQUEST_LOCATION);}
 @Override public void onRequestPermissionsResult(int requestCode,@NonNull String[] permissions,@NonNull int[] grants){super.onRequestPermissionsResult(requestCode,permissions,grants);if(requestCode==REQUEST_LOCATION&&grants.length>0&&grants[0]==PackageManager.PERMISSION_GRANTED)checkLocationPermission();else if(requestCode==REQUEST_LOCATION)UiMessages.showError(this,"Location permission was not granted.");}
 @Override public void onLocationChanged(@NonNull Location location){if(coordinates!=null)coordinates.setText(String.format(java.util.Locale.ROOT,"Current Coordinates:\nLat: %.4f | Lng: %.4f",location.getLatitude(),location.getLongitude()));}
 private void launchGoogleMaps(double lat,double lng,String label){Uri uri=Uri.parse(String.format(java.util.Locale.ROOT,"geo:%.4f,%.4f?q=%.4f,%.4f(%s)",lat,lng,lat,lng,Uri.encode(label)));openMapUri(uri);}
 private void launchGoogleMaps(String destination){openMapUri(Uri.parse("geo:0,0?q="+Uri.encode(destination)));}
 private void openMapUri(Uri uri){try{Intent i=new Intent(Intent.ACTION_VIEW,uri);i.setPackage("com.google.android.apps.maps");startActivity(i);}catch(Exception noGoogleMaps){try{startActivity(new Intent(Intent.ACTION_VIEW,uri));}catch(Exception noMapHandler){UiMessages.showError(this,"Unable to open a map for this venue.");}}}
 @Override protected void onDestroy(){if(locationManager!=null){try{locationManager.removeUpdates(this);}catch(SecurityException ignored){}}super.onDestroy();}
}



