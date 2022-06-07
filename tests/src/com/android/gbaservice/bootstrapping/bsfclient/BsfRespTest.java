/*
 * Copyright (C) 2022 The Android Open Source Project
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

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.android.gbaservice.bootstrapping.AuthInfoHeader;
import com.android.gbaservice.bootstrapping.AuthInfoParser;
import com.android.gbaservice.bootstrapping.IAuthInfoHeaderParser;
import com.android.gbaservice.bootstrapping.IWwwAuthHeaderParser;
import com.android.gbaservice.bootstrapping.WwwAuthHeader;
import com.android.gbaservice.bootstrapping.WwwAuthParser;
import com.android.gbaservice.util.data.DataStack2App;

import org.junit.Test;

import java.io.IOException;

public class BsfRespTest {

    @Test
    public void testParseResponseFor200() throws IOException {
        DataStack2App response = new DataStack2App();
        String parserXml =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><BootstrappingInfo "
                    + "xmlns=\"uri:3gpp-gba\"><btid>OFb1giqQGtDDdYwTtNbnGA==@bsf.nokia"
                    + ".com</btid><lifetime>2022-01-28T04:23:14Z</lifetime></BootstrappingInfo>";

        response.setStatusCode(200);
        response.setServer("3gpp-gba-tmpi");
        response.setContentType("application/vnd.3gpp.bsf+xml");
        response.setParseXmlEntity(parserXml);
        String wwwAuthInfo =
                "rspauth=\"707a46c885ac39a232406a6812642719\", qop=auth-int, "
                        + "cnonce=\"c89fb9d84bd7ec01d851043f01e02abc\", nc=00000001";
        IAuthInfoHeaderParser authenticationInfoHeaderParser = new AuthInfoParser();
        AuthInfoHeader authenticationInfoH = authenticationInfoHeaderParser.parse(wwwAuthInfo);
        response.setWWWAuthInfo(wwwAuthInfo);
        BsfResp bsfResp = BsfResp.parseResponse(response);
        assertEquals(200, bsfResp.getStatusCode());
        assertTrue(bsfResp.isTmpiSupportedByBsf());
        assertEquals("3gpp-gba-tmpi", bsfResp.getServerHeader());
        assertEquals(parserXml, bsfResp.getXmlContent());
        assertEquals(
                authenticationInfoH.getRspauth(),
                bsfResp.getAuthenticationInfoHeader().getRspauth());
        assertEquals(authenticationInfoH.getQop(), bsfResp.getAuthenticationInfoHeader().getQop());
        assertEquals(
                authenticationInfoH.getCnonce(), bsfResp.getAuthenticationInfoHeader().getCnonce());
        assertEquals(
                authenticationInfoH.getNonce(), bsfResp.getAuthenticationInfoHeader().getNonce());
        assertEquals(
                authenticationInfoH.getOpaque(), bsfResp.getAuthenticationInfoHeader().getOpaque());
    }

    @Test
    public void testParseResponseFor401() throws IOException {
        DataStack2App response = new DataStack2App();
        String wwwAuthenticateHeaderStr =
                "Digest realm=\"msg.pc.t-mobile.com\","
                        + " nonce=\"zGoeIya0EIqT4dkPTopttxnqtTCR4QAAgZyowIqRy70=\","
                        + " algorithm=AKAv1-MD5, qop=\"auth-int\","
                        + " opaque=\"zGoeIya0EIqT4dkPTopttw==\"";
        response.setStatusCode(401);
        response.setServer(null);
        response.setWWWAuthenticate(wwwAuthenticateHeaderStr);
        IWwwAuthHeaderParser wwwAuthenticateHeaderParser = new WwwAuthParser();
        WwwAuthHeader wwwAuthenticateHeader =
                wwwAuthenticateHeaderParser.parse(wwwAuthenticateHeaderStr);
        response.setWWWAuthInfo(null);
        BsfResp bsfResp = BsfResp.parseResponse(response);
        assertNull(bsfResp.getServerHeader());
        assertNull(bsfResp.getAuthenticationInfoHeader());
        assertEquals(
                wwwAuthenticateHeader.getRealm(), bsfResp.getWwwAuthenticateHeader().getRealm());
        assertEquals(
                wwwAuthenticateHeader.getNonce(), bsfResp.getWwwAuthenticateHeader().getNonce());
        assertEquals(
                wwwAuthenticateHeader.getAlgorithm(),
                bsfResp.getWwwAuthenticateHeader().getAlgorithm());
        assertEquals(wwwAuthenticateHeader.getQop(), bsfResp.getWwwAuthenticateHeader().getQop());
        assertEquals(
                wwwAuthenticateHeader.getOpaque(), bsfResp.getWwwAuthenticateHeader().getOpaque());
    }
}
