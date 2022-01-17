package com.android.gbaservice.http;

import com.android.gbaservice.util.GbaLog;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import  java.security.NoSuchAlgorithmException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;

import java.security.cert.*;
import java.io.ByteArrayInputStream;
import java.security.KeyStoreException;

import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;

public class custTrustManager implements X509TrustManager {

    private static final String TAG = "GBA";

    static class LocalStoreX509TrustManager implements X509TrustManager {

        private X509TrustManager trustManager;
        private KeyStore local_ks;

        LocalStoreX509TrustManager(KeyStore localTrustStore) {
            try {
                GbaLog.i(TAG, "creating local Trust Stoere with KDDI cert");
                if (isExist() == false) {
                    try {
                        if (createLocalTrustStore() == false) {
                            GbaLog.i(TAG, "Creating Local Trust Manager failed");
                        }
                    } catch(Exception e) {
                        GbaLog.i(TAG, "Exception");
                    }
                } else {
                    GbaLog.i(TAG, "Local Trust Manager Exist");
                }

                TrustManagerFactory tmf = TrustManagerFactory
                        .getInstance(TrustManagerFactory.getDefaultAlgorithm());
                tmf.init(local_ks);

                trustManager = findX509TrustManager(tmf);
                if (trustManager == null) {
                    throw new IllegalStateException("Couldn't find X509TrustManager");
                }
                GbaLog.i(TAG, "Created Trust Stoere with KDDI cert");
            } catch (GeneralSecurityException e) {
                GbaLog.i(TAG, "Exception creating Trust Stoere with KDDI cert");
                throw new RuntimeException(e);
            }
        }

        public boolean isExist() {
            String filePath = "/data/data/com.android.gbaservice/gbaTrustStore.bks";
            File file = new File(filePath);
            if (file.exists() == false) {
                GbaLog.i(TAG, "Gba Trust store dose not exist");
                return false;
            }
            return true;
        }

        public boolean createLocalTrustStore() throws KeyStoreException,
                IOException, CertificateException, NoSuchAlgorithmException {
            String filePath = "/data/data/com.android.gbaservice/gbaTrustStore.bks";
            String passPhrase = "password";
            String alias = "bsf_kddi_gba_cert";
            File file = new File(filePath);
            KeyStore ks = KeyStore.getInstance(KeyStore.getDefaultType());

            if (file.exists() == false) {
                String certPath="/data/data/com.android.gbaservice/server.crt";
                File certFile = new File(certPath);
                if (certFile.exists() == true) {
                    file.createNewFile();
                    GbaLog.d(TAG, "Create GBA KeyStore " + file + "...");
                    InputStream in = null;
                    ByteArrayInputStream bais = null;
                    try {
                        in = new FileInputStream(certPath);
                        int size = in.available();

                        if (size == 0) {
                            GbaLog.i(TAG, "Empty certificate file");
                            return false;
                        }

                        byte value[] = new byte[size];
                        size = in.read(value);

                        bais = new ByteArrayInputStream(value);
                    } catch (IOException e) {
                        GbaLog.i(TAG, "InStream File not found");
                    } finally {
                        if (null != in) {
                            in.close();
                        }
                    }

                    if (bais == null) {
                        GbaLog.i(TAG, "Reading certificate file failed");
                        return false;
                    }

                    CertificateFactory certFact = CertificateFactory.getInstance("X.509");
                    X509Certificate cert = (X509Certificate) certFact.generateCertificate(bais);
                    bais.close();
                    OutputStream out = null;
                    try {
                        out = new FileOutputStream(file);
                        // Load the default Key Store
                        ks.load(null, null);
                        ks.store(out, passPhrase.toCharArray());
                        out.close();
                        try {
                            in = new FileInputStream(file);
                            ks.load(in, passPhrase.toCharArray());
                        } catch (IOException e) {
                            GbaLog.i(TAG, "InStream File not found");
                        } finally {
                            if (null != in) {
                                in.close();
                            }
                        }
                        ks.setCertificateEntry(alias, cert);
                        out = new FileOutputStream(file);
                        ks.store(out, passPhrase.toCharArray());
                        local_ks = ks;
                    } catch (FileNotFoundException e) {
                        GbaLog.i(TAG, "OutStream File not found");
                    } finally {
                        if (null != out) {
                            out.close();
                        }
                    }
                }else {
                    GbaLog.i(TAG, "Unable to Locate Certificate)");
                    return false;
                }
            } else {
                GbaLog.i(TAG, "GBA Trust Store already exist)");
            }
            return true;
        }

        @Override
        public void checkClientTrusted(X509Certificate[] chain, String authType)
            throws CertificateException {
            trustManager.checkClientTrusted(chain, authType);
        }

        @Override
        public void checkServerTrusted(X509Certificate[] chain, String authType)
                throws CertificateException {
            trustManager.checkServerTrusted(chain, authType);
        }

        @Override
        public X509Certificate[] getAcceptedIssuers() {
            return trustManager.getAcceptedIssuers();
        }
    }

    static X509TrustManager findX509TrustManager(TrustManagerFactory tmf) {
        TrustManager tms[] = tmf.getTrustManagers();
        for (int i = 0; i < tms.length; i++) {
            if (tms[i] instanceof X509TrustManager) {
                return (X509TrustManager) tms[i];
            }
        }

        return null;
    }

    private X509TrustManager defaultTrustManager;
    private X509TrustManager localTrustManager;

    private X509Certificate[] acceptedIssuers;

    public custTrustManager(KeyStore localKeyStore) {
        try {
            GbaLog.i(TAG, "CustTrustManager(keystore)");
            TrustManagerFactory tmf = TrustManagerFactory
                    .getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init((KeyStore) null);

            defaultTrustManager = findX509TrustManager(tmf);
            if (defaultTrustManager == null) {
                throw new IllegalStateException("Couldn't find X509TrustManager");
            }
            GbaLog.i(TAG, "found default Trust store)");

            localTrustManager = new LocalStoreX509TrustManager(localKeyStore);

            List<X509Certificate> allIssuers = new ArrayList<X509Certificate>();
            for (X509Certificate cert : defaultTrustManager.getAcceptedIssuers()) {
                allIssuers.add(cert);
            }
            for (X509Certificate cert : localTrustManager.getAcceptedIssuers()) {
                allIssuers.add(cert);
            }
            acceptedIssuers = allIssuers.toArray(new X509Certificate[allIssuers.size()]);
        } catch (GeneralSecurityException e) {
            throw new RuntimeException(e);
        }


    }

    public void checkClientTrusted(X509Certificate[] chain, String authType)
            throws CertificateException {
        try {
            GbaLog.i(TAG, "checkServerTrusted() with default trust manager...");
            localTrustManager.checkClientTrusted(chain, authType);
        } catch (CertificateException ce) {
        //GbaLog.i(TAG, "checkServerTrusted() with local trust manager...");
        //defaultTrustManager.checkClientTrusted(chain, authType);
        }
    }

    public void checkServerTrusted(X509Certificate[] chain, String authType)
            throws CertificateException {
        try {
            GbaLog.i(TAG, "checkServerTrusted() with default trust manager...");
            localTrustManager.checkServerTrusted(chain, authType);
        } catch (CertificateException ce) {
           // GbaLog.i(TAG, "checkServerTrusted() with local trust manager...");
           // defaultTrustManager.checkServerTrusted(chain, authType);
        }
    }

    public X509Certificate[] getAcceptedIssuers() {
        return acceptedIssuers;
    }
}
