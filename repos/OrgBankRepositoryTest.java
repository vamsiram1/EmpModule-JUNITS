package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.OrgBank;

@DataJpaTest
@ActiveProfiles("test")
public class OrgBankRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private OrgBankRepository orgBankRepository;

    @Test
    void testFindByIsActive() {
        OrgBank bank = new OrgBank();
        bank.setOrg_bank_id(1);
        bank.setBank_name("HDFC");
        bank.setIsActive(1);
        entityManager.persist(bank);
        entityManager.flush();

        List<OrgBank> results = orgBankRepository.findByIsActive(1);
        assertThat(results).isNotEmpty();
    }
}
