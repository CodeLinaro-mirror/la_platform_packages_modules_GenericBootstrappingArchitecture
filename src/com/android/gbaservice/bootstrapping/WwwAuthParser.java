package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.GbaLog;

public class WwwAuthParser implements IWwwAuthHeaderParser
{
    private static final String TAG = LogTag.getTag(WwwAuthParser.class);

    private static WwwAuthHeader mWWAuthHead = null;

    private String mRealm = null;
    private String mNonce = null;
    private String mQop = null;
    private String mOpaque = null;
    private String mAlgorithm = null;
    private String  mStale = "false";

    public WwwAuthHeader parse(String wwwAuthenticateLine) {
        if (wwwAuthenticateLine == null) {
            GbaLog.d(TAG, "parse : wwwAuthenticateLine is null " +
                    "please check 401 message received contain " +
                    "Www-Authenticat header presents or not ");
            return null;
        }

        wwwAuthenticateLine = wwwAuthenticateLine.trim();
        String tempAuthLine = wwwAuthenticateLine;

        GbaLog.d(TAG, "parse : wwwAuthenticateLine <" + wwwAuthenticateLine + ">");

        // find first space index to remove Digest or Basic token from Line.
        int index = tempAuthLine.indexOf(' ');
        if(index != -1) {
            tempAuthLine = tempAuthLine.substring(index);
        }

        /*
            we can also use diff logic, to remove Digest (or) basic token from Line.
            please use below logic if Digest/Basic toekn is not at the beginning of Line.
            But but as per spec it should be the first toekn in Www-AuthenticateLine

            tempAuthLine = tempAuthLine.replace("Digest","");  //works if auth scheme is Digest
            tempAuthLine = tempAuthLine.replace("Basic","");   //works if auth scheme is Basic

        */

        tempAuthLine = tempAuthLine.replaceAll("\\p{Space}", "");  // remove all inbetween spaces

        String authTokens[] = tempAuthLine.split(",");

        for (int i = 0; i < authTokens.length; i++) {
            GbaLog.d(TAG, "parse authToken[" + i + "] = <" + authTokens[i]  + ">");

            String fdNameValue [] = authTokens[i].split("=");
             /* where fdNameValue is field name value
                      for example algorithm (field name )
                      and corresponding MD5 (value pf algorithm field)
             */

            if ("realm".equalsIgnoreCase(fdNameValue[0])) {
                 // realm may not contain "=" symbal but i am handling it such
                 // that below code works if it contains also.

                fdNameValue[1] = authTokens[i].replaceAll("(?i)realm=","");
                mRealm = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parseed mRealm <" + mRealm  + ">");
            } else if ("nonce".equalsIgnoreCase(fdNameValue[0])) {
                 // nonce may contain "=" symbal so need to handle properly
                fdNameValue[1] = authTokens[i].replaceAll("(?i)nonce=","");
                mNonce = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parseed mNonce <" + mNonce  + ">");
            } else if ("qop".equalsIgnoreCase(fdNameValue[0])) {
                 // qop will not contain "="
                mQop  = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parseed qop <" + mQop  + ">");

            } else if ("opaque".equalsIgnoreCase(fdNameValue[0])) {
                 // opaque may contain "="
                fdNameValue[1] = authTokens[i].replaceAll("(?i)opaque=","");
                mOpaque = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parseed mOpaque <" + mOpaque  + ">");

            } else if ("algorithm".equalsIgnoreCase(fdNameValue[0])) {
                mAlgorithm = fdNameValue[1].replaceAll("\"","");

                GbaLog.d(TAG, "parseed mAlgorithm <" + mAlgorithm  + ">");

            } else if ("stale".equalsIgnoreCase(fdNameValue[0])) {
                // stale will not be received in case of gba.
                // NEED to remove after having discussion on it
                mStale = fdNameValue[1];

                GbaLog.d(TAG, "parseed mStale <" + mStale  + ">");
            }
        }

        mWWAuthHead = new WwwAuthHeader();

        mWWAuthHead.setRealm(mRealm);
        mWWAuthHead.setNonce(mNonce);
        mWWAuthHead.setOpaque(mOpaque);
        if (mQop.equalsIgnoreCase("auth") || mQop.equalsIgnoreCase("auth-int")
                || mQop.equalsIgnoreCase("auth,auth-int")) {
            mWWAuthHead.setQop(mQop);
        } else {
            GbaLog.e(TAG, "parse un supported QOP ("  + mQop  + ") .... infrom operator");
        }
        if (mStale.equalsIgnoreCase("true")) {
            mWWAuthHead.setStale(true);
        } else {
            mWWAuthHead.setStale(false);
        }

        // algorithm we have separate class and as a string we should not set.
        // so make proper enum from parsed algorithm and set to aInfo object
        // this dependency NEED to REMOVE in further refactoring

        if (mAlgorithm.equalsIgnoreCase("MD5")) {
            mWWAuthHead.setAlgorithm(AlgoMd5.MD5);
        } else if (mAlgorithm.equalsIgnoreCase("MD5Sess")) {
            mWWAuthHead.setAlgorithm(AlgoMd5.MD5Sess);
        } else if (mAlgorithm.equalsIgnoreCase("AKAv1-MD5")) {
            mWWAuthHead.setAlgorithm(AlgoMd5.AKAv1_MD5);
        } else {
            GbaLog.e(TAG, "parse un supported algorithm ("  + mAlgorithm +
                ") .... infrom operator");

            mWWAuthHead.setAlgorithm(AlgoMd5.AKAv1_MD5);  // default algo akav1-md5
        }

        GbaLog.e(TAG, " WWW-Authenticate :  header parsed successfully!!!");

        return mWWAuthHead;
    }
}
