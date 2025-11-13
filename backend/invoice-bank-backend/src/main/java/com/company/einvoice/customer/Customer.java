package com.company.einvoice.customer;

import com.company.einvoice.common.BaseEntity;
import com.company.einvoice.tenant.Tenant;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Customer extends BaseEntity {
    
    @Column(nullable = false)
    private String name;
    
    @Column(name = "tax_code")
    private String taxCode;
    
    private String address;
    
    private String email;
    
    private String phone;
    
    @Column(length = 3)
    private String currency = "USD";
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tenant_id", nullable = false)
    private Tenant tenant;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}

