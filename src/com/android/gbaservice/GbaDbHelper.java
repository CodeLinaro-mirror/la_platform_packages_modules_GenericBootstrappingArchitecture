/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.android.gbaservice.GbaDbReaderContract.GbaColumnEntry;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoField;

/**
 * It is used to store the KsNaf Key, BTid and KeyLifeTimer values along with other relevant
 * information after every successful GBA transaction.
 * Only one record is stored for one unique combination of Subscription_Id + NAF_ID.
 * If the KeyLifeTimer expires for any certain transaction, then the corresponding data will be
 * deleted from the DB.
 * We can also delete all the GBA transactions related to a certain subscription_Id.
 */
public class GbaDbHelper extends SQLiteOpenHelper {

    private static final String TAG = LogTag.getTag(GbaDbHelper.class);
    private static final int DATABASE_VERSION = 1;
    private static final String DATABASE_NAME = "GBADatabase.db";

    private static final String SQL_CREATE_ENTRIES =
            "CREATE TABLE " + GbaColumnEntry.TABLE_NAME + "("
                    + GbaColumnEntry.ID + " INT PRIMARY KEY, "
                    + GbaColumnEntry.SUBSCRIPTION_ID + " INT, "
                    + GbaColumnEntry.B_TID + " TEXT, "
                    + GbaColumnEntry.KS_NAF + " Byte, "
                    + GbaColumnEntry.KEY_LIFE_TIMER + " TEXT, "
                    + GbaColumnEntry.NAF_ID + " TEXT, "
                    + GbaColumnEntry.GBA_MODE + " TEXT"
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

    /**
     * Once the GBA Authentication is success, the Data will be added to DB to support next
     * transaction
     * @return True=if data is added, or False
     */
    public boolean insertData(int subscriptionId, String bTid, byte[] ksNaf,
            String keyLifeTimer, String nafId, String gbaMode) {
        SQLiteDatabase db = getWritableDatabase();
        GbaLog.d(TAG, "Insert data to DB");
        ContentValues values = new ContentValues();
        values.put(GbaColumnEntry.SUBSCRIPTION_ID, subscriptionId);
        values.put(GbaColumnEntry.B_TID, bTid);
        values.put(GbaColumnEntry.KS_NAF, ksNaf);
        values.put(GbaColumnEntry.KEY_LIFE_TIMER, keyLifeTimer);
        values.put(GbaColumnEntry.NAF_ID, nafId);
        values.put(GbaColumnEntry.GBA_MODE, gbaMode);
        boolean isDataInserted = db.insert(GbaColumnEntry.TABLE_NAME, null, values) != -1;
        GbaLog.d(TAG, "Data added to DB: " + isDataInserted);
        db.close();
        return isDataInserted;
    }

    /**
     * Checks whether previously calculated keys are valid w.r.t the calling App.
     * @return keys, BTid and keyLifeTimer if data exists in DB.
     */
    public IGbaParams getExistingData(int subscriptionId, String nafId, String gbaMode) {
        SQLiteDatabase db = getReadableDatabase();
        GbaLog.d(TAG, "getExistingData() from the DB, if present");
        IGbaParams gbaParams = null;
        String selectQuery = "SELECT * FROM " + GbaColumnEntry.TABLE_NAME + " WHERE "
                + GbaColumnEntry.SUBSCRIPTION_ID + "='" + subscriptionId + "' AND "
                + GbaColumnEntry.NAF_ID + "='" + nafId + "' AND "
                + GbaColumnEntry.GBA_MODE + "='" + gbaMode + "'";
        Cursor cursor = db.rawQuery(selectQuery, null);
        if ((cursor.getCount() > 0) && cursor.moveToFirst()) {
            String bTid = cursor.getString(cursor.getColumnIndexOrThrow(GbaColumnEntry.B_TID));
            byte[] ksNaf = cursor.getBlob(cursor.getColumnIndexOrThrow(GbaColumnEntry.KS_NAF));
            String keyLifeTimer =
                    cursor.getString(cursor.getColumnIndexOrThrow(GbaColumnEntry.KEY_LIFE_TIMER));
            boolean isKeyValid = isGbaLifeTimeKeyValid(keyLifeTimer);
            if (isKeyValid) {
                gbaParams = new GbaParamsImpl(200, bTid, ksNaf, keyLifeTimer);
            } else {
                GbaLog.d(TAG, "Deleting the data from DB as keyLifeTimer expired");
                deleteData(subscriptionId, nafId, gbaMode);
            }
        }
        cursor.close();
        db.close();
        return gbaParams;
    }

    /**
     * Deletes specific row from the data from the DB if the keyLifeTimer is expired.
     * @return True=if data is deleted, or False
     */
    public boolean deleteData(int subscriptionId, String nafId, String gbaMode) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete(GbaColumnEntry.TABLE_NAME,
                GbaColumnEntry.SUBSCRIPTION_ID + "=? AND " + GbaColumnEntry.NAF_ID + "=? AND "
                        + GbaColumnEntry.GBA_MODE + "=?",
                new String[]{String.valueOf(subscriptionId), nafId, gbaMode});
        db.close();
        return deletedRows > 0;
    }

    /**
     * Deletes all the rows associated with subscription_Id the data from the DB.
     * @return True=if data is deleted, or False
     */
    public boolean deleteAllRowsWithSubId(int subscriptionId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int deletedRows = db.delete(GbaColumnEntry.TABLE_NAME,
                GbaColumnEntry.SUBSCRIPTION_ID + "=?",
                new String[]{String.valueOf(subscriptionId)});
        db.close();
        return deletedRows > 0;
    }

    boolean isGbaLifeTimeKeyValid(String keyLifeTimer) {
        GbaLog.d(TAG, "Check whether the existing key is valid or not");

        long gbaKeyLifeTime = 0L;
        DateTimeFormatter dateTimeFormatter = new DateTimeFormatterBuilder()
                .appendPattern("yyyy-MM-dd'T'HH:mm")
                .optionalStart()
                .appendPattern(":ss")
                .optionalStart()
                .appendFraction(ChronoField.MICRO_OF_SECOND, 0, 9, true)
                .optionalEnd()
                .optionalStart()
                .appendOffsetId()
                .optionalEnd()
                .toFormatter();

        try {
            if (keyLifeTimer.indexOf('Z', 18) == -1
                    && keyLifeTimer.indexOf('-', 18) == -1
                    && keyLifeTimer.indexOf('+', 18) == -1) {
                keyLifeTimer += "Z";
            }
            gbaKeyLifeTime =
                    ZonedDateTime.parse(keyLifeTimer, dateTimeFormatter).toInstant().toEpochMilli();
        } catch (DateTimeParseException e) {
            GbaLog.e(TAG, "Invalid time format: " + e.getMessage());
        }

        long diff = 0L;
        if (gbaKeyLifeTime != 0L) {
            diff = gbaKeyLifeTime - System.currentTimeMillis();
        }
        return diff > 0;
    }
}
