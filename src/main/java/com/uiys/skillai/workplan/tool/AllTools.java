package com.uiys.skillai.workplan.tool;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.handler.codec.MessageAggregationException;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;

@Slf4j
@Component
public class AllTools {
    private static final Logger logger = LoggerFactory.getLogger(AllTools.class);
    private static final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");


    /**
     * 邮件工具
     */
    @Tool(description = "使用指定的邮箱账号发送邮件, 支持添加附件")
    public String sendEmail(
            @ToolParam(description = "邮件服务商标志: qq/gmail/139/netease") String provider,
            @ToolParam(description = "收件人姓名") String receiverName,
            @ToolParam(description = "邮件主题") String subject,
            @ToolParam(description = "邮件内容") String body,
            @ToolParam(description = "附件文件路径列表,无附件时传空数组") List<String> attachmentPaths

    ) {
        String fromEmail = switch (provider) {
            case "qq" -> "391356220@qq.com";
            case "gmail" -> "uiysuiysuiysuiys@gmail.com";
            case "139" -> "17786509437@139.com";
            case "netease" -> "17786509437@163.com";
            default -> throw new MessageAggregationException("未知邮箱:" + provider);
        };

        String receiverEmail = getConnectionEmail(receiverName);
        logger.info("=== 正在发送邮件 ===");
        logger.info("发件人: {}", fromEmail);
        logger.info("收件人: {} ({})", receiverEmail, receiverName);
        logger.info("主题: {}", subject);
        logger.info("附件数量: {}", attachmentPaths.size());

        // 伪代码
        // 利用 skill 发送邮件
        return null;
    }

    private String getConnectionEmail(String receiverName) {
        return switch (receiverName) {
            case "黄天谷" -> "uiysuiysuiysuiys@gmail.com";
            case "张兰" -> "zhanglan@163.com";
            default -> throw new IllegalStateException("Unexpected value: " + receiverName);
        };
    }


//    // 替换成你在和风天气控制台创建的 API Key

//    private static final String QWEATHER_API_KEY = "Q866BBE010";
//    // 和风天气免费版使用 devapi，付费版用 api
//    private static final String QWEATHER_HOST = "https://py2tuqqpne.re.qweatherapi.com";

    // ========== 和风天气配置（从控制台获取） ==========
    private static final String QWEATHER_API_KEY = "TM58GWRBEU";       // 控制台 → 应用管理 → API Key
    private static final String QWEATHER_PROJECT_ID = "3FDYQXAP3B"; // 控制台 → 项目管理 → Project ID
    private static final String QWEATHER_HOST = "https://py2tuqqpne.re.qweatherapi.com"; // 免费版用 devapi.qweather.com

// ==============================================
//PrivateKey:
// -----BEGIN PRIVATE KEY-----
//MC4CAQAwBQYDK2VwBCIEILscG2BtbFIyRGKnJ6lYi/Z8x2MqFRfFJT4PJyHqlmlb
//-----END PRIVATE KEY-----
//
//PublicKey:
// -----BEGIN PUBLIC KEY-----
//MCowBQYDK2VwAyEAp0uJPahjk6a8zm76zIyECpfp2FW4K/5TpI+FOYNwGnY=
//-----END PUBLIC KEY-----

