package com.example.individualassignment_athiqahtsaljun;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataHelper extends SQLiteOpenHelper {

    // ─────────────────────────────────────────────
    // DATABASE CONSTANTS
    // ─────────────────────────────────────────────
    private static final String DB_NAME    = "electricity.db";
    private static final int    DB_VERSION = 2;

    // Table name
    public static final String TABLE = "bills";

    // Column names — use these everywhere so you never mistype a string
    public static final String COL_ID            = "_id";
    public static final String COL_MONTH         = "month";
    public static final String COL_UNITS         = "units";
    public static final String COL_REBATE        = "rebate";
    public static final String COL_TOTAL_CHARGES = "total_charges";
    public static final String COL_FINAL_COST    = "final_cost";

    // ─────────────────────────────────────────────
    // CONSTRUCTOR
    // ─────────────────────────────────────────────
    public DataHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    // ─────────────────────────────────────────────
    // CREATE TABLE
    // Called automatically the first time the app runs
    // ─────────────────────────────────────────────
    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable =
                "CREATE TABLE " + TABLE + " (" +
                        COL_ID            + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_MONTH         + " TEXT, " +
                        COL_UNITS         + " REAL, " +
                        COL_REBATE        + " REAL, " +
                        COL_TOTAL_CHARGES + " REAL, " +
                        COL_FINAL_COST    + " REAL" +
                        ")";
        db.execSQL(createTable);
    }

    // ─────────────────────────────────────────────
    // UPGRADE TABLE
    // Called if DB_VERSION is bumped — drops and recreates
    // ─────────────────────────────────────────────
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    // ─────────────────────────────────────────────
    // INSERT — save a new bill record
    // Returns the row ID of the new record, or -1 if failed
    // ─────────────────────────────────────────────
    public long insertRecord(String month, double units, double rebate,
                             double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH,         month);
        values.put(COL_UNITS,         units);
        values.put(COL_REBATE,        rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST,    finalCost);

        long id = db.insert(TABLE, null, values);
        db.close();
        return id;
    }

    // ─────────────────────────────────────────────
    // READ ALL — get every record for the List View
    // Returns a Cursor with all rows, newest first
    // ─────────────────────────────────────────────
    public Cursor getAllRecords() {
        SQLiteDatabase db = this.getReadableDatabase();
        // ORDER BY _id DESC = newest record at the top
        return db.rawQuery(
                "SELECT * FROM " + TABLE + " ORDER BY " + COL_ID + " DESC",
                null
        );
    }

    // ─────────────────────────────────────────────
    // READ ONE — get a single record by its ID
    // Used by Detail Activity to load full info
    // ─────────────────────────────────────────────
    public Cursor getRecordById(long id) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery(
                "SELECT * FROM " + TABLE + " WHERE " + COL_ID + " = ?",
                new String[]{ String.valueOf(id) }
        );
    }

    // ─────────────────────────────────────────────
    // UPDATE — edit an existing record
    // Called from Detail Activity after user edits
    // ─────────────────────────────────────────────
    public int updateRecord(long id, String month, double units, double rebate,
                            double totalCharges, double finalCost) {
        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_MONTH,         month);
        values.put(COL_UNITS,         units);
        values.put(COL_REBATE,        rebate);
        values.put(COL_TOTAL_CHARGES, totalCharges);
        values.put(COL_FINAL_COST,    finalCost);

        int rowsAffected = db.update(
                TABLE,
                values,
                COL_ID + " = ?",
                new String[]{ String.valueOf(id) }
        );
        db.close();
        return rowsAffected; // returns 1 if successful, 0 if not found
    }

    // ─────────────────────────────────────────────
    // DELETE — remove a record by ID
    // Called from Detail Activity
    // ─────────────────────────────────────────────
    public int deleteRecord(long id) {
        SQLiteDatabase db = this.getWritableDatabase();

        int rowsDeleted = db.delete(
                TABLE,
                COL_ID + " = ?",
                new String[]{ String.valueOf(id) }
        );
        db.close();
        return rowsDeleted; // returns 1 if successful, 0 if not found
    }
}
