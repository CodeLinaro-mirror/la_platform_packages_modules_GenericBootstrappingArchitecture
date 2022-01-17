package com.android.gbaservice.settings;

public class UaParamsImpl implements IUaParams {
    private  String mUserAgent;

    private  String mUserAgentVersion;

    public UaParamsImpl(final String userAgentName, final String userAgentVersion) {
        super();
        this.mUserAgent = userAgentName;
        this.mUserAgentVersion = userAgentVersion;
    }

    public UaParamsImpl() {
    }

    public String getUserAgentName() {
        return mUserAgent;
    }

    public String getUserAgentVersion() {
        return mUserAgentVersion;
    }

    public void setUserAgentName(String userAgent) {
        mUserAgent = userAgent;
    }

    public void setUserAgentVersion(String userAgentVer) {
        mUserAgentVersion =  userAgentVer;
    }

    @Override
    public String toString() {
        return "UserAgentSettingsImpl [userAgentName=" + mUserAgent + ", userAgentVersion="
                + mUserAgentVersion + "]";
    }
}
