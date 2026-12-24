package com.csplmrepair.microtek.ui.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHandler extends SQLiteOpenHelper {
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "LocationManager";
    private static final String TABLE_CONTACTS = "Location";
    private static final String KEY_ID = "id";
    private static final String eng_id = "eng_id";
    private static final String lat = "lat";
    private static final String longitude = "longitude";
    private static final String address = "address";
    private static final String time = "time";

    public DatabaseHandler(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        //3rd argument to be passed is CursorFactory instance
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_CONTACTS_TABLE = "CREATE TABLE " + TABLE_CONTACTS + "("
                + KEY_ID + " INTEGER PRIMARY KEY," + eng_id + " TEXT,"
                + lat + " TEXT," + longitude + " TEXT," + address + " TEXT," + time + " TEXT" + ")";
        db.execSQL(CREATE_CONTACTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CONTACTS);
        // Create tables again
        onCreate(db);
    }

    void addContact(LocationData contact) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(eng_id, contact.getEng_id());
        values.put(lat, contact.getLat());
        values.put(longitude, contact.getLongitude());
        values.put(address, contact.getAddress());
        values.put(time, contact.getTime());
        // Inserting Row
        db.insert(TABLE_CONTACTS, null, values);
        //2nd argument is String containing nullColumnHack
        db.close(); // Closing database connection
    }

    public List<LocationData> getAllContacts() {
        List<LocationData> contactList = new ArrayList<LocationData>();
        // Select All Query
        String selectQuery = "SELECT  * FROM " + TABLE_CONTACTS;

        SQLiteDatabase db = this.getWritableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);

        // looping through all rows and adding to list
        if (cursor.moveToFirst()) {
            do {
                LocationData contact = new LocationData();
                contact.setEng_id(cursor.getString(1));
                contact.setLat(cursor.getString(2));
                contact.setLongitude(cursor.getString(3));
                contact.setAddress(cursor.getString(4));
                contact.setTime(cursor.getString(5));

                contactList.add(contact);
            } while (cursor.moveToNext());
        }
        return contactList;
    }
}
