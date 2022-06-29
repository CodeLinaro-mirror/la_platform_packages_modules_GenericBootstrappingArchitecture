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

import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingException;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaMe;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaU;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicReference;

public class GbaNetworkTask {
    protected final ISettingsProvider mSettingsProvider;
    protected final String mNafFQDN;
    protected final byte[] mNafSecurityProtocolId;
    protected TelephonyManagerGbaU mTelephoneManagerGbaU = null;
    protected TelephonyManagerGbaMe mTelephoneManagerGbaMe = null;
    protected AtomicReference<GbaResult> mGbaResultHolder = new AtomicReference<>(null);

    public GbaNetworkTask(TelephonyManagerGbaU telephonyManagerGbaU, String nafFqdn,
            ISettingsProvider settingsProvider, byte[] nafSecureProtocolId) {
        this.mTelephoneManagerGbaU = telephonyManagerGbaU;
        this.mSettingsProvider = settingsProvider;
        this.mNafFQDN = nafFqdn;
        this.mNafSecurityProtocolId = nafSecureProtocolId;
    }

    public GbaNetworkTask(TelephonyManagerGbaMe telephonyManagerGbaMe, String nafFqdn,
            ISettingsProvider settingsProvider, byte[] nafSecureProtocolId) {
        this.mTelephoneManagerGbaMe = telephonyManagerGbaMe;
        this.mSettingsProvider = settingsProvider;
        this.mNafFQDN = nafFqdn;
        this.mNafSecurityProtocolId = nafSecureProtocolId;
    }

    private void gbaCreateThread(final String typeOfGba) {
        final Thread gbaThread = new Thread() {
            @Override
            public void run() {
                try {
                    mGbaResultHolder.set(generateKey(typeOfGba));
                } catch (Throwable e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
                super.run();
            }
        };

        gbaThread.start();
        try {
            gbaThread.join();
        } catch (InterruptedException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
    }

    public GbaResult getGbaResult() {
        return mGbaResultHolder.get();
    }

    public void performGba(String typeOfGba) {
        gbaCreateThread(typeOfGba);
    }

    private GbaResult generateKey(String typeOfGba) throws
            IOException,
            NoSuchAlgorithmException,
            BootstrappingException {
        GbaResult gbaResult = null;

        if (typeOfGba.equalsIgnoreCase("3GPP-bootstrapping-uicc")) {
            final BootstrappingGbaU gbaBootstrap = new BootstrappingGbaU(
                    mTelephoneManagerGbaU, mSettingsProvider);
            NafId nafId = new NafId(mNafFQDN, mNafSecurityProtocolId);

            gbaResult = gbaBootstrap.bootstrap(nafId);
        } else {
            final BootstrappingGbaMe gbaBootstrap = new BootstrappingGbaMe(
                    mSettingsProvider, mTelephoneManagerGbaMe);
            NafId nafId = new NafId(mNafFQDN, mNafSecurityProtocolId);

            gbaResult = gbaBootstrap.bootstrap(nafId);
        }
        return gbaResult;
    }
}
