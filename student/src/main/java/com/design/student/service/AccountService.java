package com.design.student.service;

import com.design.student.entity.Account;
import com.design.student.repository.AccountRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Page<Account> getAll(String username, String role, Pageable pageable) {
        boolean hasFilters = (username != null && !username.trim().isEmpty())
                || (role != null && !role.trim().isEmpty());
        if (hasFilters) {
            return accountRepository.findByFilters(
                    username != null ? username : "",
                    role != null ? role : "",
                    pageable
            );
        }
        return accountRepository.findAll(pageable);
    }

    public Account save(Account account) {
        if (account.getUsername() == null || account.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("用户名不能为空");
        }
        if (account.getPassword() == null || account.getPassword().trim().isEmpty()) {
            throw new IllegalArgumentException("密码不能为空");
        }
        if (account.getRole() == null || account.getRole().trim().isEmpty()) {
            throw new IllegalArgumentException("角色不能为空");
        }
        if (accountRepository.existsByUsername(account.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        return accountRepository.save(account);
    }

    public Optional<Account> getById(Long id) {
        return accountRepository.findById(id);
    }

    public Account update(Long id, Account account) {
        if (!accountRepository.existsById(id)) {
            throw new IllegalArgumentException("账号不存在");
        }
        account.setId(id);
        return accountRepository.save(account);
    }

    public void delete(Long id) {
        accountRepository.deleteById(id);
    }

    public Optional<Account> login(String username, String password) {
        Optional<Account> accountOpt = accountRepository.findByUsername(username);
        if (accountOpt.isEmpty()) {
            return Optional.empty();
        }
        Account account = accountOpt.get();
        if (!account.getPassword().equals(password)) {
            return Optional.empty();
        }
        if ("停用".equals(account.getStatus())) {
            return Optional.empty();
        }
        return Optional.of(account);
    }

    public Account changePassword(String username, String newPassword) {
        Account account = accountRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("账号不存在"));
        account.setPassword(newPassword);
        return accountRepository.save(account);
    }
}
