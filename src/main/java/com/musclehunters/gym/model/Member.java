package com.musclehunters.gym.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** A gym member together with the plan currently attached to them. */
public record Member(
        int id,
        String code,
        String firstName,
        String lastName,
        String nic,
        String gender,
        String phone,
        String email,
        LocalDate dob,
        int planId,
        String planName,
        LocalDate joinDate,
        LocalDate expiryDate,
        String status,
        String notes) {

    public static final String ACTIVE = "ACTIVE";
    public static final String FROZEN = "FROZEN";

    public String fullName() {
        return (firstName + " " + lastName).trim();
    }

    public boolean frozen() {
        return FROZEN.equalsIgnoreCase(status);
    }

    public boolean expired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public long daysLeft() {
        if (expiryDate == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), expiryDate);
    }

    /** ACTIVE / EXPIRING / EXPIRED / FROZEN, derived from the expiry date. */
    public String displayStatus() {
        if (frozen()) {
            return "FROZEN";
        }
        long days = daysLeft();
        if (days < 0) {
            return "EXPIRED";
        }
        return days <= 7 ? "EXPIRING" : "ACTIVE";
    }

    public String initials() {
        String a = firstName == null || firstName.isBlank() ? "" : firstName.substring(0, 1);
        String b = lastName == null || lastName.isBlank() ? "" : lastName.substring(0, 1);
        return (a + b).toUpperCase();
    }
}
