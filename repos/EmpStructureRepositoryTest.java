package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpStructure;

@DataJpaTest
@ActiveProfiles("test")
public class EmpStructureRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpStructureRepository empStructureRepository;

    @Test
    void testFindByIdAndIsActive() {
        EmpStructure es = new EmpStructure();
        es.setStructreName("Zonal");
        es.setIsActive(1);
        es.setCreatedDate(LocalDateTime.now());
        es.setCreatedBy(1);
        es = entityManager.persist(es);
        entityManager.flush();

        Optional<EmpStructure> found = empStructureRepository.findByIdAndIsActive(es.getEmpStructureId(), 1);
        assertThat(found).isPresent();
    }
}
