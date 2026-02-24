package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Qualification;

@DataJpaTest
@ActiveProfiles("test")
public class QualificationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private QualificationRepository qualificationRepository;

    @Test
    void testFindByIsActive() {
        Qualification q = new Qualification();
        q.setQualification_name("Graduate");
        q.setIsActive(1);
        entityManager.persist(q);
        entityManager.flush();

        List<Qualification> results = qualificationRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
