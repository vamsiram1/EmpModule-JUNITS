package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.CostCenter;

@DataJpaTest
@ActiveProfiles("test")
public class CostCenterRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CostCenterRepository costCenterRepository;

    @Test
    void testBasicCrud() {
        CostCenter cc = new CostCenter();
        cc.setCostCenterName("Test Center");
        cc.setCostCenterCode("CC001");
        cc.setCreatedOn(LocalDateTime.now());
        cc.setCreatedBy(1);
        cc = entityManager.persist(cc);
        entityManager.flush();

        Optional<CostCenter> found = costCenterRepository.findById(cc.getCostCenterId());
        assertThat(found).isPresent();
        assertThat(found.get().getCostCenterName()).isEqualTo("Test Center");
    }
}
