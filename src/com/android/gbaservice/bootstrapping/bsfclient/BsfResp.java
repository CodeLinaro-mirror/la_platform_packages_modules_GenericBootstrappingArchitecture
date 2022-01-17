package com.android.gbaservice.bootstrapping.bsfclient;

import com.android.gbaservice.bootstrapping.AuthInfoHeader;
import com.android.gbaservice.bootstrapping.AuthInfoParser;
import com.android.gbaservice.bootstrapping.IAuthInfoHeaderParser;
import com.android.gbaservice.bootstrapping.IWwwAuthHeaderParser;
import com.android.gbaservice.bootstrapping.WwwAuthHeader;
import com.android.gbaservice.bootstrapping.WwwAuthParser;

import com.android.gbaservice.util.data.DataStack2App;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.StringTokenizer;

class BsfResp {

    private final static String BSF_XML_CONTENT_TYPE = "application/vnd.3gpp.bsf+xml";

    public static final String TMPI_INDICATOR = "3gpp-gba-tmpi";

    private int mStatusCode;

    private boolean mbIsTmpiSupported;

    private String mServerHeader;

    private WwwAuthHeader mWwwAuthenticateHeader;

    private AuthInfoHeader mAuthenticationInfoH;

    private String mXmlContent;

    protected BsfResp() {
        super();
        this.mbIsTmpiSupported = false;
    }

    protected void parse(DataStack2App httpResponse) throws IOException {
        mStatusCode = httpResponse.getStatusCode();
        parseServer(httpResponse);
        parseWwwAuthenticate(httpResponse);

        if (mStatusCode == 200) {
            parseAuthenticationInfo(httpResponse);

            if (isBsfXmlContentTypePresent(httpResponse)) {
                parseXmlContent(httpResponse);
            }
        }
    }

    protected void parseServer(DataStack2App httpResponse) {
        mServerHeader = httpResponse.getServer();
        if (mServerHeader == null) {
            return;
        }

        StringTokenizer tk = new StringTokenizer(mServerHeader, " ");
        while (tk.hasMoreTokens()) {
            String token = tk.nextToken();

            if (token.contains(TMPI_INDICATOR)) {
                this.mbIsTmpiSupported = true;
                break;
            }
        }
    }

    public boolean isTmpiSupportedByBsf() {
        return mbIsTmpiSupported;
    }

    public String getServerHeader() {
        return mServerHeader;
    }

    public int getStatusCode() {
        return mStatusCode;
    }

    protected void parseWwwAuthenticate(DataStack2App httpResponse) throws IOException {
        if (httpResponse.getWWWAuthenticate()!= null) {
             final String wwwAuthenticateHeaderValue = httpResponse.getWWWAuthenticate();

             IWwwAuthHeaderParser wwwAuthenticateHeaderParser = new WwwAuthParser();
             mWwwAuthenticateHeader = wwwAuthenticateHeaderParser.parse(
                    wwwAuthenticateHeaderValue);
        }

    }

    public WwwAuthHeader getWwwAuthenticateHeader() {
        return mWwwAuthenticateHeader;
    }

    private boolean isBsfXmlContentTypePresent(DataStack2App httpResponse) {
        if (httpResponse.getContentType() != null) {
            String contentTypeHeaderValue = httpResponse.getContentType();
            if (contentTypeHeaderValue.equalsIgnoreCase(BSF_XML_CONTENT_TYPE)) {
                return true;
            }
        }
        return false;
    }

    private void parseXmlContent(DataStack2App httpResponse) throws IOException {
        this.mXmlContent = httpResponse.getParseXmlEntity();
    }

    private void parseAuthenticationInfo(DataStack2App httpResponse) {
        if (httpResponse.getWWWAuthInfo() != null) {
            final String authenticationInfoHttpHeaderValue = httpResponse.getWWWAuthInfo();

            IAuthInfoHeaderParser authenticationInfoHeaderParser = new AuthInfoParser();
            mAuthenticationInfoH = authenticationInfoHeaderParser
                    .parse(authenticationInfoHttpHeaderValue);
        }
    }

    public AuthInfoHeader getAuthenticationInfoHeader() {
        return mAuthenticationInfoH;
    }

    public String getXmlContent() {
        return mXmlContent;
    }

    public static BsfResp parseResponse(DataStack2App httpResponse) throws IOException {
        BsfResp bsfResponse = new BsfResp();
        bsfResponse.parse(httpResponse);
        return bsfResponse;
    }
}
