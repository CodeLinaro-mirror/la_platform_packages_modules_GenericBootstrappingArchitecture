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

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;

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
public class CarrierConfigProviderTest {
    @Mock
    private Context mContext;
    @Mock
    private CarrierConfigManager mConfigManager;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(mConfigManager);
        when(mConfigManager.getConfigForSubId(anyInt())).thenReturn(null);
    }

    @Test
    public void testBsfPort() {
        int bsfPort = CarrierConfigProvider.getBsfPort(mContext, 1);
        int dummyPort = 80;
        Assert.assertEquals(dummyPort, bsfPort);
    }

    @Test
    public void testBsfFqdn() {
        String bsfFqdn = CarrierConfigProvider.getBsfFqdn(mContext, 1);
        String dummyFqdnString = "";
        Assert.assertEquals(dummyFqdnString, bsfFqdn);
    }

    @Test
    public void testTransportType() {
        String transportType = CarrierConfigProvider.bsfTransportType(mContext, 1);
        String dummyTransportType = "http";
        Assert.assertEquals(dummyTransportType, transportType);
    }

    @Test
    public void testGbaMode() {
        int gbaMode = CarrierConfigProvider.getGBAMode(mContext, 1);
        int dummyGbaMode = 1;
        Assert.assertEquals(dummyGbaMode, gbaMode);
    }
}
