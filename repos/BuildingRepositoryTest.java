package com.employee.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import com.employee.dto.BuildingDropdownDTO;
import com.employee.entity.Building;
import com.employee.entity.Campus;
import com.employee.entity.City;

@DataJpaTest
@ActiveProfiles("test")
public class BuildingRepositoryTest {

    @Autowired
    private TestEntityManager entityManager;

    @Autowired
    private BuildingRepository buildingRepository;

    private Campus campus;
    private Building building;

    @BeforeEach
    void setUp() {
        campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Test Campus");
        campus.setIsActive(1);
        campus = entityManager.persist(campus);

        building = new Building();
        building.setBuildingId(1);
        building.setBuildingName("Main Block");
        building.setCampusId(campus);
        building.setIsActive(1);
        building.setIsMainBuilding(1);
        building = entityManager.persist(building);
        
        entityManager.flush();
    }

    @Test
    void testFindBuildingsByCampusId_Projection() {
        List<com.employee.dto.BuildingDropdownDTO> results = buildingRepository.findBuildingsByCampusId(campus.getCampusId());
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getName()).isEqualTo("Main Block");
    }

    @Test
    void testFindbyBuildingIdAndCampusId() {
        Building found = buildingRepository.findbyBuildingIdAndCampusId(1, 1);
        assertThat(found).isNotNull();
        assertThat(found.getBuildingName()).isEqualTo("Main Block");
    }

    @Test
    void testFindBuildingsByCampusId_Entity() {
        // Explicitly use Integer to call the other overloaded method
        List<Building> results = buildingRepository.findBuildingsByCampusId(Integer.valueOf(campus.getCampusId()));
        assertThat(results).isNotEmpty();
        assertThat(results.get(0).getBuildingId()).isEqualTo(1);
    }

    @Test
    void testFindMainBuildingByCampusId() {
        Optional<Building> found = buildingRepository.findMainBuildingByCampusId(campus.getCampusId());
        assertThat(found).isPresent();
        assertThat(found.get().getIsMainBuilding()).isEqualTo(1);
    }
}
