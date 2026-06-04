package com.example.electricitybillapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "ElectricityBill.db";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        db.execSQL(
                "CREATE TABLE bills(" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "month TEXT," +
                        "unitUsed INTEGER," +
                        "totalCharges DOUBLE," +
                        "rebate DOUBLE," +
                        "finalCost DOUBLE)"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {

        db.execSQL("DROP TABLE IF EXISTS bills");
        onCreate(db);
    }

    // =========================
    // INSERT
    // =========================
    public boolean insertData(String month,
                              int unitUsed,
                              double totalCharges,
                              double rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("unitUsed", unitUsed);
        cv.put("totalCharges", totalCharges);
        cv.put("rebate", rebate);
        cv.put("finalCost", finalCost);

        long result = db.insert("bills", null, cv);
        return result != -1;
    }

    // =========================
    // GET ALL (HISTORY)
    // =========================
    public Cursor getAllData() {

        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM bills", null);
    }

    // =========================
    // GET ONE (DETAIL PAGE)
    // =========================
    public Cursor getOneData(int id) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.rawQuery(
                "SELECT * FROM bills WHERE id = " + id,
                null
        );
    }

    // =========================
    // UPDATE
    // =========================
    public boolean updateData(int id,
                              String month,
                              int unitUsed,
                              double totalCharges,
                              double rebate,
                              double finalCost) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues cv = new ContentValues();
        cv.put("month", month);
        cv.put("unitUsed", unitUsed);
        cv.put("totalCharges", totalCharges);
        cv.put("rebate", rebate);
        cv.put("finalCost", finalCost);

        int result = db.update(
                "bills",
                cv,
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }

    // =========================
    // DELETE
    // =========================
    public boolean deleteData(int id) {

        SQLiteDatabase db = this.getWritableDatabase();

        int result = db.delete(
                "bills",
                "id=?",
                new String[]{String.valueOf(id)}
        );

        return result > 0;
    }
}