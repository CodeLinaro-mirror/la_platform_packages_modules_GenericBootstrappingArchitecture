package com.android.gbaservice.bootstrapping.aka;

public enum HttpMethod {
    NONE(""), GET("GET"), POST("POST"), UNKNOWN("UNKNOWN");

    private final String mNAME;

    private HttpMethod(String name) {
        this.mNAME = name;
    }

    public String getName() {
        return mNAME;
    }

    /**
     * It parses string representation of HTTP method
     *
     * @param methodStr - name of method
     * @return object representation of HTTP method
     */
    public static HttpMethod parse(final String methodStr) {
        if (methodStr == null || methodStr.length() == 0) {
            return NONE;
        }
        for (HttpMethod value : HttpMethod.values()) {
            if (value.getName().equalsIgnoreCase(methodStr)) {
                return value;
            }
        }
        return UNKNOWN;
    }
}
