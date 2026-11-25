package upi_offline_mesh.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import upi_offline_mesh.model.Transaction;

import java.util.List;
import java.util.Optional;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {
    Optional<Transaction> findByTxnId(String txnId);
    List<Transaction> findTop50ByOrderByCreatedAtDesc();
}