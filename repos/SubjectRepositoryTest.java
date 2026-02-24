package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Subject;

@DataJpaTest
@ActiveProfiles("test")
public class SubjectRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private SubjectRepository subjectRepository;

    @Test
    void testFindByIsActive() {
        Subject subject = new Subject();
        subject.setSubject_name("Mathematics");
        subject.setIsActive(1);
        entityManager.persist(subject);
        entityManager.flush();

        List<Subject> results = subjectRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
