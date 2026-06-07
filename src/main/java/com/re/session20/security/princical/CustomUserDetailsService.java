package com.re.session20.security.princical;

import com.re.session20.model.entity.FanAccount;
import com.re.session20.repository.FanAccountRepository;
import com.re.session20.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final FanAccountRepository fanAccountRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy tài khoản Fan sở hữu email: " + email));
        return new CustomUserDetails(fan);
    }
}