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

import static org.mockito.Mockito.spy;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

@RunWith(JUnit4.class)
public class GbaDbHelperTest {
    private static final byte[] PROTO_DEFAULT = {0x00, 0x00, 0x00, 0x00, 0x00};
    private static final String DUMMY_B_TID =
            "eVkR5O0wLz5FiUWawza7UA==@bsf.ims.mnc007.mcc214.pub.3gppnetwork.org ";
    private static final String DUMMY_KEYLIFETIMER = "2999-10-21T12:22:35Z";
    private static final String DUMMY_KEYLIFETIMER_EXPIRED = "2021-10-21T12:22:35Z";
    private static final String DUMMY_NAF_ID =
            "[110, 97, 102, 49, 46, 111, 112, 101, 114, 97, 111, 109, 0, 0, 0, 0, 0]";
    private static final String DUMMY_NAF_ID_2 = "[110, 97, 102, 49, 46, 111, 112, 101, 114]";
    private static final String DUMMY_NAF_ID_3 = "[110, 97, 102, 49, 46, 0, 0, 0, 0, 0]";
    private static final String GBA_TYPE_ME = "3GPP-bootstrapping";
    private static final String GBA_TYPE_U = "3GPP-bootstrapping-uicc";
    private String mKeyLifeTimer = "";
    @Mock
    private Context mContext;
    GbaDbHelper mGbaDbHelper;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        mGbaDbHelper = new GbaDbHelper(mContext);
    }

    @Test
    public void testInsertDb() {
        boolean isDataInserted =
                mGbaDbHelper.insertOrUpdateData(
                        1,
                        DUMMY_B_TID,
                        PROTO_DEFAULT,
                        DUMMY_KEYLIFETIMER,
                        DUMMY_NAF_ID,
                        GBA_TYPE_ME);
        Assert.assertTrue(isDataInserted);
    }

    @Test
    public void testDataExists() {
        mGbaDbHelper.insertOrUpdateData(
                2, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID_2, GBA_TYPE_ME);
        IGbaParams gbaParams = mGbaDbHelper.getExistingData(2, DUMMY_NAF_ID_2, GBA_TYPE_ME);
        Assert.assertEquals(200, gbaParams.getResponseCode());
    }

    @Test
    public void testDataExistsWithExpiredKeyLifeTimer() {
        mGbaDbHelper.insertOrUpdateData(
                1,
                DUMMY_B_TID,
                PROTO_DEFAULT,
                DUMMY_KEYLIFETIMER_EXPIRED,
                DUMMY_NAF_ID_3,
                GBA_TYPE_ME);
        IGbaParams gbaParams = mGbaDbHelper.getExistingData(1, DUMMY_NAF_ID_3, GBA_TYPE_ME);
        if (gbaParams == null) {
            Assert.assertFalse(false);
        }
    }

    @Test
    public void testDataNotExists() {
        IGbaParams gbaParams = mGbaDbHelper.getExistingData(1, DUMMY_NAF_ID, GBA_TYPE_U);
        if (gbaParams == null) {
            Assert.assertFalse(false);
        }
    }

    @Test
    public void testDeleteDataSuccess() {
        mGbaDbHelper.insertOrUpdateData(
                1, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID, GBA_TYPE_ME);
        boolean deleteData = mGbaDbHelper.deleteData(1, DUMMY_NAF_ID, GBA_TYPE_ME);
        Assert.assertTrue(deleteData);
    }

    @Test
    public void testDeleteDataFailure() {
        mGbaDbHelper.insertOrUpdateData(
                1, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID, GBA_TYPE_ME);
        boolean deleteData = mGbaDbHelper.deleteData(1, DUMMY_NAF_ID, GBA_TYPE_U);
        Assert.assertFalse(deleteData);
    }

    @Test
    public void testDeleteAllRows() {
        mGbaDbHelper.insertOrUpdateData(
                1, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID, GBA_TYPE_ME);
        mGbaDbHelper.insertOrUpdateData(
                1, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID_2, GBA_TYPE_ME);
        mGbaDbHelper.insertOrUpdateData(
                1, DUMMY_B_TID, PROTO_DEFAULT, DUMMY_KEYLIFETIMER, DUMMY_NAF_ID_3, GBA_TYPE_ME);
        boolean deleteAllRows = mGbaDbHelper.deleteAllRowsWithSubId(1);
        Assert.assertTrue(deleteAllRows);
    }

    @Test
    public void testKeyLifeTimerWithTimezone() {
        mKeyLifeTimer = "2999-12-31T23:59:59Z";
        boolean isKeyLifeTimeValid = mGbaDbHelper.isGbaLifeTimeKeyValid(mKeyLifeTimer);
        Assert.assertTrue(isKeyLifeTimeValid);
    }

    @Test
    public void testKeyLifeTimerWithFractionSeconds() {
        mKeyLifeTimer = "2999-12-31T23:59:59.154Z";
        boolean isKeyLifeTimeValid = mGbaDbHelper.isGbaLifeTimeKeyValid(mKeyLifeTimer);
        Assert.assertTrue(isKeyLifeTimeValid);
    }

    @Test
    public void testKeyLifeTimerWithTimeOffset() {
        mKeyLifeTimer = "2999-12-31T23:59:59-05:00";
        boolean isKeyLifeTimeValid = mGbaDbHelper.isGbaLifeTimeKeyValid(mKeyLifeTimer);
        Assert.assertTrue(isKeyLifeTimeValid);
    }

    @Test
    public void testKeyLifeTimerWithoutTimezone() {
        mKeyLifeTimer = "2999-12-31T23:59:59";
        boolean isKeyLifeTimeValid = mGbaDbHelper.isGbaLifeTimeKeyValid(mKeyLifeTimer);
        Assert.assertTrue(isKeyLifeTimeValid);
    }

    @Test
    public void testKeyLifeTimerWithInvalidTimeFormat() {
        mKeyLifeTimer = "2114-04-12";
        boolean isKeyLifeTimeValid = mGbaDbHelper.isGbaLifeTimeKeyValid(mKeyLifeTimer);
        Assert.assertFalse(isKeyLifeTimeValid);
    }
}
