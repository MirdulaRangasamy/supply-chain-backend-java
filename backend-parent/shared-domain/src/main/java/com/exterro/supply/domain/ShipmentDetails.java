package com.exterro.supply.domain;

/**
 * Immutable record representing the state of a shipment.
 * This is the exact object the MCP Server will return to the AI Orchestrator.
 */
public record ShipmentDetails(
        String trackingId,
        String currentLocation,
        String destination,
        ShipmentStatus status,
        String estimatedDelivery,
        String notes
) {}