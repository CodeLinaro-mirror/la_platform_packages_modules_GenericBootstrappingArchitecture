package com.android.gbaservice.settings;

/*
 * Interface for User-Agent settings
 */
public interface IUaParams {

    String getUserAgentName();
    String getUserAgentVersion();
    void setUserAgentName(String userAgent);
    void setUserAgentVersion(String userAgentVer);
}
