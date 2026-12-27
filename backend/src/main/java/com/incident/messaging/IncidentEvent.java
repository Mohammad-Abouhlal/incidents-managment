package com.incident.messaging;

public record IncidentEvent(
        String eventType,
        Long incidentId,
        Long departmentId,
        String insuranceCompany,
        String accidentLocation
) {
}

