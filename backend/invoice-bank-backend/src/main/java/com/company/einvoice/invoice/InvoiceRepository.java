package com.company.einvoice.invoice;

import com.company.einvoice.common.InvoiceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    List<Invoice> findByTenantId(Long tenantId);
    Optional<Invoice> findByInvoiceNumberAndTenantId(String invoiceNumber, Long tenantId);
    
    @Query("SELECT i FROM Invoice i WHERE i.tenant.id = :tenantId " +
           "AND (:status IS NULL OR i.status = :status) " +
           "AND (:customerId IS NULL OR i.customer.id = :customerId) " +
           "AND (:startDate IS NULL OR i.issueDate >= :startDate) " +
           "AND (:endDate IS NULL OR i.issueDate <= :endDate)")
    List<Invoice> findWithFilters(@Param("tenantId") Long tenantId,
                                   @Param("status") InvoiceStatus status,
                                   @Param("customerId") Long customerId,
                                   @Param("startDate") LocalDate startDate,
                                   @Param("endDate") LocalDate endDate);
    
    @Query("SELECT i FROM Invoice i WHERE i.tenant.id = :tenantId " +
           "AND i.dueDate < :date " +
           "AND i.status NOT IN ('PAID', 'CANCELLED')")
    List<Invoice> findOverdueInvoices(@Param("tenantId") Long tenantId, @Param("date") LocalDate date);
}

