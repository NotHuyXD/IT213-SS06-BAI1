package com.rikkeipay.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Set;

public class Main {

    // Java Record TransferRequest với các ràng buộc Validation
    public record TransferRequest(
        @NotBlank(message = "ID tài khoản nguồn không được để trống")
        String senderAccountId,

        @NotBlank(message = "Số tài khoản người nhận không được để trống")
        String receiverAccountNumber,

        @NotBlank(message = "Mã ngân hàng không được để trống")
        @Pattern(regexp = "^(VCB|TCB|MB|ACB|BIDV|CTG|VPB|TPB)$", message = "Mã ngân hàng không nằm trong danh sách hợp lệ")
        String bankCode,

        @NotNull(message = "Số tiền chuyển khoản là bắt buộc")
        @DecimalMin(value = "10001", message = "Số tiền chuyển khoản phải lớn hơn 10,000 VND")
        BigDecimal amount,

        @Size(max = 255, message = "Nội dung chuyển khoản không được vượt quá 255 ký tự")
        String description
    ) {}

    // Java Record TransferResponse
    public record TransferResponse(
        String transactionId,
        TransactionStatus status,
        String message
    ) {
        public enum TransactionStatus {
            SUCCESS,
            FAILED
        }
    }

    // Lớp Main để chạy thử nghiệm cơ chế Validation
    public static void main(String[] args) {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        Validator validator = factory.getValidator();

        System.out.println("=== GIẢ LẬP GỬI TRANSFER REQUEST KHÔNG HỢP LỆ ===");
        
        // Request vi phạm: receiverAccountNumber rỗng, bankCode không hợp lệ, amount <= 10,000 VND
        TransferRequest invalidRequest = new TransferRequest(
            "ACC_SENDER_123",
            "",                       // Lỗi: @NotBlank
            "INVALID_BANK",            // Lỗi: @Pattern
            new BigDecimal("5000"),    // Lỗi: @DecimalMin > 10000
            "Chuyen tien cafe"
        );

        Set<ConstraintViolation<TransferRequest>> violations = validator.validate(invalidRequest);

        if (!violations.isEmpty()) {
            System.out.println("[XÁC NHẬN] Cơ chế Validation đã CHẶN ĐỨNG request lỗi!");
            System.out.println("Danh sách lỗi phát hiện:");
            for (ConstraintViolation<TransferRequest> violation : violations) {
                System.out.println(" - Trường '" + violation.getPropertyPath() + "': " + violation.getMessage());
            }
        } else {
            System.out.println("Request hợp lệ.");
        }
    }
}