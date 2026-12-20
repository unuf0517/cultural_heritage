package com.culturalheritage.auth;

/** 签发的登录端及受保护接口的角色要求。 */
public enum SessionArea {
    USER("user", 2, 3),
    ADMIN("admin", 1),
    MERCHANT("user", 3);

    private final String audience;
    private final int[] accountTypes;

    SessionArea(String audience, int... accountTypes) {
        this.audience = audience;
        this.accountTypes = accountTypes;
    }

    public String audience() {
        return audience;
    }

    public boolean allows(Integer accountType) {
        if (accountType == null) {
            return false;
        }
        for (int allowed : accountTypes) {
            if (allowed == accountType) {
                return true;
            }
        }
        return false;
    }
}
