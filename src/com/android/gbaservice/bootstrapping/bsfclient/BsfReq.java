package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;

import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

import com.android.gbaservice.util.data.DataApp2Stack;

import java.net.URI;
import java.net.URISyntaxException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;
import java.util.Locale;

abstract class BsfReq {
    private static final String TMPI_INDICATOR = "3gpp-gba-tmpi";
    private static final String USER_AGENT_HEADER_SEPARATOR = "; ";
    private static final String ACCEPT_HEADER_VALUE = "*/*";
    //private static final String X_IMEI_HEADER_NAME = "X-CSL-IMEI";
    //private static final String X_IMEI_HEADER_NAME = "X-TMUS-IMEI";
    //private static final String HOST_HEADER_NAME = "Host";
   // private static final String DATE_HEADER_NAME = "Date";

    final protected IBsfParams mBsfParams;
    final protected Username mUserName;
    final private IUaParams mUserAgentParams;
    final private GbaType mGbaType;
    final private String mImei;

    private static final String TAG = LogTag.getTag(BsfReq.class);

    public BsfReq(final IBsfParams bsfParams,
            final Username username, final IUaParams uaParams,
            final GbaType gbaTypeIndicator, final String imei) {
        super();
        this.mBsfParams = bsfParams;
        this.mUserName = username;
        this.mUserAgentParams = uaParams;
        this.mGbaType = gbaTypeIndicator;
        this.mImei = imei;
    }

    public  DataApp2Stack build() throws URISyntaxException {

        DataApp2Stack datasource = new DataApp2Stack();

        String uri = mBsfParams.getSchema() +"://" + mBsfParams.getBsfFullDnsName() +
                ":" + mBsfParams.getPort() + mBsfParams.getRequestUri();
        datasource.setURI(uri);

        buildHost(datasource);
        buildUserAgent(datasource);
        buildDate(datasource);
        buildAccept(datasource);

        if (mGbaType == GbaType.GBA_U) {
            buildXImei(datasource);
        } else {
            datasource.setXIMEI(null);
        }
        buildCustom(datasource);
        return datasource;
    }

    protected void buildHost(DataApp2Stack datasource) {
        String headerValue = mBsfParams.getBsfFullDnsName();
        if (mBsfParams.getIsPortNumInHost()) {
            headerValue += ":" + mBsfParams.getPort();
        }

        GbaLog.d(TAG, "Host headerValue: " + headerValue);
        datasource.setHost(headerValue);
    }

    protected void buildXImei(DataApp2Stack datasource) {
        datasource.setXIMEI(mImei);
    }

    protected void buildDate(DataApp2Stack datasource) {
        final SimpleDateFormat sdf = new SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss z", Locale.US);
        sdf.setTimeZone(TimeZone.getTimeZone("GMT"));
        String dateTimeString = sdf.format(new Date());

        datasource.setDate(dateTimeString);
     }

    protected void buildUserAgent(DataApp2Stack datasource) {

        String userAgentHeaderNewValue = mUserAgentParams.getUserAgentName()
                + USER_AGENT_HEADER_SEPARATOR + mUserAgentParams.getUserAgentVersion()
                + USER_AGENT_HEADER_SEPARATOR + mGbaType.getValue();

        if (isTmpiIndicatorNeeded()) {
            userAgentHeaderNewValue += USER_AGENT_HEADER_SEPARATOR + TMPI_INDICATOR;
        }

        datasource.setUserAgent(userAgentHeaderNewValue);
    }

    /**
     * Adding Accept header
     */
    protected void buildAccept(DataApp2Stack datasource) {
        datasource.setAccept(ACCEPT_HEADER_VALUE);
    }

    protected abstract void buildCustom(DataApp2Stack datasource);

    protected boolean isTmpiIndicatorNeeded() {
        // according to 3gpp TS 33.220 4.5.2 and 5.3.2 UE shall always include
        // 3gpp-gba-tmpi
        return true;
        //return false; //TODO use it only for testing purposes
    }
}
