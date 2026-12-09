package com.talha.contactmanagement.security;

import com.talha.contactmanagement.entity.User;
import com.talha.contactmanagement.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        User user = findUser(identifier);

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getId().toString())
            .password(user.getPasswordHash())
            .authorities("ROLE_USER")
            .build();
    }

    public User findAccountByIdentifier(String identifier) {
        return userRepository.findByEmailIgnoreCase(identifier)
            .or(() -> userRepository.findByPhone(identifier))
            .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
    }

    private User findUser(String identifier) {
        if (identifier.startsWith("user:")) {
            try {
                return userRepository.findById(Long.parseLong(identifier.substring(5)))
                    .orElseThrow(() -> new UsernameNotFoundException("Account not found"));
            } catch (NumberFormatException exception) {
                throw new UsernameNotFoundException("Account not found");
            }
        }
        return findAccountByIdentifier(identifier);
    }
}
