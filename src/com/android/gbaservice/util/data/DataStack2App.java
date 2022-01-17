package com.android.gbaservice.util.data;

public class DataStack2App {
    private int mStatusCode;
    private String mServer;
    private String mWWWAuthenticate;
    private String mWWWAuthInfo;
    private String mContentType;
    private String mParseXmlEntity;

    public int getStatusCode() {
       return mStatusCode;
    }

    public void setStatusCode(int mStatusCode) {
       this.mStatusCode = mStatusCode;
    }

    public String getServer() {
        return mServer;
    }

    public void setServer(String mServer) {
        this.mServer = mServer;
    }

    public String getWWWAuthenticate() {
        return mWWWAuthenticate;
    }

    public void setWWWAuthenticate(String mWWWAuthenticate) {
        this.mWWWAuthenticate = mWWWAuthenticate;
    }

    public String getWWWAuthInfo() {
        return mWWWAuthInfo;
    }

    public void setWWWAuthInfo(String mWWWAuthInfo) {
        this.mWWWAuthInfo = mWWWAuthInfo;
    }

    public String getContentType() {
        return mContentType;
    }

    public void setContentType(String mContentType) {
        this.mContentType = mContentType;
    }

    public String getParseXmlEntity() {
        return mParseXmlEntity;
    }

    public void setParseXmlEntity(String mParseXmlEntity) {
        this.mParseXmlEntity = mParseXmlEntity;
    }
}
