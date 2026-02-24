package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.PaymentMode;

@DataJpaTest
@ActiveProfiles("test")
public class PaymentModeRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private PaymentModeRepository paymentModeRepository;

    @Test
    void testBasicCrud() {
        PaymentMode mode = new PaymentMode();
        mode.setPayment_mode_id(1);
        mode.setPayment_type("CASH");
        mode.setCreated_by(1);
        entityManager.persist(mode);
        entityManager.flush();

        Optional<PaymentMode> found = paymentModeRepository.findById(1);
        assertThat(found).isPresent();
    }
}
