package com.example.ReactiveProductService.repository;

import com.example.ReactiveProductService.entity.Product;
import org.springframework.data.r2dbc.repository.Modifying;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ProductRepository extends ReactiveCrudRepository<Product,Long> {
    Flux<Product> findByPriceLessThan(Double price);
    @Modifying
    @Query("DELETE FROM product WHERE id = :id")
    Mono<Void> deleteByProductId(@Param("id") Long id);

}
