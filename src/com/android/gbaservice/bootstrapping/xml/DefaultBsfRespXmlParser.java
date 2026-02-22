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

package com.android.gbaservice.bootstrapping.xml;

import android.util.Log;

import com.android.gbaservice.util.GbaLog;
import com.android.gbaservice.util.LogTag;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;

import java.io.ByteArrayInputStream;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;

/**
 * This class is used to parse the XML response received from server
 */
public class DefaultBsfRespXmlParser implements IBsfRespXmlParser {
    private static final String TAG = LogTag.getTag(DefaultBsfRespXmlParser.class);
    private static final String ALL_NAMESPACES = "*";
    private static final String BOOTSTRAPPING_INFO_NODE = "BootstrappingInfo";
    private static final String BTID_NODE = "btid";
    private static final String LIFETIME_NODE = "lifetime";
    private DocumentBuilder mDocumentBuilder;

    public DefaultBsfRespXmlParser() {
        super();

        DocumentBuilderFactory documentBuilderFactory = DocumentBuilderFactory.newInstance();

        documentBuilderFactory.setNamespaceAware(true);

        try {
            mDocumentBuilder = documentBuilderFactory.newDocumentBuilder();
        } catch (ParserConfigurationException e) {
            e.printStackTrace();
            mDocumentBuilder = null;
        }
    }

    /**
     * BSF final success response parser
     */
    public BsfRespXmlParserResult parseXml(String xmlFromResponse) {
        if (mDocumentBuilder == null) {
            Log.e(TAG, "DocumentBuilder is null");
            return null;
        }

        final ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(
                xmlFromResponse.getBytes());

        Document document = null;

        try {
            document = mDocumentBuilder.parse(byteArrayInputStream);
        } catch (Throwable t) {
            GbaLog.e(TAG, "unexpected exception thrown" + t.getMessage());
        }

        if (document == null) {
            Log.e(TAG, "Parsing BootstrappingInfo XML is failed");
            return null;
        }

        final NodeList bootstrappingInfoNodeList = document.getElementsByTagNameNS(ALL_NAMESPACES,
                BOOTSTRAPPING_INFO_NODE);
        if (bootstrappingInfoNodeList == null || bootstrappingInfoNodeList.getLength() != 1) {
            Log.e(TAG, "Something wrong with parsing " + BOOTSTRAPPING_INFO_NODE + " node.");
            return null;
        }

        final BsfRespXmlParserResult result = new BsfRespXmlParserResult();
        final Node bootstrappingInfoNode = bootstrappingInfoNodeList.item(0);

        if (bootstrappingInfoNode.getNodeType() == Node.ELEMENT_NODE) {
            Element bootstrappingInfoElement = (Element) bootstrappingInfoNode;

            parseBtidNode(result, bootstrappingInfoElement);

            parseKeylifetimeNode(result, bootstrappingInfoElement);

        } else {
            Log.e(TAG, "Node type is " + bootstrappingInfoNode.getNodeType());
        }

        return result;
    }

    /**
     * It parses key lifetime node
     */
    private void parseKeylifetimeNode(final BsfRespXmlParserResult result,
            Element bootstrappingInfoElement) {

        final NodeList keylifetimeNodeList = bootstrappingInfoElement.getElementsByTagNameNS(
                ALL_NAMESPACES, LIFETIME_NODE);
        if (keylifetimeNodeList == null || keylifetimeNodeList.getLength() != 1) {
            result.setKeylifetime(null);

            Log.e(TAG, "Something wrong with parsing " + LIFETIME_NODE + " node.");
            return;
        }

        final Node keylifetimeNode = keylifetimeNodeList.item(0);
        if (keylifetimeNode == null) {
            result.setKeylifetime(null);

            Log.e(TAG, "Something wrong with parsing " + LIFETIME_NODE + " node.");
            return;
        }

        final String keylifetime = keylifetimeNode.getFirstChild().getNodeValue();

        result.setKeylifetime(keylifetime);
    }

    /**
     * It parses B-TID node
     */
    private void parseBtidNode(final BsfRespXmlParserResult result,
            Element bootstrappingInfoElement) {
        final NodeList btidNodeList = bootstrappingInfoElement.getElementsByTagNameNS(
                ALL_NAMESPACES, BTID_NODE);
        if (btidNodeList == null || btidNodeList.getLength() != 1) {
            result.setBtid(null);
            Log.e(TAG, "Something wrong with parsing " + BTID_NODE + " node.");
            return;
        }

        final Node btidNode = btidNodeList.item(0);
        if (btidNode == null) {
            result.setBtid(null);
            Log.e(TAG, "Something wrong with parsing " + BTID_NODE + " node.");
            return;
        }

        final String btid = btidNode.getFirstChild().getNodeValue();

        result.setBtid(btid);
    }

}
