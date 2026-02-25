package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.SkillTestDetailsDto;
import com.employee.dto.SkillTestDetailsRequestDto;
import com.employee.dto.SkillTestDetailsResultDto;
import com.employee.dto.SkillTestResultDTO;
import com.employee.entity.*;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.*;

@ExtendWith(MockitoExtension.class)
class SkillTestDetailsServiceTest {

    @Mock
    private SkillTestDetailsRepository skillTestDetailsRepository;
    @Mock
    private CampusRepository campusrepository;
    @Mock
    private GenderRepository genderRepository;
    @Mock
    private QualificationRepository qualificationRepository;
    @Mock
    private JoiningAsRepository joiningAsRepository;
    @Mock
    private StreamRepository streamRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private EmployeeLevelRepository employeeLevelRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private GradeRepository graderepository;
    @Mock
    private StructureRepository structurerepository;
    @Mock
    private EmployeeTypeRepository employeeTypeRepository;
    @Mock
    private SkillTestResultRepository skilltestresultrepository;
    @Mock
    private CityRepository cityRepository;
    @Mock
    private BuildingRepository buildingRepository;
    @Mock
    private SkillTestApprovalStatusRepository skillTestApprovalStatusRepository;
    @Mock
    private SkillTestApprovalRepository skillTestApprovalRepository;
    @Mock
    private OrientationGroupRepository orientationGroupRepository;
    @Mock
    private com.employee.repository.OrientationRepository orientationRepository;
    @Mock
    private com.employee.repository.EmpDetailsRepository empDetailsRepository;

    @InjectMocks
    private SkillTestDetailsService skillTestDetailsService;

    private SkillTestDetailsRequestDto requestDto;
    private Employee employee;
    private Campus campus;

    @BeforeEach
    void setUp() {
        requestDto = new SkillTestDetailsRequestDto();
        requestDto.setCreatedBy(1);
        requestDto.setFirstName("John");
        requestDto.setLastName("Doe");
        requestDto.setDob(LocalDate.of(1990, 1, 1));
        requestDto.setAadhaarNo(123456789012L);

        campus = new Campus();
        campus.setCampusId(1);
        campus.setCode(123);

        employee = new Employee();
        employee.setEmp_id(1);
        employee.setCampus_id(campus);
    }

    @Test
    void testInitializeCounters() {
        Campus c1 = new Campus();
        c1.setCode(1);
        when(campusrepository.findAllWithCodeNotNull()).thenReturn(Arrays.asList(c1));
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey("TEMP1%")).thenReturn("TEMP10005");
        when(employeeRepository.findMaxTempPayrollIdByKey("TEMP1%")).thenReturn("TEMP10010");

        skillTestDetailsService.initializeCounters();
        
