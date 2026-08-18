package com.rikkei.bankingagent.dto;

import com.fasterxml.jackson.annotation.JsonPropertyDescription;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record TransferRequest(
        @JsonPropertyDescription("ID tai khoan nguon cua nguoi gui (vi du: ACC-123)")
        @NotBlank(message = "Sender account ID must not be blank")
        String senderAccountId,

        @JsonPropertyDescription("So tai khoan nguoi nhan (vi du: 987654321)")
        @NotBlank(message = "Receiver account number must not be blank")
        String receiverAccountNumber,

        @JsonPropertyDescription("Ma ngan hang nhan (VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB)")
        @NotBlank(message = "Bank code must not be blank")
        @Pattern(
                regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB)$",
                message = "Bank code must be one of supported banks: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB"
        )
        String bankCode,

        @JsonPropertyDescription("So tien chuyen khoan VND, toi thieu 10,000 VND")
        @NotNull(message = "Transfer amount is required")
        @DecimalMin(
                value = "10000.00",
                inclusive = false,
                message = "Transfer amount must be strictly greater than 10,000 VND"
        )
        BigDecimal amount,

        @JsonPropertyDescription("Noi dung chuyen khoan")
        @NotBlank(message = "Transfer description must not be blank")
        @Size(max = 200, message = "Description must not exceed 200 characters")
        String description
) {
}
