package com.parkflow.inventory.api.graphql;

import com.parkflow.inventory.api.dto.ParkingLotResponse;
import com.parkflow.inventory.api.dto.SpotResponse;
import com.parkflow.inventory.application.ParkingLotService;
import com.parkflow.inventory.application.SpotService;
import com.parkflow.inventory.domain.enums.ParkingLotStatus;
import com.parkflow.inventory.domain.enums.ParkingLotType;
import com.parkflow.inventory.domain.enums.PhysicalStatus;
import com.parkflow.inventory.domain.enums.SpotType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.graphql.GraphQlTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.graphql.test.tester.GraphQlTester;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@GraphQlTest(InventoryGraphController.class)
class InventoryGraphControllerTest {

    @Autowired
    private GraphQlTester graphQlTester;

    @MockitoBean
    private ParkingLotService parkingLotService;

    @MockitoBean
    private SpotService spotService;

    @Test
    void shouldReturnEmptyParkingLotsWhenNoBboxProvided() {
        String document = """
            query {
                parkingLots {
                    id
                    name
                }
            }
        """;

        graphQlTester.document(document)
            .execute()
            .path("parkingLots")
            .entityList(Object.class)
            .hasSize(0);
    }

    @Test
    void shouldResolveSpotsViaBatchMapping() {
        UUID lotId = UUID.randomUUID();
        ParkingLotResponse lot = new ParkingLotResponse(
                lotId, "Central Lot", "Main St 1", 50.0, 30.0,
                ParkingLotType.OPEN_AIR,
                BigDecimal.valueOf(5.0),
                null, null, "UTC",
                ParkingLotStatus.ACTIVE
        );
        when(parkingLotService.getAll()).thenReturn(List.of(lot));

        SpotResponse spot = new SpotResponse(
                UUID.randomUUID(), lotId, "A-1",
                SpotType.STANDARD,
                PhysicalStatus.FREE,
                null, 10.0, 20.0
        );
        when(spotService.getByParkingLotIds(any())).thenReturn(Map.of(lotId, List.of(spot)));

        String document = """
            query {
                parkingLots {
                    id
                    name
                    spots {
                        id
                        code
                        type
                        physicalStatus
                    }
                }
            }
        """;

        graphQlTester.document(document)
            .execute()
            .path("parkingLots[0].spots[0].code")
            .entity(String.class)
            .isEqualTo("A-1");
    }
}
