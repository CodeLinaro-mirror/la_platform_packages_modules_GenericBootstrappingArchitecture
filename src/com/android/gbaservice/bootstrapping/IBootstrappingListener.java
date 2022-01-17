package com.android.gbaservice.bootstrapping;

import com.android.gbaservice.NafSessKey;

public interface IBootstrappingListener {
    /*
     * key param - new key
     */
    void newKeyObtained(NafSessKey key);
}
