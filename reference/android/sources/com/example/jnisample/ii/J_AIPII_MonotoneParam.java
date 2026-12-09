package com.example.jnisample.ii;

/* loaded from: classes.dex */
public class J_AIPII_MonotoneParam {
    private J_AIPII_CmyKey m_monotoneBalance = new J_AIPII_CmyKey();
    private int m_monotoneLevel;

    public int getMonotoneLevel() {
        return this.m_monotoneLevel;
    }

    public void setMonotoneLevel(int i) {
        this.m_monotoneLevel = i;
    }

    public J_AIPII_CmyKey getMonotoneBalance() {
        return this.m_monotoneBalance;
    }

    public int getMonotoneBalance(int i) {
        return this.m_monotoneBalance.getCmy(i);
    }

    public void setMonotoneBalance(J_AIPII_CmyKey j_AIPII_CmyKey) {
        this.m_monotoneBalance = j_AIPII_CmyKey;
    }
}
