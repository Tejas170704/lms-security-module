
package com.Ims.security.dto;

import jakarta.validation.constraints.NotNull;

public class UserUnlockRequest {

    @NotNull
    private Boolean unlocked;

    public Boolean getUnlocked() {
        return unlocked;
    }

    public void setUnlocked(Boolean unlocked) {
        this.unlocked = unlocked;
    }
}
