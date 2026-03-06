package com.example.arithmeticapi.security;

import com.example.arithmeticapi.model.User;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final Map<String, User> users = new ConcurrentHashMap<>();

    public CustomUserDetailsService(
            @Value("${app.auth.default-user.username:admin}") String defaultUsername,
            @Value("${app.auth.default-user.password:admin123}") String defaultPassword,
            PasswordEncoder passwordEncoder
    ) {
        users.put(defaultUsername, new User(defaultUsername, passwordEncoder.encode(defaultPassword), "ROLE_USER"));
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = users.get(username);
        if (user == null) {
            throw new UsernameNotFoundException("User not found: " + username);
        }

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(user.getRole()))
        );
    }
}
