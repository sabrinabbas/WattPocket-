package com.example.wattpocket_sabrina_cdcs2405c;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class BillDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "WattPocket.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_BILLS = "bills";

    public static final String COL_ID = "id";
    public static final String COL_MONTH = "month";
    public static final String COL_UNITS = "units";
    public static final String COL_CHARGES = "charges";
    public static final String COL_REBATE_PERCENT = "rebate_percent";
    public static final String COL_REBATE_AMOUNT = "rebate_amount";
    public static final String COL_FINAL_COST = "final_cost";

    public BillDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String createTable = "CREATE TABLE " + TABLE_BILLS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_MONTH + " TEXT NOT NULL, " +
                COL_UNITS + " INTEGER NOT NULL, " +
                COL_CHARGES + " REAL NOT NULL, " +
                COL_REBATE_PERCENT + " INTEGER NOT NULL, " +
                COL_REBATE_AMOUNT + " REAL NOT NULL, " +
                COL_FINAL_COST + " REAL NOT NULL" +
                ")";

        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BILLS);
        onCreate(db);
    }

    // SAVE a bill
    public long insertBill(String month, int units, double charges,
                           int rebatePercent, double rebateAmount,
                           double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_CHARGES, charges);
        values.put(COL_REBATE_PERCENT, rebatePercent);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        return db.insert(TABLE_BILLS, null, values);
    }

    // GET all bills
    public Cursor getAllBills() {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                null,
                null,
                null,
                null,
                COL_ID + " DESC"
        );
    }

    // GET one bill by ID
    public Cursor getBillById(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_BILLS,
                null,
                COL_ID + "=?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        );
    }

    // UPDATE a bill
    public int updateBill(int id, String month, int units, double charges,
                          int rebatePercent, double rebateAmount,
                          double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();

        values.put(COL_MONTH, month);
        values.put(COL_UNITS, units);
        values.put(COL_CHARGES, charges);
        values.put(COL_REBATE_PERCENT, rebatePercent);
        values.put(COL_REBATE_AMOUNT, rebateAmount);
        values.put(COL_FINAL_COST, finalCost);

        return db.update(
                TABLE_BILLS,
                values,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }

    // DELETE a bill
    public int deleteBill(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        return db.delete(
                TABLE_BILLS,
                COL_ID + "=?",
                new String[]{String.valueOf(id)}
        );
    }
}
