package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Occupation;

@DataJpaTest
@ActiveProfiles("test")
public class OccupationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OccupationRepository occupationRepository;

    @Test
    void testFindByIsActive() {
        Occupation occ = new Occupation();
        occ.setOccupation_name("Software Engineer");
        occ.setIsActive(1);
        entityManager.persist(occ);
        entityManager.flush();

        List<Occupation> results = occupationRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
