package com.incident.api;

public record BatchItemDto(Long employeeId, String personalNumber, Long rowNumber,
        String result, BatchItemMessageDto message) { }
