package com.example.ReactiveProductService.service;


import com.example.ReactiveProductService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class AuthUserDetailsService implements ReactiveUserDetailsService {
    private final UserRepository userRepository;

    /*@Override
    public UserDetails loadUserByUsername(String username){
        return userRepository.findUserByUsername(username)
                .map(AuthUser::new)
                .orElseThrow(()-> new UsernameNotFoundException("User not found"+ username));
    }*/

    @Override
    public Mono<UserDetails> findByUsername(String username) {
        return userRepository.findByUsername(username)
                // 1. Throw an error if the user isn't found in PostgreSQL
                .switchIfEmpty(Mono.error(new UsernameNotFoundException("User not found: " + username)))
                // 2. Map your DB User entity into Spring Security's UserDetails
                .map(user -> org.springframework.security.core.userdetails.User
                        .withUsername(user.getUsername())
                        .password(user.getPassword()) // Maps the $2a$10$... hash securely
                        .authorities("ROLE_ADMIN","ROLE_USER")
                        .build()
                );
    }
}
