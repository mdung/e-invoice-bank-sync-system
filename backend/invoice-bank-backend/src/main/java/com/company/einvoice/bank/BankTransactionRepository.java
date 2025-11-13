package com.company.einvoice.bank;

import com.company.einvoice.common.TransactionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {
    List<BankTransaction> findByBankAccountId(Long bankAccountId);
    
    @Query("SELECT bt FROM BankTransaction bt WHERE bt.bankAccount.tenant.id = :tenantId " +
           "AND (:status IS NULL OR bt.status = :status) " +
           "AND (:startDate IS NULL OR bt.transactionDate >= :startDate) " +
           "AND (:endDate IS NULL OR bt.transactionDate <= :endDate)")
    List<BankTransaction> findWithFilters(@Param("tenantId") Long tenantId,
                                          @Param("status") TransactionStatus status,
                                          @Param("startDate") LocalDate startDate,
                                          @Param("endDate") LocalDate endDate);
    
    List<BankTransaction> findByStatusAndBankAccountTenantId(TransactionStatus status, Long tenantId);
    
    @Query("SELECT bt FROM BankTransaction bt WHERE bt.bankAccount.tenant.id = :tenantId " +
           "AND bt.amount = :amount " +
           "AND bt.transactionDate BETWEEN :startDate AND :endDate")
    List<BankTransaction> findPotentialMatches(@Param("tenantId") Long tenantId,
                                               @Param("amount") java.math.BigDecimal amount,
                                               @Param("startDate") LocalDate startDate,
                                               @Param("endDate") LocalDate endDate);
}

