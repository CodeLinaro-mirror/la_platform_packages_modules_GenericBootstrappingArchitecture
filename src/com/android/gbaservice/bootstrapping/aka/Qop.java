package com.android.gbaservice.bootstrapping.aka;

import java.util.StringTokenizer;

public class Qop {
    private final static String QOP_AUTH_NAME = "auth";

    private final static String QOP_AUTH_INT_NAME = "auth-int";

    private final static String sQOP_DEFAULT = QOP_AUTH_INT_NAME;

    private enum QopValues {
        QOP_UNSPECIFIED(""), QOP_AUTH(QOP_AUTH_NAME), QOP_AUTH_INT(QOP_AUTH_INT_NAME),
        QOP_UNKNOWN_NOT_EMPTY("");

        private String name;

        private QopValues(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }
    }

    private QopValues value;

    private Qop(QopValues value) {
        super();
        this.value = value;
    }

    /**
     * @return true if it is auth
     */
    public boolean isAuth() {
        boolean res = value == QopValues.QOP_AUTH;
        return res;
    }

    /**
     * @return true if it is auth-int
     */
    public boolean isAuthInt() {
        boolean res = value == QopValues.QOP_AUTH_INT;
        return res;
    }

    /**
     * @return true if it wasn't specified
     */
    public boolean isUnspecified() {
        boolean res = value == QopValues.QOP_UNSPECIFIED;
        return res;
    }

    /**
     * @return name
     */
    public String getName() {
        String res = value.getName();
        return res;
    }

    /**
     * It parses qop from string
     *
     * @param qopFromResponse - original string
     * @return object representation
     */
    public static Qop parseServerQop(final String qopFromResponse) {
        Qop qopRes = null;
        if (qopFromResponse == null || qopFromResponse.length() == 0) {
            qopRes = new Qop(QopValues.QOP_UNSPECIFIED);

        } else if (qopFromResponse.equalsIgnoreCase(QopValues.QOP_AUTH.getName())) {
            qopRes = new Qop(QopValues.QOP_AUTH);

        } else if (qopFromResponse.equalsIgnoreCase(QopValues.QOP_AUTH_INT.getName())) {
            qopRes = new Qop(QopValues.QOP_AUTH_INT);

        } else if (qopFromResponse.contains(",")) {
            StringTokenizer tk = new StringTokenizer(qopFromResponse, ",");
            while (tk.hasMoreTokens()) {
                final String token = tk.nextToken().trim();
                if (token.equalsIgnoreCase(sQOP_DEFAULT)) {
                    qopRes = new Qop(QopValues.QOP_AUTH_INT);
                    break;
                }
            }

        } else {
            qopRes = new Qop(QopValues.QOP_UNKNOWN_NOT_EMPTY);
        }
        return qopRes;
    }

    @Override
    public String toString() {
        return "Qop [value=" + value + "]";
    }
}
