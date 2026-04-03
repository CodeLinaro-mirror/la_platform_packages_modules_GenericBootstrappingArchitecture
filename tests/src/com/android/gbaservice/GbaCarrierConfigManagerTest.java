/*
 * Copyright (C) 2025 The Android Open Source Project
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.spy;

import android.content.Context;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.io.IOException;

public class GbaCarrierConfigManagerTest {
    // Carrier_Id for T-Mobile-US
    private static final int CARRIER_ID_1 = 1;
    // Carrier_Id for TELUS-Mobility
    private static final int CARRIER_ID_2 = 1404;
    // Carrier_Id for Singtel
    private static final int CARRIER_ID_3 = 31;
    // Carrier_Id for Tele2_LT
    private static final int CARRIER_ID_4 = 894;
    @Mock
    private Context mContext;

    private GbaCarrierConfigManager mConfigManager;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        mConfigManager = new GbaCarrierConfigManager(0, mContext);
    }

    @Test
    public void testGetXimeiHeader() {
        String ximeiHeader;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_1);

        // XimeiHeader value comes from assets/carrier_config_carrierid_1_T-Mobile-US.xml.
        ximeiHeader = mConfigManager.getXimeiHeader();
        assertEquals(ximeiHeader, "X-TMUS-IMEI");
    }

    @Test
    public void testGetDefaultValueForKey() {
        String ximeiHeader;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_2);

        ximeiHeader = mConfigManager.getXimeiHeader();
        assertEquals(ximeiHeader, "");
    }

    @Test
    public void includePortInHostHeader() {
        boolean isIncludePortInHostHeader;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_2);

        // isIncludePortInHostHeader value comes from
        //     assets/carrier_config_carrierid_1404_TELUS-Mobility.xml.
        isIncludePortInHostHeader = mConfigManager.isIncludePortInHostHeader();
        assertFalse(isIncludePortInHostHeader);
    }

    @Test
    public void includePortInHostHeader_defaultValue() {
        boolean isIncludePortInHostHeader;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_1);

        isIncludePortInHostHeader = mConfigManager.isIncludePortInHostHeader();
        assertTrue(isIncludePortInHostHeader);
    }

    @Test
    public void includeImsPrefixInUrl() {
        boolean isIncludeImsPrefix;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_3);

        // isIncludeImsPrefixInUrl value comes from assets/carrier_config_carrierid_31_Singtel.xml.
        isIncludeImsPrefix = mConfigManager.isIncludeImsPrefixInUrl();
        assertTrue(isIncludeImsPrefix);
    }

    @Test
    public void includeImsPrefixInUrl_defaultValue() {
        boolean isIncludeImsPrefix;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_1);

        isIncludeImsPrefix = mConfigManager.isIncludeImsPrefixInUrl();
        assertFalse(isIncludeImsPrefix);
    }

    @Test
    public void httpConnectionTimeout_defaultValue() {
        int httpConnectionTimeoutMs;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_1);

        httpConnectionTimeoutMs = mConfigManager.getHttpConnectionTimeoutMs();
        assertEquals(25000, httpConnectionTimeoutMs);
    }

    @Test
    public void httpConnectionTimeout() {
        int httpConnectionTimeoutMs;
        mConfigManager.loadGbaConfigurations(CARRIER_ID_4);

        httpConnectionTimeoutMs = mConfigManager.getHttpConnectionTimeoutMs();
        assertEquals(5000, httpConnectionTimeoutMs);
    }
}
