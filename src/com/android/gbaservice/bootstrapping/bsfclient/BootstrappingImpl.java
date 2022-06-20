/*
 * Copyright (C) 2021 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.gbaservice.bootstrapping.bsfclient;

import android.text.TextUtils;

import com.android.gbaservice.BsfId;
import com.android.gbaservice.GbaResult;
import com.android.gbaservice.NafId;
import com.android.gbaservice.NafSessKey;
import com.android.gbaservice.bootstrapping.CNonceProvider;
import com.android.gbaservice.bootstrapping.DefaultNonceCoder;
import com.android.gbaservice.bootstrapping.INonceCoder;
import com.android.gbaservice.bootstrapping.TmpiProvider;
import com.android.gbaservice.bootstrapping.WwwAuthHeader;
import com.android.gbaservice.bootstrapping.aka.AkaDigestCalculationContext;
import com.android.gbaservice.bootstrapping.aka.Algorithm;
import com.android.gbaservice.bootstrapping.aka.HttpMethod;
import com.android.gbaservice.bootstrapping.aka.IAkaDigestCalculator;
import com.android.gbaservice.bootstrapping.aka.Qop;
import com.android.gbaservice.bootstrapping.aka.Username;
import com.android.gbaservice.bootstrapping.wrappers.Auts;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.GbaType;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;
import com.android.gbaservice.bootstrapping.xml.BsfRespXmlParserResult;
import com.android.gbaservice.bootstrapping.xml.DefaultBsfRespXmlParser;
import com.android.gbaservice.bootstrapping.xml.IBsfRespXmlParser;
import com.android.gbaservice.http.GbaHttp;
import com.android.gbaservice.settings.IBsfParams;
import com.android.gbaservice.settings.IUaParams;
import com.android.gbaservice.settings.SettingsProviderImpl;
import com.android.gbaservice.telephony.IAutsAndResProvider;
import com.android.gbaservice.telephony.TelephonyManagerGba;
import com.android.gbaservice.util.FastHex;
import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;
import com.android.gbaservice.util.data.DataApp2Stack;
import com.android.gbaservice.util.data.DataStack2App;

import java.io.IOException;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;

public abstract class BootstrappingImpl {
    private static final String TAG = LogTag.getTag(BootstrappingImpl.class);
    protected GbaHttp mGbaHttpProvider;
    protected SettingsProviderImpl mSettingsProvider;
    protected IAkaDigestCalculator mAkaDigestCalc;
    protected Username mUserName;
    protected String mImei;
    protected String mImpi;
    protected boolean mIsRJILOperator;
    protected GbaType mGbaType;
    protected TmpiProvider mTmpiProvider = new TmpiProvider();
    protected CNonceProvider mCNonceProvider = new CNonceProvider();

    /**
     * bootstrap starts
     */
    public GbaResult bootstrap(final NafId nafId) throws
            IOException,
            NoSuchAlgorithmException,
            BootstrappingException {
        GbaLog.d(TAG, "bootstrap()#started nafId=" + nafId);

        final BsfId bsfId4Tmpi = calculateBsfId4Tmpi(nafId);

        int currentBsfRequestNumber = 0;
        final int BSF_REQUESTS_LIMIT = 5;
        WwwAuthHeader lastWwwAuthenticateHeader = null;
        BsfResp lastBsfResponse = null;

        GbaLog.d(TAG, "Device impi: " + mImpi);

        NafSessKey nafSessionKey = null;
        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();

        do {
            currentBsfRequestNumber++;
            GbaLog.d(TAG, "bootstrap()#   currentBsfRequestNumber=" + currentBsfRequestNumber);

            if (mImpi != null && mImpi.length() > 0) {
                GbaLog.d(TAG, "Received impi/username value from SIM");
                mUserName = new Username(mImpi);
            } else if (!TextUtils.isEmpty(bsfSettings.getUsername())) {
                mUserName = new Username(bsfSettings.getUsername());
            } else if (mTmpiProvider.isTmpiAvailable()) {
                final String lastTmpi = mTmpiProvider.getTmpiValue();
                mUserName = new Username(lastTmpi);
            } else {
                mUserName = new Username(mImpi);
            }

            if (lastWwwAuthenticateHeader == null) {
                lastBsfResponse = sendInitialRequest();
                GbaLog.d(TAG, " first response from network " + lastBsfResponse);
                if (lastBsfResponse != null) {
                    GbaLog.d(TAG, " first response from network response code " +
                            lastBsfResponse.getStatusCode());
                    if (lastBsfResponse.getStatusCode() == 401) {
                        GbaLog.i(TAG, "Initial Request was successful. Challenge was received.");
                        lastWwwAuthenticateHeader = lastBsfResponse.getWwwAuthenticateHeader();
                    } else if (lastBsfResponse.getStatusCode() == 403) {
                        GbaLog.i(TAG, "403 received. do not send GET request");
                        break;
                    } else {
                        GbaLog.i(TAG, "Initial Request was unsuccessful. "
                                + "Challenge wasn't received. Retrying...");
                        continue; /* continue to send request again*/
                    }
                }
            }

            final Nonce nonce = decodeNonce(lastWwwAuthenticateHeader);

            final byte[] rand = nonce.getRand();
            final byte[] autn = nonce.getAutn();

            IAutsAndResProvider provider = calculateAuthAndRes(rand, autn);

            if (lastBsfResponse != null) {
                if (lastBsfResponse.isTmpiSupportedByBsf()) {
                    recalculateTmpi(rand, bsfId4Tmpi);
                }
            }

            final BsfRespResult bsfResponseResult
                    = getLastBsfResponse(provider, lastWwwAuthenticateHeader, nonce);

            lastBsfResponse = (bsfResponseResult != null)
                    ? bsfResponseResult.getBsfResponse() : null;

            if (lastBsfResponse != null) {
                if (lastBsfResponse.getStatusCode() == 200) {

                    GbaLog.i(TAG, "200OK received, Authentication-Info header "
                            + "validation passed successfully");

                    nafSessionKey = parseBsfXmlFromResponse(lastBsfResponse);
                    if (null != nafSessionKey) {
                        GbaLog.i(TAG, "XML response was parsed");

                        storeNafKeyParameters(rand, nafSessionKey.getBtid(),
                                nafSessionKey.getKeyLifeTime());

                        GbaLog.i(TAG, "NAF session key's parameters stored");

                        calculateNafKey(nafId, rand, nafSessionKey);

                        GbaLog.i(TAG, "NAF session key is calculated");
                    } else {
                        throw new BootstrappingException(
                                "NafSessionKey is null (XML parsing error)");
                    }
                    GbaLog.i(TAG, "Checking UICC status after updates.");
                    printUiccStatus();
                    break;

                } else if (lastBsfResponse.getStatusCode() == 401) {

                    lastWwwAuthenticateHeader = lastBsfResponse.getWwwAuthenticateHeader();

                    GbaLog.i(TAG, "Last Request was unsuccessful. "
                            + "New challenge was received. Retrying...");
                } else if (lastBsfResponse.getStatusCode() == 403) {
                    GbaLog.i(TAG, "403 received. do not send GET request");
                    break;
                } else {
                    lastWwwAuthenticateHeader = null;
                }
            }
        } while (currentBsfRequestNumber < BSF_REQUESTS_LIMIT);

        if (currentBsfRequestNumber == BSF_REQUESTS_LIMIT && nafSessionKey == null) {
            throw new BootstrappingException(
                    "The limit of requests was reached, key wasn't calculated.");
        }

        GbaLog.d(TAG, "bootstrap()#finished nafSessionKey=" + nafSessionKey);
        return new GbaResult(nafSessionKey, lastBsfResponse.getStatusCode());

    }

    /**
     *
     */
    protected BsfId calculateBsfId4Tmpi(final NafId nafId) {
        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();
        final String bsfFullDnsName = bsfSettings.getBsfFullDnsName();
        final BsfId bsfId = new BsfId(bsfFullDnsName, nafId.getUaSecurityProtocolId());
        return bsfId;
    }

    protected abstract void calculateNafKey(NafId nafId, byte[] rand, NafSessKey nafSessionKey);

    protected abstract void printUiccStatus();

    protected abstract void storeNafKeyParameters(byte[] rand, String btid, String keyLifetime);

    protected abstract TelephonyManagerGba getTelephonySupport();

    protected abstract IAutsAndResProvider calculateAuthAndRes(byte[] rand, byte[] autn);

    protected abstract void recalculateTmpi(byte[] rand, BsfId bsfId);

    /**
     * It obtains the final BSF response
     */
    protected BsfRespResult getLastBsfResponse(final IAutsAndResProvider provider,
            final WwwAuthHeader lastWwwAuthenticateHeader, final Nonce nonce)
            throws NoSuchAlgorithmException, IOException {
        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();
        final Nc nc = Nc.createNext();
        final CNonce cnonce = mCNonceProvider.create();
        if (lastWwwAuthenticateHeader.getQop() == null) {
            GbaLog.w(TAG, "getLastBsfResponse WwwAuthHeader.QOP_AUTH_INT");
            lastWwwAuthenticateHeader.setQop(WwwAuthHeader.QOP_AUTH_INT);
        }
        final Qop qop = Qop.parseServerQop(lastWwwAuthenticateHeader.getQop());
        final String passw = getPassw(provider);
        final Algorithm algorithm = Algorithm.parseServerAlgorithm(lastWwwAuthenticateHeader
                .getAlgorithm());
        final String realm = lastWwwAuthenticateHeader.getRealm();
        final String digestUriValue = bsfSettings.getRequestUri();
        final String entityBody = ""; // TODO get entityBody for Digest AKA
        // calculation
        final HttpMethod method = HttpMethod.GET;

        final String opaque = lastWwwAuthenticateHeader.getOpaque();

        final AkaDigestCalculationContext akaDigestCalculationContext =
                new AkaDigestCalculationContext(qop, algorithm, mUserName, realm, passw, nonce,
                        cnonce, nc, method, digestUriValue, entityBody);

        final String response = mAkaDigestCalc.calculateRequestDigest(akaDigestCalculationContext);

        Auts auts = null;
        final byte[] autsBin = provider.getAuts();
        GbaLog.d(TAG, "getLastBsfResponse() autsBin=" + Arrays.toString(autsBin));
        if (autsBin != null) {
            auts = new Auts(autsBin);
        }

        BsfResp lastBsfResponse = sendFinalRequest(response, nc, cnonce, qop,
                algorithm, realm, nonce, opaque, auts);

        BsfRespResult result = new BsfRespResult(lastBsfResponse,
                opaque, response);

        return result;
    }

    /**
     * It decodes nonce
     */
    protected Nonce decodeNonce(WwwAuthHeader wwwAuthenticateHeader) {
        String nonceStr = wwwAuthenticateHeader.getNonce();

        INonceCoder nonceCoder = new DefaultNonceCoder();
        Nonce nonce = nonceCoder.decodeNonceString(nonceStr);
        return nonce;
    }

    /**
     * It parses final BSF response
     *
     * @param bsfResponse - BSF server response
     */
    protected NafSessKey parseBsfXmlFromResponse(BsfResp bsfResponse) {
        IBsfRespXmlParser bsfResponseXmlParser = new DefaultBsfRespXmlParser();

        String xmlFromResponse = bsfResponse.getXmlContent();

        final BsfRespXmlParserResult parserResult = bsfResponseXmlParser.parseXml(xmlFromResponse);

        if (parserResult != null) {
            final NafSessKey nafSessionKey = new NafSessKey();
            nafSessionKey.setBtid(parserResult.getBtid());
            nafSessionKey.setKeyLifeTime(parserResult.getKeylifetime());

            return nafSessionKey;
        }

        return null;
    }

    /**
     * It sends initial BSF request
     */
    protected BsfResp sendInitialRequest() throws IOException {
        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();
        IUaParams userAgentSettings = mSettingsProvider.getUserAgentSettings();

        GbaLog.d(TAG, "sendInitialRequest() username=" + mUserName);

        final BsfReqInitial bsfRequestInitial = new BsfReqInitial(bsfSettings, mUserName,
                userAgentSettings, mGbaType, mImei);

        DataApp2Stack datasource1 = bsfRequestInitial.build();
        BsfResp bsfResponse = executeRequest(datasource1);

        GbaLog.d(TAG, "sendInitialRequest() finished");
        return bsfResponse;
    }

    /**
     * It sends final BSF request
     *
     * @param nc AKA parameter
     * @param cnonce AKA parameter
     * @param qop AKA parameter
     * @param algorithm AKA parameter
     * @param nonce AKA parameter
     * @param opaque AKA parameter
     * @param auts AKA parameter
     * @return response
     */
    protected BsfResp sendFinalRequest(final String gbaBootstrappingResponse, final Nc nc,
            final CNonce cnonce, final Qop qop, final Algorithm algorithm, final String realm,
            final Nonce nonce, final String opaque, final Auts auts)
            throws IOException {
        GbaLog.d(TAG, "sendFinalRequest()#started   username=" + mUserName + " response="
                + gbaBootstrappingResponse + "   nc=" + nc + "   cnonce=" + cnonce + "   qop="
                + qop + "   algorithm=" + algorithm + "   realm=" + realm + "   nonce=" + nonce
                + "   opaque=" + opaque);

        IBsfParams bsfSettings = mSettingsProvider.getBsfSettings();
        IUaParams userAgentSettings = mSettingsProvider.getUserAgentSettings();

        final BsfReq bsfRequestFinal = new BsfReqFinal(bsfSettings, mUserName,
                userAgentSettings, getGbaType(), gbaBootstrappingResponse, nc,
                cnonce, qop, algorithm, realm, nonce, opaque, mImei, auts);

        DataApp2Stack datasrcfor2 = bsfRequestFinal.build();

        BsfResp bsfResponse = executeRequest(datasrcfor2);

        GbaLog.d(TAG, "sendFinalRequest()#finished");
        return bsfResponse;
    }

    /**
     * It sends request
     */
    protected BsfResp executeRequest(DataApp2Stack datasource) throws IOException {
        GbaLog.i(TAG, "executeRequest()#started  ");

        DataStack2App httpResponse = mGbaHttpProvider.execute(datasource);

        BsfResp bsfResponse = null;
        if (httpResponse != null) {
            bsfResponse = BsfResp.parseResponse(httpResponse);
            GbaLog.i(TAG, "executeRequest()#finished");
        }

        return bsfResponse;
    }

    /**
     * It obtains password
     */
    protected String getPassw(final IAutsAndResProvider provider) {
        GbaLog.i(TAG, "getPassw()#started");

        if (provider == null) {
            throw new IllegalStateException("IAutsAndResProvider cannot be null.");
        }

        String passw;

        final byte[] auts = provider.getAuts();
        GbaLog.d(TAG, "getPassw() auts=" + Arrays.toString(auts));

        final byte[] res = provider.getRes();
        GbaLog.d(TAG, "getPassw() res=" + Arrays.toString(res));

        if (auts != null && auts.length > 0) {
            passw = "";
        } else {
            byte[] res1 = getPasswdForGbaU(res);
            passw = FastHex.toStrUp(res1);
        }

        GbaLog.d(TAG, "getPassw()   passw=" + passw);

        GbaLog.i(TAG, "getPassw()#finished");
        return passw;
    }

    public static byte[] getPasswdForGbaU(final byte[] origPassw) {
        GbaLog.d(TAG, "getPasswFix()#started   origPassw=" + Arrays.toString(origPassw));
        byte[] result = origPassw;
        final byte FIXABLE_LENGTH = 10;
        final byte FIRST_MAGIC_BYTE = -37;
        final byte SECOND_MAGIC_BYTE = 8;
        final byte EXPECTED_LENGTH = 8;

        if (origPassw != null) {
            if (origPassw.length == FIXABLE_LENGTH) {
                if (origPassw[0] == FIRST_MAGIC_BYTE && origPassw[1] == SECOND_MAGIC_BYTE) {
                    result = new byte[EXPECTED_LENGTH];
                    System.arraycopy(origPassw, 2, result, 0, EXPECTED_LENGTH);

                    GbaLog.i(TAG, "getPasswFix()# is done");
                } else {
                    GbaLog.d(TAG, "getPasswFix()#   the first two bytes of origPassw is not ["
                            + FIRST_MAGIC_BYTE + ", " + SECOND_MAGIC_BYTE
                            + "], no transformations");
                }
            } else {
                GbaLog.d(TAG, "getPasswFix()#   origPassw.length!=" + FIXABLE_LENGTH
                        + ", no transformations");
            }
        } else {
            GbaLog.i(TAG, "getPasswFix()#   origPassw==null, no transformations");
        }

        GbaLog.d(TAG, "getPasswFix()#finished");
        return result;
    }

    public abstract GbaType getGbaType();

    protected void updateSettingsProvBasedOnImpi() {
        IBsfParams bsfParams = mSettingsProvider.getBsfSettings();
        bsfParams.setUserName(mImpi);

        String strFullDnsName = bsfParams.getBsfFullDnsName();
        if (strFullDnsName == null || strFullDnsName.isEmpty()) {
            GbaLog.i(TAG, " We have not received FQDN from app..."
                    + "so will try to construct based on MNC and MCC");
            if (mImpi == null || mImpi.isEmpty()) {
                GbaLog.i(TAG, " No impi found from telephony also check "
                        + "whether SIM card is proper so updating some standard value");
                strFullDnsName = "bsf.mnc.mcc.3gppnetwork.org";
                bsfParams.setBsfFullDnsName(strFullDnsName);
            } else {
                GbaLog.i(TAG, " we have impi so will generate bsf FQDN ");
                String[] impTokens = mImpi.split("@");

                if (mIsRJILOperator) {
                    strFullDnsName = impTokens[1].replace("ims", "bsf.ims");
                } else {
                    strFullDnsName = impTokens[1].replace("ims", "bsf");
                }

                GbaLog.d(TAG, " strFullDnsName--- Initial  =  " + strFullDnsName);

                if (!strFullDnsName.contains("bsf")) {
                    strFullDnsName = "bsf.".concat(strFullDnsName);
                }

                if (strFullDnsName.contains("3gppnetwork.org")) {
                    strFullDnsName = strFullDnsName.replaceAll(
                            "3gppnetwork.org", "pub.3gppnetwork.org");
                }

                GbaLog.d(TAG, " strFullDnsName--- final =  " + strFullDnsName);

                bsfParams.setBsfFullDnsName(strFullDnsName);
            }
        }

        String strRealm = bsfParams.getRealm();
        if (strRealm == null || strRealm.isEmpty()) {
            bsfParams.setRealm(strFullDnsName);
        }

        String strHost = bsfParams.getHost();

        if (strHost == null || strHost.isEmpty()) {
            bsfParams.setHost(strFullDnsName);
        }
    }
}
