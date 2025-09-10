// BusinessOwner.java
package com.halisaha.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;

@Entity
public class BusinessOwner extends User {

    private String businessName;
    private String pricingStrategy;

    @Column(name = "tenant_id")
    private String tenantId;

    public BusinessOwner() {
        super();
    }

    public BusinessOwner(String name, String email, String password) {
        super(name, email, password);
    }

    public BusinessOwner(String name, String email, String password, String businessName) {
        super(name, email, password);
        this.businessName = businessName;
    }

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getPricingStrategy() {
        return pricingStrategy;
    }

    public void setPricingStrategy(String pricingStrategy) {
        this.pricingStrategy = pricingStrategy;
    }

    public String getTenantId() {
        return tenantId;
    }

    public void setTenantId(String tenantId) {
        this.tenantId = tenantId;
    }
}