package com.company.einvoice.customer;

import com.company.einvoice.config.TenantContext;
import com.company.einvoice.tenant.Tenant;
import com.company.einvoice.tenant.TenantRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CustomerService {
    
    private final CustomerRepository customerRepository;
    private final TenantRepository tenantRepository;
    
    @Transactional
    public Customer createCustomer(Customer customer) {
        Long tenantId = TenantContext.getCurrentTenant();
        Tenant tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Tenant not found"));
        customer.setTenant(tenant);
        return customerRepository.save(customer);
    }
    
    public List<Customer> getCustomers(String search) {
        Long tenantId = TenantContext.getCurrentTenant();
        if (search != null && !search.isEmpty()) {
            return customerRepository.searchByTenantId(tenantId, search);
        }
        return customerRepository.findByTenantIdAndIsActiveTrue(tenantId);
    }
    
    public Customer getCustomer(Long id) {
        Long tenantId = TenantContext.getCurrentTenant();
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Customer not found"));
        if (!customer.getTenant().getId().equals(tenantId)) {
            throw new RuntimeException("Customer does not belong to current tenant");
        }
        return customer;
    }
    
    @Transactional
    public Customer updateCustomer(Long id, Customer updated) {
        Customer customer = getCustomer(id);
        customer.setName(updated.getName());
        customer.setTaxCode(updated.getTaxCode());
        customer.setAddress(updated.getAddress());
        customer.setEmail(updated.getEmail());
        customer.setPhone(updated.getPhone());
        customer.setCurrency(updated.getCurrency());
        return customerRepository.save(customer);
    }
    
    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = getCustomer(id);
        customer.setIsActive(false);
        customerRepository.save(customer);
    }
}

