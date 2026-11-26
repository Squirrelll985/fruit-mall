package com.fruitmall.common;

/**
 * 全站常量。角色和订单状态用字符串落库，
 * 查日志时比 0/1/2 好认，代价是多占几个字节，这里认为值得。
 */
public final class Constants {

    private Constants() {
    }

    public static final String SESSION_USER = "loginUser";

    public static final String ROLE_CUSTOMER = "CUSTOMER";
    public static final String ROLE_MERCHANT = "MERCHANT";
    public static final String ROLE_ADMIN = "ADMIN";

    public static final String STATUS_PENDING_PAY = "PENDING_PAY";
    public static final String STATUS_PAID = "PAID";
    public static final String STATUS_SHIPPED = "SHIPPED";
    public static final String STATUS_FINISHED = "FINISHED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    /** 订单状态的中文名，页面上直接查这张表 */
    public static String statusText(String status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case STATUS_PENDING_PAY:
                return "待付款";
            case STATUS_PAID:
                return "待发货";
            case STATUS_SHIPPED:
                return "已发货";
            case STATUS_FINISHED:
                return "已完成";
            case STATUS_CANCELLED:
                return "已取消";
            default:
                return status;
        }
    }

    public static String roleText(String role) {
        if (role == null) {
            return "";
        }
        switch (role) {
            case ROLE_CUSTOMER:
                return "顾客";
            case ROLE_MERCHANT:
                return "商家";
            case ROLE_ADMIN:
                return "管理员";
            default:
                return role;
        }
    }
}
