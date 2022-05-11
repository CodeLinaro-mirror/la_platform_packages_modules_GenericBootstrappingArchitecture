package com.android.gbaservice.settings;

public class BsfParamsImpl implements IBsfParams {
    private String mRequestUri;
    private String mHost;
    private String mPdnName;
    private int mRatPolicy;
    private String mUserName;
    private String mRealm;
    private int mPort;
    private String mBsfFullDnsName;
    private String mSchema;
    private boolean mIsPortNumInHost;
    private boolean mIsIsim;
    private int mAppType;

    public BsfParamsImpl() {
    }

    public BsfParamsImpl(final String requesrtUri, final String host, final String pdnName,
            final int ratPolicy, final String username, final String realm, final int port,
            final String bsfFullDnsName, final String schema, final boolean isPortNumInhost,
            int appType) {
        super();
        this.mRequestUri = requesrtUri;
        this.mHost = host;
        this.mPdnName = pdnName;
        this.mRatPolicy = ratPolicy;
        this.mUserName = username;
        this.mRealm = realm;
        this.mPort = port;
        this.mBsfFullDnsName = bsfFullDnsName;
        this.mSchema = schema;
        this.mIsPortNumInHost = isPortNumInhost;
        this.mAppType = appType;
    }

    public boolean isIsimOn() {
        return mIsIsim;
    }

    public void setIsimOn(boolean isIsimOn) {
        mIsIsim =  isIsimOn;
    }

    public String getSchema() {
        return mSchema;
    }

    public void setSchema(String schema) {
        mSchema = schema;
    }

    public String getRequestUri() {
        return mRequestUri;
    }

    public void setRequestUri(String uri) {
        mRequestUri = uri;
    }

    public String getHost() {
        return mHost;
    }

    public void setHost(String host) {
        mHost = host;
    }

    public String getPdnType() {
        return mPdnName;
    }

    public void setPdnType(String pdnName) {
        mPdnName = pdnName;
    }

    public int getRatPolicy() {
        return mRatPolicy;
    }

    public void setRatPolicy(int ratPolicy) {
        mRatPolicy = ratPolicy;
    }

    public String getUsername() {
        return mUserName;
    }

    public void setUserName(String userName) {
        mUserName = userName;
    }

    public String getRealm() {
        return mRealm;
    }

    public void setRealm(String realm) {
        mRealm = realm;
    }

    public int getPort() {
        return mPort;
    }

    public void setPort(int port) {
        mPort = port;
    }

    public String getBsfFullDnsName() {
        return mBsfFullDnsName;
    }

    public void setBsfFullDnsName(String bsfFullDnsName) {
        mBsfFullDnsName = bsfFullDnsName;
    }

    public boolean getIsPortNumInHost() {
        return mIsPortNumInHost;
    }

    public void setIsPortNumInHost(boolean isPortNumInHost) {
        mIsPortNumInHost = isPortNumInHost;
    }

    public int getAppType() {
        return mAppType;
    }

    public void setAppType(int appType) {
        mAppType = appType;
    }

    @Override
    public String toString() {
        return "BsfSettingsImpl [requesrtUri=" + mRequestUri + ", host=" + mHost + ", username="
                + mUserName + ", realm=" + mRealm + ", port=" + mPort + ", bsfFullDnsName="
                + mBsfFullDnsName + ", schema=" + mSchema + "]";
    }
}
