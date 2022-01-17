package com.android.gbaservice.bootstrapping;

public interface IWwwAuthHeaderParser {
    /*
     * parses www-Authenticate header
     */
    WwwAuthHeader parse(String input);
}
