package com.enruta;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestDatabaseConfig.class)
class EnrutaApplicationTests {

    /** Falla si Spring no arranca, si no conecta con la base de datos o si falla una migración. */
    @Test
    void contextLoads() {
    }
}
