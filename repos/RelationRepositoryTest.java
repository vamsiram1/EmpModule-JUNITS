package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Relation;

@DataJpaTest
@ActiveProfiles("test")
public class RelationRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private RelationRepository relationRepository;

    @Test
    void testBasicCrud() {
        Relation r = new Relation();
        r.setStudentRelationId(1);
        r.setStudentRelationType("Father");
        r.setIsActive(1);
        entityManager.persist(r);
        entityManager.flush();

        Optional<Relation> found = relationRepository.findById(1);
        assertThat(found).isPresent();
    }
}
