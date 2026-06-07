package com.re.session20.repository;

import com.re.session20.model.entity.AuthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface AuthSessionRepository extends JpaRepository<AuthSession, Long> {

    List<AuthSession> findByFanIdAndIsRevokedFalse(Long fanId);
}