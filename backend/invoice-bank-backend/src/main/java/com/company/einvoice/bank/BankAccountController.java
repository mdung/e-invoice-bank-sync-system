package com.company.einvoice.bank;

import com.company.einvoice.common.dto.ApiResponse;
import com.company.einvoice.config.TenantContext;
import com.company.einvoice.tenant.Tenant;
import com.company.einvoice.tenant.TenantRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/bank-accounts")
@RequiredArgsConstructor
public class BankAccountController {
    
    private final BankAccountRepository bankAccountRepository;
    private final TenantRepository tenantRepository;
    
    @PostMapping
    public ResponseEntity<ApiResponse<BankAccount>> createAccount(@Valid @RequestBody BankAccount account) {
        Long tenantId = TenantContext.getCurrentTenant();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        account.setTenant(tenant);
        BankAccount saved = bankAccountRepository.save(account);
        return ResponseEntity.ok(ApiResponse.success("Bank account created", saved));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<BankAccount>>> getAccounts() {
        Long tenantId = TenantContext.getCurrentTenant();
        List<BankAccount> accounts = bankAccountRepository.findByTenantIdAndIsActiveTrue(tenantId);
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BankAccount>> getAccount(@PathVariable Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        if (!account.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Bank account does not belong to current tenant");
        }
        return ResponseEntity.ok(ApiResponse.success(account));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<BankAccount>> updateAccount(@PathVariable Long id, @Valid @RequestBody BankAccount updated) {
        Long tenantId = TenantContext.getCurrentTenant();
        BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        if (!account.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Bank account does not belong to current tenant");
        }
        
        account.setBankName(updated.getBankName());
        account.setAccountNumber(updated.getAccountNumber());
        account.setIban(updated.getIban());
        account.setCurrency(updated.getCurrency());
        account.setIntegrationType(updated.getIntegrationType());
        account.setApiUrl(updated.getApiUrl());
        account.setClientId(updated.getClientId());
        account.setClientSecret(updated.getClientSecret());
        account.setApiKey(updated.getApiKey());
        
        BankAccount saved = bankAccountRepository.save(account);
        return ResponseEntity.ok(ApiResponse.success("Bank account updated", saved));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteAccount(@PathVariable Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        BankAccount account = bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Bank account not found"));
        if (!account.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Bank account does not belong to current tenant");
        }
        account.setIsActive(false);
        bankAccountRepository.save(account);
        return ResponseEntity.ok(ApiResponse.success("Bank account deleted", null));
    }
}

