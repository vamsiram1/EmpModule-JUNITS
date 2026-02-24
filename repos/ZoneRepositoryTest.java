package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Zone;

@DataJpaTest
@ActiveProfiles("test")
public class ZoneRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private ZoneRepository zoneRepository;

    @Test
    void testBasicCrud() {
        Zone zone = new Zone();
        zone.setZoneId(1);
        zone.setZoneName("North Zone");
        entityManager.persist(zone);
        entityManager.flush();

        Optional<Zone> found = zoneRepository.findById(1);
        assertThat(found).isPresent();
    }
}
