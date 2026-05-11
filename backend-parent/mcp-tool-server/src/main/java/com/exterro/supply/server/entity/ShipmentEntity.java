package com.exterro.supply.server.entity;


import com.exterro.supply.domain.ShipmentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "shipments")
@Getter
@Setter
public class ShipmentEntity {

    @Id
    @Column(name = "tracking_id", length = 50)
    private String trackingId;

    @Column(name = "current_location")
    private String currentLocation;

    @Column(name = "destination")
    private String destination;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private ShipmentStatus status;

    @Column(name = "estimated_delivery")
    private String estimatedDelivery;

    @Column(name = "notes", length = 500)
    private String notes;
}
