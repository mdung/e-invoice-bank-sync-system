package com.company.einvoice.bank;

import com.company.einvoice.common.BaseEntity;
import com.company.einvoice.common.IntegrationType;
import com.company.einvoice.tenant.Tenant;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "bank_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BankAccount extends BaseEntity {
    
    @Column(name = "bank_name", nullable = false)
    private String bankName;
    
    @Column(name = "account_number", nullable = false)
    private String accountNumber;
    
    private String iban;
    
    @Column(length = 3)
    private String currency = "USD";
    
    @Enumerated(EnumType.STRING)
    @Column(name = "integration_type", nullable = false)
    private IntegrationType integrationType = IntegrationType.MANUAL_FILE_UPLOAD;
    
    @Column(name = "api_url")
    private String apiUrl;
    
    @Column(name = "client_id")
    private String clientId;
    
    @Column(name = "client_secret")
    private String clientSecret;
    
    @Column(name = "api_key")
    private String apiKey;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "last_sync_at")
    private java.time.LocalDateTime lastSyncAt;
}

