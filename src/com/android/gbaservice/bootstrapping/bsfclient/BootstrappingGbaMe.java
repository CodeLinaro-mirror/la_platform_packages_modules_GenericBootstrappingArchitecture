package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafKeyName;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.settings.SettingsProviderImpl;

import com.android.gbaservice.bootstrapping.AuthInfoHeader;
import com.android.gbaservice.bootstrapping.TmpiProvider;
import com.android.gbaservice.bootstrapping.WwwAuthHeader;

import com.android.gbaservice.bootstrapping.aka.AkaDigestCalculationContext;
import com.android.gbaservice.bootstrapping.aka.Algorithm;
import com.android.gbaservice.bootstrapping.aka.CAkaDigestCalculator;
import com.android.gbaservice.bootstrapping.aka.HttpMethod;
import com.android.gbaservice.bootstrapping.aka.Qop;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;

import com.android.gbaservice.http.GbaHttp;

import com.android.gbaservice.kdf.Kdf;

import com.android.gbaservice.telephony.AkaResponse;
import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;

import com.android.gbaservice.util.LogTag;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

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
        if (RJIL_MCC_MNC_TABLE.contains(mncmccCode)) {
            return true;
        }
        return false;
    }

    public BootstrappingGbaMe(final ISettingsProvider _settingsProvider,
            final TelephonyManagerGba _telephonyManagerGba) {
        GbaLog.d(TAG, "BootstrappingGbaMe(...)#started"
                + " settingsProvider=" + _settingsProvider + " telephonyManagerGba="
                + _telephonyManagerGba);

        if (_telephonyManagerGba == null) {
            throw new IllegalArgumentException("telephonySupport must be not null.");
        }
        mSettingsProvider = (SettingsProviderImpl)_settingsProvider;

        _telephonyManagerGba.setAppType(mSettingsProvider.getBsfSettings().getAppType());
        mImei = _telephonyManagerGba.getImei();
        mImpi = _telephonyManagerGba.getImpi(mSettingsProvider.getBsfSettings().isIsimOn());
        // TODO: Remove this code before release - when no SIM don't call GBA
        if(mImpi == null) {
            mImpi = _settingsProvider.getBsfSettings().getUsername();
            GbaLog.d(TAG, "Remove this code before release - when no SIM don't call GBA - "
                    + "impi = " + mImpi);
        }

        // some parameters might have received from other app.
        // for remaining some we populated with SettingsDefaultValueProvider
        // which are not dependant on mnc mcc (schema, uri, port)
        // other null params we will update where as we received impi from telephony

        String mccmncCode = _telephonyManagerGba.getNetworkOperator();
        GbaLog.d(TAG, "Getting Operator Info - " + "mccmncCode = " + mccmncCode);

        mIsRJILOperator = isRJILOperator(mccmncCode);
        GbaLog.d(TAG, "Getting Operator Info - " + "mIsRJILOperator = " + mIsRJILOperator);

        updateSettingsProvBasedonImpi();

        mAkaDigestCalc = new CAkaDigestCalculator();

        telephonyManagerGbaMe = (TelephonyManagerGbaMe) _telephonyManagerGba;

        //IBsfParams bsfSettings = settingsProvider.getBsfSettings();

        mGbaHttpProvider = new GbaHttp(mSettingsProvider.getBsfSettings(),
                mSettingsProvider.getBsfSettings().getPdnType(),
                mSettingsProvider.getBsfSettings().getRatPolicy(), mSettingsProvider.getContext(),
                _telephonyManagerGba.getSubId());
        mGbaType = getGbaType();

        GbaLog.i(TAG, "BootstrappingGbaMe()");
    }

    public GbaType getGbaTypeIndicator() {
        return GbaType.GBA_ME;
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
        GbaLog.i(TAG, "calculateAuthAndRes()#started");
        akaResponse = telephonyManagerGbaMe.calculateAkaResponse(rand, autn);

        if (akaResponse == null) {
            GbaLog.e(TAG, "Something wrong with keys deriviation from received nonce.");
        }
        GbaLog.d(TAG, "calculateAuthAndRes()#finished akaResponse=" + akaResponse);
        return akaResponse;
    }

    @Override
    protected void recalculateTmpi(byte[] rand, BsfId bsfId) {
        GbaLog.d(TAG, "recalculateTmpi()#started   bsfId=" + bsfId);

        if (akaResponse == null) {
            throw new IllegalStateException(
                    "Aka response is null. Please calculate if before using.");
        }

        //ajay.bukan on 30/09/2015
        if (akaResponse.getAutsOnly() == true) {
            GbaLog.i(TAG, "recalculateTmpi()#return only AUTS No ik ck");
            return;
        }

        byte[] ck = akaResponse.getCk();
        byte[] ik = akaResponse.getIk();

        Kdf kdf = new Kdf();
        final byte[] kdfTmpiOutput = kdf.calculateTmpi(ck, ik, rand, mImpi, bsfId);

        mTmpiProvider.calculateTmpi(kdfTmpiOutput);

        GbaLog.i(TAG, "recalculateTmpi()#finished");
    }

    @Override
    public GbaType getGbaType() {
        return GbaType.GBA_ME;
    }
}
