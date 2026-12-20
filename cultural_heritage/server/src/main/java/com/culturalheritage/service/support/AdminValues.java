package com.culturalheritage.service.support;

import com.culturalheritage.exception.BusinessException;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;

/**
 * 管理端请求共用的边界值、标识、金额和时间转换。
 */
public final class AdminValues {
    public static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999999999.99");

    private AdminValues() {
    }

    public static String text(String value, int max) {
        if (value == null) {
            return null;
        }
        String result = value.strip();
        if (result.isEmpty()) {
            return null;
        }
        if (result.length() > max) {
            throw bad("输入内容超过长度限制");
        }
        return result;
    }

    public static String required(String value, int max) {
        String result = text(value, max);
        if (result == null) {
            throw bad("请填写必填项");
        }
        return result;
    }

    public static String email(String value) {
        if (value == null) {
            return null;
        }
        String result = value.strip().toLowerCase(Locale.ROOT);
        if (result.isEmpty()) {
            return null;
        }
        if (result.length() > 128 || !result.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw bad("邮箱格式不正确");
        }
        return result;
    }

    public static String phone(String value) {
        if (value == null) {
            return null;
        }
        String result = value.strip();
        if (result.isEmpty()) {
            return null;
        }
        if (result.length() > 20 || !result.matches("[0-9]{6,20}")) {
            throw bad("手机号格式不正确");
        }
        return result;
    }

    public static String password(String value) {
        if (value == null || value.length() < 8 || value.length() > 64
                || value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw bad("密码长度不符合要求");
        }
        return value;
    }

    public static long id(String raw, String label) {
        if (raw == null || raw.isBlank()) {
            throw bad("缺少" + label);
        }
        try {
            long value = Long.parseLong(raw.strip());
            if (value <= 0) {
                throw bad(label + "不合法");
            }
            return value;
        } catch (NumberFormatException exception) {
            throw bad(label + "不合法");
        }
    }

    public static List<Long> ids(List<String> raw, int maximum, boolean allowEmpty) {
        if (raw == null) {
            throw bad("缺少 ID 列表");
        }
        if (raw.size() > maximum || (!allowEmpty && raw.isEmpty())) {
            throw bad("ID 列表数量不合法");
        }
        LinkedHashSet<Long> ids = new LinkedHashSet<>();
        for (String item : raw) {
            ids.add(id(item, "ID"));
        }
        return new ArrayList<>(ids);
    }

    public static int page(Integer value) {
        int page = value == null ? 1 : value;
        if (page < 1) {
            throw bad("页码必须从 1 开始");
        }
        return page;
    }

    public static int pageSize(Integer value) {
        int size = value == null ? 10 : value;
        if (size < 1 || size > 100) {
            throw bad("每页条数必须在 1 到 100 之间");
        }
        return size;
    }

    public static int offset(int page, int pageSize) {
        long offset = (long) (page - 1) * pageSize;
        if (offset > Integer.MAX_VALUE) {
            throw bad("分页范围过大");
        }
        return (int) offset;
    }

    public static Integer optionalEnum(Integer value, int... allowed) {
        if (value == null) {
            return null;
        }
        for (int candidate : allowed) {
            if (value == candidate) {
                return value;
            }
        }
        throw bad("状态值不合法");
    }

    public static int requiredEnum(Integer value, int... allowed) {
        if (value == null) {
            throw bad("状态值不能为空");
        }
        return optionalEnum(value, allowed);
    }

    public static BigDecimal price(String value) {
        if (value == null || !value.matches("^(?!0+\\.00$)[0-9]{1,10}\\.[0-9]{2}$")) {
            throw bad("商品价格须大于 0 且整数部分最多 10 位");
        }
        BigDecimal result = new BigDecimal(value);
        if (result.compareTo(MAX_PRICE) > 0) {
            throw bad("商品价格超出范围");
        }
        return result;
    }

    public static String money(BigDecimal value) {
        return value == null ? null : value.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }

    public static LocalDateTime databaseTime(OffsetDateTime value) {
        return value == null ? null : value.atZoneSameInstant(ZONE).toLocalDateTime();
    }

    public static OffsetDateTime apiTime(LocalDateTime value) {
        return value == null ? null : value.atZone(ZONE).toOffsetDateTime();
    }

    public static LocalDate date(String value, String label) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.strip());
        } catch (DateTimeParseException exception) {
            throw bad(label + "格式不正确");
        }
    }

    public static BusinessException bad(String message) {
        return new BusinessException(HttpStatus.BAD_REQUEST, message);
    }

    public static BusinessException forbidden(String message) {
        return new BusinessException(HttpStatus.FORBIDDEN, message);
    }

    public static BusinessException notFound(String resource) {
        return new BusinessException(HttpStatus.NOT_FOUND, resource + "不存在");
    }

    public static BusinessException conflict(String message) {
        return new BusinessException(HttpStatus.CONFLICT, message);
    }
}
