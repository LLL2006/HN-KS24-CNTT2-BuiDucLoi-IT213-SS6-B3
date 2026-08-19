package com.pe.ss6b3.config;

import com.pe.ss6b3.dto.TransferRequest;
import com.pe.ss6b3.dto.TransferResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Description;

import java.math.BigDecimal;
import java.util.UUID;
import java.util.function.Function;

@Configuration
public class BankToolConfig {

    private static final Logger log = LoggerFactory.getLogger(BankToolConfig.class);

    // Giả lập số dư tài khoản nguồn cố định trong hệ thống Core Banking (5,000,000 VND)
    private static final BigDecimal MOCK_INITIAL_BALANCE = new BigDecimal("5000000");

    @Bean
    @Description("""
        Thực hiện giao dịch chuyển khoản ngân hàng từ tài khoản người dùng tới tài khoản người nhận. \
        Nhận vào TransferRequest gồm: senderAccountId, receiverAccountNumber, bankCode (VCB, TCB, MB, BIDV, CTG, ACB, VPB, TPB), \
        amount (phải > 10,000 VND), và description. Trả về TransferResponse với transactionId và trạng thái SUCCESS hoặc FAILED.
        """)
    public Function<TransferRequest, TransferResponse> bankTransferTool() {
        return request -> {
            log.info("Core Banking nhận yêu cầu chuyển khoản: {}", request);

            // 1. Kiểm tra dữ liệu đầu vào cơ bản
            if (request == null || request.amount() == null) {
                return new TransferResponse(
                        null,
                        TransferResponse.TransactionStatus.FAILED,
                        "Yêu cầu giao dịch không hợp lệ hoặc thiếu số tiền."
                );
            }

            // 2. Kiểm tra số dư tài khoản nguồn
            if (MOCK_INITIAL_BALANCE.compareTo(request.amount()) < 0) {
                log.warn("Giao dịch thất bại do không đủ số dư. Số dư: {}, Số tiền chuyển: {}",
                        MOCK_INITIAL_BALANCE, request.amount());
                return new TransferResponse(
                        null,
                        TransferResponse.TransactionStatus.FAILED,
                        "Giao dịch thất bại: Số dư tài khoản không đủ để thực hiện chuyển khoản."
                );
            }

            // 3. Xử lý trừ tiền và sinh mã giao dịch ngẫu nhiên khi đủ số dư
            String transactionId = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
            log.info("Chuyển khoản thành công. Mã giao dịch: {}", transactionId);

            return new TransferResponse(
                    transactionId,
                    TransferResponse.TransactionStatus.SUCCESS,
                    "Chuyển khoản thành công số tiền " + request.amount() + " VND tới STK "
                            + request.receiverAccountNumber() + " (" + request.bankCode() + ")."
            );
        };
    }
}
