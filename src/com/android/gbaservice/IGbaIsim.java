package com.android.gbaservice;

import android.os.Bundle;

public interface IGbaIsim {
    // ImsIsimConstants#KEY_GBA_AUTS
    public static final String KEY_GBA_AUTS = "auts";
    // ImsIsimConstants#KEY_GBA_RES
    public static final String KEY_GBA_RES = "res";

    /**
     * Returns home domain name from ISIM.
     */
    public String getDomain();

    /**
     * Returns IMPI (IMS Private User Identity) from ISIM.
     */
    public String getImpi();

    /**
     * Returns IMPU (IMS Public User Identity) list from ISIM.
     */
    public String[] getImpu();

    // GBA {
    /**
     * Returns random value for GBA.
     */
    public byte[] getRand();

    /**
     * Returns the transaction id for GBA.
     */
    public String getBTid();

    /**
     * Returns the lifetime of key for GBA.
     */
    public String getKeyLifetime();

    /**
     * Checks if ISIM application is present or not.
     */
    public boolean isIsimPresent();

    /**
     * Checks if GBA is supported in ISIM.
     */
    public boolean isGbaSupported();

    /**
     * Stores bootstrapping parameters for GBA.
     *
     * @param rand Random value for GBA
     * @param btid Bootstrapping transaction id
     * @param keyLifetime Lifetime of authentication key
     */
    public void setGbaBootstrappingParameters(byte[] rand, String btid, String keyLifetime);

    /**
     * Calculates bootstrapping response for GBA.
     *
     * @param rand Random value for authentication
     * @param autn Authentication token
     * @return Bundle object
     *        key : auts / res, value : byte[] / byte[]
     */
    public Bundle getGbaBootstrappingResponse(byte[] rand, byte[] autn);

    /**
     * Returns NAF external key using the given NAF id.
     *
     * @param nafId NAF identifier
     */
    public byte[] getNafExternalKey(byte[] nafId);
    // }
}
