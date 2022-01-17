package com.android.gbaservice.bootstrapping.xml;

/*
 * Represents parsed BSF response
 */
public class BsfRespXmlParserResult {
    private String mBtid;

    private String mKeyLifeTime;

    public BsfRespXmlParserResult() {
        super();
    }

    public BsfRespXmlParserResult(String btid, String keylifetime) {
        super();
        this.mBtid = btid;
        this.mKeyLifeTime = keylifetime;
    }

    public String getBtid() {
        return mBtid;
    }

    public void setBtid(String btid) {
        this.mBtid = btid;
    }

    public String getKeylifetime() {
        return mKeyLifeTime;
    }

    public void setKeylifetime(String keylifetime) {
        this.mKeyLifeTime = keylifetime;
    }
}
