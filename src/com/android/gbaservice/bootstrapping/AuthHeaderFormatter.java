package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

public class AuthHeaderFormatter {
    private final static String TAG = LogTag.getTag(AuthHeaderFormatter.class);

    private final static String sHEADER_VALUE_FORMAT_INITIAL = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", response=\"%s\"";

    private final static String sHEADER_VALUE_FORMAT_WITH_RESPONSE = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, "
            + "nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s";

    private final static String sHEADER_VALUE_FORMAT_WITH_AUTS = ""
            + "Digest username=\"%s\", realm=\"%s\", nonce=\"%s\", uri=\"%s\", qop=%s, "
            + "nc=%s, cnonce=\"%s\", response=\"%s\", opaque=\"%s\", algorithm=%s, auts=\"%s\"";

    private AuthHeader authHeader;

    public AuthHeaderFormatter(AuthHeader authHeader) {
        super();
        this.authHeader = authHeader;
    }

    /**
     * @return Authorization header
     */
    public AuthHeader getAuthHeader() {
        return authHeader;
    }

    /**
     * @param authorizationHeader - Authorization header
     */
    public void setAuthHeader(AuthHeader authHeader) {
        this.authHeader = authHeader;
    }

    /**
     * @return Authorization header name
     */
    public String getHeaderName() {
        return AuthHeader.HEADER_NAME;
    }

    /**
     * @return Authorization header value
     */
    public String getHeaderValue() {
        GbaLog.d(TAG, "getHeaderValue()#started authHeader=" + authHeader);

        if (authHeader == null) {
            throw new IllegalStateException("The authorizationHeader must be not null.");
        }

        String value = null;
        if (authHeader.getResponse() == null || authHeader.getResponse().length() == 0) {
            value = formatInitial();
        } else {
            value = formatWithResponse();
        }

        GbaLog.d(TAG, "getHeaderValue()#finished value=" + value);
        return value;
    }

    /**
     * @return formatted for initial request
     */
    private String formatInitial() {
        final String username = getNotNullString(authHeader.getUsername());
        final String realm = getNotNullString(authHeader.getRealm());
        final String nonce = getNotNullString(authHeader.getNonce());
        final String uri = getNotNullString(authHeader.getUri());
        final String response = getNotNullString(authHeader.getResponse());

        String res = String.format(sHEADER_VALUE_FORMAT_INITIAL, username, realm, nonce, uri,
                response);
        return res;
    }

    /**
     * @return formatted for final request
     */
    private String formatWithResponse() {
        final String username = getNotNullString(authHeader.getUsername());
        final String realm = getNotNullString(authHeader.getRealm());
        final String nonce = getNotNullString(authHeader.getNonce());
        final String uri = getNotNullString(authHeader.getUri());
        final String qop = getNotNullString(authHeader.getQop());
        final String nc = getNotNullString(authHeader.getNc());
        final String cnonce = getNotNullString(authHeader.getCnonce());
        final String response = getNotNullString(authHeader.getResponse());
        final String opaque = getNotNullString(authHeader.getOpaque());
        final String algorithm = getNotNullString(authHeader.getAlgorithm());
        final String auts = getNotNullString(authHeader.getAuts());

        GbaLog.d(TAG, "formatWithResponse()#Entered   auts=" + auts + " response=" + response);

        String res;
        if (auts != null && auts.length() > 0) {
            GbaLog.i(TAG, "formatWithResponse() for auts condition");
            res = String.format(sHEADER_VALUE_FORMAT_WITH_AUTS, username, realm, nonce, uri, qop,
                    nc, cnonce, response, opaque, algorithm, auts);
        } else {
            GbaLog.i(TAG, "formatWithResponse() for NOT auts condition");
            res = String.format(sHEADER_VALUE_FORMAT_WITH_RESPONSE, username, realm, nonce, uri,
                    qop, nc, cnonce, response, opaque, algorithm);
        }

        return res;
    }

    /**
     * @param input - original string
     * @return not null string
     */
    private String getNotNullString(String input) {
        if (input == null) {
            return "";
        }
        return input;
    }
}
