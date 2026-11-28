package com.resolvenow.complaintservice.dto;

public enum ComplaintStatus {
    CREATED,
    ASSIGNED,
    IN_PROGRESS,
    RESOLVED,
    CLOSED;

    public static boolean isValid(String status) {
        if (status == null || status.isBlank()) {
            return false;
        }
        for (ComplaintStatus cs : values()) {
            if (cs.name().equalsIgnoreCase(status.trim())) {
                return true;
            }
        }
        return false;
    }
}
