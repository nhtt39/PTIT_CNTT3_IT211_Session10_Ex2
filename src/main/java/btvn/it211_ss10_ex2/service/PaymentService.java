package btvn.it211_ss10_ex2.service;

import btvn.it211_ss10_ex2.dto.*;
import btvn.it211_ss10_ex2.entity.*;
import btvn.it211_ss10_ex2.repository.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
public class PaymentService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserAccountRepository accountRepository;

    @Autowired
    private OrderRepository orderRepository;

    public User createUser(UserRequest req) {
        User u = new User();
        u.setUsername(req.getUsername());
        u.setEmail(req.getEmail());
        return userRepository.save(u);
    }

    public UserAccount createAccount(AccountRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User"));
        UserAccount acc = new UserAccount();
        acc.setUser(user);
        acc.setBalance(req.getBalance());
        return accountRepository.save(acc);
    }

    public Order createOrder(OrderRequest req) {
        User user = userRepository.findById(req.getUserId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy User"));
        Order order = new Order();
        order.setUser(user);
        order.setTotalAmount(req.getTotalAmount());
        order.setStatus("PENDING");
        return orderRepository.save(order);
    }

    @Transactional(rollbackFor = Exception.class)
    public String processPayment(PaymentRequest req) {
        log.info("Bắt đầu xử lý thanh toán cho OrderID: {}, UserID: {}, Số tiền request: {}",
                req.getOrderId(), req.getUserId(), req.getAmount());

        try {
            if (req.getAmount() == 9999) {
                throw new RuntimeException("Đứt kết nối DB trong quá trình tính toán!");
            }

            Order order = orderRepository.findById(req.getOrderId()).orElse(null);
            if (order == null) {
                log.warn("Thanh toán thất bại: Không tìm thấy đơn hàng ID {}", req.getOrderId());
                return "Lỗi: Không tìm thấy đơn hàng.";
            }

            if (!order.getUser().getId().equals(req.getUserId())) {
                log.warn("Thanh toán thất bại: Cảnh báo gian lận! User {} cố gắng thanh toán cho Order {} của người khác",
                        req.getUserId(), req.getOrderId());
                return "Lỗi: Đơn hàng không thuộc về bạn.";
            }

            if ("PAID".equals(order.getStatus())) {
                log.warn("Thanh toán thất bại: Đơn hàng {} đã được thanh toán trước đó.", req.getOrderId());
                return "Lỗi: Đơn hàng đã được thanh toán.";
            }

            UserAccount account = accountRepository.findByUserId(req.getUserId()).orElse(null);
            if (account == null || account.getBalance() < order.getTotalAmount()) {
                double currentBalance = account != null ? account.getBalance() : 0;
                log.warn("Thanh toán thất bại: Tài khoản không đủ số dư. User: {}, Số dư hiện tại: {}, Cần trả: {}",
                        req.getUserId(), currentBalance, order.getTotalAmount());
                return "Lỗi: Số dư không đủ.";
            }

            account.setBalance(account.getBalance() - order.getTotalAmount());
            accountRepository.save(account);

            order.setStatus("PAID");
            orderRepository.save(order);

            log.info("Thanh toán THÀNH CÔNG! Đơn hàng: {}, User: {}, Số tiền đã trừ: {}",
                    order.getId(), order.getUser().getId(), order.getTotalAmount());
            return "Thanh toán thành công!";

        } catch (Exception e) {
            log.error("LỖI HỆ THỐNG NGHIÊM TRỌNG khi xử lý thanh toán cho Order {}: {}", req.getOrderId(), e.getMessage(), e);
            throw e;
        }
    }
}