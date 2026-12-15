package com.yoao.boot.web;

import com.yoao.boot.auth.CurrentLoginUser;
import com.yoao.boot.auth.CurrentUserUtils;

public abstract class BaseController {

    protected CurrentLoginUser getCurrentUser() {
        return CurrentUserUtils.currentUser();
    }

    protected CurrentLoginUser getCurrentUserOrNull() {
        return CurrentUserUtils.currentUserOrNull();
    }

    protected CurrentLoginUser getCurrentAdminUser() {
        return CurrentUserUtils.currentAdminUser();
    }

    protected CurrentLoginUser getCurrentMobileUser() {
        return CurrentUserUtils.currentMobileUser();
    }

    protected Long getCurrentUserId() {
        return CurrentUserUtils.currentUserId();
    }

    protected Long getCurrentAdminUserId() {
        return CurrentUserUtils.currentAdminUserId();
    }

    protected Long getCurrentMobileUserId() {
        return CurrentUserUtils.currentMobileUserId();
    }

    protected Long getCurrentCustomerId() {
        return getCurrentMobileUser().getCustomerId();
    }

    protected String getCurrentCustomerCode() {
        return getCurrentMobileUser().getCustomerCode();
    }

    protected Long getCurrentCustomerSubscribeId() {
        return getCurrentMobileUser().getCustomerSubscribeId();
    }

    protected String getCurrentCustomerSubscribeCode() {
        return getCurrentMobileUser().getCustomerSubscribeCode();
    }
}
