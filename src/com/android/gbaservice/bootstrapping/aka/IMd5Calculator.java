package com.android.gbaservice.bootstrapping.aka;

public interface IMd5Calculator {
    Md5Result calculate(String dataStr);
    Md5Result calculate(byte[] data);
}
