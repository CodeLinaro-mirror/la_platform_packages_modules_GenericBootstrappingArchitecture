package com.android.gbaservice;

import com.android.gbaservice.GbaResult;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.NafId;

import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingException;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaMe;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingGbaU;
import com.android.gbaservice.bootstrapping.bsfclient.BootstrappingImpl;

import com.android.gbaservice.http.GbaHttp;

import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.telephony.TelephonyManagerGbaMe;
import com.android.gbaservice.telephony.TelephonyManagerGbaU;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.settings.ISettingsProvider;
import com.android.gbaservice.util.GbaLog;

import java.io.IOException;
import java.net.URISyntaxException;
import java.security.NoSuchAlgorithmException;
import java.util.concurrent.atomic.AtomicReference;

public class GbaNetworkTask {

    //private static final  String TAG = LogTag.getTag(GbaNetworkTask.class);
    private static final String TAG = "GBAService";

    protected final ISettingsProvider mSettingsProvider;

    protected final String mNafFQDN;

    protected final byte[] mNafSecurityProtocolId;

    protected TelephonyManagerGbaU mTelePhonyManagerGbaU = null;

    protected TelephonyManagerGbaMe mTelePhonyManagerGbaMe = null;

    protected AtomicReference<GbaResult> mGbaResultHolder = new AtomicReference<GbaResult>(null);

    public GbaNetworkTask(TelephonyManagerGbaU telephonyManagerGbaU, String nafFqdn,
            ISettingsProvider settingsProvider, byte[] nafSecurProtocolId ) {
        this.mTelePhonyManagerGbaU = telephonyManagerGbaU;
        this.mSettingsProvider = settingsProvider;
        this.mNafFQDN = nafFqdn;
        this.mNafSecurityProtocolId = nafSecurProtocolId;
    }

    public GbaNetworkTask(TelephonyManagerGbaMe telephonyManagerGbaMe, String nafFqdn,
            ISettingsProvider settingsProvider, byte[] nafSecurProtocolId ) {
        this.mTelePhonyManagerGbaMe = telephonyManagerGbaMe;
        //this.tmpiProvider = tmpiProvider;
        this.mSettingsProvider = settingsProvider;
        this.mNafFQDN = nafFqdn;
        this.mNafSecurityProtocolId = nafSecurProtocolId;
    }

    private void gbaCreateThread(final GBAMode typeOfGba) {
        final Thread gbaThread = new Thread() {
            @Override
            public void run() {
                try {
                    GbaLog.i(TAG, "gbaCreateThread() typeOfGba = " + typeOfGba);
                    mGbaResultHolder.set(generateKey(typeOfGba));
                } catch (Throwable e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                } finally {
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

    public void performGba(GBAMode typeOfGba) {
        gbaCreateThread(typeOfGba);
    }

    private GbaResult generateKey(GBAMode typeOfGba) throws
            IOException,
            NoSuchAlgorithmException,
            URISyntaxException,
            BootstrappingException {
        GbaResult gbaResult = null;

        if (typeOfGba.equals(GBAMode.getValGbaU())) {
            GbaLog.i(TAG, "GbaNetworkTask TypeOfGba.GBA_U");
            final BootstrappingGbaU gbaBootstrap = new BootstrappingGbaU(
                    mTelePhonyManagerGbaU, mSettingsProvider);
            NafId nafId = new NafId(mNafFQDN,mNafSecurityProtocolId);

            gbaResult = gbaBootstrap.bootstrap(nafId);
        } else {
            GbaLog.i(TAG, "GbaNetworkTask TypeOfGba.GBA_Me");
            final BootstrappingGbaMe gbaBootstrap = new BootstrappingGbaMe(
                    mSettingsProvider, mTelePhonyManagerGbaMe);
            NafId nafId = new NafId(mNafFQDN,mNafSecurityProtocolId);

            gbaResult = gbaBootstrap.bootstrap(nafId);
        }
        return gbaResult;
    }
}
