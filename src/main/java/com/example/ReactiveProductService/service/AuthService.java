package com.example.ReactiveProductService.service;

import com.example.ReactiveProductService.DTO.AuthRequest;
import com.example.ReactiveProductService.DTO.AuthResponse;
import com.example.ReactiveProductService.entity.User;
import com.example.ReactiveProductService.exception.UsernameAlreadyExistsException;
import com.example.ReactiveProductService.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.ReactiveAuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final ReactiveAuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    public Mono<AuthResponse> authenticate(AuthRequest authRequest) {
        var token = new UsernamePasswordAuthenticationToken(authRequest.username(), authRequest.password());
        return authenticationManager.authenticate(token)
                .flatMap(authentication -> {
                    UserDetails principal = (UserDetails) authentication.getPrincipal();
                    String username = principal.getUsername();

                    List<String> roles = principal.getAuthorities().stream()
                            .map(GrantedAuthority::getAuthority)   // e.g. "ROLE_ADMIN"
                            .toList();

                    return userRepository.findByUsername(username)
                            .map(user -> new AuthResponse(
                                    jwtService.generateToken(username,roles),
                                    username,
                                    user.getFirstName(),
                                    roles,
                                    jwtService.getExpirationTime()));
                })
                .onErrorMap(AuthenticationException.class,
                        ex -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials", ex));
    }

    public Mono<User> registerUser(User user) {
       User userData = new User();
       userData.setUsername(user.getUsername());
       userData.setPassword(passwordEncoder.encode(user.getPassword()));
       userData.setFirstName(user.getFirstName());
       userData.setLastName(user.getLastName());
        return userRepository.save(userData)
                .onErrorMap(DuplicateKeyException.class, e-> new UsernameAlreadyExistsException("Username already present : "+userData.getUsername()));
    }

    public Mono<User> getUserbyUsername(String username) {
        return userRepository.findByUsername(username);
    }
}
