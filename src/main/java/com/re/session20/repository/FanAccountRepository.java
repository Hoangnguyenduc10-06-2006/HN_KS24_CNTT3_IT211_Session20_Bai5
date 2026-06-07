package com.re.session20.repository;


import com.re.session20.model.entity.FanAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface FanAccountRepository extends JpaRepository<FanAccount, Long> {

    Optional<FanAccount> findByEmail(String email);
}