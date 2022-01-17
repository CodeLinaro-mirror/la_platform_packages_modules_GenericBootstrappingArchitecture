package com.android.gbaservice.bootstrapping;

import java.util.HashMap;
import java.util.Map;

public enum AuthType {
    DIGEST("Digest"), BASIC("basic"), AUTH("auth"), AUTH_INT("auth-int"), AKA("aka");

    private static final Map<String, AuthType> valuesMapping = new HashMap<String, AuthType>();

    static {
        for (AuthType authType : values()) {
            valuesMapping.put(authType.stringValue.toLowerCase(), authType);
        }
    }

    private final String stringValue;

    private AuthType(final String stringValue) {
        this.stringValue = stringValue;
    }

    public String stringValue() {
        return stringValue;
    }

    public static AuthType parse(String stringValue) {
        return valuesMapping.get(stringValue.toLowerCase());
    }
}
