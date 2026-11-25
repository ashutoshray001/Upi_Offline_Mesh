package upi_offline_mesh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import upi_offline_mesh.model.Account;

import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, Long> {
    Optional<Account> findByUpiId(String upiId);
}