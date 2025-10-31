package com.example.autopartsstore.controller;

import com.example.autopartsstore.dto.CartDTO;
import com.example.autopartsstore.entity.User;
import com.example.autopartsstore.service.CartService;
import com.example.autopartsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
public class CartController {

    @Autowired
    private CartService cartService;

    @Autowired
    private UserRepository userRepository;

    /**
     * ✅ Получить корзину текущего авторизованного пользователя
     */
    @GetMapping
    public ResponseEntity<List<CartDTO>> getUserCart() {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(cartService.getCartItemsByUserId(userId));
    }

    /**
     * ✅ Добавить товар в корзину (userId берётся из авторизации)
     */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public ResponseEntity<CartDTO> addToCart(@RequestBody CartDTO cartDTO) {
        cartDTO.setUserId(getCurrentUserId()); // 👈 добавляем автоматически
        return ResponseEntity.ok(cartService.addToCart(cartDTO));
    }

    /**
     * ✅ Обновить количество товара в корзине
     */

    // ✅ alias для /api/cart/my
    @GetMapping("/my")
    public ResponseEntity<List<CartDTO>> getMyCart() {
        return getUserCart(); // просто вызывает основной метод
    }

    @PutMapping("/{id}")
    public ResponseEntity<CartDTO> updateCartItem(@PathVariable Long id, @RequestBody CartDTO cartDTO) {
        return ResponseEntity.ok(cartService.updateCartItem(id, cartDTO));
    }

    /**
     * ✅ Удалить товар из корзины
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCartItem(@PathVariable Long id) {
        cartService.deleteCartItem(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * ✅ Очистить корзину текущего пользователя
     */
    @DeleteMapping("/clear")
    public ResponseEntity<Void> clearCart() {
        cartService.clearCart(getCurrentUserId());
        return ResponseEntity.noContent().build();
    }

    /**
     * 🔒 Вспомогательный метод — достаёт ID текущего пользователя из Spring Security
     */
    private Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Пользователь не найден: " + username));
        return user.getId();
    }
}
