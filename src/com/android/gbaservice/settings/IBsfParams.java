package com.android.gbaservice.settings;

/*
 * Interface for BSF settings
 */
public interface IBsfParams {
    boolean isIsimOn();
    String getSchema();
    String getRequestUri();
    String getHost();
    String getPdnType();
    int getRatPolicy();
    String getUsername();
    String getRealm();
    int getPort();
    String getBsfFullDnsName();
    boolean getIsPortNumInHost();
    int getAppType();

    void setIsimOn(boolean isIsimOn);
    void setSchema(String schema);
    void setRequestUri(String uri);
    void setHost(String host);
    void setPdnType(String pdnName);
    void setRatPolicy(int ratPolicy);
    void setUserName(String userName);
    void setRealm(String realm);
    void setPort(int port);
    void setBsfFullDnsName(String bsfFullDnsName);
    void setIsPortNumInHost(boolean isPortNumInHost);
    void setAppType(int appType);
}
