package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Structure;

@DataJpaTest
@ActiveProfiles("test")
public class StructureRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private StructureRepository structureRepository;

    @Test
    void testFindByIsActive() {
        Structure s = new Structure();
        s.setEmpStructureId(1);
        s.setStructureName("Zonal");
        s.setIsActive(1);
        entityManager.persist(s);
        entityManager.flush();

        List<Structure> results = structureRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
