package com.example.lostandfound;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

/**
 * SQLite helper class for the Lost and Found app.
 * Responsible for creating the database, inserting items,
 * reading items back, filtering by category/radius, and deleting items.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // Name of the database file stored on the device
    private static final String DB_NAME = "lostfound.db";

    // Database version number; increasing this triggers onUpgrade()
    private static final int DB_VERSION = 2;

    // Table name where all items are stored
    public static final String TABLE_NAME = "items";

    // Column names used in the database table
    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_CATEGORY = "category";
    public static final String COL_NAME = "name";
    public static final String COL_PHONE = "phone";
    public static final String COL_DESC = "description";
    public static final String COL_DATETIME = "datetime";
    public static final String COL_LOCATION = "location";
    public static final String COL_IMAGE = "imageUri";
    public static final String COL_LAT = "lat";
    public static final String COL_LNG = "lng";

    /**
     * Constructor required by SQLiteOpenHelper.
     *
     * @param context application or activity context
     */
    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    /**
     * Called the first time the database is created.
     * Creates the items table with fields for details, image path, and location coordinates.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {
        String create = "CREATE TABLE " + TABLE_NAME + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT, " +
                COL_CATEGORY + " TEXT, " +
                COL_NAME + " TEXT, " +
                COL_PHONE + " TEXT, " +
                COL_DESC + " TEXT, " +
                COL_DATETIME + " TEXT, " +
                COL_LOCATION + " TEXT, " +
                COL_IMAGE + " TEXT, " +
                COL_LAT + " REAL, " +
                COL_LNG + " REAL)";

        db.execSQL(create);
    }

    /**
     * Called when the database version changes.
     * This version simply drops and recreates the table.
     * Note: this deletes old data during upgrade.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    /**
     * Inserts a new item into the database.
     *
     * @param type lost or found
     * @param category item category
     * @param name item/poster name
     * @param phone contact number
     * @param desc description text
     * @param dateTime date/time string
     * @param location readable location text
     * @param imagePath local path to saved image
     * @param lat latitude for map/radius filtering
     * @param lng longitude for map/radius filtering
     * @return row ID of the inserted item, or -1 if insert fails
     */
    public long insertItem(String type, String category, String name, String phone, String desc,
                           String dateTime, String location, String imagePath, double lat, double lng) {
        SQLiteDatabase db = getWritableDatabase();

        // Put each field into a ContentValues object for insertion
        ContentValues values = new ContentValues();
        values.put(COL_TYPE, type);
        values.put(COL_CATEGORY, category);
        values.put(COL_NAME, name);
        values.put(COL_PHONE, phone);
        values.put(COL_DESC, desc);
        values.put(COL_DATETIME, dateTime);
        values.put(COL_LOCATION, location);
        values.put(COL_IMAGE, imagePath);
        values.put(COL_LAT, lat);
        values.put(COL_LNG, lng);

        return db.insert(TABLE_NAME, null, values);
    }

    /**
     * Returns all items in the database, newest first.
     *
     * @return list of Item objects
     */
    public ArrayList<Item> getAllItems() {
        ArrayList<Item> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC",
                null
        );

        if (cursor.moveToFirst()) {
            do {
                list.add(readItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    /**
     * Returns items filtered by category.
     * If category is "All" or null, it returns every item.
     *
     * @param category selected category filter
     * @return filtered list of Item objects
     */
    public ArrayList<Item> getItemsByCategory(String category) {
        ArrayList<Item> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor cursor;
        if (category == null || category.equals("All")) {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_NAME + " ORDER BY " + COL_ID + " DESC",
                    null
            );
        } else {
            cursor = db.rawQuery(
                    "SELECT * FROM " + TABLE_NAME + " WHERE " + COL_CATEGORY + "=? ORDER BY " + COL_ID + " DESC",
                    new String[]{category}
            );
        }

        if (cursor.moveToFirst()) {
            do {
                list.add(readItem(cursor));
            } while (cursor.moveToNext());
        }

        cursor.close();
        return list;
    }

    /**
     * Returns only items within a given radius of the user's current location.
     *
     * @param userLat user's latitude
     * @param userLng user's longitude
     * @param radiusKm distance in kilometres
     * @return list of nearby items
     */
    public ArrayList<Item> getItemsWithinRadius(double userLat, double userLng, double radiusKm) {
        ArrayList<Item> all = getAllItems();
        ArrayList<Item> filtered = new ArrayList<>();

        for (Item item : all) {
            double itemLat = item.getLatitude();
            double itemLng = item.getLongitude();

            if (!Double.isNaN(itemLat) && !Double.isNaN(itemLng)) {
                double distance = GeoUtils.distanceKm(userLat, userLng, itemLat, itemLng);
                if (distance <= radiusKm) {
                    filtered.add(item);
                }
            }
        }

        return filtered;
    }

    /**
     * Deletes an item from the database using its ID.
     *
     * @param id database row ID
     */
    public void deleteItem(int id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_NAME, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    /**
     * Reads the current row in a Cursor and converts it into an Item object.
     *
     * @param cursor database row cursor
     * @return populated Item object
     */
    private Item readItem(Cursor cursor) {
        return new Item(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DATETIME)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LAT)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LNG))
        );
    }
}