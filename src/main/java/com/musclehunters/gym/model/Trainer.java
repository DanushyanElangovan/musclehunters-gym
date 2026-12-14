package com.musclehunters.gym.model;

import java.time.LocalDate;

/** A coach / staff member. */
public record Trainer(
        int id,
        String name,
        String specialty,
        String phone,
        String email,
        double salary,
        LocalDate joinedOn,
        String status) {

    public boolean active() {
        return !"INACTIVE".equalsIgnoreCase(status);
    }
}
