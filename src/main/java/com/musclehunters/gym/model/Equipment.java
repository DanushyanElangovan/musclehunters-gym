package com.musclehunters.gym.model;

import java.time.LocalDate;

/** A piece of gym equipment tracked for maintenance. */
public record Equipment(
        int id,
        String name,
        String category,
        int quantity,
        String condition,
        LocalDate purchasedOn) {
}
