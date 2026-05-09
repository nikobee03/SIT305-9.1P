package com.example.lostandfound;

import android.content.Intent;
import android.location.Geocoder;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Screen used to add a new Lost/Found item.
 * The user can choose a category, enter details, pick a location,
 * upload an image, and save everything into the database.
 */
public class AddItemActivity extends AppCompatActivity {

    // Handles all database insert operations for new items
    private DatabaseHelper dbHelper;

    // Stores the URI of the selected image from gallery
    private Uri selectedImageUri;

    // ImageView used to preview the chosen image
    private ImageView previewImage;

    // Text field where the location is displayed
    private EditText locationInput;

    // Stores the latitude of the chosen location
    private double selectedLat = Double.NaN;

    // Stores the longitude of the chosen location
    private double selectedLng = Double.NaN;

    // Used to request the device's current location
    private FusedLocationProviderClient fusedLocationClient;

    /**
     * Launcher for picking an image from the gallery.
     * When the user selects an image, the URI is saved and the preview is updated.
     */
    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    selectedImageUri = result.getData().getData();
                    if (selectedImageUri != null) {
                        previewImage.setImageURI(selectedImageUri);
                    }
                }
            });

    /**
     * Launcher for the custom location picker screen.
     * It receives an address string plus latitude and longitude from LocationPickerActivity.
     */
    private final ActivityResultLauncher<Intent> locationPickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    String address = result.getData().getStringExtra("address");
                    double lat = result.getData().getDoubleExtra("lat", Double.NaN);
                    double lng = result.getData().getDoubleExtra("lng", Double.NaN);

                    // Update the location field and save the coordinates for later use
                    if (address != null) {
                        locationInput.setText(address);
                        selectedLat = lat;
                        selectedLng = lng;
                    }
                }
            });

    /**
     * Converts latitude and longitude into a readable address like:
     * street, suburb, state.
     * This uses Android's Geocoder reverse geocoding.
     *
     * @param lat latitude value
     * @param lng longitude value
     * @return formatted address string, or null if unavailable
     */
    private String getReadableAddress(double lat, double lng) {
        try {
            Geocoder geocoder = new Geocoder(this, Locale.getDefault());
            java.util.List<android.location.Address> addresses =
                    geocoder.getFromLocation(lat, lng, 1);

            if (addresses != null && !addresses.isEmpty()) {
                android.location.Address address = addresses.get(0);

                // Try to build a short readable address from the available parts
                String street = address.getThoroughfare();
                String suburb = address.getLocality();
                String state = address.getAdminArea();

                StringBuilder sb = new StringBuilder();

                if (street != null && !street.isEmpty()) sb.append(street);
                if (suburb != null && !suburb.isEmpty()) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(suburb);
                }
                if (state != null && !state.isEmpty()) {
                    if (sb.length() > 0) sb.append(", ");
                    sb.append(state);
                }

                // If we managed to build a useful address, return it
                if (sb.length() > 0) return sb.toString();

                // Otherwise fall back to the full address line
                return address.getAddressLine(0);
            }
        } catch (Exception ignored) {
        }

        // Return null if reverse geocoding fails
        return null;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);

        // Create the database helper and location client
        dbHelper = new DatabaseHelper(this);
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        // Connect Java variables to XML views
        RadioGroup typeGroup = findViewById(R.id.typeGroup);
        Spinner categorySpinner = findViewById(R.id.categorySpinner);
        EditText nameInput = findViewById(R.id.nameInput);
        EditText phoneInput = findViewById(R.id.phoneInput);
        EditText descInput = findViewById(R.id.descInput);
        locationInput = findViewById(R.id.locationInput);
        Button imageButton = findViewById(R.id.imageButton);
        Button saveButton = findViewById(R.id.saveButton);
        Button currentLocationButton = findViewById(R.id.currentLocationButton);
        Button pickLocationButton = findViewById(R.id.pickLocationButton);
        previewImage = findViewById(R.id.previewImage);

        // Populate category spinner with available item categories
        String[] categories = {"Electronics", "Pets", "Wallets", "Keys", "Documents"};
        categorySpinner.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                categories
        ));

        // Open the gallery picker when the user taps upload image
        imageButton.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Open the custom location picker screen
        pickLocationButton.setOnClickListener(v -> {
            locationPickerLauncher.launch(new Intent(this, LocationPickerActivity.class));
        });

        // Get the device's current location and convert it to a readable address
        currentLocationButton.setOnClickListener(v -> {
            if (androidx.core.content.ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                androidx.core.app.ActivityCompat.requestPermissions(
                        this,
                        new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION},
                        1001
                );
                return;
            }

            // Request a single high-accuracy location fix
            com.google.android.gms.location.CurrentLocationRequest request =
                    new com.google.android.gms.location.CurrentLocationRequest.Builder()
                            .setPriority(com.google.android.gms.location.Priority.PRIORITY_HIGH_ACCURACY)
                            .build();

            fusedLocationClient.getCurrentLocation(request, null)
                    .addOnSuccessListener(location -> {
                        if (location != null) {
                            selectedLat = location.getLatitude();
                            selectedLng = location.getLongitude();

                            // Convert lat/lng into street/suburb/state text
                            String addressText = getReadableAddress(selectedLat, selectedLng);
                            if (addressText != null) {
                                locationInput.setText(addressText);
                            } else {
                                locationInput.setText("Location found, but address unavailable");
                            }

                            Toast.makeText(this, "Current location picked", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Unable to get current location", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        });

        // Save the item to the database
        saveButton.setOnClickListener(v -> {
            String type = typeGroup.getCheckedRadioButtonId() == R.id.radioLost ? "Lost" : "Found";
            String category = categorySpinner.getSelectedItem().toString();
            String name = nameInput.getText().toString().trim();
            String phone = phoneInput.getText().toString().trim();
            String desc = descInput.getText().toString().trim();
            String location = locationInput.getText().toString().trim();
            String datetime = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

            // Check that required fields are filled in
            if (name.isEmpty() || phone.isEmpty() || desc.isEmpty() || location.isEmpty() || selectedImageUri == null) {
                Toast.makeText(this, "Please complete all fields and select an image", Toast.LENGTH_SHORT).show();
                return;
            }

            // Save the chosen image into internal app storage
            String localPath = saveImageToInternalStorage(selectedImageUri);
            if (localPath == null) {
                Toast.makeText(this, "Could not save image", Toast.LENGTH_SHORT).show();
                return;
            }

            // Insert all item data, including lat/lng, into SQLite
            dbHelper.insertItem(type, category, name, phone, desc, datetime, location, localPath, selectedLat, selectedLng);
            setResult(RESULT_OK);
            finish();
        });
    }

    /**
     * Copies the selected image into the app's internal storage so the file remains accessible later.
     *
     * @param uri selected image URI
     * @return local file path or null if copying fails
     */
    private String saveImageToInternalStorage(Uri uri) {
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream == null) return null;

            String fileName = "img_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getFilesDir(), fileName);
            FileOutputStream outputStream = new FileOutputStream(file);

            byte[] buffer = new byte[4096];
            int length;
            while ((length = inputStream.read(buffer)) > 0) {
                outputStream.write(buffer, 0, length);
            }

            outputStream.flush();
            outputStream.close();
            inputStream.close();
            return file.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }
}