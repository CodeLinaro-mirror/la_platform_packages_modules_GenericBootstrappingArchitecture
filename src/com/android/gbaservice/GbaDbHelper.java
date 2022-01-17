package com.android.gbaservice;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.android.gbaservice.GbaParamsImpl;
import com.android.gbaservice.IGbaParams;
import com.android.gbaservice.GbaDbReaderContract.GbaColumnEntry;
import com.android.gbaservice.util.LogTag;

import java.io.File;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

public class GbaDbHelper extends SQLiteOpenHelper {

    private static final String TAG = LogTag.getTag(GbaDbHelper.class);
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "GBADatabase.db";

    private static final String SQL_CREATE_ENTRIES =
            "CREATE TABLE " + GbaColumnEntry.TABLE_NAME + "("
                    + GbaColumnEntry._ID +" INT PRIMARY KEY, "
                    + GbaColumnEntry.SUBSCRIPTION_ID +" INT, "
                    + GbaColumnEntry.B_TID +" TEXT, "
                    + GbaColumnEntry.KS_NAF +" Byte, "
                    + GbaColumnEntry.KEY_LIFE_TIMER +" TEXT, "
                    + GbaColumnEntry.NAF_ID +" Byte, "
                    + GbaColumnEntry.GBA_MODE +" TEXT"
                    + ")";

    private static final String SQL_DELETE_ENTRIES =
            "DROP TABLE IF EXISTS " + GbaColumnEntry.TABLE_NAME;

    public GbaDbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase) {
        sqLiteDatabase.execSQL(SQL_CREATE_ENTRIES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int oldVersion, int newVersion) {
        sqLiteDatabase.execSQL(SQL_DELETE_ENTRIES);
        onCreate(sqLiteDatabase);
    }

    public static boolean isDatabaseExist(Context context) {
        File dbFile = context.getDatabasePath(DATABASE_NAME);
        return dbFile.exists();
    }

    public boolean insertData(int subscriptionId, String bTid, byte[] ks_naf,
            String keyLifeTimer, byte[] nafId, String gbaMode) {
        SQLiteDatabase db = getWritableDatabase();
        Log.d(TAG, "Insert data to DB");
        ContentValues values = new ContentValues();
        values.put(GbaColumnEntry.SUBSCRIPTION_ID, subscriptionId);
        values.put(GbaColumnEntry.B_TID, bTid);
        values.put(GbaColumnEntry.KS_NAF, ks_naf);
        values.put(GbaColumnEntry.KEY_LIFE_TIMER, keyLifeTimer);
        values.put(GbaColumnEntry.NAF_ID, nafId);
        values.put(GbaColumnEntry.GBA_MODE, gbaMode);
        boolean isDataInserted = db.insert(GbaColumnEntry.TABLE_NAME, null, values) != -1;
        Log.d(TAG, "Data added to DB: " + isDataInserted);
        db.close();
        return isDataInserted;
    }

    public IGbaParams getExistingData(int subscriptionId, byte[] nafId, String gbaMode) {
        SQLiteDatabase db = getReadableDatabase();
        Log.d(TAG, "getExistingData() from the DB");
        IGbaParams gbaParams = null;
        String selectQuery = "SELECT * FROM " + GbaColumnEntry.TABLE_NAME + " WHERE " +
                GbaColumnEntry.SUBSCRIPTION_ID + "='" + subscriptionId + "' AND " +
                GbaColumnEntry.NAF_ID + "='" + nafId + "' AND " +
                GbaColumnEntry.GBA_MODE + "='" + gbaMode + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if ((cursor.getCount() > 0) && cursor.moveToFirst()) {
            String bTid = cursor.getString(cursor.getColumnIndexOrThrow(GbaColumnEntry.B_TID));
            byte[] ksNaf =
                   cursor.getBlob(cursor.getColumnIndexOrThrow(GbaColumnEntry.KS_NAF));
            String keyLifeTimer =
                    cursor.getString(cursor.getColumnIndexOrThrow(GbaColumnEntry.KEY_LIFE_TIMER));
            boolean isKeyValid =
                    isGbaLifeTimeKeyValid(subscriptionId, nafId, keyLifeTimer);
            if (isKeyValid) {
                Log.d(TAG, "Existing key is valid");
                gbaParams = new GbaParamsImpl(200, bTid, ksNaf, keyLifeTimer);
            } else {
                Log.d(TAG, "Deleting the data from DB since key is not valid");
                deleteData(subscriptionId, nafId, gbaMode);
            }
        }
        cursor.close();
        db.close();
        return gbaParams;
    }

    public boolean deleteData(int subscriptionId, byte[] nafId, String gbaMode) {
        SQLiteDatabase db = getWritableDatabase();
        String selection = "SELECT * FROM " + GbaColumnEntry.TABLE_NAME + " WHERE " +
                GbaColumnEntry.SUBSCRIPTION_ID + "='" + subscriptionId + "' AND " +
                GbaColumnEntry.NAF_ID + "='" + nafId + "' AND " +
                GbaColumnEntry.GBA_MODE + "='" + gbaMode + "'";
        boolean isDataDeleted = db.delete(GbaColumnEntry.TABLE_NAME, selection, null) == 1;
        db.close();
        return isDataDeleted;
    }

    public boolean deleteAllRowsWithSubId(int subscriptionId) {
      SQLiteDatabase db = getWritableDatabase();
        String selection = "SELECT * FROM " + GbaColumnEntry.TABLE_NAME + " WHERE " +
                GbaColumnEntry.SUBSCRIPTION_ID + "=" + subscriptionId;
        boolean isDataDeleted = db.delete(GbaColumnEntry.TABLE_NAME, selection, null) > 0;
        db.close();
        return isDataDeleted;
    }

    private boolean isGbaLifeTimeKeyValid(int subscriptionId, byte[] nafId, String keyLifeTimer) {
        Log.d(TAG, "Check whether the existing key is valid or not");
        final SimpleDateFormat sdf =
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        Date currentDate = Calendar.getInstance().getTime();

        keyLifeTimer = keyLifeTimer.replace("T", " ");
        keyLifeTimer = keyLifeTimer.replace("Z", " ");

        Date gbaKeyLifeTime = null;
        try {
            gbaKeyLifeTime = sdf.parse(keyLifeTimer);
        } catch (ParseException e) {
            e.printStackTrace();
        }

        long diff = 0L;
        if (gbaKeyLifeTime != null) {
            diff = gbaKeyLifeTime.getTime() - currentDate.getTime();
        }
        if (diff <= 0) {
            return false;
        } else {
            return true;
        }
    }
}
