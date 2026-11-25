package upi_offline_mesh.service;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import upi_offline_mesh.model.Account;
import upi_offline_mesh.repository.AccountRepository;

import java.math.BigDecimal;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedAccounts(AccountRepository accountRepository) {
        return args -> {
            if (accountRepository.count() == 0) {
                accountRepository.save(new Account("ashutosh@mesh", "Ashutosh Kumar", new BigDecimal("5000.00")));
                accountRepository.save(new Account("priya@mesh", "Priya Sharma", new BigDecimal("2500.00")));
                accountRepository.save(new Account("campusstore@mesh", "Campus Mart", new BigDecimal("1000.00")));
            }
        };
    }
}