package com.banking.account.dto;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class AccountResponse {
    private Long id;

    private String accountNumber;

    private String accountType;

    private String accountHolderName;

    private BigDecimal balance;
}
