package com.example.autopartsstore.controller;

import com.example.autopartsstore.dto.OrderDTO;
import com.example.autopartsstore.dto.OrderItemDTO;
import com.example.autopartsstore.entity.Cart;
import com.example.autopartsstore.entity.User;
import com.example.autopartsstore.repository.CartRepository;
import com.example.autopartsstore.repository.UserRepository;
import com.example.autopartsstore.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * ✅ Создать заказ из корзины текущего пользователя
     */
    @PostMapping
    public ResponseEntity<OrderDTO> createOrderFromCart() {
        Long userId = getCurrentUserId();

        // Получаем все товары из корзины пользователя
        List<Cart> cartItems = cartRepository.findByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new RuntimeException("Корзина пуста — невозможно оформить заказ");
        }

        // Конвертируем товары корзины в DTO для OrderService
        List<OrderItemDTO> orderItemsDTO = cartItems.stream()
                .map(c -> new OrderItemDTO(
                        null,
                        null,
                        c.getProduct().getId(),
                        c.getQuantity(),
                        c.getProduct().getPrice(),
                        c.getProduct().getName(),
                        c.getProduct().getPrice().multiply(java.math.BigDecimal.valueOf(c.getQuantity()))
                ))
                .collect(Collectors.toList());

        // Создаём заказ
        OrderDTO order = orderService.createOrder(userId, orderItemsDTO);

        // Очищаем корзину
        cartRepository.deleteAll(cartItems);

        return ResponseEntity.ok(order);
    }

    /**
     * ✅ Получить все заказы текущего пользователя
     */
    @GetMapping("/my")
    public ResponseEntity<List<OrderDTO>> getMyOrders() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(orderService.getOrdersByUserId(userId));
    }

    /**
     * ✅ Получить все заказы (для админа или менеджера)
     */
    @GetMapping
    public ResponseEntity<List<OrderDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    /**
     * ✅ Получить заказ по ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * ✅ Изменить статус заказа (только админ / менеджер)
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<OrderDTO> updateOrderStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, status));
    }

    /**
     * ✅ Удалить заказ (только админ)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 🔒 Вспомогательный метод: получить ID текущего пользователя
     */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден: " + username));
        return user.getId();
    }
}
