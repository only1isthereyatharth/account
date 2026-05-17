package com.banking.account.services;

import java.util.List;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.banking.account.dto.AccountRequest;
import com.banking.account.dto.AccountResponse;
import com.banking.account.entity.Account;
import com.banking.account.exception.ConflictException;
import com.banking.account.exception.ResourceNotFoundException;
import com.banking.account.repository.AccountRepository;

@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<AccountResponse> getAllAccounts() {
        return accountRepository.findAll()
            .stream()
            .map(this::mapAccountToResponse)
            .toList();
    }

    public AccountResponse getAccountById(Long id) {
        return mapAccountToResponse(findAccountById(id));
    }

    public AccountResponse createAccount(AccountRequest request) {
        boolean existingAccount = accountRepository.existsByAccountNumber(request.getAccountNumber());
        if (existingAccount) {
            throw new ConflictException("Account with number " + request.getAccountNumber() + " already exists");
        }

        Account newAccount = new Account();
        mapRequestToAccount(request, newAccount);

        try {
            return mapAccountToResponse(accountRepository.save(newAccount));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Account with number " + request.getAccountNumber() + " already exists");
        }
    }

    public AccountResponse updateAccount(Long id, AccountRequest request) {
        Account existingAccount = findAccountById(id);

        if (!existingAccount.getAccountNumber().equals(request.getAccountNumber())
                && accountRepository.existsByAccountNumber(request.getAccountNumber())) {
            throw new ConflictException("Account with number " + request.getAccountNumber() + " already exists");
        }

        mapRequestToAccount(request, existingAccount);

        try {
            return mapAccountToResponse(accountRepository.save(existingAccount));
        } catch (DataIntegrityViolationException exception) {
            throw new ConflictException("Account with number " + request.getAccountNumber() + " already exists");
        }
    }

    public void deleteAccount(Long id) {
        accountRepository.delete(findAccountById(id));
    }

    private Account findAccountById(Long id) {
        return accountRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + id));
    }

    private void mapRequestToAccount(AccountRequest request, Account account) {
        account.setAccountNumber(request.getAccountNumber());
        account.setAccountHolderName(request.getAccountHolderName());
        account.setBalance(request.getBalance());
        account.setAccountType(request.getAccountType());
    }

    private AccountResponse mapAccountToResponse(Account account) {
        AccountResponse response = new AccountResponse();
        response.setId(account.getId());
        response.setAccountNumber(account.getAccountNumber());
        response.setAccountHolderName(account.getAccountHolderName());
        response.setBalance(account.getBalance());
        response.setAccountType(account.getAccountType());
        return response;
    }
}
