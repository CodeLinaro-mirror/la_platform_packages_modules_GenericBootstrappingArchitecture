package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;

import com.android.gbaservice.bootstrapping.AuthHeader;
import com.android.gbaservice.bootstrapping.AuthHeaderFormatter;
import com.android.gbaservice.bootstrapping.aka.Algorithm;
import com.android.gbaservice.bootstrapping.aka.Qop;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.data.DataApp2Stack;

import java.util.regex.Pattern;

class BsfReqFinal extends BsfReq {

    private static final String TAG = LogTag.getTag(BsfReqFinal.class);
    private final String mREALM;
    private final Nc mNONCE_COUNT;
    private final CNonce mCNONCE;
    private final Qop mQOP;
    private final Algorithm mALGORITHM;
    private final Nonce mNONCE;
    private final String mOPAQUE;
    private final String mRESPONSE;
    private final Auts mAUTS;

    public BsfReqFinal(final IBsfParams bsfSettings, final Username username,
            final IUaParams userAgentSettings, final GbaType gbaTypeIndicator,
            final String response, final Nc nc, final CNonce cnonce,
            final Qop qop, final Algorithm algorithm, final String realm, final Nonce nonce,
            final String opaque, final String imei, final Auts auts) {
        super(bsfSettings, username, userAgentSettings,gbaTypeIndicator, imei);

        this.mREALM = realm;
        this.mRESPONSE = response;
        this.mNONCE_COUNT = nc;
        this.mCNONCE = cnonce;
        this.mQOP = qop;
        this.mALGORITHM = algorithm;
        this.mNONCE = nonce;
        this.mOPAQUE = opaque;
        this.mAUTS = auts;
    }

    @Override
    protected void buildCustom(DataApp2Stack datasource) {
        final String uri = mBsfParams.getRequestUri();

        validateNc();
        validateResponse();

        AuthHeader authHeader = new AuthHeader(mUserName.getValue(),
                mREALM, mNONCE.getValueStr(), uri, mRESPONSE, mQOP.getName(),
                mNONCE_COUNT.getValue(), mCNONCE.getValue(), mOPAQUE,
                mALGORITHM.getAlgorithmFromResponse(),
                mAUTS == null ? null : mAUTS.getAutsHeaderParameterBase64());

        AuthHeaderFormatter authHeaderFormatter = new AuthHeaderFormatter(authHeader);

        String headerValue = authHeaderFormatter.getHeaderValue();

        datasource.setAuthorization(headerValue);
    }

    private void validateResponse() {
        GbaLog.d(TAG, "validateResponse()   response=" + mRESPONSE);
        if (mRESPONSE == null || mRESPONSE.length() != 32
                || !Pattern.compile("^[0-9abcdef]{32}$").matcher(mRESPONSE).matches()) {
            throw new IllegalStateException("Something wrong with response.");
        }
    }

    private void validateNc() {
        GbaLog.d(TAG, "validateNc()   nc=" + mNONCE_COUNT);
        if (mNONCE_COUNT == null || mNONCE_COUNT.getValue() == null
                || mNONCE_COUNT.getValue().length() != 8
                || !Pattern.compile("^[0-9abcdef]{8}$").matcher(
                mNONCE_COUNT.getValue()).matches()) {
            throw new IllegalStateException("Something wrong with nc.");
        }
    }
}
