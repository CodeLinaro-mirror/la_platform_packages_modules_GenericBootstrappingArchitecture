package com.android.gbaservice.settings;

public interface ISettingsProvider {
    IBsfParams getBsfSettings();
    IUaParams getUserAgentSettings();
}
