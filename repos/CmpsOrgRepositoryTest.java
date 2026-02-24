package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.dto.GenericDropdownDTO;
import com.employee.entity.Campus;
import com.employee.entity.CmpsOrg;
import com.employee.entity.Organization;

@DataJpaTest
@ActiveProfiles("test")
public class CmpsOrgRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private CmpsOrgRepository cmpsOrgRepository;

    @Test
    void testFindOrganizationsByCampusId() {
        Campus campus = new Campus();
        campus.setCampusName("Test Campus");
        campus.setIsActive(1);
        campus = entityManager.persist(campus);

        Organization org = new Organization();
        org.setOrganizationId(1);
        org.setOrganizationName("Test Org");
        org.setIsActive(1);
        org = entityManager.persist(org);

        CmpsOrg co = new CmpsOrg();
        co.setCmpsId(campus);
        co.setOrgId(org);
        co.setIsActive(1);
        entityManager.persist(co);
        
        entityManager.flush();

        List<GenericDropdownDTO> results = cmpsOrgRepository.findOrganizationsByCampusId(campus.getCampusId());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getName()).isEqualTo("Test Org");
    }
}
