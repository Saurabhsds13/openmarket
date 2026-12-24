package com.openmarket.account.infrastructure;

import com.openmarket.account.domain.Investor;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvestorRepository extends JpaRepository<Investor, UUID> {

    boolean existsByEmail(String email);
}
