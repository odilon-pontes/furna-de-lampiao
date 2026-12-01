package com.furnadelampiao;

import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Requer o Postgres do docker-compose no ar (banco furna_test_db, criado por scripts/init.sql).
 */
@SpringBootTest
@ActiveProfiles("test")
class FurnaDeLampiaoApplicationTests {

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @Test
    void contextoSobeEMapeiaAs15Entidades() {
        assertEquals(15, entityManagerFactory.getMetamodel().getEntities().size());
    }
}
