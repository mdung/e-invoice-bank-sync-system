package com.company.einvoice.tenant;

import com.company.einvoice.common.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "tenants")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Tenant extends BaseEntity {
    
    @Column(nullable = false, unique = true)
    private String name;
    
    @Column(name = "tax_code", unique = true)
    private String taxCode;
    
    private String address;
    
    private String email;
    
    private String phone;
    
    @Column(name = "default_currency", length = 3)
    private String defaultCurrency = "USD";
    
    @Column(name = "logo_url")
    private String logoUrl;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
}

