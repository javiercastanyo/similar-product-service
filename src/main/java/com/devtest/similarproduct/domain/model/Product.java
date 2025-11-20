package com.devtest.similarproduct.domain.model;

import com.devtest.similarproduct.domain.model.valueobject.ProductId;
import com.devtest.similarproduct.domain.model.valueobject.ProductName;

import java.math.BigDecimal;

public class Product {

    private final ProductId id;
    private final ProductName name;
    private final BigDecimal price;
    private final Boolean availability;

    public Product(ProductId id, ProductName name, BigDecimal price, Boolean availability) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.availability = availability;
    }

    public ProductId getId() {
        return id;
    }

    public ProductName getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Boolean getAvailability() {
        return availability;
    }

    @Override
    public String toString() {
        return "Product{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", availability=" + availability +
                '}';
    }
}
