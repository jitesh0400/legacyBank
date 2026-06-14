package com.legacybank.util;

import java.util.HashMap;
import java.util.Map;

public class ResponseUtil {
    public static Map<String, Object> error(String message) {
        Map<String, Object> result = new HashMap<String, Object>();
        result.put("status", "ERROR");
        result.put("message", message);
        return result;
    }
}
