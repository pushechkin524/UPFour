package com.example.autopartsstore.service;

import com.example.autopartsstore.dto.CartDTO;
import com.example.autopartsstore.entity.Cart;
import com.example.autopartsstore.entity.Product;
import com.example.autopartsstore.entity.User;
import com.example.autopartsstore.repository.CartRepository;
import com.example.autopartsstore.repository.ProductRepository;
import com.example.autopartsstore.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    public List<CartDTO> getAllCartItems() {
        return cartRepository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CartDTO getCartItemById(Long id) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));
        return convertToDTO(cart);
    }

    public List<CartDTO> getCartItemsByUserId(Long userId) {
        return cartRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CartDTO addToCart(CartDTO cartDTO) {
        User user = userRepository.findById(cartDTO.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Product product = productRepository.findById(cartDTO.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        // Check if item already exists in cart
        Optional<Cart> existingCart = cartRepository.findByUserIdAndProductId(
                cartDTO.getUserId(), cartDTO.getProductId());

        int totalQuantity;
        if (existingCart.isPresent()) {
            // Update quantity
            totalQuantity = existingCart.get().getQuantity() + cartDTO.getQuantity();
        } else {
            // Create new cart item
            totalQuantity = cartDTO.getQuantity();
        }

        // Check stock availability
        if (totalQuantity > product.getStockQuantity()) {
            throw new RuntimeException("Недостаточно товара на складе. Доступно: " + product.getStockQuantity() + " шт.");
        }

        if (existingCart.isPresent()) {
            // Update quantity
            Cart cart = existingCart.get();
            cart.setQuantity(totalQuantity);
            Cart updated = cartRepository.save(cart);
            return convertToDTO(updated);
        } else {
            // Create new cart item
            Cart cart = new Cart();
            cart.setUser(user);
            cart.setProduct(product);
            cart.setQuantity(totalQuantity);
            Cart saved = cartRepository.save(cart);
            return convertToDTO(saved);
        }
    }

    public CartDTO updateCartItem(Long id, CartDTO cartDTO) {
        Cart cart = cartRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Cart item not found"));

        // Check stock availability
        if (cartDTO.getQuantity() > cart.getProduct().getStockQuantity()) {
            throw new RuntimeException("Недостаточно товара на складе. Доступно: " + cart.getProduct().getStockQuantity() + " шт.");
        }

        cart.setQuantity(cartDTO.getQuantity());
        Cart updated = cartRepository.save(cart);
        return convertToDTO(updated);
    }

    @Transactional
    public void deleteCartItem(Long id) {
        if (!cartRepository.existsById(id)) {
            throw new RuntimeException("Cart item not found");
        }
        cartRepository.deleteById(id);
    }

    @Transactional
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }

    private CartDTO convertToDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setUserId(cart.getUser().getId());
        dto.setUsername(cart.getUser().getUsername());
        dto.setProductId(cart.getProduct().getId());
        dto.setProductName(cart.getProduct().getName());
        dto.setQuantity(cart.getQuantity());
        dto.setPrice(cart.getProduct().getPrice().doubleValue());
        return dto;
    }
}

