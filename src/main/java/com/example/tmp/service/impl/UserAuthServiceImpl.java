package com.example.tmp.service.impl;

import com.example.tmp.entity.UserEntity;
import com.example.tmp.model.CustomUserDetails;
import com.example.tmp.repository.UserRepository;
import com.example.tmp.service.UserAuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserAuthServiceImpl implements UserAuthService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Optional<UserEntity> user = userRepository.findByUsername(username);
        if (user.isEmpty()) {
            throw new UsernameNotFoundException(username);
        }
        UserEntity userEntity = user.get();
        return new CustomUserDetails(userEntity.getId(), userEntity.getUsername(),
                userEntity.getPassword(),
                getAuthorities(userEntity));
    }

    @Override
    public CustomUserDetails loadUserByUserId(Long userId) throws UsernameNotFoundException {
        Optional<UserEntity> user = userRepository.findById(userId);
        if (user.isEmpty()) {
            throw new UsernameNotFoundException(userId.toString());
        }
        UserEntity userEntity = user.get();
        return new CustomUserDetails(userEntity.getId(), userEntity.getUsername(),
                userEntity.getPassword(),
                getAuthorities(userEntity));
    }

    private Collection<? extends GrantedAuthority> getAuthorities(UserEntity accountEntity) {
        List<GrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(accountEntity.getRole().name()));
        return authorities;
    }
}
