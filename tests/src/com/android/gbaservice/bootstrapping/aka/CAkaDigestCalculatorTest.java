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

package com.android.gbaservice.bootstrapping.aka;

import static org.junit.Assert.assertEquals;

import com.android.gbaservice.bootstrapping.DefaultNonceCoder;
import com.android.gbaservice.bootstrapping.INonceCoder;
import com.android.gbaservice.bootstrapping.wrappers.CNonce;
import com.android.gbaservice.bootstrapping.wrappers.Nc;
import com.android.gbaservice.bootstrapping.wrappers.Nonce;

import org.junit.Test;

import java.security.NoSuchAlgorithmException;

public class CAkaDigestCalculatorTest {
    String mNonceStr = "OFb1giqQGtDDdYwTtNbnGDlcxJtqegAAdk2DQzRrXqA=";
    INonceCoder mNonceCoder = new DefaultNonceCoder();
    Nonce mNonce = mNonceCoder.decodeNonceString(mNonceStr);
    CAkaDigestCalculator mCAkaDigestCalculator = new CAkaDigestCalculator();

    @Test
    public void testCalculateRequestDigest() throws NoSuchAlgorithmException {
        AkaDigestCalculationContext akaDigestCalculationContext = new AkaDigestCalculationContext(
                Qop.parseServerQop("auth-int"), Algorithm.parseServerAlgorithm("AKAv1-MD5"),
                new Username("405861@ims.mnc861.mcc405.3gppnetwork.org"),
                "bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", "e642cdca02386662", mNonce,
                CNonce.create("266b078866a32f244c97e42a501c38bc"), Nc.create("00000001"),
                HttpMethod.GET, "/", "");
        String calculateRequestDigest = mCAkaDigestCalculator.calculateRequestDigest(
                akaDigestCalculationContext);
        assertEquals("9c4eef0c282fe2ce90330f5a9beb2d5b", calculateRequestDigest);
    }

    @Test
    public void testCalculateRequestDigestWithInvalidQop() throws NoSuchAlgorithmException {
        AkaDigestCalculationContext akaDigestCalculationContext = new AkaDigestCalculationContext(
                Qop.parseServerQop(""), Algorithm.parseServerAlgorithm("AKAv1-MD5"),
                new Username("405861@ims.mnc861.mcc405.3gppnetwork.org"),
                "bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", "e642cdca02386662", mNonce,
                CNonce.create("266b078866a32f244c97e42a501c38bc"), Nc.create("00000001"),
                HttpMethod.GET, "/", "");
        String calculateRequestDigest = mCAkaDigestCalculator.calculateRequestDigest(
                akaDigestCalculationContext);
        assertEquals("8ab16b82d5bfffe624f108d5b7e93d41", calculateRequestDigest);
    }

    @Test
    public void testCalculateRequestDigestWithMD5SessAlgorithm() throws NoSuchAlgorithmException {
        AkaDigestCalculationContext akaDigestCalculationContext = new AkaDigestCalculationContext(
                Qop.parseServerQop(""), Algorithm.parseServerAlgorithm("MD5-sess"),
                new Username("405861@ims.mnc861.mcc405.3gppnetwork.org"),
                "bsf.ims.mnc861.mcc405.pub.3gppnetwork.org", "e642cdca02386662", mNonce,
                CNonce.create("266b078866a32f244c97e42a501c38bc"), Nc.create("00000001"),
                HttpMethod.GET, "/", "");
        String calculateRequestDigest = mCAkaDigestCalculator.calculateRequestDigest(
                akaDigestCalculationContext);
        assertEquals("2cb5d7f943c91de622fd8eefc8ce0c5a", calculateRequestDigest);
    }

    @Test
    public void testRemQuotes() {
        String testString = "\"bsf.test.3gpp.com\"";
        String remQuotes = mCAkaDigestCalculator.remQuotes(testString);
        assertEquals("bsf.test.3gpp.com", remQuotes);
    }
}
