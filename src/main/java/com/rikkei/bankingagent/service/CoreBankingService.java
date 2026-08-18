package com.rikkei.bankingagent.service;

import com.rikkei.bankingagent.dto.TransferRequest;
import com.rikkei.bankingagent.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CoreBankingService {

    private static final Logger log = LoggerFactory.getLogger(CoreBankingService.class);
    private final Map<String, BigDecimal> accounts = new ConcurrentHashMap<>();

    public CoreBankingService() {
        accounts.put("ACC-123", new BigDecimal("5000000.00"));
        accounts.put("ACC-123456", new BigDecimal("5000000.00"));
    }

    public synchronized TransferResponse executeTransfer(TransferRequest request) {
        log.info("[CORE BANKING] Thuc hien giao dich: nguoi gui '{}', nguoi nhan '{}' tai NH '{}', so tien {} VND",
                request.senderAccountId(), request.receiverAccountNumber(), request.bankCode(), request.amount());

        BigDecimal currentBalance = accounts.getOrDefault(request.senderAccountId(), new BigDecimal("5000000.00"));

        if (currentBalance.compareTo(request.amount()) < 0) {
            log.warn("[CORE BANKING] So du khong du: Hien tai {} VND, Yeu cau {} VND", currentBalance, request.amount());
            return new TransferResponse(
                    null,
                    "FAILED",
                    String.format("So du tai khoan %s khong du de thuc hien chuyen %s VND.", request.senderAccountId(), request.amount())
            );
        }

        BigDecimal newBalance = currentBalance.subtract(request.amount());
        accounts.put(request.senderAccountId(), newBalance);
        String txId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        log.info("[CORE BANKING] Giao dich hoan tat! Ma GD: {}, So du moi: {} VND", txId, newBalance);

        return new TransferResponse(
                txId,
                "SUCCESS",
                String.format("Giao dich thanh cong. Ma giao dich: %s. Da chuyen %s VND den so tai khoan %s tai ngan hang %s. Noi dung: %s. So du moi: %s VND.",
                        txId, request.amount(), request.receiverAccountNumber(), request.bankCode(), request.description(), newBalance)
        );
    }
}
