package com.musclehunters.gym.model;

import java.time.LocalDateTime;

/** One gym visit: check-in and optional check-out. */
public record Attendance(
        int id,
        int memberId,
        String memberCode,
        String memberName,
        LocalDateTime checkIn,
        LocalDateTime checkOut) {

    public boolean stillInside() {
        return checkOut == null;
    }
}
