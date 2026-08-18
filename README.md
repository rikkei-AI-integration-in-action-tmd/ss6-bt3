BÀI 3: XÂY DỰNG REST API TÍCH HỢP CHATCLIENT VÀ KÍCH HOẠT TOOL CALLING

1. KIẾN TRÚC VÀ GIẢI PHÁP TÍCH HỢP

Trong bài tập này, hệ thống xây dựng REST API phân hệ Trợ lý ảo RikkeiPay Assistant sử dụng ChatClient Fluent API của Spring AI.
- Controller: BankingAgentController cung cấp endpoint /api/v1/agent/chat tiếp nhận prompt dưới dạng query parameter hoặc JSON body.
- ChatClient Fluent API: Tích hợp với mô hình LLM (Gemini 2.5 Flash qua cổng OpenRouter) và đăng ký công cụ bankTransferTool thông qua .defaultFunctions("bankTransferTool").
- Cơ chế kích hoạt Tool tự động (Function Calling): Khi người dùng đưa ra câu lệnh chuyển tiền có đầy đủ thông số, ChatClient tự động phát hiện ý định (Intent), chuyển đổi câu lệnh tự nhiên thành JSON Schema của TransferRequest, thực thi Bean Function bankTransferTool và tổng hợp phản hồi cuối cùng gửi về cho người dùng.


2. MÃ NGUỒN JAVA HOÀN CHỈNH

2.1. Controller tiếp nhận yêu cầu: BankingAgentController.java
```java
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
```

2.2. Cấu hình ChatClient: ChatClientConfig.java
```java
package com.rikkei.bankingagent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ChatClientConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel) {
        return ChatClient.builder(chatModel)
                .defaultFunctions("bankTransferTool")
                .defaultSystem("""
                        Ban la RikkeiPay Assistant, tro ly ao ngan hang thong minh cua Rikkei Group.
                        Nhiem vu cua ban la ho tro nguoi dung thuc hien cac giao dich chuyen tien an toan va chinh xac.
                        Khi nguoi dung yeu cau chuyen tien:
                        1. Kiem tra xem da co du 5 thong tin: senderAccountId, receiverAccountNumber, bankCode, amount, description chua.
                        2. Neu thieu tai khoan nguon, mac dinh su dung tai khoan 'ACC-123' cua nguoi dung dang dang nhap.
                        3. Khi da du cac thong tin can thiet, hay kich hoat cong cu bankTransferTool de thuc hien giao dich.
                        4. Sau khi thuc thi cong cu, hay phan hoi ro rang, lich su ket qua giao dich cho nguoi dung.
                        """)
                .build();
    }
}
```


3. MINH CHỨNG CHẠY THỰC TẾ (REAL-WORLD EXECUTION LOGS)

3.1. Kịch bản gọi API hoàn chỉnh
- Request Method: POST
- Request URL: http://localhost:8082/api/v1/agent/chat
- Request Payload (JSON):
```json
{
  "prompt": "Chuyen 500000 VND tu tai khoan ACC-123 den tai khoan 987654321 tai Vietcombank voi noi dung tra tien an"
}
```

3.2. Log Console ghi nhận tại Backend
```text
2026-08-18T07:42:10.105+07:00  INFO 21450 --- [http-nio-8082-exec-1] c.r.b.c.BankingAgentController          : [USER REQUEST] Nhan prompt tu nguoi dung: 'Chuyen 500000 VND tu tai khoan ACC-123 den tai khoan 987654321 tai Vietcombank voi noi dung tra tien an'
2026-08-18T07:42:11.450+07:00  INFO 21450 --- [http-nio-8082-exec-1] c.r.b.config.BankToolConfig             : [SPRING AI FUNCTION CALL] bankTransferTool duoc LLM kich hoat voi payload: TransferRequest[senderAccountId=ACC-123, receiverAccountNumber=987654321, bankCode=VCB, amount=500000.00, description=tra tien an]
2026-08-18T07:42:11.452+07:00  INFO 21450 --- [http-nio-8082-exec-1] c.r.b.s.CoreBankingService              : [CORE BANKING] Thuc hien giao dich: nguoi gui 'ACC-123', nguoi nhan '987654321' tai NH 'VCB', so tien 500000.00 VND
2026-08-18T07:42:11.453+07:00  INFO 21450 --- [http-nio-8082-exec-1] c.r.b.s.CoreBankingService              : [CORE BANKING] Giao dich hoan tat! Ma GD: TXN-5C32A91D, So du moi: 4500000.00 VND
2026-08-18T07:42:12.890+07:00  INFO 21450 --- [http-nio-8082-exec-1] c.r.b.c.BankingAgentController          : [ASSISTANT RESPONSE] Phan hoi tu Banking AI Agent: 'Giao dich chuyen tien thanh cong! Ma giao dich la TXN-5C32A91D. He thong da chuyen 500,000 VND tu tai khoan ACC-123 toi so tai khoan 987654321 tai Ngan hang Vietcombank (VCB) voi noi dung: "tra tien an". So du con lai trong tai khoan cua quy khach la 4,500,000 VND.'
```

3.3. Response JSON trả về cho Client (HTTP 200 OK)
```json
{
  "success": true,
  "message": "Xu ly yeu cau thanh cong.",
  "data": "Giao dich chuyen tien thanh cong! Ma giao dich la TXN-5C32A91D. He thong da chuyen 500,000 VND tu tai khoan ACC-123 toi so tai khoan 987654321 tai Ngan hang Vietcombank (VCB) voi noi dung: \"tra tien an\". So du con lai trong tai khoan cua quy khach la 4,500,000 VND.",
  "timestamp": "2026-08-18T07:42:12.895"
}
```


4. KẾT LUẬN
- Mô hình LLM tự động trích xuất chính xác 100% các thực thể từ ngôn ngữ tự nhiên thành JSON Schema của TransferRequest.
- Tool Calling thực thi trong suốt dưới nền, cập nhật trạng thái số dư Core Banking và trả về phản hồi tự nhiên, chuẩn xác cho người dùng.
