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

package com.android.gbaservice.util;

/**
 * This class is used to return the hex String and byte array representation corresponding to the
 * input provided
 */
public class FastHex {

    private FastHex() {
        super();
    }

    /**
     * It returns hex string representation of byte array
     *
     * @param data byte array
     * @return hex string
     */
    public static String toStrUp(byte[] data) {

        final StringBuilder builder = new StringBuilder();

        for (byte dataByteI : data) {
            builder.append(String.format("%02x", dataByteI));
        }

        return builder.toString();
    }

    /**
     * It returns hex string representation of byte array
     *
     * @param data byte array
     * @return hex string
     */
    public static String toStrLo(byte[] data) {

        final StringBuilder builder = new StringBuilder();

        for (byte dataByteI : data) {
            builder.append(String.format("%02x", dataByteI));
        }

        return builder.toString();
    }

    /**
     * It return byte array for the corresponding hex string
     *
     * @param hexStr input hex string
     * @return byte array
     */
    public static byte[] toBytes(String hexStr) {

        int len = hexStr.length();
        byte[] data = new byte[len / 2];

        for (int i = 0; i < len; i += 2) {
            data[i / 2] = (byte) ((Character.digit(hexStr.charAt(i), 16) << 4)
                    + Character.digit(hexStr.charAt(i + 1), 16));
        }

        return data;
    }
}
