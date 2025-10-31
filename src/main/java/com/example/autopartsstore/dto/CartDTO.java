package com.example.autopartsstore.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartDTO {
    private Long id;
    private Long userId;
    private String username;
    private Long productId;
    private String productName;
    private Integer quantity;
    private Double price;
}

