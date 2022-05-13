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

package com.android.gbaservice.settings;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.os.PersistableBundle;
import android.telephony.CarrierConfigManager;
import android.telephony.TelephonyManager;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class BsfInputSettingsParserTest {
    private BsfInputSettingsParser mBsfInputSettingsParser;

    @Mock private Context mContext;
    @Mock private CarrierConfigManager mConfigManager;
    @Mock private TelephonyManager mTelephonyManager;
    private PersistableBundle mBundle;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(TelephonyManager.class)).thenReturn(mTelephonyManager);
        when(mTelephonyManager.createForSubscriptionId(anyInt())).thenReturn(mTelephonyManager);
        mBsfInputSettingsParser = new BsfInputSettingsParser("gba-me");
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(mConfigManager);
        mBundle = new PersistableBundle();
        when(mConfigManager.getConfigForSubId(1)).thenReturn(null);
    }

    @Test
    public void testParseAndFillGbaParams() {
        SettingsProviderImpl mSettingsProviderImpl =
                mBsfInputSettingsParser.parseAndFillGbaParams(
                        mContext, 1, TelephonyManager.APPTYPE_USIM);
        assertNotNull(mSettingsProviderImpl);
        assertTrue(mSettingsProviderImpl instanceof SettingsProviderImpl);
    }
}
