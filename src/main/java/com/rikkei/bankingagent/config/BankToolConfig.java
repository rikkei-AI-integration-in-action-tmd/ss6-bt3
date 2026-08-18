package com.rikkei.bankingagent.config;

import com.rikkei.bankingagent.dto.TransferRequest;
import com.rikkei.bankingagent.dto.TransferResponse;
import com.rikkei.bankingagent.service.CoreBankingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.util.function.Function;

@Configuration
public class BankToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankToolConfig.class);

    @Bean(name = "bankTransferTool")
    @Description("""
            Thuc hien chuyen tien ngan hang tu tai khoan nguoi dung dang dang nhap den tai khoan nguoi thu huong.
            Cac tham so yeu cau:
            - senderAccountId: ID tai khoan nguon cua nguoi gui (vi du: ACC-123).
            - receiverAccountNumber: So tai khoan nguoi nhan thu huong (vi du: 987654321).
            - bankCode: Ma ngan hang nhan hop le (VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB).
            - amount: So tien chuyen khoan VND (so duong, toi thieu 10,000 VND).
            - description: Noi dung ghi chu chuyen khoan.
            """)
    public Function<TransferRequest, TransferResponse> bankTransferTool(CoreBankingService coreBankingService) {
        return request -> {
            log.info("[SPRING AI FUNCTION CALL] bankTransferTool duoc LLM kich hoat voi payload: {}", request);
            return coreBankingService.executeTransfer(request);
        };
    }
}
