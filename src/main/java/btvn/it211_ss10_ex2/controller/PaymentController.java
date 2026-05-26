package btvn.it211_ss10_ex2.controller;

import btvn.it211_ss10_ex2.dto.*;
import btvn.it211_ss10_ex2.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody UserRequest req) {
        return ResponseEntity.ok(paymentService.createUser(req));
    }

    @PostMapping("/accounts")
    public ResponseEntity<?> createAccount(@RequestBody AccountRequest req) {
        return ResponseEntity.ok(paymentService.createAccount(req));
    }

    @PostMapping("/orders")
    public ResponseEntity<?> createOrder(@RequestBody OrderRequest req) {
        return ResponseEntity.ok(paymentService.createOrder(req));
    }

    @PostMapping("/payment/pay")
    public ResponseEntity<String> payOrder(@RequestBody PaymentRequest req) {
        try {
            String result = paymentService.processPayment(req);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Giao dịch thất bại do lỗi hệ thống. Đã rollback toàn bộ dữ liệu.");
        }
    }
}