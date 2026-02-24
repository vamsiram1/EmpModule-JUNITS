package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.MaritalStatus;

@DataJpaTest
@ActiveProfiles("test")
public class MaritalStatusRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private MaritalStatusRepository maritalStatusRepository;

    @Test
    void testFindByIdAndIsActive() {
        MaritalStatus status = new MaritalStatus();
        status.setMarital_status_id(1);
        status.setMarital_status_type("Single");
        status.setIsActive(1);
        entityManager.persist(status);
        entityManager.flush();

        Optional<MaritalStatus> found = maritalStatusRepository.findByIdAndIsActive(1, 1);
        assertThat(found).isPresent();
        assertThat(found.get().getMarital_status_type()).isEqualTo("Single");
    }

    @Test
    void testFindByIsActive() {
        MaritalStatus status = new MaritalStatus();
        status.setMarital_status_id(1);
        status.setMarital_status_type("Single");
        status.setIsActive(1);
        entityManager.persist(status);
        entityManager.flush();

        List<MaritalStatus> results = maritalStatusRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
