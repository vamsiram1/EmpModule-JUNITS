package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.WoringMode;

@DataJpaTest
@ActiveProfiles("test")
public class WorkingModeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private WorkingModeRepository workingModeRepository;

    @Test
    void testFindByIdAndIsActive() {
        WoringMode mode = new WoringMode();
        mode.setWork_mode_type("WFH");
        mode.setIsActive(1);
        mode = entityManager.persist(mode);
        entityManager.flush();

        Optional<WoringMode> found = workingModeRepository.findByIdAndIsActive(mode.getEmp_work_mode_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByIsActive() {
        WoringMode mode = new WoringMode();
        mode.setWork_mode_type("WFH");
        mode.setIsActive(1);
        entityManager.persist(mode);
        entityManager.flush();

        List<WoringMode> results = workingModeRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
