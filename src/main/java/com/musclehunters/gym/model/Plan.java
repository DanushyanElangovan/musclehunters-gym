package com.musclehunters.gym.model;

/** A membership package sold by the gym. */
public record Plan(int id, String name, int durationDays, double price, String description) {

    public String durationLabel() {
        if (durationDays % 365 == 0) {
            int years = durationDays / 365;
            return years + (years == 1 ? " year" : " years");
        }
        if (durationDays % 30 == 0) {
            int months = durationDays / 30;
            return months + (months == 1 ? " month" : " months");
        }
        return durationDays + " days";
    }

    @Override
    public String toString() {
        return name;
    }
}
