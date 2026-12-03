package com.example.ReactiveProductService.service;

import com.example.ReactiveProductService.DTO.ProductRequest;
import com.example.ReactiveProductService.entity.Product;
import com.example.ReactiveProductService.exception.UsernameAlreadyExistsException;
import com.example.ReactiveProductService.repository.ProductRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

@Service
@Slf4j
public class ProductService {

    private final ProductRepository repository;
    private final ObjectMapper objectMapper;
    public ProductService(ProductRepository repository, ObjectMapper objectMapper){
        this.repository=repository;
        this.objectMapper = objectMapper;
    }

    public Flux<Product> findAllProduct(){
        return repository.findAll();
    }

    WebClient webClient = WebClient.builder()
            .baseUrl("http://localhost:9090")
            .build();

    public Flux<Product> getPageableProduct() {

        return webClient.get()
                .uri("/api/products?page=0&size=10")
                .retrieve()
                .bodyToFlux(Product.class);
    }

    @Transactional
    public Mono<Product> saveProduct(ProductRequest pr) {
        Product product = new Product();
        product.setName(pr.name());
        product.setPrice(pr.price());
        product.setQuantity(pr.quantity());
        return repository.save(product)
                .doOnError(e -> log.error("Save failed", e))
                .onErrorMap(DuplicateKeyException.class,
                        e -> new UsernameAlreadyExistsException("Duplicate"));
    }


    public Mono<Product> findById(int id) {
        return repository.findById((long) id);
    }


    @Transactional
    public Mono<Object> deleteById(Long id) {
       return repository.deleteByProductId(id)
                .then(Mono.just("Deleted SuccessFully"));
    }

    public Mono<Product> updateProduct(Product product) {
        return repository.save(product).doOnError(e-> {
            throw new UsernameAlreadyExistsException("Duplicate");
        });
    }
}
