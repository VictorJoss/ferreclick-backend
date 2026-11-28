package com.victordev.ferreclickbackend;

import com.victordev.ferreclickbackend.service.ICloudinaryService;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FerreclickBackendApplicationTests {

    @MockBean
    private ICloudinaryService cloudinaryService;

    @Test
    void contextLoads() {
    }

}
