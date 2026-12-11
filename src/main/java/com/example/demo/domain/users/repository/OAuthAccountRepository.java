package com.example.demo.domain.users.repository;

import com.example.demo.domain.users.entity.OAuthAccount;
import com.example.demo.domain.users.entity.OAuthProvider;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface OAuthAccountRepository extends JpaRepository<OAuthAccount,Long> {
    Optional<OAuthAccount> findByProviderAndProviderSubject(OAuthProvider provider,String providerSubject);
    void deleteAllByUser_Id(Long userId);
}
