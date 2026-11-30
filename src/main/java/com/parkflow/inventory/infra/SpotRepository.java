package com.parkflow.inventory.infra;

import com.parkflow.inventory.domain.Spot;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface SpotRepository extends JpaRepository<Spot, UUID> {
    @EntityGraph(attributePaths = {"parkingLot"})
    List<Spot> findByParkingLotId(UUID parkingLotId);

    @EntityGraph(attributePaths = {"parkingLot"})
    List<Spot> findByParkingLotIdIn(Collection<UUID> parkingLotIds);
}
