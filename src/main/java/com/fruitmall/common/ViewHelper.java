package com.fruitmall.common;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * 给 Thymeleaf 用的格式化工具，模板里写 ${@vh.money(p.price)}。
 * 放成 bean 而不是在模板里拼表达式，改格式只改一处。
 */
@Component("vh")
public class ViewHelper {

    private static final DateTimeFormatter FULL = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SHORT = DateTimeFormatter.ofPattern("MM-dd HH:mm");
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public String money(BigDecimal value) {
        if (value == null) {
            return "0.00";
        }
        return value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public String time(LocalDateTime time) {
        return time == null ? "" : time.format(FULL);
    }

    public String shortTime(LocalDateTime time) {
        return time == null ? "" : time.format(SHORT);
    }

    public String date(LocalDateTime time) {
        return time == null ? "" : time.format(DATE);
    }

    public String statusText(String status) {
        return Constants.statusText(status);
    }

    public String roleText(String role) {
        return Constants.roleText(role);
    }

    /** 商品名过长时截断，列表页用 */
    public String ellipsis(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, max) + "…";
    }
}
