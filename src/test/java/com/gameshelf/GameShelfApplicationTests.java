package com.gameshelf;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/** Comprueba que el contexto de Spring arranca (con H2 en memoria, perfil test). */
@SpringBootTest
@ActiveProfiles("test")
class GameShelfApplicationTests {

    @Test
    void contextLoads() {
    }
}
