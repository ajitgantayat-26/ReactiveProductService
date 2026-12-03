package com.example.ReactiveProductService.controller;

import com.example.ReactiveProductService.DTO.ProductRequest;
import com.example.ReactiveProductService.entity.Product;
import com.example.ReactiveProductService.exception.UsernameAlreadyExistsException;
import com.example.ReactiveProductService.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/product")
@Slf4j
//@CrossOrigin("http://localhost:5173/")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/all")
    public Flux<Product> getAllProduct(){
        return service.findAllProduct();
    }

    @GetMapping("/page")
    public Flux<Product> getAllPaginationProduct(){
        return service.getPageableProduct();
    }

    @PostMapping("/save")
    public Mono<ResponseEntity<Product>> saveProduct(@RequestBody ProductRequest productRequest){
        return service.saveProduct(productRequest)
                .map(savedProduct -> ResponseEntity.status(HttpStatus.CREATED).body(savedProduct));
    }

    @GetMapping("/{id}")
    public Mono<Product> getProductById(@PathVariable("id") int id){
        return service.findById(id).onErrorMap(e->{
            throw new NoSuchElementException("No product found.");
        });
    }

    @DeleteMapping("/delete/{id}")
    public Mono<Object> getDeleteProduct(@PathVariable("id") int id){
        return service.deleteById((long)id);

    }

    @PutMapping("/update")
    public Mono<Product> getUpdateProduct(@RequestBody Product product){
        return service.updateProduct(product);
    }


}
