package com.exterro.supply.server.service;


import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.exterro.supply.domain.ShipmentDetails;
import com.exterro.supply.domain.ShipmentStatus;
import com.exterro.supply.server.entity.ShipmentEntity;
import com.exterro.supply.server.repository.ShipmentRepository;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SupplyChainService {

    private final ShipmentRepository repository;

    @PostConstruct
    public void seedDatabase() {
        if (repository.count() == 0) {
            ShipmentEntity s1 = new ShipmentEntity();
            s1.setTrackingId("SC-100");
            s1.setCurrentLocation("Chicago");
            s1.setDestination("New York");
            s1.setStatus(ShipmentStatus.IN_TRANSIT);
            s1.setEstimatedDelivery("2026-05-06");
            s1.setNotes("On schedule");
            
            ShipmentEntity s2 = new ShipmentEntity();
            s2.setTrackingId("SC-998");
            s2.setCurrentLocation("Denver");
            s2.setDestination("Seattle");
            s2.setStatus(ShipmentStatus.DELAYED);
            s2.setEstimatedDelivery("Unknown");
            s2.setNotes("Severe weather in Rockies");
            
            repository.save(s1);
            repository.save(s2);
        }
    }

    @McpTool(description = "Check the current status and location of a shipment by its tracking ID.")
    public ShipmentDetails getShipmentStatus(
            @McpToolParam(description = "The tracking ID of the shipment", required = true) String trackingId) {
        
        return repository.findById(trackingId)
                .map(this::mapToRecord)
                .orElse(new ShipmentDetails(trackingId, "Unknown", "Unknown", ShipmentStatus.PENDING, "N/A", "Not found"));
    }

    @Transactional
    @McpTool(description = "Reroutes a delayed shipment to a new destination warehouse.")
    public ShipmentDetails rerouteShipment(
            @McpToolParam(description = "The tracking ID", required = true) String trackingId,
            @McpToolParam(description = "The new destination warehouse city", required = true) String newDestination) {
        
        ShipmentEntity existing = repository.findById(trackingId)
                .orElseThrow(() -> new IllegalArgumentException("Shipment not found: " + trackingId));

        existing.setDestination(newDestination);
        existing.setStatus(ShipmentStatus.REROUTED);
        existing.setNotes("Emergency reroute requested by management.");
        existing.setEstimatedDelivery("Recalculating...");

        ShipmentEntity saved = repository.save(existing);
        return mapToRecord(saved);
    }

    // Mapper function: Converts DB Entity to our Shared Domain Record
    private ShipmentDetails mapToRecord(ShipmentEntity entity) {
        return new ShipmentDetails(
                entity.getTrackingId(),
                entity.getCurrentLocation(),
                entity.getDestination(),
                entity.getStatus(),
                entity.getEstimatedDelivery(),
                entity.getNotes()
        );
    }
}