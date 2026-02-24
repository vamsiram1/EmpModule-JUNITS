package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.CampusProfileView;

@DataJpaTest
@ActiveProfiles("test")
public class CampusProfileViewRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CampusProfileViewRepository campusProfileViewRepository;

    @Test
    void testFindCampusDetailsByCmpsId() {
        CampusProfileView view = new CampusProfileView();
        view.setCmpsId(1);
        view.setCmpsName("Test Campus");
        view.setCmpsCode("TC001");
        entityManager.persist(view);
        entityManager.flush();

        List<CampusProfileView> results = campusProfileViewRepository.findCampusDetailsByCmpsId(1);
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getCmpsName()).isEqualTo("Test Campus");
    }
}
