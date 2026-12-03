package com.example.ReactiveProductService.repository;

import com.example.ReactiveProductService.entity.User;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface UserRepository extends ReactiveCrudRepository<User,Long> {
    Mono<User> findUserByUsername(String username);
    Mono<User> findByUsername(String username);

}
