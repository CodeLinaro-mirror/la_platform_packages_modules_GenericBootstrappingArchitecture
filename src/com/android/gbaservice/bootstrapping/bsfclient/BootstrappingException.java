package com.android.gbaservice.bootstrapping.bsfclient;

public class BootstrappingException extends Exception {
    public BootstrappingException(Throwable throwable) {
        super(throwable);
    }

    public BootstrappingException(String detailMessage) {
        super(detailMessage);
    }
}
