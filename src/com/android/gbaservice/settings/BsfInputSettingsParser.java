package com.android.gbaservice.settings;

import android.content.Context;
import android.telephony.SubscriptionManager;
import android.telephony.TelephonyManager;

public class BsfInputSettingsParser {
    // GBA type which used for loading default settings provider in case null values
    private String mGbaType;


    public BsfInputSettingsParser(String strgbaType) {
        mGbaType = strgbaType;
    }

    public SettingsProviderImpl parseAndFillGbaParams(Context context, int subId, int appType) {
        SettingsDefaultValueProvider nullPsfiller =
                new SettingsDefaultValueProvider(this.mGbaType);

        String bsfFullDnsName = CarrierConfigProvider.getBsfFqdn(context, subId);
        if (bsfFullDnsName == null || bsfFullDnsName.isEmpty()) {
            bsfFullDnsName = nullPsfiller.generateBsfFullDnsName(context, appType, subId);
        }

        String requestUri = nullPsfiller.getDefaultReqUri();

        int iPort = CarrierConfigProvider.getBsfPort(context, subId);

        String strPdnType = "mobile_xcap";

        String schema = CarrierConfigProvider.bsfTransportType(context, subId);

        String userAgent = nullPsfiller.getDefaultUserAgentName();

        /**
         * Parameters are filled as per Carrier Configuration
         * Default values are filled if not defined in carrier configuration
         * RatPolicy is currently set to default value i.e., 0
         * RatPolicy will be removed as part of refactoring once QNS implements
         * Host, realm values are set as null. if null, calculated during Bootstrapping
         * isIsimOn and portNumInHost are hardcoded for now.
         */
        SettingsProviderImpl spi = getSettingsProviderImpl(bsfFullDnsName, requestUri, iPort,
                strPdnType, 0, null, null, schema, userAgent, true, false, appType);

        return spi;
    }

    private SettingsProviderImpl getSettingsProviderImpl(String bsfFullDnsName,
            String requestUri, int iport, String pdnType, int ratPolicy,
            String host, String realm, String schema, String userAgent, boolean isIsimOn,
            boolean portNumInHost, int appType) {
        IBsfParams bsfCoreDetails = new BsfParamsImpl();
        bsfCoreDetails.setBsfFullDnsName(bsfFullDnsName);
        bsfCoreDetails.setRequestUri(requestUri);
        bsfCoreDetails.setPort(iport);
        bsfCoreDetails.setHost(host);
        bsfCoreDetails.setRealm(realm);
        bsfCoreDetails.setSchema(schema);
        bsfCoreDetails.setUserName(null);  //will be filled latter using telephony support
        bsfCoreDetails.setPdnType(pdnType);
        bsfCoreDetails.setRatPolicy(ratPolicy);
        bsfCoreDetails.setIsimOn(isIsimOn);
        bsfCoreDetails.setIsPortNumInHost(portNumInHost);
        bsfCoreDetails.setAppType(appType);

        IUaParams userAgentDetails = new UaParamsImpl(userAgent,"Release 1");

        SettingsProviderImpl spi = new SettingsProviderImpl(bsfCoreDetails, userAgentDetails);
        return spi;
    }
}
