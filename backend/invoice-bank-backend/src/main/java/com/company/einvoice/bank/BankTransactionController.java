package com.company.einvoice.bank;

import com.company.einvoice.bank.dto.BankTransactionDTO;
import com.company.einvoice.common.TransactionStatus;
import com.company.einvoice.common.dto.ApiResponse;
import com.company.einvoice.config.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/bank-transactions")
@RequiredArgsConstructor
public class BankTransactionController {
    
    private final BankTransactionRepository transactionRepository;
    private final BankSyncService bankSyncService;
    
    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<List<BankTransaction>>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long bankAccountId) {
        List<BankTransaction> transactions = bankSyncService.importFromFile(file, bankAccountId);
        return ResponseEntity.ok(ApiResponse.success("Transactions imported", transactions));
    }
    
    @PostMapping("/sync")
    public ResponseEntity<ApiResponse<List<BankTransaction>>> syncFromApi(@RequestParam Long bankAccountId) {
        List<BankTransaction> transactions = bankSyncService.syncFromApi(bankAccountId);
        return ResponseEntity.ok(ApiResponse.success("Transactions synced", transactions));
    }
    
    @GetMapping
    public ResponseEntity<ApiResponse<List<BankTransactionDTO>>> getTransactions(
            @RequestParam(required = false) TransactionStatus status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        Long tenantId = TenantContext.getCurrentTenant();
        List<BankTransaction> transactions = transactionRepository.findWithFilters(tenantId, status, startDate, endDate);
        List<BankTransactionDTO> dtos = transactions.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    @GetMapping("/unmatched")
    public ResponseEntity<ApiResponse<List<BankTransactionDTO>>> getUnmatchedTransactions() {
        Long tenantId = TenantContext.getCurrentTenant();
        List<BankTransaction> transactions = transactionRepository
                .findByStatusAndBankAccountTenantId(TransactionStatus.NEW, tenantId);
        List<BankTransactionDTO> dtos = transactions.stream().map(this::toDTO).collect(Collectors.toList());
        return ResponseEntity.ok(ApiResponse.success(dtos));
    }
    
    private BankTransactionDTO toDTO(BankTransaction transaction) {
        BankTransactionDTO dto = new BankTransactionDTO();
        dto.setId(transaction.getId());
        dto.setBankAccountId(transaction.getBankAccount().getId());
        dto.setTransactionDate(transaction.getTransactionDate());
        dto.setValueDate(transaction.getValueDate());
        dto.setDescription(transaction.getDescription());
        dto.setReference(transaction.getReference());
        dto.setAmount(transaction.getAmount());
        dto.setBalanceAfter(transaction.getBalanceAfter());
        dto.setCurrency(transaction.getCurrency());
        dto.setStatus(transaction.getStatus());
        if (transaction.getMatchedInvoice() != null) {
            dto.setMatchedInvoiceId(transaction.getMatchedInvoice().getId());
        }
        dto.setMatchConfidence(transaction.getMatchConfidence());
        dto.setMatchReason(transaction.getMatchReason());
        return dto;
    }
}

