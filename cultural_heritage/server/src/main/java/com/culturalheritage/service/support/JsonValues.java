package com.culturalheritage.service.support;

import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 数据库 JSON 数组字段与接口字符串列表之间的转换。
 */
public final class JsonValues {
    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private JsonValues() {
    }

    public static String stringList(List<String> values) {
        if (values == null) {
            return null;
        }
        try {
            return MAPPER.writeValueAsString(values);
        } catch (Exception exception) {
            throw new IllegalStateException("无法保存字符串列表", exception);
        }
    }

    public static List<String> stringList(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return new ArrayList<>(Arrays.asList(MAPPER.readValue(value, String[].class)));
        } catch (Exception exception) {
            throw new IllegalStateException("数据库中的列表数据格式异常", exception);
        }
    }
}
