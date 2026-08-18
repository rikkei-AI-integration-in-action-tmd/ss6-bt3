package com.rikkei.bankingagent.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;

public record TransferResponse(
        @JsonPropertyDescription("Ma giao dich chuyen khoan duy nhat tu Core Banking")
        String transactionId,

        @JsonPropertyDescription("Trang thai giao dich: SUCCESS hoac FAILED")
        String status,

        @JsonPropertyDescription("Thong bao chi tiet ve ket qua giao dich")
        String message
) {
}
