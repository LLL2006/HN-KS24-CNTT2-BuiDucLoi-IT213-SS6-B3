package com.pe.ss6b3.dto;


import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record TransferRequest(
        @NotBlank(message = "ID tài khoản nguồn không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản nhận không được để trống")
        @Size(min = 6, max = 20, message = "Số tài khoản nhận phải từ 6 đến 20 ký tự")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng nhận không được để trống")
        @Pattern(
                regexp = "^(VCB|TCB|MB|BIDV|CTG|ACB|VPB|TPB)$",
                message = "Mã ngân hàng không hợp lệ (hỗ trợ: VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB)"
        )
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản không được để trống")
        @DecimalMin(value = "10000", inclusive = false, message = "Số tiền chuyển khoản phải lớn hơn 10,000 VND")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung chuyển khoản tối đa 255 ký tự")
        String description
) {}
