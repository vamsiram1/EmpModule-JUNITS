package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.EmpPaymentType;

@DataJpaTest
@ActiveProfiles("test")
public class EmpPaymentTypeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private EmpPaymentTypeRepository empPaymentTypeRepository;

    @Test
    void testFindByIdAndIsActive() {
        EmpPaymentType type = new EmpPaymentType();
        type.setPayment_type("Bank Transfer");
        type.setIs_active(1);
        type = entityManager.persist(type);
        entityManager.flush();

        Optional<EmpPaymentType> found = empPaymentTypeRepository.findByIdAndIsActive(type.getEmp_payment_type_id(), 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByPayment_type() {
        EmpPaymentType type = new EmpPaymentType();
        type.setPayment_type("Bank Transfer");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        Optional<EmpPaymentType> found = empPaymentTypeRepository.findByPayment_type("Bank Transfer");
        assertThat(found).isPresent();
    }

    @Test
    void testFindByPayment_typeAndIsActive() {
        EmpPaymentType type = new EmpPaymentType();
        type.setPayment_type("Bank Transfer");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        Optional<EmpPaymentType> found = empPaymentTypeRepository.findByPayment_typeAndIsActive("Bank Transfer", 1);
        assertThat(found).isPresent();
    }

    @Test
    void testFindByIsActive() {
        EmpPaymentType type = new EmpPaymentType();
        type.setPayment_type("Bank Transfer");
        type.setIs_active(1);
        entityManager.persist(type);
        entityManager.flush();

        List<EmpPaymentType> results = empPaymentTypeRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
