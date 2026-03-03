package com.design.student.config;

import com.design.student.entity.Account;
import com.design.student.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class AccountSeeder implements CommandLineRunner {

    private final AccountRepository accountRepository;

    public AccountSeeder(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public void run(String... args) {
        seed("stu", "123456", "STUDENT");
        seed("tea", "123456", "TEACHER");
        seed("admin", "123456", "ADMIN");
    }

    private void seed(String username, String password, String role) {
        if (accountRepository.existsByUsername(username)) {
            return;
        }
        Account account = new Account();
        account.setUsername(username);
        account.setPassword(password);
        account.setRole(role);
        account.setStatus("启用");
        accountRepository.save(account);
    }
}
