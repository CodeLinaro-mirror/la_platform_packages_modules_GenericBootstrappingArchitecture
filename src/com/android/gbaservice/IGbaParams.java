package com.android.gbaservice;

public interface IGbaParams {
    String getBTid();
    byte[] getKsNaf();
    String getKeyLifeTime();
    int getResponseCode();
}
