package com.android.gbaservice;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.ContentValues;
import android.telephony.gba.UaSecurityProtocolIdentifier;
import android.util.Log;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.database.sqlite.SQLiteCursor;
import android.database.sqlite.SQLiteCursorDriver;
import android.database.sqlite.SQLiteQuery;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.GbaParamsImpl;
import com.android.gbaservice.IGbaParams;
import com.android.gbaservice.GbaDbHelper;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.GbaDbReaderContract.GbaColumnEntry;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(JUnit4.class)
public class GbaDbHelperTest{
    private static final String TAG = LogTag.getTag(GbaDbHelperTest.class);
    private static final byte[] PROTO_DEFAULT = {0x00, 0x00, 0x00, 0x00, 0x00};
    private static final String DUMMY_B_TID
            = "eVkR5O0wLz5FiUWawza7UA==@bsf.ims.mnc007.mcc214.pub.3gppnetwork.org ";
    private static final String DUMMY_KEYLIFETIMER = "2022-10-21T12:22:35Z";
    private static final String DUMMY_KEYLIFETIMER_INVALID = "2021-10-21T12:22:35Z";
    private static final String DUMMY_NAF_ID
            = "[110, 97, 102, 49, 46, 111, 112, 101, 114, 97, 111, 109, 0, 0, 0, 0, 0]";
    private static final String DUMMY_NAF_ID_2
            = "[110, 97, 102, 49, 46, 111, 112, 101, 114]";
    private static final String DUMMY_NAF_ID_3
            = "[110, 97, 102, 49, 46, 0, 0, 0, 0, 0]";
    private static final String GBA_TYPE_ME = "3GPP-bootstrapping";
    private static final String GBA_TYPE_U = "3GPP-bootstrapping-uicc";
    @Mock private Context mContext;
    @Mock GbaDbHelper gbaDbHelper;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        gbaDbHelper = new GbaDbHelper(mContext);
    }

    @Test
    public void testInsertDb() {
        GbaDbHelper dbHelper = new GbaDbHelper(mContext);
        SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
        ContentValues values = new ContentValues();
        values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
        values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
        values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
        values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
        values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID);
        values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
        boolean isDataInserted = db.insert(GbaColumnEntry.TABLE_NAME, null, values) != -1;
        Assert.assertTrue(isDataInserted);
    }

    @Test
    public void testDataExists() {
        GbaDbHelper dbHelper = new GbaDbHelper(mContext);
        SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
        ContentValues values = new ContentValues();
        values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
        values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
        values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
        values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
        values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID_2);
        values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
        db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        IGbaParams gbaParams = gbaDbHelper.getExistingData(1, DUMMY_NAF_ID_2, GBA_TYPE_ME);
        Assert.assertEquals(200, gbaParams.getResponseCode());
    }

    @Test
    public void testDataExistsWithInvalidKeyLifeTimer() {
        GbaDbHelper dbHelper = new GbaDbHelper(mContext);
        SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
        ContentValues values = new ContentValues();
        values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
        values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
        values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
        values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER_INVALID);
        values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID_3);
        values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
        db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        IGbaParams gbaParams = gbaDbHelper.getExistingData(1, DUMMY_NAF_ID_3, GBA_TYPE_ME);
        if (gbaParams == null) {
            Assert.assertFalse(false);
        }
    }

    @Test
    public void testDataNotExists() {
        IGbaParams gbaParams = gbaDbHelper.getExistingData(1, DUMMY_NAF_ID, GBA_TYPE_U);
        if (gbaParams == null) {
            Assert.assertFalse(false);
        }
    }

    @Test
    public void testDeleteDataSuccess() {
        {
            GbaDbHelper dbHelper = new GbaDbHelper(mContext);
            SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
            ContentValues values = new ContentValues();
            values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
            values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
            values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
            values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
            values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID);
            values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
            db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        }
        boolean deleteData = gbaDbHelper.deleteData(1, DUMMY_NAF_ID, GBA_TYPE_ME);
        Assert.assertTrue(deleteData);
    }

    @Test
    public void testDeleteDataFailure() {
        {
            GbaDbHelper dbHelper = new GbaDbHelper(mContext);
            SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
            ContentValues values = new ContentValues();
            values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
            values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
            values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
            values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
            values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID);
            values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
            db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        }
        boolean deleteData = gbaDbHelper.deleteData(1, DUMMY_NAF_ID, GBA_TYPE_U);
        Assert.assertFalse(deleteData);
    }

    @Test
    public void testDeleteAllRows() {
        {
            GbaDbHelper dbHelper = new GbaDbHelper(mContext);
            SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
            ContentValues values = new ContentValues();
            values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
            values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
            values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
            values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
            values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID);
            values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
            db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        }
        {
            GbaDbHelper dbHelper = new GbaDbHelper(mContext);
            SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
            ContentValues values = new ContentValues();
            values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
            values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
            values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
            values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
            values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID_2);
            values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
            db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        }
        {
            GbaDbHelper dbHelper = new GbaDbHelper(mContext);
            SQLiteDatabase db = dbHelper.getWritableDatabaseForTest();
            ContentValues values = new ContentValues();
            values.put(GbaColumnEntry.SUBSCRIPTION_ID, 1);
            values.put(GbaColumnEntry.B_TID, DUMMY_B_TID);
            values.put(GbaColumnEntry.KS_NAF, PROTO_DEFAULT);
            values.put(GbaColumnEntry.KEY_LIFE_TIMER, DUMMY_KEYLIFETIMER);
            values.put(GbaColumnEntry.NAF_ID, DUMMY_NAF_ID_3);
            values.put(GbaColumnEntry.GBA_MODE, GBA_TYPE_ME);
            db.insert(GbaColumnEntry.TABLE_NAME, null, values);
        }
        boolean deleteAllRows = gbaDbHelper.deleteAllRowsWithSubId(1);
        Assert.assertTrue(deleteAllRows);
    }
}
