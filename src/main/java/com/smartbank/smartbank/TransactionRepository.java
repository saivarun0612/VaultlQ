
package com.smartbank.smartbank;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCustomerIdOrderByTimestampDesc(Long customerId);
}
