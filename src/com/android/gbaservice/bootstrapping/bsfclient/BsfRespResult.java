package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.bootstrapping.aka.AkaDigestCalculationContext;

public class BsfRespResult {
    private final BsfResp mBSF_RESPONSE;

    private final String mOPAQUE;

    private final AkaDigestCalculationContext mAKA_DIG_CONTEXT;

    private final String mRESPONSE;

    public BsfRespResult(final BsfResp bsfResponse, final String opaque,
            final AkaDigestCalculationContext requestDigestCalculationContext,
            final String response) {
        super();
        this.mBSF_RESPONSE = bsfResponse;
        this.mOPAQUE = opaque;
        this.mAKA_DIG_CONTEXT = requestDigestCalculationContext;
        this.mRESPONSE = response;
    }

    public BsfResp getBsfResponse() {
        return mBSF_RESPONSE;
    }

    public String getOpaque() {
        return mOPAQUE;
    }

    public AkaDigestCalculationContext getRequestDigestCalculationContext() {
        return mAKA_DIG_CONTEXT;
    }

    public String getResponse() {
        return mRESPONSE;
    }
}
