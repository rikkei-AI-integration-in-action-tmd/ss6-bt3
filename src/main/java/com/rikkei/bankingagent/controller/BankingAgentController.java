package com.rikkei.bankingagent.controller;

import com.rikkei.bankingagent.dto.ApiResponse;
import com.rikkei.bankingagent.dto.ChatRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/agent")
public class BankingAgentController {

    private static final Logger log = LoggerFactory.getLogger(BankingAgentController.class);
    private final ChatClient chatClient;

    public BankingAgentController(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @GetMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chatWithAgentGet(@RequestParam("prompt") String prompt) {
        return processChat(prompt);
    }

    @PostMapping("/chat")
    public ResponseEntity<ApiResponse<String>> chatWithAgentPost(@RequestBody ChatRequest request) {
        String prompt = (request != null && request.prompt() != null) ? request.prompt() : "";
        return processChat(prompt);
    }

    private ResponseEntity<ApiResponse<String>> processChat(String prompt) {
        if (prompt == null || prompt.isBlank()) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Tin nhan prompt khong duoc de trong."));
        }

        log.info("[USER REQUEST] Nhan prompt tu nguoi dung: '{}'", prompt);

        try {
            String assistantResponse = chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();

            log.info("[ASSISTANT RESPONSE] Phan hoi tu Banking AI Agent: '{}'", assistantResponse);
            return ResponseEntity.ok(ApiResponse.success(assistantResponse, "Xu ly yeu cau thanh cong."));
        } catch (Exception e) {
            log.error("[ERROR] Loi trong qua trinh xu ly chat voi AI: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(ApiResponse.error("Loi he thong: " + e.getMessage()));
        }
    }
}
