package com.example.e_commerce1.controller;

import com.example.e_commerce1.dto.CreateOrderRequestDTO;
import com.example.e_commerce1.dto.RazorpayOrderResponseDTO;
import com.example.e_commerce1.model.Order;
import com.example.e_commerce1.model.Payment;
import com.example.e_commerce1.repository.OrderRepository;
import com.example.e_commerce1.repository.PaymentRepository;
import com.example.e_commerce1.service.PaymentService;
import com.razorpay.Utils;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;

    public PaymentController(PaymentService paymentService,
                            OrderRepository orderRepository,
                            PaymentRepository paymentRepository) {
        this.paymentService = paymentService;
        this.orderRepository = orderRepository;
        this.paymentRepository = paymentRepository;
    }

    @PostMapping("/create-order")
    public RazorpayOrderResponseDTO createPayment(@RequestBody CreateOrderRequestDTO dto) throws Exception {
        return paymentService.createRazorpayOrder(dto.getUserId());
    }

    @PostMapping("/webhook")
    public String handleWebhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String signature) {

        try {
            // Validate signature if provided
            if (signature != null && !signature.isEmpty()) {
                boolean isValid = Utils.verifyWebhookSignature(payload, signature, webhookSecret);
                if (!isValid) {
                    return "Invalid signature";
                }
            }

            JSONObject json = new JSONObject(payload);
            String event = json.optString("event", "payment.captured");

            if ("payment.captured".equals(event)) {
                String razorpayOrderId = json
                        .getJSONObject("payload")
                        .getJSONObject("payment")
                        .getJSONObject("entity")
                        .getString("order_id");

                Optional<Payment> paymentOpt = paymentRepository.findAll().stream()
                        .filter(p -> razorpayOrderId.equals(p.getPaymentId()))
                        .findFirst();

                if (paymentOpt.isPresent()) {
                    Payment payment = paymentOpt.get();
                    payment.setStatus("SUCCESS");
                    paymentRepository.save(payment);

                    Order order = orderRepository.findById(payment.getOrderId())
                            .orElseThrow(() -> new RuntimeException("Order not found"));
                    order.setStatus("PAID");
                    orderRepository.save(order);
                }
            }

            return "Webhook processed";
        } catch (Exception e) {
            return "Webhook failed: " + e.getMessage();
        }
    }
}
