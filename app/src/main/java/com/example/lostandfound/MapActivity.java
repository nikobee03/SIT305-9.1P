package com.example.lostandfound;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.FragmentActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

import java.util.ArrayList;

/**
 * Map screen that displays:
 * 1. The user's current location.
 * 2. All lost/found item markers stored in the database.
 * 3. A click action that opens the item details screen when a marker is tapped.
 */
public class MapActivity extends FragmentActivity implements OnMapReadyCallback {

    // GoogleMap object used to add markers and control camera movement
    private GoogleMap mMap;

    // Database helper used to load all saved items from SQLite
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        // Create the database helper so we can read all stored items
        dbHelper = new DatabaseHelper(this);

        // Get the map fragment from the layout and request the map asynchronously
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);

        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }
    }

    /**
     * Called when the Google Map is ready to be used.
     * This is where the user marker and item markers are added.
     */
    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Read the user's current location passed from MainActivity
        double userLat = getIntent().getDoubleExtra("userLat", Double.NaN);
        double userLng = getIntent().getDoubleExtra("userLng", Double.NaN);

        // If user coordinates were passed, place a blue marker at that location
        if (!Double.isNaN(userLat) && !Double.isNaN(userLng)) {
            LatLng userLocation = new LatLng(userLat, userLng);

            mMap.addMarker(new MarkerOptions()
                    .position(userLocation)
                    .title("Your Current Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE)));

            // Move the camera to the user's location and zoom in
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(userLocation, 14f));
        }

        // Load all items from the database
        ArrayList<Item> items = dbHelper.getAllItems();

        // Add each item as a marker on the map
        for (Item item : items) {
            // Only show markers for items that have valid coordinates saved
            if (!Double.isNaN(item.getLatitude()) && !Double.isNaN(item.getLongitude())) {
                LatLng pos = new LatLng(item.getLatitude(), item.getLongitude());

                // Use different marker colors for Lost and Found items
                float color = item.getType().equals("Lost")
                        ? BitmapDescriptorFactory.HUE_RED
                        : BitmapDescriptorFactory.HUE_ORANGE;

                // Create the marker for the item
                Marker marker = mMap.addMarker(new MarkerOptions()
                        .position(pos)
                        .title(item.getName())
                        .snippet(item.getType() + " | " + item.getCategory())
                        .icon(BitmapDescriptorFactory.defaultMarker(color)));

                // Store the Item object in the marker so we can open details later
                if (marker != null) {
                    marker.setTag(item);
                }
            }
        }

        // When a marker is clicked, open the corresponding item details screen
        mMap.setOnMarkerClickListener(marker -> {
            Object tag = marker.getTag();

            // Only item markers have an Item object attached as a tag
            if (tag instanceof Item) {
                Item item = (Item) tag;

                // Build intent for the detail screen and pass all item data
                Intent intent = new Intent(MapActivity.this, ItemDetailActivity.class);
                intent.putExtra("id", item.getId());
                intent.putExtra("type", item.getType());
                intent.putExtra("category", item.getCategory());
                intent.putExtra("name", item.getName());
                intent.putExtra("phone", item.getPhone());
                intent.putExtra("description", item.getDescription());
                intent.putExtra("dateTime", item.getDateTime());
                intent.putExtra("location", item.getLocation());
                intent.putExtra("imageUri", item.getImageUri());

                // Open the details screen
                startActivity(intent);

                // Return true so the default marker behavior does not run
                return true;
            }

            // Let Google Maps handle non-item markers normally
            return false;
        });
    }
}