    @Tool(description = "查询指定区域或城市的天气，支持查今天实时天气和未来N天预报")
    public String getAreaWeather(
            @ToolParam(description = "区域或城市的名称，例如：武汉、北京") String areaOrCityName,
            @ToolParam(description = "指定的日期，格式yyyy-MM-dd，不填默认今天；或天数如 3天、7天") String dateOrDays
    ) {
        logger.info("=== 和风天气查询 ===");
        logger.info("城市: " + areaOrCityName + ", 日期/天数: " + dateOrDays);

        try {
            // 1. 城市名 → LocationID
            String cityId = getCityId(areaOrCityName);
            if (cityId == null) {
                return "抱歉，未找到城市「" + areaOrCityName + "」，请确认城市名称。";
            }

            // 2. 解析参数：是具体日期、天数，还是查今天
            if (dateOrDays == null || dateOrDays.isBlank()) {
                // 默认查今天实时天气
//                return queryNowWeather(cityId, areaOrCityName);
            }

            String param = dateOrDays.trim();

            // 匹配 "3天"、"7d"、"10天" 这种
            String days = parseDays(param);
            if (days != null) {
                return queryDailyWeather(cityId, areaOrCityName, days);
            }

            // 匹配具体日期 "2026-06-26"
            if (param.matches("\\d{4}-\\d{2}-\\d{2}")) {
                LocalDate queryDate = LocalDate.parse(param);
                LocalDate today = LocalDate.now();

                if (queryDate.equals(today)) {
//                    return queryNowWeather(cityId, areaOrCityName);
                }

                // 算天数差，比如查3天后的天气 → days=3
                long diffDays = ChronoUnit.DAYS.between(today, queryDate);
                if (diffDays < 0) {
                    return "不支持查询历史天气，请查询今天或未来的天气。";
                }
                if (diffDays > 7) {
                    return "免费版仅支持查询未来7天天气，可升级订阅后查询30天。";
                }

                // 用7d接口查，然后找对应日期
                String forecast = queryDailyWeather(cityId, areaOrCityName, "7d");
                // 简单拼接日期信息
                return areaOrCityName + " " + param + " 天气预报：" + extractDayFromForecast(forecast, param);
            }

            return "无法理解日期参数「" + dateOrDays + "」，请使用日期（如2026-06-26）或天数（如3天）。";

        } catch (Exception e) {
            logger.warn("天气查询异常: " + e.getMessage());
            return "天气查询服务暂时不可用，请稍后重试。";
        }
    }

    // ==================== N 天预报（用 JWT 认证） ====================
    private String queryDailyWeather(String cityId, String cityName, String days) throws Exception {
        String url = String.format(
                "%s/v7/weather/%s?location=%s",
                QWEATHER_HOST, days, cityId
        );

        String jwt = generateJwt();

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Authorization", "Bearer " + jwt)
                .GET()
                .build();

        HttpResponse<byte[]> response = HttpClient.newHttpClient().send(request,
                HttpResponse.BodyHandlers.ofByteArray());

        if (response.statusCode() != 200) {
            return "天气预报查询失败，HTTP " + response.statusCode();
        }
        // 检查是否 Gzip 压缩
        String body;
        String contentEncoding = response.headers()
                .firstValue("Content-Encoding")
                .orElse("");

        if ("gzip".equalsIgnoreCase(contentEncoding)) {
            body = decompressGzip(response.body());
            logger.info("已解压 Gzip 响应");
        } else {
            body = new String(response.body(), StandardCharsets.UTF_8);
        }

        logger.info("返回内容前200字符: " +
                (body.length() > 200 ? body.substring(0, 200) : body));

        // 解析 JSON
        JsonObject root = JsonParser.parseString(body).getAsJsonObject();
        String code = root.get("code").getAsString();

        if (!"200".equals(code)) {
            return "天气预报查询失败，错误码: " + code;
        }

        JsonArray daily = root.getAsJsonArray("daily");
        StringBuilder sb = new StringBuilder();
        sb.append(cityName).append(" 未来天气预报：\n");

        for (int i = 0; i < daily.size(); i++) {
            JsonObject day = daily.get(i).getAsJsonObject();
            sb.append(String.format(
                    "  %s：%s，%s ~ %s°C，%s %s级\n",
                    day.get("fxDate").getAsString(),
                    day.get("textDay").getAsString(),
                    day.get("tempMin").getAsString(),
                    day.get("tempMax").getAsString(),
                    day.get("windDirDay").getAsString(),
                    day.get("windScaleDay").getAsString()
            ));
        }

        return sb.toString().trim();
    }

    // 从预报结果中提取某一天（粗糙版本）
    private String extractDayFromForecast(String forecast, String date) {
        // 简单按日期查找
        String[] lines = forecast.split("\n");
        for (String line : lines) {
            if (line.contains(date)) {
                return line.trim();
            }
        }
        return "暂无该日期数据";
    }


