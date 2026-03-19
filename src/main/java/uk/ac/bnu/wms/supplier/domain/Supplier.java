package uk.ac.bnu.wms.supplier.domain;

import java.util.Objects;
import java.util.UUID;

public final class Supplier {

    private final UUID id;
    private String name;
    private String contactName;
    private String email;
    private String phoneNumber;
    private boolean active;

    public Supplier(UUID id, String name, String contactName, String email, String phoneNumber, boolean active) {
        this.id = Objects.requireNonNull(id, "id must not be null");
        this.name = requireText(name, "name");
        this.contactName = requireText(contactName, "contactName");
        this.email = requireText(email, "email");
        this.phoneNumber = requireText(phoneNumber, "phoneNumber");
        this.active = active;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getContactName() {
        return contactName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public boolean isActive() {
        return active;
    }

    /**
     * Updates the editable supplier profile in one place so validation remains with the entity.
     */
    public void updateProfile(String name, String contactName, String email, String phoneNumber) {
        this.name = requireText(name, "name");
        this.contactName = requireText(contactName, "contactName");
        this.email = requireText(email, "email");
        this.phoneNumber = requireText(phoneNumber, "phoneNumber");
    }

    public void updateContactDetails(String email, String phoneNumber) {
        this.email = requireText(email, "email");
        this.phoneNumber = requireText(phoneNumber, "phoneNumber");
    }

    public void activate() {
        this.active = true;
    }

    public void deactivate() {
        this.active = false;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
