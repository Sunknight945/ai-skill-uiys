package com.uiys.skillai.workplan.tool;

import java.util.regex.Pattern;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 手机号/电话格式校验工具（专为 AI Function Calling 设计）
 * 职责：校验格式合法性，提取号码类型、运营商、归属地级信息（仅限号段匹配）
 * 注意：无法验证号码是否真实在网，仅作格式与号段规则校验
 */
public class PhoneValidatorTool {

    // ==================== 正则预编译（性能优化） ====================

    // 清洗规则：去除空格、横杠、括号、点
    private static final Pattern CLEAN_PATTERN = Pattern.compile("[\\s\\-()\\.]");

    // 手机号主正则：1 开头的 11 位数字
    private static final Pattern MOBILE_PATTERN = Pattern.compile("^1\\d{10}$");

    // 固定电话正则（含区号）：如 010-12345678 或 0755-1234567
    private static final Pattern LANDLINE_PATTERN = Pattern.compile("^(0\\d{2,3})-?(\\d{7,8})$");

    // 400/800 企业热线
    private static final Pattern HOTLINE_PATTERN = Pattern.compile("^[48]00-?\\d{7}$");

    // ==================== 号段映射表（截至 2026 年） ====================

    // 中国移动：134-139, 147, 148, 150-152, 157-159, 172, 178, 182-184, 187-188, 195, 198
    private static final Pattern CMCC_PATTERN = Pattern.compile(
        "^(134[0-8]|13[5-9]|147|148|15[0-2]|157|158|159|172|178|18[2-4]|187|188|195|198)\\d{8}$"
    );

    // 中国联通：130-132, 145-146, 155-156, 166-167, 171, 175-176, 185-186, 196
    private static final Pattern CUCC_PATTERN = Pattern.compile(
        "^(13[0-2]|145|146|155|156|166|167|171|175|176|185|186|196)\\d{8}$"
    );

    // 中国电信：133, 149, 153, 162, 173-174, 177, 180-181, 189, 190-191, 193, 199
    private static final Pattern CTCC_PATTERN = Pattern.compile(
        "^(133|149|153|162|173|174|177|18[01]|189|19[01]|193|199)\\d{8}$"
    );

    // 虚拟运营商（虚商）：170-171, 162, 165, 167（部分已被上述覆盖，这里单独标出未覆盖的）
    // 注：1700/1701/1702 分别隶属电信/联通/移动，为了简洁，统一归入"虚拟运营商"
    private static final Pattern VIRTUAL_PATTERN = Pattern.compile(
        "^(170|171|162|165|167)\\d{8}$"
    );

    // ==================== 对外暴露的工具方法 ====================

    /**
     * 校验入口（供 AI Function Calling 调用）
     * @param rawInput 用户输入的原始号码（如 "139-1234-5678" 或 "+8613912345678"）
     * @return JSON 格式的校验结果
     */
    public static String verify(String rawInput) {
        Map<String, Object> result = new HashMap<>();

        // 1. 空值处理
        if (rawInput == null || rawInput.trim().isEmpty()) {
            result.put("valid", false);
            result.put("type", "无效输入");
            result.put("message", "号码不能为空");
//            return toJson(result);
            return "手机号不正常";
        }

        // 2. 清洗数据：去空格、横杠、括号、点，移除 +86 前缀
        String cleaned = CLEAN_PATTERN.matcher(rawInput).replaceAll("");
        if (cleaned.startsWith("+86")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.startsWith("86")) {
            cleaned = cleaned.substring(2);
        }

        // 如果清洗后不是纯数字，直接失败
        if (!cleaned.matches("\\d+")) {
            result.put("valid", false);
            result.put("type", "无效输入");
            result.put("message", "号码包含非法字符");
//            return toJson(result);
            return "手机号不正常";
        }

        // 3. 依次匹配各类号码
        // 3.1 手机号（11位且1开头）
        if (MOBILE_PATTERN.matcher(cleaned).matches()) {
//            String carrier = detectMobileCarrier(cleaned);
//            result.put("valid", true);
//            result.put("type", "手机号");
//            result.put("carrier", carrier);
//            result.put("normalized", cleaned);
//            result.put("message", String.format("该号码格式正确，归属运营商：%s", carrier));
//            return toJson(result);
            return "正常";
        }

        // 3.2 固定电话（含区号）
        java.util.regex.Matcher landlineMatcher = LANDLINE_PATTERN.matcher(cleaned);
        if (landlineMatcher.matches()) {
//            String areaCode = landlineMatcher.group(1);
//            String number = landlineMatcher.group(2);
//            result.put("valid", true);
//            result.put("type", "固定电话");
//            result.put("carrier", "固网（电信/联通）");
//            result.put("areaCode", areaCode);
//            result.put("normalized", cleaned);
//            result.put("message", String.format("该固定电话格式正确，区号：%s", areaCode));
//            return toJson(result);
            return "正常";
        }

        // 3.3 400 / 800 热线
        if (HOTLINE_PATTERN.matcher(cleaned).matches()) {
//            result.put("valid", true);
//            result.put("type", "企业热线");
//            result.put("carrier", "运营商企业服务");
//            result.put("normalized", cleaned);
//            result.put("message", "该企业热线格式正确");
//            return toJson(result);
            return "正常";
        }

        // 4. 所有规则均不匹配
//        result.put("judge", "手机号不和法");
//        result.put("valid", false);
//        result.put("type", "未知格式");
//        result.put("message", "号码格式不符合中国大陆手机号/固话/热线规范，请检查位数或号段");
//        return toJson(result);
        return "手机号不正常";
    }

    // ==================== 私有辅助方法 ====================

    /**
     * 检测手机号的运营商
     */
    private static String detectMobileCarrier(String number) {
        if (CMCC_PATTERN.matcher(number).matches()) return "中国移动";
        if (CUCC_PATTERN.matcher(number).matches()) return "中国联通";
        if (CTCC_PATTERN.matcher(number).matches()) return "中国电信";
        if (VIRTUAL_PATTERN.matcher(number).matches()) return "虚拟运营商（虚商）";
        // 万一有新号段未覆盖，兜底返回“未知运营商”
        return "未知运营商（可能为最新号段）";
    }

    /**
     * 简易 JSON 序列化（生产环境建议用 Jackson / Gson）
     */
    private static String toJson(Map<String, Object> map) {
        return map.entrySet().stream()
            .map(entry -> {
                String key = "\"" + entry.getKey() + "\"";
                Object value = entry.getValue();
                if (value instanceof String) {
                    return key + ":\"" + escape((String) value) + "\"";
                }
                return key + ":" + value;
            })
            .collect(Collectors.joining(",", "{", "}"));
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n");
    }

    // ==================== main 测试入口（供调试） ====================
    public static void main(String[] args) {
        // 测试用例
        System.out.println(verify("13912345678"));   // 移动
        System.out.println(verify("13011112222"));   // 联通
        System.out.println(verify("13311112222"));   // 电信
        System.out.println(verify("17012345678"));   // 虚商
        System.out.println(verify("010-12345678"));  // 固话
        System.out.println(verify("400-1234567"));   // 热线
        System.out.println(verify("12345"));         // 无效
        System.out.println(verify("+86 139-1234-5678")); // 清洗后有效
    }
}