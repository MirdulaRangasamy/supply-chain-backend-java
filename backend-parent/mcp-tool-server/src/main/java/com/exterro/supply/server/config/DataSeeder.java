package com.exterro.supply.server.config;

import com.exterro.supply.server.entity.AppUser;
import com.exterro.supply.server.entity.ShipmentEntity;
import com.exterro.supply.domain.ShipmentStatus;
import com.exterro.supply.server.repository.AppUserRepository;
import com.exterro.supply.server.repository.ShipmentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final ShipmentRepository shipmentRepository; // Add this!

    public DataSeeder(AppUserRepository userRepository, ShipmentRepository shipmentRepository) {
        this.userRepository = userRepository;
        this.shipmentRepository = shipmentRepository;
    }

    @Override
    public void run(String... args) throws Exception {
        // 1. Seed Users
        if (userRepository.count() == 0) {
            System.out.println("Seeding Alice and Bob with REAL hashes...");
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            userRepository.save(new AppUser("alice", encoder.encode("pass"), "ROLE_MANAGER"));
            userRepository.save(new AppUser("bob", encoder.encode("pass"), "ROLE_OPERATOR"));
        }

        // 2. Seed Shipments
        if (shipmentRepository.count() == 0) {
            System.out.println("Seeding initial shipments (SC-100 & SC-998)...");
            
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
            
            shipmentRepository.save(s1);
            shipmentRepository.save(s2);
        }
        System.out.println("Database seeding complete!");
    }
}