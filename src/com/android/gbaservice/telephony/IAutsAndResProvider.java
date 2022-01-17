package com.android.gbaservice.telephony;

/*
 * Common interface for AKA and Bootstrapping responses
 */
public interface IAutsAndResProvider {
    /*
     * returns RES
     */
    public byte[] getRes();

    /*
     * returns AUTS synchronization failure
     */
    public byte[] getAuts();
}
