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
import com.android.gbaservice.bootstrapping.aka.CAkaDigestCalculator;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class BootstrappingGbaMe extends BootstrappingImpl {
    private static final String TAG = LogTag.getTag(BootstrappingGbaMe.class);
    private final TelephonyManagerGbaMe telephonyManagerGbaMe;
    private AkaResponse akaResponse;

    private static final List<String> RJIL_MCC_MNC_TABLE = new ArrayList<String>() {
        {   // VDF MCC/MNC Table
            add("405840");
            add("405854");
            add("405855");
            add("405856");
            add("405857");
            add("405858");
            add("405859");
            add("405860");
            add("405861");
            add("405862");
            add("405863");
            add("405864");
            add("405865");
            add("405866");
            add("405867");
            add("405868");
            add("405869");
            add("405870");
            add("405871");
            add("405872");
            add("405873");
            add("405874");
        }
    };

    private boolean isRJILOperator(String mncmccCode) {
        return RJIL_MCC_MNC_TABLE.contains(mncmccCode);
    }

    public BootstrappingGbaMe(final ISettingsProvider _settingsProvider,
            final TelephonyManagerGba _telephonyManagerGba) {
        GbaLog.d(TAG, "BootstrappingGbaMe(...)#started"
                + " settingsProvider=" + _settingsProvider + " telephonyManagerGba="
                + _telephonyManagerGba);

        if (_telephonyManagerGba == null) {
            throw new IllegalArgumentException("telephonySupport must be not null.");
        }
        mSettingsProvider = (SettingsProviderImpl) _settingsProvider;

        _telephonyManagerGba.setAppType(mSettingsProvider.getBsfSettings().getAppType());
        mImei = _telephonyManagerGba.getImei();
        mImpi = _telephonyManagerGba.getImpi(mSettingsProvider.getBsfSettings().isIsimOn());

        // some parameters might have received from other app.
        // for remaining some we populated with SettingsDefaultValueProvider
        // which are not dependent on mnc mcc (schema, uri, port)
        // other null params we will update whereas we received impi from telephony

        String mccmncCode = _telephonyManagerGba.getNetworkOperator();
        GbaLog.d(TAG, "Getting Operator Info - " + "mccmncCode = " + mccmncCode);

        mIsRJILOperator = isRJILOperator(mccmncCode);
        GbaLog.d(TAG, "Getting Operator Info - " + "mIsRJILOperator = " + mIsRJILOperator);

        updateSettingsProvBasedOnImpi();

        mAkaDigestCalc = new CAkaDigestCalculator();

        telephonyManagerGbaMe = (TelephonyManagerGbaMe) _telephonyManagerGba;

        mGbaHttpProvider = new GbaHttp(mSettingsProvider.getBsfSettings().getPdnType(),
                mSettingsProvider.getBsfSettings().getRatPolicy(), mSettingsProvider.getContext(),
                _telephonyManagerGba.getSubId());
        mGbaType = getGbaType();

        GbaLog.i(TAG, "BootstrappingGbaMe()");
    }


    @Override
    protected void calculateNafKey(NafId nafId, byte[] rand, NafSessKey nafSessionKey) {
        GbaLog.d(TAG, "calculateNafKey()#started   nafId=" + nafId + "   rand="
                + Arrays.toString(rand));

        if (nafSessionKey == null) {
            throw new IllegalArgumentException("nafSessionKey must be not null.");
        }
        if (akaResponse == null) {
            throw new IllegalStateException(
                    "Aka response is null. Please calculate if before using.");
        }

        final byte[] ck = akaResponse.getCk();
        final byte[] ik = akaResponse.getIk();

        final Kdf kdf = new Kdf();

        final byte[] keyKsNaf = kdf.calculateKsNaf(ck, ik, rand, mImpi, nafId);

        nafSessionKey.setKey(keyKsNaf);
        nafSessionKey.setNafKeyName(NafKeyName.KS_NAF);

        GbaLog.d(TAG, "calculateNafKey()#finished   keyKsNaf=" +
                Nonce.byteArrayToHexString(keyKsNaf));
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
        return telephonyManagerGbaMe;
    }

    @Override
    protected IAutsAndResProvider calculateAuthAndRes(byte[] rand, byte[] autn) {
        akaResponse = telephonyManagerGbaMe.calculateAkaResponse(rand, autn);

        if (akaResponse == null) {
            GbaLog.e(TAG, "Something wrong with keys derivation from received nonce.");
        }
        GbaLog.d(TAG, "calculateAuthAndRes()#finished akaResponse=" + akaResponse);
        return akaResponse;
    }

    @Override
    protected void recalculateTmpi(byte[] rand, BsfId bsfId) {
        if (akaResponse == null) {
            throw new IllegalStateException(
                    "Aka response is null. Please calculate if before using.");
        }

        if (akaResponse.getAutsOnly()) {
            GbaLog.d(TAG, "recalculateTmpi()#return only AUTS No ik ck");
            return;
        }

        byte[] ck = akaResponse.getCk();
        byte[] ik = akaResponse.getIk();

        Kdf kdf = new Kdf();
        final byte[] kdfTmpiOutput = kdf.calculateTmpi(ck, ik, rand, mImpi, bsfId);

        mTmpiProvider.calculateTmpi(kdfTmpiOutput);
    }

    @Override
    public GbaType getGbaType() {
        return GbaType.GBA_ME;
    }
}
