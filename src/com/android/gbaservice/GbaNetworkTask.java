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

import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaMe;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaU;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingImpl;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicReference;

/**
 * This class creates a separate thread to perform the GBA authentication.
 * Separate bootstrapping procedure is initiated based on the GBA_Mode request that is received.
 * Once the authentication is done, the result is then forwarded to the GbaAuthManagerImpl.
 */
public class GbaNetworkTask {
    private static final String TAG = LogTag.getTag(GbaNetworkTask.class);
    protected final ISettingsProvider mSettingsProvider;
    protected final String mNafFQDN;
    protected final byte[] mNafSecurityProtocolId;
    protected TelephonyManagerGba mTelephoneManagerGba = null;
    protected AtomicReference<GbaResult> mGbaResultHolder = new AtomicReference<>(null);

    public GbaNetworkTask(TelephonyManagerGba telephonyManagerGba, String nafFqdn,
            ISettingsProvider settingsProvider, byte[] nafSecureProtocolId) {
        this.mTelephoneManagerGba = telephonyManagerGba;
        this.mSettingsProvider = settingsProvider;
        this.mNafFQDN = nafFqdn;
        this.mNafSecurityProtocolId = nafSecureProtocolId;
    }

    private void gbaCreateThread() {
        final Thread gbaThread = new Thread() {
            @Override
            public void run() {
                try {
                    mGbaResultHolder.set(generateKey());
                } catch (Throwable e) {
                    GbaLog.e(TAG, "unexpected exception thrown" + e.getMessage());
                }
                super.run();
            }
        };

        gbaThread.start();
        try {
            gbaThread.join();
        } catch (InterruptedException e) {
            GbaLog.e(TAG, "unexpectedly interrupted while joining" + e.getMessage());
        }
    }

    public GbaResult getGbaResult() {
        return mGbaResultHolder.get();
    }

    /**
     * Initiates GBA Authentication on a separate thread.
     */
    public void performGba() {
        gbaCreateThread();
    }

    private GbaResult generateKey() throws IOException, NoSuchAlgorithmException {
        BootstrappingImpl gbaBootstrap = null;

        if (mTelephoneManagerGba instanceof TelephonyManagerGbaU) {
            gbaBootstrap = new BootstrappingGbaU(mTelephoneManagerGba, mSettingsProvider);
        } else {
            gbaBootstrap = new BootstrappingGbaMe(mTelephoneManagerGba, mSettingsProvider);
        }

        NafId nafId = new NafId(mNafFQDN, mNafSecurityProtocolId);

        return gbaBootstrap.bootstrap(nafId);
    }
}
