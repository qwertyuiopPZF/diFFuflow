package com.diffuflow.context;

import java.io.Serializable;
import java.util.Map;

/**
 * 异步线程中丢失的 Web 用户信息，入队前写入 Redis，worker 再取出。
 */
public class UserContext implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userId;
    private String displayName;
    private boolean vip;
    private Map<String, String> extra;

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public boolean isVip() {
        return vip;
    }

    public void setVip(boolean vip) {
        this.vip = vip;
    }

    public Map<String, String> getExtra() {
        return extra;
    }

    public void setExtra(Map<String, String> extra) {
        this.extra = extra;
    }
}
