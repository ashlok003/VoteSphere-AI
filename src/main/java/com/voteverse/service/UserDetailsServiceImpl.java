package com.voteverse.service;

import com.voteverse.model.User;
import com.voteverse.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String loginId) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(loginId)
                .map(u -> u)
                .or(() -> userRepository.findByPhone(loginId))
                .orElseThrow(() -> new UsernameNotFoundException("User not found with email or phone: " + loginId));

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail() != null && !user.getEmail().isEmpty() ? user.getEmail() : user.getPhone())
                .password(user.getPassword())
                .authorities(Collections.singletonList(new SimpleGrantedAuthority(user.getRole())))
                .accountExpired(false)
                .accountLocked(false)
                .credentialsExpired(false)
                .disabled(false)
                .build();
    }
}
