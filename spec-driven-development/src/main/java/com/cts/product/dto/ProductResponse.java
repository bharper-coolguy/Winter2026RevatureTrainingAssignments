package com.cts.product.dto;

public class ProductResponse {

    private final Long id;
    private final String name;
    private final String description;
    private final Double price;
    private final Integer quantity;
    private final String category;

    public ProductResponse(Long id, String name, String description, Double price, Integer quantity, String category) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.quantity = quantity;
        this.category = category;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Double getPrice() {
        return price;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public String getCategory() {
        return category;
    }
}
