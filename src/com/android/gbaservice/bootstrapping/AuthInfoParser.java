package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

public class AuthInfoParser implements IAuthInfoHeaderParser {
    private static final String TAG = LogTag.getTag(AuthInfoParser.class);

    private static AuthInfoHeader mAuthInfoHeader = null;

    private String mRespAuth = null;
    private String mNextNonce = null;
    private String mQop = null;
    private String mNonceCount = null;
    private String mCnonce = null;

    public AuthInfoHeader parse(String authInfoLine) {
        if (authInfoLine == null) {
            GbaLog.i(TAG, "parse : authInfoLine is null check " +
                    "if any parameter presents after Authentication-Info : header");
            return null;
        }

        authInfoLine = authInfoLine.trim();
        String tempAuthLine = authInfoLine;

        GbaLog.d(TAG, "parse : authInfoLine = <" + authInfoLine + ">\n\n");

        // find first space index to remove Digest or Basic token from Line.
        int index = tempAuthLine.indexOf(' ');
        if (index != -1 && isTokenPresent(tempAuthLine)) {
            tempAuthLine = tempAuthLine.substring(index);
        }
        tempAuthLine = tempAuthLine.replaceAll("\\p{Space}", "");  // remove all inbetween spaces
        GbaLog.d(TAG, "tempAuthLine after replace  : tempAuthLine = <" + tempAuthLine + ">\n\n");
        String authInfoTokens[] = tempAuthLine.split(",");

        for (int i = 0; i < authInfoTokens.length; i++) {
            GbaLog.d(TAG, "parse : authInfoTokens[" + i + "] \t " + authInfoTokens[i]);
            String fdNameValue [] = authInfoTokens[i].split("=");

            if ("rspauth".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoTokens[i].replaceAll("(?i)rspauth=","");
                mRespAuth = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parsed : mRespAuth <" + mRespAuth + ">");
            } else if ("nonce".equalsIgnoreCase(fdNameValue[0])
                    || "nextnonce".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoTokens[i].replaceAll("(?i)nextnoNce=","");
                fdNameValue[1] = fdNameValue[1].replaceAll("(?i)nonce=","");
                mNextNonce = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parsed : mNextNonce  <" + mNextNonce + ">");
            } else if ("cnonce".equalsIgnoreCase(fdNameValue[0])) {
                fdNameValue[1] = authInfoTokens[i].replaceAll("(?i)cnonce=","");
                mCnonce = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parsed : mCnonce  <" + mCnonce  + ">");
            } else if ("nc".equalsIgnoreCase(fdNameValue[0])) {
                mNonceCount = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parsed : mNonceCount  <" + mNonceCount + ">");
            } else if ("qop".equalsIgnoreCase(fdNameValue[0])) {
                mQop = fdNameValue[1].replaceAll("\"","");
                GbaLog.d(TAG, "parsed : mQop  <" + mQop  + ">");
            }
        }

        // TO-Do will use parameterised construtor once it's refactored
        mAuthInfoHeader = new AuthInfoHeader();

        mAuthInfoHeader.setRspauth(mRespAuth);
        mAuthInfoHeader.setNonce(mNextNonce);
        mAuthInfoHeader.setCnonce(mCnonce);
        mAuthInfoHeader.setNonceCount(mNonceCount);
        if (mQop.equalsIgnoreCase("auth") || mQop.equalsIgnoreCase("auth-int")
                || mQop.equalsIgnoreCase("auth,auth-int")) {
            mAuthInfoHeader.setQop(mQop);
        } else {
            GbaLog.e(TAG, "parse un supported QOP ("  + mQop  + ") .... infrom operator");
        }

        GbaLog.i(TAG, "Authentication-Info : header parsed succussfully!!!");

        return mAuthInfoHeader;

    }
    boolean isTokenPresent(String temp) {
        temp = temp.toLowerCase();
        if (!(temp.startsWith("rspauth") || temp.startsWith("nonce")
                || temp.startsWith("cnonce") || temp.startsWith("nc")
                || temp.startsWith("qop"))) {
            return true;
        }
        return false;
    }
}
