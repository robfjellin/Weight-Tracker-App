package com.example.weighttracker;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "weighttracker.db";
    private static final int DATABASE_VERSION = 2;

    // User table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PASSWORD = "password";

    // Weight entries table
    private static final String TABLE_WEIGHT_ENTRIES = "weight_entries";
    private static final String COLUMN_ENTRY_ID = "id";
    private static final String COLUMN_ENTRY_USER_ID = "user_id";
    private static final String COLUMN_ENTRY_WEIGHT = "weight";
    private static final String COLUMN_ENTRY_DATE = "date";
    private static final String COLUMN_ENTRY_NOTES = "notes";

    // Date formatter for storing and retrieving dates
    private SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());

    // Create table statements
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT UNIQUE,"
            + COLUMN_USER_PASSWORD + " TEXT"
            + ")";

    private static final String CREATE_TABLE_WEIGHT_ENTRIES = "CREATE TABLE " + TABLE_WEIGHT_ENTRIES + "("
            + COLUMN_ENTRY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_ENTRY_USER_ID + " INTEGER,"
            + COLUMN_ENTRY_WEIGHT + " REAL,"
            + COLUMN_ENTRY_DATE + " TEXT,"
            + COLUMN_ENTRY_NOTES + " TEXT"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Creating required tables
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_WEIGHT_ENTRIES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_WEIGHT_ENTRIES + " ADD COLUMN " + COLUMN_ENTRY_NOTES + " TEXT");
        }
    }

    // User related operations
    public long addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);

        // Insert row
        long id = db.insert(TABLE_USERS, null, values);
        db.close();

        return id;
    }

    public boolean checkUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null);

        int count = cursor.getCount();
        cursor.close();
        db.close();

        return count > 0;
    }

    public int getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(
                TABLE_USERS,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null);

        int userId = -1;
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(0);
        }
        cursor.close();
        db.close();

        return userId;
    }

    // Weight entries operations
    public long addWeightEntry(int userId, float weight, Date date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ENTRY_USER_ID, userId);
        values.put(COLUMN_ENTRY_WEIGHT, weight);
        values.put(COLUMN_ENTRY_DATE, dateFormat.format(date));
        values.put(COLUMN_ENTRY_NOTES, notes);

        // Insert row
        long id = db.insert(TABLE_WEIGHT_ENTRIES, null, values);
        db.close();

        return id;
    }

    public List<WeightEntry> getUserWeightEntries(int userId) {
        List<WeightEntry> entries = new ArrayList<>();

        String selectQuery = "SELECT * FROM " + TABLE_WEIGHT_ENTRIES +
                " WHERE " + COLUMN_ENTRY_USER_ID + " = ?" +
                " ORDER BY " + COLUMN_ENTRY_DATE + " DESC";

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)});

        try {
            // Loop through all rows and add to list
            if (cursor.moveToFirst()) {
                do {
                    WeightEntry entry = new WeightEntry();
                    entry.setId(cursor.getInt(0));
                    entry.setUserId(cursor.getInt(1));
                    entry.setWeight(cursor.getFloat(2));

                    // Parse date
                    String dateStr = cursor.getString(3);
                    try {
                        entry.setDate(dateFormat.parse(dateStr));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }

                    // Get notes
                    String notes = cursor.getString(4);
                    entry.setNotes(notes != null ? notes : "");

                    entries.add(entry);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
            db.close();
        }

        return entries;
    }

    public boolean deleteWeightEntry(int entryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_WEIGHT_ENTRIES, COLUMN_ENTRY_ID + " = ?",
                new String[]{String.valueOf(entryId)});
        db.close();

        return result > 0;
    }

    // Update weight entry notes
    public boolean updateWeightEntryNotes(int entryId, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ENTRY_NOTES, notes);

        int result = db.update(TABLE_WEIGHT_ENTRIES, values,
                COLUMN_ENTRY_ID + " = ?",
                new String[]{String.valueOf(entryId)});
        db.close();

        return result > 0;
    }

    // Update entire weight entry
    public boolean updateWeightEntry(int entryId, float weight, Date date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COLUMN_ENTRY_WEIGHT, weight);
        values.put(COLUMN_ENTRY_DATE, dateFormat.format(date));
        values.put(COLUMN_ENTRY_NOTES, notes);

        int result = db.update(TABLE_WEIGHT_ENTRIES, values,
                COLUMN_ENTRY_ID + " = ?",
                new String[]{String.valueOf(entryId)});
        db.close();

        return result > 0;
    }

    // Get notes for a specific entry
    public String getEntryNotes(int entryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String notes = "";

        String[] columns = {COLUMN_ENTRY_NOTES};
        String selection = COLUMN_ENTRY_ID + " = ?";
        String[] selectionArgs = {String.valueOf(entryId)};

        Cursor cursor = db.query(
                TABLE_WEIGHT_ENTRIES,
                columns,
                selection,
                selectionArgs,
                null,
                null,
                null);

        if (cursor.moveToFirst()) {
            notes = cursor.getString(0);
            if (notes == null) {
                notes = "";
            }
        }
        cursor.close();
        db.close();

        return notes;
    }
}