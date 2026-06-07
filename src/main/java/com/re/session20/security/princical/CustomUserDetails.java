package com.re.session20.security;

import com.re.session20.model.entity.FanAccount;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {
    private final FanAccount fanAccount;

    public CustomUserDetails(FanAccount fanAccount) {
        this.fanAccount = fanAccount;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + fanAccount.getRole()));
    }

    @Override
    public String getPassword() { return fanAccount.getPassword(); }

    @Override
    public String getUsername() { return fanAccount.getEmail(); } // Sử dụng email làm Username định danh

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }
}