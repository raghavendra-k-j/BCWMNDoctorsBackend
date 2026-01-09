package sentia.aryamba.clinic_mgmt.modules.pg.services;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@TestPropertySource(locations = "file:properties/application.properties")
public class GetPGOrderServiceTest {

    @Autowired
    private GetPGOrderService getPGOrderService;

    @Test
    void testGetOrderDetails() {
        getPGOrderService.fetchOrderDetails(1L, "order_S1QHHQm2wL3vYq");
    }

}