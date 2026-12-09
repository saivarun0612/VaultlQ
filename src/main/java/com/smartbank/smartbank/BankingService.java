
package com.smartbank.smartbank;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BankingService {

    private final CustomerRepository customerRepository;
    private final TransactionRepository transactionRepository;

    public BankingService(CustomerRepository customerRepository,
                          TransactionRepository transactionRepository) {
        this.customerRepository = customerRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public void deposit(Long customerId, BigDecimal amount) {
        validateAmount(amount);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found!"));

        customer.setBalance(customer.getBalance().add(amount));
        customerRepository.save(customer);

        saveTransaction(customer, amount, "DEPOSIT");
    }

    @Transactional
    public void withdraw(Long customerId, BigDecimal amount) {
        validateAmount(amount);

        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Customer not found!"));

        if (customer.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }

        customer.setBalance(customer.getBalance().subtract(amount));
        customerRepository.save(customer);

        saveTransaction(customer, amount, "WITHDRAWAL");
    }

    @Transactional
    public void transfer(Long senderId, String receiverAccountNumber,
                         BigDecimal amount) {

        validateAmount(amount);

        Customer sender = customerRepository.findById(senderId)
                .orElseThrow(() -> new IllegalArgumentException("Sender not found!"));

        Customer receiver = customerRepository.findByAccountNumber(receiverAccountNumber)
                .orElseThrow(() -> new IllegalArgumentException("Receiver account not found!"));

        if (sender.getId().equals(receiver.getId())) {
            throw new IllegalArgumentException("Cannot transfer to your own account!");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance!");
        }

        sender.setBalance(sender.getBalance().subtract(amount));
        receiver.setBalance(receiver.getBalance().add(amount));

        customerRepository.save(sender);
        customerRepository.save(receiver);

        saveTransaction(sender, amount, "TRANSFER_SENT");
        saveTransaction(receiver, amount, "TRANSFER_RECEIVED");
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero!");
        }
    }

    private void saveTransaction(Customer customer, BigDecimal amount, String type) {
        Transaction transaction = new Transaction();

        transaction.setCustomer(customer);
        transaction.setAmount(amount);
        transaction.setType(type);
        transaction.setTimestamp(LocalDateTime.now());
        transaction.setStatus("SUCCESS");

        transactionRepository.save(transaction);
    }
}
