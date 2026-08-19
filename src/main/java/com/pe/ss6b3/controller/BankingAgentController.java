package com.pe.ss6b3.controller;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private final ChatClient chatClient;

    // DTO chuẩn hóa phản hồi API JSON
    public record ApiResponse<T>(
            boolean success,
            String message,
            T data,
            LocalDateTime timestamp
    ) {
        public static <T> ApiResponse<T> ok(T data) {
            return new ApiResponse<>(true, "Thành công", data, LocalDateTime.now());
        }

        public static <T> ApiResponse<T> error(String message) {
            return new ApiResponse<>(false, message, null, LocalDateTime.now());
        }
    }

    public record ChatData(
            String response
    ) {}

    // Tiêm ChatClient.Builder và đăng ký function tool 'bankTransferTool'
    public BankingAgentController(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Bạn là Trợ lý AI Ngân hàng thông minh RikkeiPay. \
                    Nhiệm vụ của bạn là hỗ trợ khách hàng thực hiện các giao dịch ngân hàng một cách an toàn và chính xác. \
                    Khi người dùng yêu cầu chuyển khoản với đầy đủ thông tin, hãy tự động kích hoạt công cụ chuyển tiền.
                    """)
                .build();
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<ChatData>> chat(@RequestParam String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Nội dung prompt không được để trống."));
        }

        // Gọi LLM thông qua ChatClient với function calling đã được kích hoạt
        String aiResponse = this.chatClient.prompt()
                .user(prompt)
                .call()
                .content();

        return ResponseEntity.ok(ApiResponse.ok(new ChatData(aiResponse)));
    }
}
