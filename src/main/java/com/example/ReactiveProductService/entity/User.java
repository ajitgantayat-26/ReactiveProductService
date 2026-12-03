package com.example.ReactiveProductService.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;


@Table("users")
@Data
@NoArgsConstructor
public class User {

    @Id
    private Long id;
    private String username;
    private String password;
    @Column("first_name")
    private String firstName;
    @Column("last_name")
    private String lastName;


}
