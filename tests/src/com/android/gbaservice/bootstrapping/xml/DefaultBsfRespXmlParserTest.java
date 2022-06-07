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

package com.android.gbaservice.bootstrapping.xml;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class DefaultBsfRespXmlParserTest {

    IBsfRespXmlParser mDefaultBsfRespXmlParser = new DefaultBsfRespXmlParser();

    @Test
    public void testParseXml() {
        String validXml =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><BootstrappingInfo "
                    + "xmlns=\"uri:3gpp-gba\"><btid>OFb1giqQGtDDdYwTtNbnGA==@bsf.nokia"
                    + ".com</btid><lifetime>2022-01-28T04:23:14Z</lifetime></BootstrappingInfo>";
        String validBtid = "OFb1giqQGtDDdYwTtNbnGA==@bsf.nokia.com";
        String validLifeTime = "2022-01-28T04:23:14Z";
        BsfRespXmlParserResult response = mDefaultBsfRespXmlParser.parseXml(validXml);
        assertEquals(validBtid, response.getBtid());
        assertEquals(validLifeTime, response.getKeylifetime());
    }

    @Test
    public void testParseXmlWithoutBtidNode() {
        String invalidXml =
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?><BootstrappingInfo "
                        + "xmlns=\"uri:3gpp-gba\"></BootstrappingInfo>";
        BsfRespXmlParserResult response = mDefaultBsfRespXmlParser.parseXml(invalidXml);
        assertNull(response.getBtid());
        assertNull(response.getKeylifetime());
    }

    @Test
    public void testParseXmlWithoutBootstrappingInfoNode() {
        String invalidXml = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>";
        BsfRespXmlParserResult response = mDefaultBsfRespXmlParser.parseXml(invalidXml);
        assertNull(response);
    }
}
