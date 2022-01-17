package com.android.gbaservice.bootstrapping.aka;

import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;

import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public class CAkaDigestCalculator implements IAkaDigestCalculator {
    private static final String TAG = LogTag.getTag(CAkaDigestCalculator.class);
    protected final static String sSEPARATOR = ":";
    protected final static String sQUOTE = "\"";

    public CAkaDigestCalculator() {
        super();
    }

    public String calculateRequestDigest(AkaDigestCalculationContext requestContext)
            throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateRequestDigest()#started");

        GbaLog.d(TAG, "   context=" + requestContext);

        final Qop qop = requestContext.getQop();
        final Algorithm algorithm = requestContext.getAlgorithm();
        final Username username = requestContext.getUsername();
        final String realm = requestContext.getRealm();
        final String passw = requestContext.getPassw();
        final Nonce nonce = requestContext.getNonce();
        final CNonce cnonce = requestContext.getCnonce();
        final HttpMethod method = requestContext.getMethod();
        final String digestUriValue = requestContext.getDigestUriValue();
        final String entityBody = requestContext.getEntityBody();
        final Nc nc = requestContext.getNc();


        GbaLog.d(TAG, "calculateRequestDigest()#----------------------------------------------");
        GbaLog.d(TAG, "calculateRequestDigest()#   qop=" + qop.getName());
        GbaLog.d(TAG, "calculateRequestDigest()#   algorithm="
                + algorithm.getAlgorithmFromResponse());
        GbaLog.d(TAG, "calculateRequestDigest()#   username=" + username.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#   realm=" + realm);
        GbaLog.d(TAG, "calculateRequestDigest()#   passw=" + passw);
        GbaLog.d(TAG, "calculateRequestDigest()#   nonce=" + nonce.getValueStr());
        GbaLog.d(TAG, "calculateRequestDigest()#   cnonce=" + cnonce.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#   method=" + method.getName());
        GbaLog.d(TAG, "calculateRequestDigest()#   digestUriValue=" + digestUriValue);
        GbaLog.d(TAG, "calculateRequestDigest()#   entityBody=" + entityBody);
        GbaLog.d(TAG, "calculateRequestDigest()#   nonceCount=" + nc.getValue());
        GbaLog.d(TAG, "calculateRequestDigest()#------------------------------------------------");

        String res = null;

        if (qop.isAuth() || qop.isAuthInt()) {
            GbaLog.d(TAG, "calculateRequestDigest()   CASE<<qop.isAuth() || qop.isAuthInt()>> qop="
                    + qop.getName());

            final String secret = calculateHA1(algorithm, username, realm, passw, nonce, cnonce);

            final String data = remQuotes(nonce.getValueStr()) + sSEPARATOR + nc.getValue() +
                    sSEPARATOR + remQuotes(cnonce.getValue()) + sSEPARATOR +
                    remQuotes(qop.getName()) + sSEPARATOR +
                    calculateHA2(qop, method, digestUriValue, entityBody);

            res = calculateKd(secret, data);

            GbaLog.i(TAG, "request-digest = KD ( H(A1), remQuotes(nonce-value) \":\" nc-" +
                    "value \":\" remQuotes(cnonce-value) \":\" remQuotes(qop-value) \":\" H(A2) )");

        } else if (qop.isUnspecified()) {
            GbaLog.d(TAG, "calculateRequestDigest()   CASE<<qop.isUnspecified()>> qop="
                    + qop.getName());

            final String secret = calculateHA1(algorithm, username, realm, passw, nonce, cnonce);

            final String data = remQuotes(nonce.getValueStr()) + sSEPARATOR
                    + calculateHA2(qop, method, digestUriValue, entityBody);

            res = calculateKd(secret, data);

            GbaLog.i(TAG, "request-digest = KD ( H(A1), remQuotes(nonce-value) \":\" H(A2) )");

        } else {
            GbaLog.e(TAG, "Unsupported qop value, qop=" + qop);
        }
        // res = QUOTE + res + QUOTE;

        GbaLog.d(TAG, "calculateRequestDigest()#finished   response=" + res);

        return res;
    }

    public String calculateResponseDigest(AkaDigestCalculationContext lastRequestContext,
            String res, String entityBody) {
        GbaLog.i(TAG, "calculateResponseDigest()#started ERROR null");
        return null;
    }

    public String calculateHA1(Algorithm algorithm, Username username, String realm,
            String passw, Nonce nonce, CNonce cnonce) throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateHA1()#started");

        GbaLog.d(TAG, "calculateHA1()   algorithm=" + algorithm.getName() + " username="
                    + username.getValue() + " realm=" + realm + " passw=" + passw + " nonce="
                    + nonce.getValueStr() + " cnonce=" + cnonce.getValue());

        String a1Res = null;

        if (algorithm.isUnspecified() || algorithm.isMd5()) {
            GbaLog.d(TAG,
                  "calculateHA1() CASE<<algorithm.isUnspecified() || algorithm.isMd5()>> algorithm="
                  + algorithm.getName());

            final String firstPart = remQuotes(username.getValue()) +
                    sSEPARATOR + remQuotes(realm) + sSEPARATOR;
            final String firstPartHex = FastHex.toStrLo(firstPart.getBytes());
            final String hexRes = firstPartHex + passw;

            final byte[] bytes = FastHex.toBytes(hexRes);

            a1Res = calculateH(bytes);

            GbaLog.i(TAG, "A1 = unq(username-value) \":\" unq(realm-value) \":\" passwd");

        } else if (algorithm.isMd5Sess()) {
            GbaLog.d(TAG, "calculateHA1()   CASE<<algorithm.isMd5Sess()>> algorithm="
                    + algorithm.getName());

            a1Res = calculateH(remQuotes(username.getValue()) + sSEPARATOR +
                    remQuotes(realm) + sSEPARATOR + passw) +
                    sSEPARATOR + remQuotes(nonce.getValueStr()) + sSEPARATOR +
                    remQuotes(cnonce.getValue());

            a1Res = calculateH(a1Res);

            GbaLog.i(TAG, "A1 = H( unq(username-value) \":\" unq(realm-value)"
                    + " \":\" passwd ) \":\" unq(nonce-value) \":\" unq(cnonce-value)");

        } else {
            GbaLog.d(TAG, "Error unsupported algorithm value, algorithm=" + algorithm);
        }

        GbaLog.d(TAG, "calculateHA1()#finished a1Res=" + a1Res);
        return a1Res;
    }

     /**
     * Removes surrounding quotes
     *
     * src - original string
     * returns string without quotes
     */
    String remQuotes(final String src) {
        String unqRes = src;
        if (src.startsWith(sQUOTE) && src.endsWith(sQUOTE)) {
            unqRes = src.substring(1, src.length() - 1);
        }
        return unqRes;
    }

    public String calculateH(final String hInputString) throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateH()#started");

        final String hResultString = calculateMd5Hex(hInputString);
        GbaLog.d(TAG, "calculateH()   hInputString=" + hInputString + "   hResultString="
                + hResultString);

        GbaLog.i(TAG, "calculateH()#finished");
        return hResultString;
    }

    private String calculateMd5Hex(final String dataStr) throws NoSuchAlgorithmException {

        IMd5Calculator md5Calculator = getMd5Calc();

        final Md5Result md5Result = md5Calculator.calculate(dataStr);

        final String hexRes = md5Result.getHexRepresentation();
        return hexRes;
    }

    private IMd5Calculator getMd5Calc() throws NoSuchAlgorithmException {
        IMd5Calculator md5Calculator = null;

        md5Calculator = new DefaultMd5Calculator();

        return md5Calculator;
    }

    public String calculateH(final byte[] hInputData) throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateH()#started");

        final String hResultString = calculateMd5Hex(hInputData);

        GbaLog.d(TAG, "calculateH()   hInputData=" + Arrays.toString(hInputData)
                + "   hResultString=" + hResultString);

        GbaLog.i(TAG, "calculateH()#finished");
        return hResultString;
    }

    private String calculateMd5Hex(final byte[] data) throws NoSuchAlgorithmException {

        IMd5Calculator md5Calculator = getMd5Calc();

        final Md5Result md5Result = md5Calculator.calculate(data);

        final String hexRes = md5Result.getHexRepresentation();
        return hexRes;
    }

    private String calculateKd(final String secret, final String data)
            throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateKd()#started");

        final String concatenatedData = secret + sSEPARATOR + data;

        final String kdResult = calculateH(concatenatedData);

        GbaLog.d(TAG, "calculateKd()#started   secret=" + secret + "   data=" + data
                + "   concatenatedData=" + concatenatedData + "   kdResult=" + kdResult);

        GbaLog.i(TAG, "calculateKd()#finished");
        return kdResult;
    }

    public String calculateHA2(final Qop qop, final HttpMethod method, final String digestUriValue,
            final String entityBody) throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateHA2()#started");

        final String a2 = calculateA2(qop, method, digestUriValue, entityBody);
        final String ha2Result = calculateH(a2);

        GbaLog.d(TAG, "calculateHA2()   ha2Result=" + ha2Result);

        GbaLog.i(TAG, "calculateHA2()#finished");
        return ha2Result;
    }

    public String calculateA2(final Qop qop, final HttpMethod method, final String digestUriValue,
            final String entityBody) throws NoSuchAlgorithmException {
        GbaLog.i(TAG, "calculateA2()#started");

        GbaLog.d(TAG, "calculateA2()   qop=" + qop.getName() + " method=" + method.getName()
                + " digestUriValue=" + digestUriValue + " entityBody=" + entityBody);

        String a2Res = null;

        if (qop.isUnspecified() || qop.isAuth()) {
            GbaLog.i(TAG, "calculateA2()   CASE<<qop.isUnspecified() || qop.isAuth()>> qop="
                    + qop.getName());

            a2Res = method.getName() + sSEPARATOR + digestUriValue;

            GbaLog.i(TAG, "A2 = Method \":\" digest-uri-value");

        } else if (qop.isAuthInt()) {
            GbaLog.d(TAG, "calculateA2()   CASE<<qop.isAuthInt()>> qop=" + qop.getName());

            a2Res = method.getName() + sSEPARATOR + digestUriValue + sSEPARATOR
                    + calculateH(entityBody);

            GbaLog.i(TAG, "A2 = Method \":\" digest-uri-value \":\" H(entity-body)");

        } else {
            GbaLog.e(TAG, "Unsupported qop value, qop=" + qop);
        }

        GbaLog.d(TAG, "calculateA2()   a2Res=" + a2Res);

        GbaLog.i(TAG, "calculateA2()#finished");
        return a2Res;
    }
}