        verify(campusrepository).findAllWithCodeNotNull();
        verify(skillTestDetailsRepository).findMaxTempPayrollIdByKey("TEMP1%");
        verify(employeeRepository).findMaxTempPayrollIdByKey("TEMP1%");
    }

    @Test
    void testInitializeCounters_ExceptionHandling() {
        Campus c1 = new Campus();
        c1.setCode(1);
        when(campusrepository.findAllWithCodeNotNull()).thenReturn(Arrays.asList(c1));
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenThrow(new RuntimeException("DB Error"));

        assertDoesNotThrow(() -> skillTestDetailsService.initializeCounters());
    }

    @Test
    void testSaveSkillTestDetails_Success() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        
        // Aadhaar: Set to null to skip validation for this test
        requestDto.setAadhaarNo(null);

        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        requestDto.setGenderId(1);
        
        when(skillTestDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        SkillTestDetailsDto result = skillTestDetailsService.saveSkillTestDetails(requestDto, 1);

        assertNotNull(result);
        assertEquals("TEMP1230001", result.getTempPayrollId());
    }

    @Test
    void testSaveSkillTestDetails_InvalidInputs() {
        assertThrows(IllegalArgumentException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 0));
        
        requestDto.setCreatedBy(null);
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
        
        requestDto.setCreatedBy(1);
        when(employeeRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
    }

    @Test
    void testSaveSkillTestDetails_CampusNull() {
        employee.setCampus_id(null);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
    }

    @Test
    void testSaveSkillTestDetails_InvalidAadhaar() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        // The service checks uniqueness before length — mock both existsBy calls
        when(skillTestDetailsRepository.existsByAadhaar_no(anyLong())).thenReturn(false);
        when(empDetailsRepository.existsByAdhaar_no(anyLong())).thenReturn(false);

        requestDto.setAadhaarNo(123L); // Too short → fails the 12-digit regex
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));

        requestDto.setAadhaarNo(123456789012L); // 12 digits but Verhoeff checksum fails
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
    }

    @Test
    void testSaveSkillTestDetails_RelationsNotFound() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        requestDto.setAadhaarNo(null);
        
        requestDto.setGenderId(1);
        when(genderRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
    }

    @Test
    void testGetSkillTestDetailsByTempPayrollId() {
        SkillTestDetails entity = new SkillTestDetails();
        entity.setTempPayrollId("TEMP001");
        when(skillTestDetailsRepository.findActiveByTempPayrollId("TEMP001")).thenReturn(Optional.of(entity));

        SkillTestDetailsDto result = skillTestDetailsService.getSkillTestDetailsByTempPayrollId("TEMP001");
        assertNotNull(result);
        assertEquals("TEMP001", result.getTempPayrollId());
        
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.getSkillTestDetailsByTempPayrollId(null));
        when(skillTestDetailsRepository.findActiveByTempPayrollId("NONEXISTENT")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.getSkillTestDetailsByTempPayrollId("NONEXISTENT"));
    }

    @Test
    void testGetDetailsOfPassedEmployees() {
        SkillTestResult result = new SkillTestResult();
        SkillTestDetails details = new SkillTestDetails();
        details.setFirstName("John");
        details.setLastName("Doe");
        details.setTempPayrollId("TEMP001");
        result.setSkillTestDetlId(details);
        
        SkillTestApprovalStatus status = new SkillTestApprovalStatus();
        status.setStatusName("Passed");
        result.setSkillTestApprovalStatus(status);

        when(skilltestresultrepository.findTestResultsWithIds()).thenReturn(Arrays.asList(result));

        List<SkillTestDetailsResultDto> list = skillTestDetailsService.get_details_of_passed_employees();
        assertFalse(list.isEmpty());
        assertEquals("TEMP001", list.get(0).getTempPayrollId());
    }

    @Test
    void testGetDetailsOfPassedEmployees_Empty() {
        when(skilltestresultrepository.findTestResultsWithIds()).thenReturn(null);
        assertTrue(skillTestDetailsService.get_details_of_passed_employees().isEmpty());
    }

    @Test
    void testGetApprovalDetailsByTempPayrollId() {
        SkillTestApproval approval = new SkillTestApproval();
        when(skillTestApprovalRepository.findByTempEmployeeId("TEMP001")).thenReturn(Optional.of(approval));
        
        assertNotNull(skillTestDetailsService.getApprovalDetailsByTempPayrollId("TEMP001"));
        
        when(skillTestApprovalRepository.findByTempEmployeeId("NONE")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.getApprovalDetailsByTempPayrollId("NONE"));
    }

    @Test
    void testGetSkillTestResultsByPayrollId() {
        when(skilltestresultrepository.findSkillTestDetailsByPayrollId("TEMP001")).thenReturn(new ArrayList<>());
        assertNotNull(skillTestDetailsService.getSkillTestResultsByPayrollId("TEMP001"));
        
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.getSkillTestResultsByPayrollId(null));
    }

    @Test
    void testGetSkillTestList() {
        SkillTestDetails entity = new SkillTestDetails();
        entity.setFirstName("John");
        entity.setTempPayrollId("TEMP001");
        when(skillTestDetailsRepository.findByIsActive(1)).thenReturn(Arrays.asList(entity));

        List<com.employee.dto.SkillTestListDto> list = skillTestDetailsService.getSkillTestList();
        assertFalse(list.isEmpty());
        assertEquals("TEMP001", list.get(0).getTempPayrollId());
    }

    @Test
    void testUpdateSkillTestStatus() {
        SkillTestResult result = new SkillTestResult();
        when(skilltestresultrepository.findActiveByTempPayrollId("TEMP001")).thenReturn(Arrays.asList(result));
        
        SkillTestApprovalStatus status = new SkillTestApprovalStatus();
        when(skillTestApprovalStatusRepository.findById(2)).thenReturn(Optional.of(status));

        skillTestDetailsService.updateSkillTestStatus("TEMP001", 2, 1);
        
        verify(skilltestresultrepository).save(result);
        assertEquals(status, result.getSkillTestApprovalStatus());
    }

    @Test
    void testUpdateSkillTestStatus_Errors() {
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.updateSkillTestStatus(null, 2, 1));
        
        when(skilltestresultrepository.findActiveByTempPayrollId("TEMP001")).thenReturn(null);
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.updateSkillTestStatus("TEMP001", 2, 1));
        
        when(skilltestresultrepository.findActiveByTempPayrollId("TEMP001")).thenReturn(Arrays.asList(new SkillTestResult()));
        when(skillTestApprovalStatusRepository.findById(2)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> skillTestDetailsService.updateSkillTestStatus("TEMP001", 2, 1));
    }

    @Test
    void testApproveReject() {
        SkillTestResult result = new SkillTestResult();
        when(skilltestresultrepository.findActiveByTempPayrollId("TEMP001")).thenReturn(Arrays.asList(result));
        when(skillTestApprovalStatusRepository.findById(anyInt())).thenReturn(Optional.of(new SkillTestApprovalStatus()));

        skillTestDetailsService.approveSkillTestResult("TEMP001", 1);
        skillTestDetailsService.rejectSkillTestResult("TEMP001", 1);
        
        verify(skilltestresultrepository, times(2)).save(any());
    }

    @Test
    void testSaveSkillTestDetails_AllRelationsPresent() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);
        when(employeeRepository.findMaxTempPayrollIdByKey(anyString())).thenReturn(null);

        requestDto.setAadhaarNo(null); // Skip Aadhaar validation

        // Set all IDs
        requestDto.setGenderId(1);
        requestDto.setQualificationId(1);
        requestDto.setJoiningAsId(1);
        requestDto.setStreamId(1);
        requestDto.setSubjectId(1);
        requestDto.setEmp_level_id(1);
        requestDto.setEmp_grade_id(1);
        requestDto.setEmp_structure_id(1);
        requestDto.setEmpTypeId(1);
        requestDto.setGroupId(1);
        // cmpsId=1: service calls campusrepository.findById(1) TWICE —
        // once to derive the baseKey for the counter, and once for detailCampus.
        // We must return a Campus with a valid non-zero code BOTH times.
        requestDto.setCmpsId(1);
        requestDto.setCityId(1);
        requestDto.setBuildingId(1);

        // Campus with valid code so the "code == null || code == 0" guard passes
        Campus validCampus = new Campus();
        validCampus.setCampusId(1);
        validCampus.setCode(123);
        when(campusrepository.findById(1)).thenReturn(Optional.of(validCampus));

        // Mock all other repos
        when(genderRepository.findById(1)).thenReturn(Optional.of(new Gender()));
        when(qualificationRepository.findById(1)).thenReturn(Optional.of(new Qualification()));
        when(joiningAsRepository.findById(1)).thenReturn(Optional.of(new JoiningAs()));
        when(streamRepository.findById(1)).thenReturn(Optional.of(new Stream()));
        Subject mockSubject = new Subject();
        mockSubject.setSubject_id(1);
        mockSubject.setSubject_name("Science "); // with trailing space to test trim logic
        when(subjectRepository.findById(1)).thenReturn(Optional.of(mockSubject));
        when(employeeLevelRepository.findById(1)).thenReturn(Optional.of(new EmployeeLevel()));
        when(graderepository.findById(1)).thenReturn(Optional.of(new Grade()));
        when(structurerepository.findById(1)).thenReturn(Optional.of(new Structure()));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(new EmployeeType()));
        when(orientationGroupRepository.findById(1)).thenReturn(Optional.of(new OrientationGroup()));
        when(cityRepository.findById(1)).thenReturn(Optional.of(new City()));
        when(buildingRepository.findById(1)).thenReturn(Optional.of(new Building()));

        when(skillTestDetailsRepository.save(any())).thenAnswer(i -> {
            SkillTestDetails saved = (SkillTestDetails) i.getArguments()[0];
            saved.setSkillTestDetlId(100);
            return saved;
        });

        SkillTestDetailsDto result = skillTestDetailsService.saveSkillTestDetails(requestDto, 1);
        assertNotNull(result);
    }

    @Test
    void testSaveSkillTestDetails_NoRelations() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        // No IDs set in requestDto (default null/0)
        requestDto.setAadhaarNo(null);
        
        when(skillTestDetailsRepository.save(any())).thenAnswer(i -> {
            SkillTestDetails saved = (SkillTestDetails) i.getArguments()[0];
            return saved;
        });
        
        assertNotNull(skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
    }
    
    @Test
    void testGetSkillTestDetailsByTempPayrollId_FullEntity() {
        SkillTestDetails entity = new SkillTestDetails();
        entity.setTempPayrollId("TEMP001");
        
        // Populate all relations for convertToDto coverage
        Gender g = new Gender(); g.setGender_id(1); g.setGenderName("Male"); entity.setGender(g);
        Qualification q = new Qualification(); q.setQualification_id(1); q.setQualification_name("B.Tech"); entity.setQualification(q);
        JoiningAs j = new JoiningAs(); j.setJoin_type_id(1); j.setJoin_type("Fresher"); entity.setJoiningAs(j);
        Stream s = new Stream(); s.setStreamId(1); s.setStreamName("CS"); entity.setStream(s);
        Subject sub = new Subject(); sub.setSubject_id(1); sub.setSubject_name("Java"); entity.setSubject(sub);
        EmployeeLevel el = new EmployeeLevel(); el.setEmp_level_id(1); el.setLevel_name("L1"); entity.setEmployeeLevel(el);
        Grade gr = new Grade(); gr.setEmpGradeId(1); gr.setGradeName("A"); entity.setEmpGrade(gr);
        Structure st = new Structure(); st.setEmpStructureId(1); st.setStructureName("S1"); entity.setEmpStructure(st);
        EmployeeType et = new EmployeeType(); et.setEmp_type_id(1); et.setEmp_type("FullTime"); entity.setEmployeeType(et);
        OrientationGroup og = new OrientationGroup(); og.setGroupId(1); entity.setOrientationGroup(og);
        Campus c = new Campus(); c.setCampusId(1); entity.setCampus(c);
        City ci = new City(); ci.setCityId(1); entity.setCity(ci);
        Building b = new Building(); b.setBuildingId(1); entity.setBuilding(b);
        
        when(skillTestDetailsRepository.findActiveByTempPayrollId("TEMP001")).thenReturn(Optional.of(entity));
        
        SkillTestDetailsDto dto = skillTestDetailsService.getSkillTestDetailsByTempPayrollId("TEMP001");
        assertNotNull(dto.getGenderName());
        assertNotNull(dto.getQualificationName());
        assertEquals(1, dto.getGroupId());
    }

    @Test
    void testGet_details_of_passed_employees_Full() {
        SkillTestResult result = new SkillTestResult();
        SkillTestDetails details = new SkillTestDetails();
        details.setFirstName("John");
        details.setLastName("Doe");
        details.setTempPayrollId("TEMP001");
        
        Employee emp = new Employee(); emp.setPayRollId("PAY001");
        details.setEmpId(emp);
        
        City city = new City(); city.setCityName("Hyd"); details.setCity(city);
        Campus campus = new Campus(); campus.setCampusName("C1"); details.setCampus(campus);
        Gender gender = new Gender(); gender.setGenderName("Male"); details.setGender(gender);
        
        result.setSkillTestDetlId(details);
        SkillTestApprovalStatus status = new SkillTestApprovalStatus(); status.setStatusName("Passed");
        result.setSkillTestApprovalStatus(status);
        
        when(skilltestresultrepository.findTestResultsWithIds()).thenReturn(Collections.singletonList(result));
        
        List<SkillTestDetailsResultDto> list = skillTestDetailsService.get_details_of_passed_employees();
        assertEquals("PAY001", list.get(0).getEmployeeNumber());
        assertEquals("Hyd", list.get(0).getCity());
        assertEquals("Male", list.get(0).getGender());
    }
    
    @Test
    void testGet_details_of_passed_employees_Nulls() {
        SkillTestResult result = new SkillTestResult();
        SkillTestDetails details = new SkillTestDetails();
        details.setTempPayrollId("TEMP001");
        // Null name, null city, etc.
        
        result.setSkillTestDetlId(details);
        // Null status
        
        when(skilltestresultrepository.findTestResultsWithIds()).thenReturn(Collections.singletonList(result));
        
        List<SkillTestDetailsResultDto> list = skillTestDetailsService.get_details_of_passed_employees();
        assertEquals("N/A", list.get(0).getCity());
        assertEquals("N/A", list.get(0).getCampus());
        assertEquals("N/A", list.get(0).getGender());
        assertEquals("N/A", list.get(0).getEmployeeNumber());
        assertEquals("N/A", list.get(0).getStatus());
    }

    @Test
    void testGetSkillTestList_Full() {
        SkillTestDetails entity = new SkillTestDetails();
        entity.setFirstName("John"); entity.setLastName("Doe");
        entity.setTempPayrollId("TEMP001");
        Employee emp = new Employee(); emp.setPayRollId("PAY001"); entity.setEmpId(emp);
        City city = new City(); city.setCityName("Hyd"); entity.setCity(city);
        Campus campus = new Campus(); campus.setCampusName("C1"); entity.setCampus(campus);
        Gender gender = new Gender(); gender.setGenderName("Male"); entity.setGender(gender);
        
        when(skillTestDetailsRepository.findByIsActive(1)).thenReturn(Collections.singletonList(entity));
        
        var list = skillTestDetailsService.getSkillTestList();
        assertEquals("PAY001", list.get(0).getEmployeeNumber());
        assertEquals("Hyd", list.get(0).getCity());
    }

    @Test
    void testGetSkillTestList_Nulls() {
        SkillTestDetails entity = new SkillTestDetails();
        entity.setTempPayrollId("TEMP001");
        // Null everything else
        
        when(skillTestDetailsRepository.findByIsActive(1)).thenReturn(Collections.singletonList(entity));
        
        var list = skillTestDetailsService.getSkillTestList();
        assertEquals("N/A", list.get(0).getCity());
        assertEquals("N/A", list.get(0).getCampus());
        assertEquals("N/A", list.get(0).getGender());
        assertEquals("N/A", list.get(0).getEmployeeNumber());
    }
    @Test
    void testSaveSkillTestDetails_MaxIdExists() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        requestDto.setAadhaarNo(null);
        
        Campus c = new Campus();
        c.setCode(1);
        employee.setCampus_id(c);
        
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey("TEMP1%")).thenReturn("TEMP10005");
        when(employeeRepository.findMaxTempPayrollIdByKey("TEMP1%")).thenReturn(null);
        
        when(skillTestDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        SkillTestDetailsDto result = skillTestDetailsService.saveSkillTestDetails(requestDto, 1);
        assertEquals("TEMP10006", result.getTempPayrollId());
    }

    @Test
    void testSaveSkillTestDetails_IdGenerationException() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        requestDto.setAadhaarNo(null);
        
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey(anyString())).thenThrow(new RuntimeException("DB specific error"));
        
        RuntimeException ex = assertThrows(RuntimeException.class, () -> skillTestDetailsService.saveSkillTestDetails(requestDto, 1));
        assertEquals("DB specific error", ex.getMessage());
    }

    @Test
    void testSaveSkillTestDetails_IdParsingException() {
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        requestDto.setAadhaarNo(null);
        
        Campus c = new Campus(); c.setCode(1); employee.setCampus_id(c);
        
        // Return a value that causes NumberFormatException
        when(skillTestDetailsRepository.findMaxTempPayrollIdByKey("TEMP1%")).thenReturn("TEMP1INVALID");
        
        when(skillTestDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        
        // This should not throw, but swallow exception and use nextId = 1
        SkillTestDetailsDto result = skillTestDetailsService.saveSkillTestDetails(requestDto, 1);
        assertEquals("TEMP10001", result.getTempPayrollId());
    }
}
