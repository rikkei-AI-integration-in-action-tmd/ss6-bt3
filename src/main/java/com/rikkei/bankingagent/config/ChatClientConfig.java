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
