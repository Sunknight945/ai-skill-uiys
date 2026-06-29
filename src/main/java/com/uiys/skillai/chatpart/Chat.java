package com.uiys.skillai.chatpart;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import net.coobird.thumbnailator.Thumbnails;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.content.Media;
import org.springframework.ai.ollama.api.OllamaChatOptions;
import org.springframework.util.MimeType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@RestController("Chat")
@RequestMapping("/chat")
@Slf4j
@Tag(
        name = "Chat Controller",
        description = "Chat 管理接口"
)
public class Chat {

    @Resource
    private ChatClient chatClient;


    @PostMapping("ask")
    public String ask(@RequestParam String message) {
        return chatClient.prompt(message).call().content();
    }


    @PostMapping("ask2")
    public String ask2(@RequestParam String message, HttpServletRequest request) {
        return chatClient.prompt(message).call().content();
    }

    @PostMapping("/ask3")
    public String ask3(@RequestParam("message") String message,
                       @RequestPart(value = "files", required = false) MultipartFile[] files,
                       HttpServletRequest request) throws IOException {

        // 1. 构建用户消息（文字部分）
        var userSpec = chatClient.prompt()
                .user(user -> user.text(message));
        // 2. 处理图片（如果有）
        if (files != null && files.length > 0) {
            List<Media> mediaList = new ArrayList<>();
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;
                byte[] bytes = compressImage(file);
                String mimeType = file.getContentType();
                if (mimeType == null) mimeType = "application/octet-stream"; // 防止空指针
                Media media = Media.builder()
                        .name(Objects.requireNonNull(file.getOriginalFilename()))
                        .mimeType(MimeType.valueOf(mimeType))
                        .data(bytes)
                        .build();
                mediaList.add(media);
            }
            userSpec = userSpec.user(user -> user.media(mediaList.toArray(new Media[0])));
        }
        // 3. 指定视觉模型（根据实际环境修改模型名）
        return userSpec
                .call()
                .content();
    }


    private byte[] compressImage(MultipartFile file) throws IOException {
        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
        Thumbnails.of(file.getInputStream())
                .size(512, 512) // 例如 512x512
                .outputQuality(0.8) // 80% 质量
                .toOutputStream(outputStream);
        return outputStream.toByteArray();
    }


    @PostMapping("/ask4")
    public String ask4(@RequestParam("message") String message,
                       @RequestPart(value = "files", required = false) MultipartFile[] files,
                       HttpServletRequest request) throws IOException {

        String sessionId = request.getSession().getId();  // 或其他会话标识逻辑

        // 1. 构建用户消息（文字部分）
        var userSpec = chatClient.prompt()
                .user(user -> user.text(message))
                .advisors(a -> a.param("chat_memory_conversation_id", sessionId).param("chat_memory_retrieve_size", 10));
        // 2. 处理图片（如果有）
        if (files != null && files.length > 0) {
            List<Media> mediaList = new ArrayList<>();
            for (MultipartFile file : files) {
                if (file.isEmpty()) continue;
                byte[] bytes = compressImage(file);
                String mimeType = file.getContentType();
                if (mimeType == null) mimeType = "application/octet-stream"; // 防止空指针
                Media media = Media.builder()
                        .name(Objects.requireNonNull(file.getOriginalFilename()))
                        .mimeType(MimeType.valueOf(mimeType))
                        .data(bytes)
                        .build();
                mediaList.add(media);
            }
            userSpec = userSpec.user(user -> user.media(mediaList.toArray(new Media[0])));
        }
        // 3. 指定视觉模型（根据实际环境修改模型名）
        return userSpec
                .call()
                .content();
    }


    public record Address(
            @JsonProperty("name") String name,
            @JsonProperty("phone") String phone,
            @JsonProperty("city") String city,
            @JsonProperty("address") String address,
            @JsonProperty("street") String street,
            @JsonProperty("detailAddress") String detailAddress,
            @JsonProperty("postalCode") String postalCode
    ) {

    }

    // 结构化输出
    @PostMapping("/ask5")
    public String ask5(@RequestParam("message") String message,
                       @RequestPart(value = "files", required = false) MultipartFile[] files,
                       HttpServletRequest request) throws IOException {

        String sessionId = request.getSession().getId();

        Address entity = chatClient.prompt()
                .system("""
                         你是一个地址信息提取专家。从用户输入中提取地址信息，严格返回以下 JSON 格式：
                         {"name":"姓名","phone":"电话","city":"城市","address":"区/街道","street":"街道","detailAddress":"详细地址","postalCode":"邮编"}
                         只返回 JSON，不要添加任何其他文字。
                        """)
                .user(message)
                .advisors(a -> a.param("chat_memory_conversation_id", sessionId)
                        .param("chat_memory_retrieve_size", 10))
                .options(OllamaChatOptions.builder()
                        .temperature(0.3)
                        .topP(0.9))
                // 限制输出长度，防止超时
                .call()
                .entity(Address.class);

        System.out.println("entity = " + entity);
        return entity != null ? entity.toString() : "解析失败";


    }

}
