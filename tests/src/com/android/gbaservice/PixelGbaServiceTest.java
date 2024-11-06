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

package com.android.gbaservice;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.after;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.RemoteException;
import android.telephony.IBootstrapAuthenticationCallback;
import android.telephony.TelephonyManager;
import android.telephony.gba.GbaAuthRequest;
import android.telephony.gba.IGbaService;

import androidx.test.core.app.ApplicationProvider;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

public class PixelGbaServiceTest {
    @Mock Context mContext;
    @Mock GbaAuthManagerImpl mGbaAuthManagerImpl;
    @Mock IBootstrapAuthenticationCallback mGbaCallback;
    @Mock Intent mIntent;
    @Mock IGbaParams mGbaParams;
    PixelGbaService mGbaService;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
        mContext = spy(ApplicationProvider.getApplicationContext());
        mGbaService = new FakePixelGbaService();
        when(mIntent.getAction()).thenReturn("android.telephony.gba.GbaService");
    }

    @Test
    public void testAuthenticationSuccess() throws RemoteException {
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        mGbaService.mGbaAuthManagerImpl = mGbaAuthManagerImpl;
        when(mGbaParams.getResponseCode()).thenReturn(200);
        when(mGbaParams.getKsNaf()).thenReturn("nafKey".getBytes());
        when(mGbaParams.getBTid()).thenReturn("transactionId");
        when(mGbaAuthManagerImpl.performGbaAuthentication(
                        anyInt(), anyInt(), anyInt(), anyString(), any(), eq(false)))
                .thenReturn(mGbaParams);
        Uri nafUrl = Uri.parse("3GPP-bootstrapping@naf.operator.com");
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_USIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onKeysAvailable(anyInt(), eq("nafKey".getBytes()), eq("transactionId"));
    }

    @Test
    public void testAuthenticationFailure() throws RemoteException {
        Uri nafUrl = Uri.parse("3GPP-bootstrapping-uicc@naf1.operator.com");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        mGbaService.mGbaAuthManagerImpl = mGbaAuthManagerImpl;
        when(mGbaAuthManagerImpl.performGbaAuthentication(
                        anyInt(), anyInt(), anyInt(), anyString(), any(), eq(false)))
                .thenReturn(null);
        GbaAuthRequest requestGba =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_USIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        true,
                        mGbaCallback);
        binder.authenticationRequest(requestGba);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_UNKNOWN));
    }

    @Test
    public void testAuthenticationFailureForUnsupportedGba() throws RemoteException {
        Uri nafUrl = Uri.parse("3GPP-bootstrapping-digest@naf.operator.com");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_ISIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        true,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(
                        anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_FEATURE_NOT_SUPPORTED));
    }

    @Test
    public void testAuthenticationFailureForWrongNafUrl() throws RemoteException {
        Uri nafUrl = Uri.parse("WRONG_NAF_FQDN@3gpp.org");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_USIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(
                        anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_INCORRECT_NAF_ID));
    }

    @Test
    public void testAuthenticationFailureForInvalidNafUrl() throws RemoteException {
        Uri nafUrl = Uri.parse("INVALID_NAF_FQDN3gpp.org");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_ISIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(
                        anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_INCORRECT_NAF_ID));
    }

    @Test
    public void testAuthenticationFailureForInvalidSecurityProtocol() throws RemoteException {
        Uri nafUrl = Uri.parse("3GPP-bootstrapping@naf.operator.com");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_ISIM,
                        nafUrl,
                        new byte[] {0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(
                        anyInt(),
                        eq(TelephonyManager.GBA_FAILURE_REASON_SECURITY_PROTOCOL_NOT_SUPPORTED));
    }

    @Test
    public void testAuthenticationFailureForInvalidAppType() throws RemoteException {
        Uri nafUrl = Uri.parse("3GPP-bootstrapping@naf.operator.com");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        0,
                        TelephonyManager.APPTYPE_UNKNOWN,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(
                        anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_FEATURE_NOT_SUPPORTED));
    }

    @Test
    public void testAuthenticationFailureForInvalidSubscriptionId() throws RemoteException {
        Uri nafUrl = Uri.parse("3GPP-bootstrapping@naf.operator.com");
        IGbaService.Stub binder = (IGbaService.Stub) mGbaService.onBind(mIntent);
        GbaAuthRequest request =
                new GbaAuthRequest(
                        -1,
                        TelephonyManager.APPTYPE_ISIM,
                        nafUrl,
                        new byte[] {0, 0, 0, 0, 0},
                        false,
                        mGbaCallback);
        binder.authenticationRequest(request);
        verify(mGbaCallback, after(300))
                .onAuthenticationFailure(anyInt(), eq(TelephonyManager.GBA_FAILURE_REASON_UNKNOWN));
    }

    private class FakePixelGbaService extends PixelGbaService {
        private FakePixelGbaService() {
            super();
        }

        @Override
        protected Context getContext() {
            return mContext;
        }
    }
}
