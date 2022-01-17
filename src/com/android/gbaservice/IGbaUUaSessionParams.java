package com.android.gbaservice;

public interface IGbaUUaSessionParams {

    /*
     * This method returns transaction identifier
     */
    String getBTid();

    /*
     * This method returns Ks-ext-NAF key
     */
    byte[] getKsExtNaf();

    /*
     * This method returns key life time
     */
    String getKeyLifeTime();

    /*
     * this method return responsecode from NW
     */
    int getResponseCode();
}
