package com.inventory.model;

/**
 * Vendor class represents a supplier of products.
 */
public class Vendor {
    private String vendorId;
    private String name;
    private String description;
    private String contact;
    private String email;
    private String address;

    public Vendor() {
    }

    public Vendor(String vendorId, String name, String description, String contact, String email, String address) {
        this.vendorId = vendorId;
        this.name = name;
        this.description = description;
        this.contact = contact;
        this.email = email;
        this.address = address;
    }

    // Getters and Setters
    public String getVendorId() {
        return vendorId;
    }

    public void setVendorId(String vendorId) {
        this.vendorId = vendorId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    @Override
    public String toString() {
        return name + " (" + vendorId + ")";
    }
}
