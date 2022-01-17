package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;
import com.android.gbaservice.bootstrapping.AuthHeader;
import com.android.gbaservice.bootstrapping.AuthHeaderFormatter;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.util.data.DataApp2Stack;

class BsfReqInitial extends BsfReq {

    private final static String sINITIAL_NONCE_VALUE = "";
    private final static String sINITIAL_RESPONSE_VALUE = "";

    public BsfReqInitial(final IBsfParams bsfParams, final Username username,
            final IUaParams uaParams, final GbaType gbaTypeIndicator, final String imei) {
        super(bsfParams, username, uaParams, gbaTypeIndicator, imei);
    }

    protected void buildCustom(DataApp2Stack datasource) {
        final String nonce = sINITIAL_NONCE_VALUE;
        final String response = sINITIAL_RESPONSE_VALUE;
        final String uri = mBsfParams.getRequestUri();
        final String realm = mBsfParams.getRealm();

        AuthHeader authHeader = new AuthHeader(mUserName.getValue(), realm, nonce, uri, response);

        AuthHeaderFormatter authHeaderFormatter = new AuthHeaderFormatter(authHeader);

        String headerValue = authHeaderFormatter.getHeaderValue();

        datasource.setAuthorization(headerValue);
    }
}
