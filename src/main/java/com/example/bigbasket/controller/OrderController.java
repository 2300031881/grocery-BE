package com.example.bigbasket.controller;

import com.example.bigbasket.model.*;
import com.example.bigbasket.repository.AddressRepository;
import com.example.bigbasket.repository.CartRepository;
import com.example.bigbasket.repository.OrderRepository;
import com.example.bigbasket.service.CurrentUserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin
public class OrderController {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private CurrentUserService currentUserService;

    @GetMapping
    public List<Order> getOrders(HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        return orderRepository.findByUser(user);
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id, HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Order order = orderRepository.findById(id).orElseThrow();
        if (!order.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("Order does not belong to user");
        }
        return order;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestBody CreateOrderRequest body,
                                             HttpServletRequest request) {
        User user = currentUserService.getCurrentUser(request);
        Cart cart = cartRepository.findByUser(user).orElseThrow();

        if (cart.getItems().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        Address address = null;
        if (body.addressId != null) {
            address = addressRepository.findById(body.addressId).orElse(null);
        }

        Order order = new Order();
        order.setUser(user);
        order.setAddress(address);
        order.setPaymentMethod(body.paymentMethod != null ? body.paymentMethod : "COD");
        order.setNotes(body.notes);
        order.setCreatedAt(LocalDateTime.now());
        order.setStatus(Order.Status.PENDING);

        double total = 0.0;
        for (CartItem ci : cart.getItems()) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(ci.getProduct());
            oi.setQuantity(ci.getQuantity());
            oi.setPrice(ci.getProduct().getPrice());
            order.getItems().add(oi);
            total += ci.getProduct().getPrice() * ci.getQuantity();
        }
        order.setTotalAmount(total);
        order.setEstimatedDelivery(LocalDateTime.now().plusDays(1));

        Order saved = orderRepository.save(order);

        cart.getItems().clear();
        cartRepository.save(cart);

        return ResponseEntity.ok(saved);
    }

    public static class CreateOrderRequest {
        public Long addressId;
        public String paymentMethod;
        public String notes;
    }
}

