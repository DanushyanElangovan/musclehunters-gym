package com.musclehunters.gym.model;

import java.time.LocalDate;

/** A membership payment recorded at the front desk. */
public record Payment(
        int id,
        String invoiceNo,
        int memberId,
        String memberCode,
        String memberName,
        String planName,
        double amount,
        LocalDate paidOn,
        String method,
        String note) {
}
