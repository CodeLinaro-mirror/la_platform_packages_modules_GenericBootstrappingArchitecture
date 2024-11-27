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

package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafKeyName;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.bootstrapping.aka.AkaDigestCalculatorImpl;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.http.GbaHttp;
import com.android.gbaservice.kdf.Kdf;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.AkaResponse;
import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

/**
 * This class handles the bootstrapping procedure for GBA_ME
 * Calculating NafKey and calculation Auth&Res will the handled here
 */
public class BootstrappingGbaMe extends BootstrappingImpl {
    private static final String TAG = LogTag.getTag(BootstrappingGbaMe.class);
    private final TelephonyManagerGbaMe mTelephonyManagerGbaMe;
    private AkaResponse mAkaResponse;

    public BootstrappingGbaMe(final TelephonyManagerGba telephonyManagerGba,
            final ISettingsProvider settingsProvider) {
        GbaLog.d(TAG, "BootstrappingGbaMe() "
                + " settingsProvider = " + settingsProvider + " telephonyManagerGba = "
                + telephonyManagerGba);

        if (telephonyManagerGba == null) {
            throw new IllegalArgumentException("telephonySupport must be not null.");
        }
        mSettingsProvider = (SettingsProviderImpl) settingsProvider;

        telephonyManagerGba.setAppType(mSettingsProvider.getBsfSettings().getAppType());
        mImei = telephonyManagerGba.getImei();
        mImpi = telephonyManagerGba.getImpi(mSettingsProvider.getBsfSettings().isIsimOn());

        // some parameters might have received from other app.
        // for remaining some we populated with SettingsDefaultValueProvider
        // which are not dependent on mnc mcc (schema, uri, port)
        // other null params we will update whereas we received impi from telephony

        String mccmncCode = telephonyManagerGba.getNetworkOperator();
        GbaLog.d(TAG, "Getting Operator Info - " + "mccmncCode = " + mccmncCode);

        updateSettingsProvBasedOnImpi();

        mAkaDigestCalc = new AkaDigestCalculatorImpl();

        mTelephonyManagerGbaMe = (TelephonyManagerGbaMe) telephonyManagerGba;

        mGbaHttpProvider = new GbaHttp(mSettingsProvider.getBsfSettings().getPdnType(),
                mSettingsProvider.getBsfSettings().getRatPolicy(), mSettingsProvider.getContext(),
                telephonyManagerGba.getSubId());
        mGbaType = getGbaType();
    }

    @Override
    protected void calculateNafKey(NafId nafId, byte[] rand, NafSessKey nafSessionKey) {
        GbaLog.d(TAG, "calculateNafKey() nafId = " + nafId + "   rand = "
                + Arrays.toString(rand));

        if (nafSessionKey == null) {
            throw new IllegalArgumentException("nafSessionKey must be not null.");
        }
        if (mAkaResponse == null) {
            throw new IllegalStateException(
                    "Aka response is null. Please calculate if before using.");
        }

        final byte[] ck = mAkaResponse.getCk();
        final byte[] ik = mAkaResponse.getIk();

        final Kdf kdf = new Kdf();

        final byte[] keyKsNaf = kdf.calculateKsNaf(ck, ik, rand, mImpi, nafId);

        nafSessionKey.setKey(keyKsNaf);
        nafSessionKey.setNafKeyName(NafKeyName.KS_NAF);
    }

    @Override
    protected void printUiccStatus() {
        // Not for GBA_ME
    }

    @Override
    protected void storeNafKeyParameters(byte[] rand, String btid, String keyLifetime) {
        // Not for GBA_ME
    }

    @Override
    protected TelephonyManagerGba getTelephonySupport() {
        // TODO Auto-generated method stub
        return mTelephonyManagerGbaMe;
    }

    @Override
    protected IAutsAndResProvider calculateAuthAndRes(byte[] rand, byte[] autn) {
        mAkaResponse = mTelephonyManagerGbaMe.calculateAkaResponse(rand, autn);

        if (mAkaResponse == null) {
            GbaLog.e(TAG, "Something wrong with keys derivation from received nonce.");
        }
        GbaLog.d(TAG, "calculateAuthAndRes() akaResponse = " + mAkaResponse);
        return mAkaResponse;
    }

    @Override
    protected void recalculateTmpi(byte[] rand, BsfId bsfId) {
        if (mAkaResponse == null) {
            throw new IllegalStateException(
                    "Aka response is null. Please calculate if before using.");
        }

        if (mAkaResponse.getAutsOnly()) {
            GbaLog.d(TAG, "recalculateTmpi()#return only AUTS No ik ck");
            return;
        }

        byte[] ck = mAkaResponse.getCk();
        byte[] ik = mAkaResponse.getIk();

        Kdf kdf = new Kdf();
        final byte[] kdfTmpiOutput = kdf.calculateTmpi(ck, ik, rand, mImpi, bsfId);

        mTmpiProvider.calculateTmpi(kdfTmpiOutput);
    }

    @Override
    public GbaType getGbaType() {
        return GbaType.GBA_ME;
    }
}
