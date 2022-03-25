package com.android.gbaservice.settings;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.telephony.CarrierConfigManager;
import android.os.PersistableBundle;

import androidx.test.core.app.ApplicationProvider;

import com.android.gbaservice.settings.CarrierConfigProvider;
import com.android.gbaservice.util.LogTag;

import java.io.File;
import java.io.IOException;
import java.util.Arrays;

import org.junit.After;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.junit.runners.JUnit4;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(JUnit4.class)
public class CarrierConfigProviderTest{
    private static final String TAG = LogTag.getTag(CarrierConfigProviderTest.class);
    @Mock private Context mContext;
    @Mock private CarrierConfigManager mConfigManager;
    private PersistableBundle mBundle;
    private static int DUMMY_BSF_PORT = 80;
    private static String DUMMY_BSF_SERVER_FQDN_STRING = "";
    private static String DUMMY_BSF_TRANSPORT_TYPE_INT = "http";
    private static int DUMMY_GBA_MODE_INT = 1;

    @Before
    public void setup() throws IOException {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        when(mContext.getSystemService(CarrierConfigManager.class)).thenReturn(mConfigManager);
        mBundle = new PersistableBundle();
        when(mConfigManager.getConfigForSubId(anyInt())).thenReturn(null);
    }

    @Test
    public void testBsfPort() {
        int bsfPort = CarrierConfigProvider.getBsfPort(mContext, 1);
        Assert.assertEquals(DUMMY_BSF_PORT, bsfPort);
    }

    @Test
    public void testBsfFqdn() {
        String bsfFqdn = CarrierConfigProvider.getBsfFqdn(mContext, 1);
        Assert.assertEquals(DUMMY_BSF_SERVER_FQDN_STRING, bsfFqdn);
    }

    @Test
    public void testTransportType() {
        String transportType = CarrierConfigProvider.bsfTransportType(mContext, 1);
        Assert.assertEquals(DUMMY_BSF_TRANSPORT_TYPE_INT, transportType);
    }

    @Test
    public void testGbaMode() {
        int gbaMode = CarrierConfigProvider.getGBAMode(mContext, 1);
        Assert.assertEquals(DUMMY_GBA_MODE_INT, gbaMode);
    }
}
