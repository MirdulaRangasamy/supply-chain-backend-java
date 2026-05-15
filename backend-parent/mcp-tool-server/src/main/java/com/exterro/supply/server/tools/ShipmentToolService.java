package com.exterro.supply.server.tools;

import com.exterro.supply.server.entity.ShipmentEntity;
import com.exterro.supply.domain.ShipmentStatus; 
import com.exterro.supply.server.repository.ShipmentRepository;
import org.springframework.ai.mcp.annotation.McpTool;
import org.springframework.ai.mcp.annotation.McpToolParam;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class ShipmentToolService {

    private final ShipmentRepository repo;

    public ShipmentToolService(ShipmentRepository repo) {
        this.repo = repo;
    }

    // 1. CREATE
    @McpTool(description = "Creates a new shipment. Returns the new Shipment tracking ID.")
    public String createShipment(
            @McpToolParam(description = "The current location", required = true) String currentLocation,
            @McpToolParam(description = "The destination city", required = true) String destination,
            @McpToolParam(description = "Special notes or handling instructions", required = true) String notes) {
        
        ShipmentEntity newShipment = new ShipmentEntity();
        String newId = "SC-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        
        newShipment.setTrackingId(newId);
        newShipment.setCurrentLocation(currentLocation);
        newShipment.setDestination(destination);
        newShipment.setNotes(notes);
        // Assuming your enum has IN_TRANSIT or PENDING. Change if needed!
        newShipment.setStatus(ShipmentStatus.IN_TRANSIT); 
        newShipment.setEstimatedDelivery("TBD");

        repo.save(newShipment);
        return "Successfully created shipment! Tracking ID is: " + newId;
    }

    // 2. READ
    @McpTool(description = "Retrieves the current status and location of an existing shipment.")
    public String getShipmentDetails(
            @McpToolParam(description = "The tracking ID", required = true) String trackingId) {
        
        Optional<ShipmentEntity> shipmentOpt = repo.findById(trackingId);
        if (shipmentOpt.isEmpty()) {
            return "Error: Shipment " + trackingId + " not found in the database.";
        }
        
        ShipmentEntity s = shipmentOpt.get();
        return "Shipment " + s.getTrackingId() + " is currently at " + s.getCurrentLocation() + 
               ", heading to " + s.getDestination() + ". Status: " + s.getStatus();
    }

    // 3. UPDATE
    @McpTool(description = "Updates the status or destination of an existing shipment.")
    public String updateShipment(
            @McpToolParam(description = "The tracking ID", required = true) String trackingId,
            @McpToolParam(description = "The new status (e.g., DELAYED, REROUTED)", required = true) String newStatus,
            @McpToolParam(description = "The new destination city", required = true) String newDestination) {
        
        Optional<ShipmentEntity> shipmentOpt = repo.findById(trackingId);
        if (shipmentOpt.isEmpty()) {
            return "Error: Cannot update. Shipment " + trackingId + " not found.";
        }
        
        ShipmentEntity shipment = shipmentOpt.get();
        try {
            shipment.setStatus(ShipmentStatus.valueOf(newStatus.toUpperCase()));
        } catch (IllegalArgumentException e) {
            return "Error: Invalid status. Valid statuses are defined in the system.";
        }
        
        shipment.setDestination(newDestination);
        repo.save(shipment); 
        
        return "Shipment " + trackingId + " updated successfully. New status: " + shipment.getStatus() + 
               ", Rerouted to: " + shipment.getDestination();
    }

    // 4. DELETE
    @McpTool(description = "Cancels or deletes a shipment from the system.")
    public String cancelShipment(
            @McpToolParam(description = "The tracking ID to delete", required = true) String trackingId,
            @McpToolParam(description = "The reason for cancellation", required = true) String reason) {
        
        if (!repo.existsById(trackingId)) {
            return "Error: Cannot cancel. Shipment " + trackingId + " not found.";
        }
        
        repo.deleteById(trackingId);
        return "Shipment " + trackingId + " has been successfully deleted. Reason: " + reason;
    }
}