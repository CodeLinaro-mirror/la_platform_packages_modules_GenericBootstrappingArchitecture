package com.android.gbaservice.bootstrapping.xml;

import java.io.IOException;

public interface IBsfRespXmlParser {
    BsfRespXmlParserResult parseXml(String xmlFromResponse);
}
