


package com.workflowhub.backend.organisation.entity;

import com.workflowhub.backend.common.entity.BaseEntity;
import jakarta.persistence.*;



@Entity
@Table(name = "organization_locations")
public class OrganizationLocation extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
        name = "organization_id",
        nullable = false,
        foreignKey = @ForeignKey(name = "fk_organization_locations_organization")
    )
    private Organization organization;

    @Column(name = "location_name", nullable = false, length = 100)
    private String locationName;

    @Column(name = "address_line1", nullable = false, length = 255)
    private String addressLine1;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 100)
    private String state;

    @Column(nullable = false, length = 100)
    private String country;

    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

  

    @Column(name = "is_primary", nullable = false)
    private boolean primary;

    protected OrganizationLocation() {
    }

    public OrganizationLocation(
            Organization organization,
            String locationName,
            String addressLine1,
            String city,
            String state,
            String country,
            String postalCode,
         
            boolean primary
    ) {
        this.organization = organization;
        this.locationName = locationName;
        this.addressLine1 = addressLine1;
        this.city = city;
        this.state = state;
        this.country = country;
        this.postalCode = postalCode;
      
        this.primary = primary;
    }

    public Long getId() {
        return id;
    }

    public Organization getOrganization() {
        return organization;
    }

    public String getLocationName() {
        return locationName;
    }

    public String getAddressLine1() {
        return addressLine1;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getCountry() {
        return country;
    }

    public String getPostalCode() {
        return postalCode;
    }

    

    public boolean isPrimary() {
        return primary;
    }

    public void setOrganization(Organization organization) {
        this.organization = organization;
    }

    public void setLocationName(String locationName) {
        this.locationName = locationName;
    }

    public void setAddressLine1(String addressLine1) {
        this.addressLine1 = addressLine1;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setState(String state) {
        this.state = state;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode;
    }

   

    public void setPrimary(boolean primary) {
        this.primary = primary;
    }
}