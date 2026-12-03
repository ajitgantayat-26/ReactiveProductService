package com.example.ReactiveProductService.entity;

import lombok.Getter;
import lombok.NonNull;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@Table("product")
public class Product {
    @Id
    private Integer id;
    //@NonNull
    private String name;
    private Double price;
    private Integer quantity;
}
