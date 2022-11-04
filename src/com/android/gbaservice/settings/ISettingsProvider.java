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

package com.android.gbaservice.settings;

/**
 * Interface for Settings Provider
 */
public interface ISettingsProvider {
    /**
     * It gives access to the stored GBA parameters such as requestUri, port, PDN, Schema, UserAgent
     * etc.
     *
     * @return BsfParams data
     */
    IBsfParams getBsfSettings();

    /**
     * It gives access to UserAgent and UserAgent_version information
     *
     * @return UserAgent data
     */
    IUaParams getUserAgentSettings();
}
