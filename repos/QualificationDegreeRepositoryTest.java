package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Qualification;
import com.employee.entity.QualificationDegree;

@DataJpaTest
@ActiveProfiles("test")
public class QualificationDegreeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private QualificationDegreeRepository qualificationDegreeRepository;

    @Test
    void testFindByQualification_QualificationIdAndIsActive() {
        Qualification q = new Qualification();
        q.setQualification_name("Graduate");
        q.setIsActive(1);
        q = entityManager.persist(q);

        QualificationDegree qd = new QualificationDegree();
        qd.setDegree_name("B.Tech");
        qd.setQualification_id(q);
        qd.setIs_active(1);
        entityManager.persist(qd);
        
        entityManager.flush();

        List<QualificationDegree> results = qualificationDegreeRepository.findByQualification_QualificationIdAndIsActive(q.getQualification_id(), 1);
        assertThat(results).isNotEmpty();
    }
}