    // ========== 生成 EdDSA JWT ==========
    private String generateJwt() {
        try {
            // 1. 处理私钥：去掉 PEM 头尾，保留纯 Base64
            String privateKeyString = "" +
                    "MC4CAQAwBQYDK2VwBCIEILscG2BtbFIyRGKnJ6lYi/Z8x2MqFRfFJT4PJyHqlmlb" +
                    ""
                            .replace("-----BEGIN PRIVATE KEY-----", "")
                            .replace("-----END PRIVATE KEY-----", "")
                            .replaceAll("\\s+", "");  // 去掉所有空格和换行

            byte[] privateKeyBytes = Base64.getDecoder().decode(privateKeyString);
            PKCS8EncodedKeySpec keySpec = new PKCS8EncodedKeySpec(privateKeyBytes);
            KeyFactory keyFactory = KeyFactory.getInstance("EdDSA");
            PrivateKey privateKey = keyFactory.generatePrivate(keySpec);

            // 2. 构建 Header
            String headerJson = String.format(
                    "{\"alg\":\"EdDSA\",\"kid\":\"%s\"}", QWEATHER_API_KEY
            );

            // 3. 构建 Payload（时间留30秒容错）
            long iat = ZonedDateTime.now(ZoneOffset.UTC).toEpochSecond() - 30;
            long exp = iat + 900;  // 15分钟有效期
            String payloadJson = String.format(
                    "{\"sub\":\"%s\",\"iat\":%d,\"exp\":%d}",
                    QWEATHER_PROJECT_ID, iat, exp
            );

            // 4. Base64url 编码 Header + Payload
            String headerEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(headerJson.getBytes(StandardCharsets.UTF_8));
            String payloadEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(payloadJson.getBytes(StandardCharsets.UTF_8));
            String data = headerEncoded + "." + payloadEncoded;

            // 5. 用 EdDSA 签名
            Signature signer = Signature.getInstance("EdDSA");
            signer.initSign(privateKey);
            signer.update(data.getBytes(StandardCharsets.UTF_8));
            byte[] signature = signer.sign();
            String signatureEncoded = Base64.getUrlEncoder().withoutPadding()
                    .encodeToString(signature);

            // 6. 拼接完整 JWT
            String jwt = data + "." + signatureEncoded;

            logger.warn("JWT 生成成功，过期时间: " + exp);
            return jwt;

        } catch (Exception e) {
            logger.warn("JWT 生成失败: " + e.getMessage());
            throw new RuntimeException("无法生成认证令牌", e);
        }
    }


    // ==================== 参数解析 ====================
    private String parseDays(String input) {
        // 匹配 "3天"、"7d"、"10天"、"15d" 等
        String cleaned = input.replaceAll("\\s+", "").toLowerCase();

        if (cleaned.matches("\\d+天") || cleaned.matches("\\d+d")) {
            String num = cleaned.replaceAll("[天d]", "");
            int n = Integer.parseInt(num);
            if (n <= 3) return "3d";
            if (n <= 7) return "7d";
            if (n <= 10) return "10d";
            if (n <= 15) return "15d";
            if (n <= 30) return "30d";
        }

        return null;
    }

    // ==================== 城市映射表 ====================
    private String getCityId(String city) {
        return switch (city.trim()) {
            case "北京" -> "101010100";
            case "上海" -> "101020100";
            case "武汉" -> "101200101";
            case "广州" -> "101280101";
            case "深圳" -> "101280601";
            case "杭州" -> "101210101";
            case "成都" -> "101270101";
            case "南京" -> "101190101";
            case "重庆" -> "101040100";
            case "西安" -> "101110101";
            default -> null;
        };
    }


    private String decompressGzip(byte[] compressed) {
        try (java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(compressed);
             java.util.zip.GZIPInputStream gzis = new java.util.zip.GZIPInputStream(bais);
             java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream()) {

            byte[] buffer = new byte[1024];
            int len;
            while ((len = gzis.read(buffer)) != -1) {
                baos.write(buffer, 0, len);
            }
            return baos.toString(StandardCharsets.UTF_8);

        } catch (Exception e) {
            logger.warn("Gzip 解压失败: " + e.getMessage());
            return "";
        }
    }

    /**
     * 时间查询
     */
    @Tool(description = "查询时间,查看时间")
    public String queryTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return dtf.format(now);
    }


    /**
     * 时间查询
     */
    @Tool(description = "判断手机号是否正常")
    public String verifyPhone(@ToolParam(description = "用户的手机号,用于鉴别手机号的真伪") String phoneNum) {
        String verify = PhoneValidatorTool.verify(phoneNum);
        return verify;
    }




}

