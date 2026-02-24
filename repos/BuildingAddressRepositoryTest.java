package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.entity.Building;
import com.employee.entity.BuildingAddress;
import com.employee.entity.Campus;

@DataJpaTest
@ActiveProfiles("test")
public class BuildingAddressRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BuildingAddressRepository buildingAddressRepository;

    private Building building;

    @BeforeEach
    void setUp() {
        Campus campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Test Campus");
        campus.setIsActive(1);
        entityManager.persist(campus);

        building = new Building();
        building.setBuildingId(1);
        building.setBuildingName("Main Block");
        building.setCampusId(campus);
        building.setIsActive(1);
        building = entityManager.persist(building);

        BuildingAddress address = new BuildingAddress();
        address.setBuilding(building);
        address.setAddress_type("PERMANENT");
        address.setIs_active(1);
        entityManager.persist(address);
        
        entityManager.flush();
    }

    @Test
    void testFindByBuildingIdAndAddressType() {
        BuildingAddress found = buildingAddressRepository.findByBuildingIdAndAddressType(building.getBuildingId(), "PERMANENT");
        assertThat(found).isNotNull();
        assertThat(found.getAddress_type()).isEqualTo("PERMANENT");
    }

    @Test
    void testFindAddressByBuildingId() {
        BuildingAddress found = buildingAddressRepository.findAddressByBuildingId(building.getBuildingId());
        assertThat(found).isNotNull();
        assertThat(found.getBuilding().getBuildingId()).isEqualTo(building.getBuildingId());
    }
}
