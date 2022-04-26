package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafKeyName;
import com.android.gbaservice.NafSessKey;

import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.settings.IBsfParams;

import com.android.gbaservice.bootstrapping.AuthInfoHeader;
import com.android.gbaservice.bootstrapping.TmpiProvider;
import com.android.gbaservice.bootstrapping.aka.AkaDigestCalculationContext;
import com.android.gbaservice.bootstrapping.aka.Algorithm;
import com.android.gbaservice.bootstrapping.aka.CAkaDigestCalculator;
import com.android.gbaservice.bootstrapping.aka.HttpMethod;
import com.android.gbaservice.bootstrapping.aka.Qop;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.bootstrapping.WwwAuthHeader;
import com.android.gbaservice.util.GbaLog;

import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;

import com.android.gbaservice.http.GbaHttp;

import com.android.gbaservice.util.LogTag;

import java.util.Arrays;

public class BootstrappingGbaU extends BootstrappingImpl {
    private static final String TAG = LogTag.getTag(BootstrappingGbaU.class);

    private TelephonyManagerGbaU mTelephonyManageGbaU;

    //final GbaHttp httpProvider = new GbaHttp();

    public BootstrappingGbaU(TelephonyManagerGba telephonyManagerGba,
            final ISettingsProvider settingsProvider) {
        GbaLog.i(TAG, "BootstrappingGbaU(...)#started " + " settingsProvider=" + settingsProvider
                + " telephonyManagerGba=" + telephonyManagerGba);

        if (telephonyManagerGba == null) {
            throw new IllegalArgumentException("telephonySupport must be not null.");
        }
        mSettingsProvider =(SettingsProviderImpl) settingsProvider;

        telephonyManagerGba.setAppType(mSettingsProvider.getBsfSettings().getAppType());
        mImei = telephonyManagerGba.getImei();
        mImpi = telephonyManagerGba.getImpi(mSettingsProvider.getBsfSettings().isIsimOn());
        if(mImpi == null) {   // TODO: Remove this code before release - when no SIM don't call GBA
            mImpi = settingsProvider.getBsfSettings().getUsername();
            GbaLog.d(TAG, "Remove this code before release - when no SIM don't call GBA - impi = "
                    + mImpi);
        }

        updateSettingsProvBasedonImpi();

        mAkaDigestCalc = new CAkaDigestCalculator();

        GbaLog.i(TAG, "BootstrappingGbaU()");

        mTelephonyManageGbaU = (TelephonyManagerGbaU) telephonyManagerGba;

        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();
        mGbaHttpProvider = new GbaHttp(bsfSettings, bsfSettings.getPdnType(),
                bsfSettings.getRatPolicy(), mSettingsProvider.getContext(),
                telephonyManagerGba.getSubId());
        mGbaType = getGbaType();
    }

    @Override
    protected TelephonyManagerGba getTelephonySupport() {
        return mTelephonyManageGbaU;
    }

    @Override
    protected IAutsAndResProvider calculateAuthAndRes(byte[] rand, byte[] autn) {
        GbaLog.i(TAG, "calculateAuthAndRes()#started   rand=" + Arrays.toString(rand)
                + " autn=" + Arrays.toString(autn));
        // IAutsAndResProvider represents GBA bootstrapping response
        final IAutsAndResProvider gbaBootstrappingResponse = mTelephonyManageGbaU
                .calculateGbaBootstrappingResponse(rand, autn);
        GbaLog.i(TAG, "calculateAuthAndRes()#finished gbaBootstrappingResponse="
                + gbaBootstrappingResponse);
        return gbaBootstrappingResponse;
    }

    @Override
    protected void calculateNafKey(NafId nafId, byte[] rand, NafSessKey nafSessionKey) {
        GbaLog.i(TAG, "calculateNafKey()#started   nafId=" + nafId + " rand="
                + Arrays.toString(rand));

        if (nafSessionKey == null) {
            throw new IllegalArgumentException("nafSessionKey must be not null.");
        }

        final byte[] keyKsNaf = mTelephonyManageGbaU.calculateNafExternalKey(nafId.getNafIdBin());

        nafSessionKey.setKey(keyKsNaf);
        nafSessionKey.setNafKeyName(NafKeyName.KS_EXT_NAF);

        GbaLog.i(TAG, "calculateNafKey()#finished   nafSessionKey=" + nafSessionKey);
    }

    @Override
    protected void printUiccStatus() {
        // TODO: Will be modified after verifying the GBA_U change.
        /*GbaLog.i(TAG, "printUiccStatus()#started");

        final String uiccRand = mTelephonyManageGbaU.getRand();
        if(uiccRand != null) {
            GbaLog.d(TAG, "printUiccStatus()#   uiccRand=" + uiccRand);
        }
        final String uiccBtid = mTelephonyManageGbaU.getBtid();
        if(uiccBtid != null) {
            GbaLog.d(TAG, "printUiccStatus()#   uiccBtid=" + uiccBtid);
        }
        final String uiccKeyLifeTime = mTelephonyManageGbaU.getKeyLifeTime();
        if(uiccKeyLifeTime != null) {
            GbaLog.d(TAG, "printUiccStatus()#   uiccKeyLifeTime=" + uiccKeyLifeTime);
        }

        GbaLog.i(TAG, "printUiccStatus()#finished");*/
    }

    @Override
    protected void storeNafKeyParameters(byte[] rand, String btid, String keyLifetime) {
        GbaLog.i(TAG, "storeNafKeyParameters()#started   rand=" + Arrays.toString(rand)
                + "   btid=" + btid + "   keyLifetime=" + keyLifetime);
        // TODO: Will be modified after verifying the GBA_U change.
        //mTelephonyManageGbaU.setGbaBootstrappingParameters(rand, btid, keyLifetime);
        GbaLog.i(TAG, "storeNafKeyParameters()#finished");
    }

    @Override
    protected void recalculateTmpi(byte[] rand, BsfId bsfId) {
        GbaLog.i(TAG, "recalculateTmpi()#started   rand=" + Arrays.toString(rand)
                + " bsfId=" + bsfId);

        final byte[] bsfIdBin = bsfId.getBsfIdBin();
        /*
         * TMPI and Ks_ext_NAF have the same calculation algorithm. The only
         * difference is one of parameters: NAF_ID for Ks_ext_NAF and BSF_ID for
         * TMPI. So here we use function calculateNafExternalKey() with BSF_ID
         * parameter for TMPI derivation.
         */
        final byte[] kdfTmpiOutput = mTelephonyManageGbaU.calculateNafExternalKey(bsfIdBin);

        mTmpiProvider.calculateTmpi(kdfTmpiOutput);

        GbaLog.i(TAG, "recalculateTmpi()#finished");
    }

    @Override
    public GbaType getGbaType() {
        return GbaType.GBA_U;
    }
}
