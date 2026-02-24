package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.BasicInfoDTO;
import com.employee.dto.EmployeeOnboardingDTO;
import com.employee.entity.EmpDetails;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.Employee;
import com.employee.entity.Gender;
import com.employee.entity.Category;
import com.employee.entity.Campus;
import com.employee.entity.EmployeeType;
import com.employee.entity.Qualification;
import com.employee.entity.WoringMode;
import com.employee.entity.JoiningAs;
import com.employee.entity.ModeOfHiring;
import com.employee.entity.BloodGroup;
import com.employee.entity.Relation;
import com.employee.entity.EmployeeStatus;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.SkillTestDetails;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.*;

@ExtendWith(MockitoExtension.class)
class EmployeeValidationServiceTest {

    @Mock private EmployeeRepository employeeRepository;
    @Mock private DepartmentRepository departmentRepository;
    @Mock private GenderRepository genderRepository;
    @Mock private BloodGroupRepository bloodGroupRepository;
    @Mock private CategoryRepository categoryRepository;
    @Mock private DesignationRepository designationRepository;
    @Mock private EmployeeTypeRepository employeeTypeRepository;
    @Mock private QualificationRepository qualificationRepository;
    @Mock private QualificationDegreeRepository qualificationDegreeRepository;
    @Mock private WorkingModeRepository workingModeRepository;
    @Mock private JoiningAsRepository joiningAsRepository;
    @Mock private ModeOfHiringRepository modeOfHiringRepository;
    @Mock private CountryRepository countryRepository;
    @Mock private StateRepository stateRepository;
    @Mock private CityRepository cityRepository;
    @Mock private RelationRepository relationRepository;
    @Mock private EmpDocTypeRepository empDocTypeRepository;
    @Mock private SubjectRepository subjectRepository;
    @Mock private SkillTestDetailsRepository skillTestDetlRepository;
    @Mock private CampusRepository campusRepository;
    @Mock private BuildingRepository buildingRepository;
    @Mock private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Mock private OrgBankRepository orgBankRepository;
    @Mock private OrgBankBranchRepository orgBankBranchRepository;
    @Mock private EmpDetailsRepository empDetailsRepository;
    @Mock private EmpPfDetailsRepository empPfDetailsRepository;

    @InjectMocks
    private EmployeeValidationService validationService;

    private EmployeeOnboardingDTO onboardingDTO;
    private BasicInfoDTO basicInfo;

    @BeforeEach
    void setUp() {
        onboardingDTO = new EmployeeOnboardingDTO();
        basicInfo = new BasicInfoDTO();
        onboardingDTO.setBasicInfo(basicInfo);
        
        // Setup minimal valid basicInfo
        basicInfo.setFirstName("John");
        basicInfo.setLastName("Doe");
        basicInfo.setDateOfJoin(new Date(System.currentTimeMillis()));
        basicInfo.setPrimaryMobileNo(9876543210L);
        basicInfo.setGenderId(1);
        basicInfo.setCategoryId(1);
        basicInfo.setBloodGroupId(1);
        basicInfo.setEmergencyPhNo("1234567890");
        basicInfo.setCasteId(1);
        basicInfo.setReligionId(1);
        basicInfo.setMaritalStatusId(1);
    }

    @Test
    void testPerformPreFlightChecks_NullData() {
        validationService.performPreFlightChecks(null);
        validationService.performPreFlightChecks(new EmployeeOnboardingDTO());
    }

    @Test
    void testPerformPreFlightChecks_StringLengths() {
        basicInfo.setFirstName("A".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.performPreFlightChecks(onboardingDTO));
        
        basicInfo.setFirstName("John");
        basicInfo.setLastName("B".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.performPreFlightChecks(onboardingDTO));
        
        basicInfo.setLastName("Doe");
        basicInfo.setEmail("C".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.performPreFlightChecks(onboardingDTO));
        
        // Success case with username substring
        basicInfo.setEmail("test@test.com");
        basicInfo.setFirstName("ShortName"); // Changed from 58 chars to "ShortName"
        validationService.performPreFlightChecks(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_NullDTO() {
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(null));
    }

    @Test
    void testValidateOnboardingData_RequiredFields() {
        // Missing First Name
        basicInfo.setFirstName(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        basicInfo.setFirstName(" ");
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Missing Last Name
        basicInfo.setFirstName("John");
        basicInfo.setLastName(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Missing DOJ
        basicInfo.setLastName("Doe");
        basicInfo.setDateOfJoin(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Missing Mobile
        basicInfo.setDateOfJoin(new Date(System.currentTimeMillis()));
        basicInfo.setPrimaryMobileNo(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        basicInfo.setPrimaryMobileNo(0L);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
    }

    @Test
    void testValidateOnboardingData_RepositoryLookups() {
        // Mock all required lookups to succeed first
        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));
        
        // Success case for lookups
        validationService.validateOnboardingData(onboardingDTO);

        // Gender not found
        when(genderRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(genderRepository.findById(1)).thenReturn(Optional.of(new Gender()));

        // Category not found
        when(categoryRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(categoryRepository.findById(1)).thenReturn(Optional.of(new Category()));

        // BloodGroup not found
        when(bloodGroupRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
    }

    @Test
    void testValidateOnboardingData_OptionalLookups() {
        lenient().when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        lenient().when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));

        // Reference EMP
        basicInfo.setReferenceEmpId(10);
        when(employeeRepository.findByIdAndIs_active(10, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(employeeRepository.findByIdAndIs_active(10, 1)).thenReturn(Optional.of(new Employee()));

        // Hired By
        basicInfo.setHiredByEmpId(20);
        when(employeeRepository.findByIdAndIs_active(20, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(employeeRepository.findByIdAndIs_active(20, 1)).thenReturn(Optional.of(new Employee()));

        // Manager
        basicInfo.setManagerId(30);
        when(employeeRepository.findByIdAndIs_active(30, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(employeeRepository.findByIdAndIs_active(30, 1)).thenReturn(Optional.of(new Employee()));

        // Campus
        basicInfo.setCampusId(5);
        when(campusRepository.findByCampusIdAndIsActive(5, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(campusRepository.findByCampusIdAndIsActive(5, 1)).thenReturn(Optional.of(new Campus()));

        // Employee Type
        basicInfo.setEmpTypeId(1);
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(new EmployeeType()));

        // Qualification
        basicInfo.setQualificationId(1);
        when(qualificationRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(qualificationRepository.findById(1)).thenReturn(Optional.of(new Qualification()));

        // Working Mode
        basicInfo.setEmpWorkModeId(1);
        when(workingModeRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(workingModeRepository.findById(1)).thenReturn(Optional.of(new WoringMode()));

        // Mode of Hiring
        basicInfo.setModeOfHiringId(1);
        when(modeOfHiringRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(modeOfHiringRepository.findById(1)).thenReturn(Optional.of(new ModeOfHiring()));

        // Emergency Relation
        basicInfo.setEmergencyRelationId(1);
        when(relationRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        when(relationRepository.findById(1)).thenReturn(Optional.of(new Relation()));
        
        // Final success call
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_JoinTypeReplacementFail() {
        lenient().when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        lenient().when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));
        when(joiningAsRepository.findById(3)).thenReturn(Optional.of(new JoiningAs()));

        basicInfo.setJoinTypeId(3);
        basicInfo.setReplacedByEmpId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        basicInfo.setReplacedByEmpId(0);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        basicInfo.setReplacedByEmpId(-1);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
    }

    @Test
    void testValidateOnboardingData_PreChaitanyaId() {
        lenient().when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        lenient().when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));

        basicInfo.setPreChaitanyaId(100);
        // preChaitanyaId must be inactive (is_active = 0)
        when(employeeRepository.findByIdAndIs_active(100, 0)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        when(employeeRepository.findByIdAndIs_active(100, 0)).thenReturn(Optional.of(new Employee()));
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_MissingMandatoryIds() {
        // Blood Group
        basicInfo.setBloodGroupId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        // Caste (Mandatory ID check)
        basicInfo.setBloodGroupId(1);
        basicInfo.setCasteId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        // Religion
        basicInfo.setCasteId(1);
        basicInfo.setReligionId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        // Marital Status
        basicInfo.setReligionId(1);
        basicInfo.setMaritalStatusId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Emergency Phone
        basicInfo.setMaritalStatusId(1);
        basicInfo.setEmergencyPhNo(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        basicInfo.setEmergencyPhNo("");
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
    }
    @Test
    void testValidateOnboardingData_JoinTypeReplacement() {
        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));
        when(joiningAsRepository.findById(3)).thenReturn(Optional.of(new JoiningAs()));

        basicInfo.setJoinTypeId(3); // Replacement
        // replacedByEmpId is missing
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));
        
        basicInfo.setReplacedByEmpId(100);
        when(employeeRepository.findById(100)).thenReturn(Optional.of(new Employee()));
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_AadhaarValidation() {
        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));

        // Layer 1: Pattern check (12 digits)
        basicInfo.setAdhaarNo(123L); // Short
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Layer 2: Verhoeff check (Invalid checksum)
        // A valid 12 digit number but not a valid Aadhaar checksum
        basicInfo.setAdhaarNo(223456789012L); 
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Valid Aadhaar
        // 821369724032 is a mathematically valid Verhoeff Aadhaar
        basicInfo.setAdhaarNo(821369724032L);
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_TempPayrollIdValidation() {
        lenient().when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        lenient().when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));

        basicInfo.setTempPayrollId("TEMP123");
        when(skillTestDetlRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(employeeRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateOnboardingData(onboardingDTO));

        // Found in SkillTest
        when(skillTestDetlRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(new SkillTestDetails()));
        validationService.validateOnboardingData(onboardingDTO);
        
        // Found in Employee
        when(skillTestDetlRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(employeeRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(new Employee()));
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testValidateOnboardingData_IdEdgeCases() {
        lenient().when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        lenient().when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        lenient().when(bloodGroupRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new BloodGroup()));

        // Case: ID is 0 (should skip repo lookup)
        basicInfo.setReferenceEmpId(0);
        basicInfo.setHiredByEmpId(0);
        basicInfo.setManagerId(0);
        basicInfo.setReportingManagerId(0);
        basicInfo.setReplacedByEmpId(0);
        basicInfo.setPreChaitanyaId(0);
        basicInfo.setCampusId(0);
        validationService.validateOnboardingData(onboardingDTO);
        
        // Case: ID is negative (should skip repo lookup)
        basicInfo.setReferenceEmpId(-1);
        validationService.validateOnboardingData(onboardingDTO);
    }

    @Test
    void testIsValidAadhaar_EdgeCases() {
        // Aadhaar should not be null for onboarding if it's being validated
        // but the method is private, so we test it via validateField or validateOnboardingData
        
        // Starts with 0
        basicInfo.setAdhaarNo(234567890123L); // Just to reset
        Map<String, Object> resp = validationService.validateField("aadhar", "023456789012");
        assertFalse((Boolean)resp.get("exists"));
        assertTrue(resp.get("message").toString().contains("Invalid Aadhaar"));

        // Starts with 1
        resp = validationService.validateField("aadhar", "123456789123");
        assertFalse((Boolean)resp.get("exists"));

        // Wrong length
        resp = validationService.validateField("aadhar", "222");
        assertFalse((Boolean)resp.get("exists"));
        
        // Non-numeric
        resp = validationService.validateField("aadhar", "ABCDEFGHIJKL");
        assertFalse((Boolean)resp.get("exists"));
    }

    @Test
    void testValidatePreparedEntities() {
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(null, null, null));
        
        Employee emp = new Employee();
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, null, null));
        
        emp.setFirst_name("John");
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, null, null));
        
        emp.setLast_name("Doe");
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, null, null));
        
        emp.setCreated_by(1);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, null, null));
        
        EmpDetails details = new EmpDetails();
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, details, null));
        
        details.setEmergency_ph_no("12345");
        validationService.validatePreparedEntities(emp, details, null);
        
        // EmpPfDetails created_by update
        EmpPfDetails pf = new EmpPfDetails();
        pf.setCreated_by(0);
        validationService.validatePreparedEntities(emp, details, pf);
        assertEquals(1, pf.getCreated_by());

        // Exception cases
        emp.setCreated_by(0);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, details, null));
        emp.setCreated_by(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validatePreparedEntities(emp, details, null));
    }

    @Test
    void testValidateEntityConstraints() {
        Employee emp = new Employee();
        EmpDetails details = new EmpDetails();
        
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        emp.setCreated_date(LocalDateTime.now());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        emp.setCreated_by(1);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        emp.setEmp_status_id(new EmployeeStatus());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        emp.setEmp_check_list_status_id(new EmployeeCheckListStatus());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        details.setCreated_date(LocalDateTime.now());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        details.setCreated_by(1);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        details.setFatherName("Bob");
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        details.setUanNo(1L); // Too small
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        
        details.setUanNo(100000000000L); // Valid range
        validationService.validateEntityConstraints(emp, details, null);
        
        // EmpPfDetails constraints
        EmpPfDetails pf = new EmpPfDetails();
        pf.setCreated_by(null); // Explicitly set to null because entity has a default value of 1
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, pf));
        
        pf.setCreated_date(LocalDateTime.now());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, pf));
        
        pf.setCreated_by(1);
        validationService.validateEntityConstraints(emp, details, pf);

        // created_by <= 0 cases
        emp.setCreated_by(0);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        emp.setCreated_by(1);
        details.setCreated_by(0);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, null));
        details.setCreated_by(1);
        pf.setCreated_by(0);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateEntityConstraints(emp, details, pf));
    }

    @Test
    void testValidateField_Aadhaar() {
        // Layer 1: Pattern
        Map<String, Object> resp = validationService.validateField("aadhar", "123");
        assertFalse((Boolean)resp.get("exists"));
        assertTrue(resp.get("message").toString().contains("12 numeric digits"));

        // Layer 2: Verhoeff
        resp = validationService.validateField("aadhar", "223456789012");
        assertTrue(resp.get("message").toString().contains("Mathematical validation failed"));

        // Layer 3: DB check
        when(empDetailsRepository.existsByAdhaar_no(821369724032L)).thenReturn(true);
        resp = validationService.validateField("aadhar", "821369724032");
        assertTrue((Boolean)resp.get("exists"));
        assertTrue(resp.get("message").toString().contains("already exists"));
        
        when(empDetailsRepository.existsByAdhaar_no(821369724032L)).thenReturn(false);
        resp = validationService.validateField("aadhar", "821369724032");
        assertFalse((Boolean)resp.get("exists"));
    }

    @Test
    void testValidateField_Others() {
        // SSC aliases
        when(employeeRepository.existsBySsc_no(123L)).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("ssc", "123").get("exists"));
        assertTrue((Boolean)validationService.validateField("ssc_no", "123").get("exists"));

        // PAN aliases
        when(empDetailsRepository.existsByPancard_no("ABCDE1234F")).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("pan", "ABCDE1234F").get("exists"));
        assertTrue((Boolean)validationService.validateField("pancard", "ABCDE1234F").get("exists"));
        assertTrue((Boolean)validationService.validateField("pancard_no", "ABCDE1234F").get("exists"));
        assertTrue((Boolean)validationService.validateField("pan no", "ABCDE1234F").get("exists"));

        // Mobile aliases
        when(employeeRepository.existsByPrimary_mobile_no(9876543210L)).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("mobile", "9876543210").get("exists"));
        assertTrue((Boolean)validationService.validateField("mobile no", "9876543210").get("exists"));
        assertTrue((Boolean)validationService.validateField("primary_mobile_no", "9876543210").get("exists"));

        // Email aliases
        when(employeeRepository.existsByEmail("test@test.com")).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("email", "test@test.com").get("exists"));
        assertTrue((Boolean)validationService.validateField("personal_email", "test@test.com").get("exists"));

        // ESI aliases
        when(empPfDetailsRepository.existsByEsi_no(123L)).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("esi", "123").get("exists"));
        assertTrue((Boolean)validationService.validateField("esino", "123").get("exists"));
        assertTrue((Boolean)validationService.validateField("esi_no", "123").get("exists"));

        // UAN aliases
        when(empDetailsRepository.existsByUanNo(123456789012L)).thenReturn(true);
        assertTrue((Boolean)validationService.validateField("uan", "123456789012").get("exists"));
        assertTrue((Boolean)validationService.validateField("uan no", "123456789012").get("exists"));
        assertTrue((Boolean)validationService.validateField("uan_no", "123456789012").get("exists"));
        
        // Default / Error
        assertTrue(validationService.validateField("invalid", "123").get("message").toString().contains("Invalid field"));
        assertTrue(validationService.validateField("ssc", "not_a_number").get("message").toString().contains("Invalid format"));
        
        // General Exception catch
        assertFalse((Boolean)validationService.validateField(null, "123").get("exists"));
        assertTrue(validationService.validateField(null, "123").get("message").toString().contains("Invalid field"));
    }

    @Test
    void testValidateBasicInfo() {
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(null, null));
        
        // Use mocks for successful validation
        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));

        validationService.validateBasicInfo(basicInfo, null);
        
        validationService.validateBasicInfo(basicInfo, ""); // Empty temp ID

        // Temp ID validation
        when(employeeRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(new Employee()));
        validationService.validateBasicInfo(basicInfo, "TEMP123");
        
        // Optional fields lookups in validateBasicInfo
        basicInfo.setReferenceEmpId(10);
        when(employeeRepository.findByIdAndIs_active(10, 1)).thenReturn(Optional.of(new Employee()));
        
        basicInfo.setHiredByEmpId(20);
        when(employeeRepository.findByIdAndIs_active(20, 1)).thenReturn(Optional.of(new Employee()));
        
        basicInfo.setManagerId(30);
        when(employeeRepository.findByIdAndIs_active(30, 1)).thenReturn(Optional.of(new Employee()));
        
        basicInfo.setReportingManagerId(40);
        when(employeeRepository.findByIdAndIs_active(40, 1)).thenReturn(Optional.of(new Employee()));
        
        basicInfo.setReplacedByEmpId(50);
        when(employeeRepository.findById(50)).thenReturn(Optional.of(new Employee()));
        
        basicInfo.setCampusId(5);
        when(campusRepository.findByCampusIdAndIsActive(5, 1)).thenReturn(Optional.of(new Campus()));
        
        basicInfo.setEmpTypeId(1);
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(new EmployeeType()));
        
        basicInfo.setEmpWorkModeId(1);
        when(workingModeRepository.findById(1)).thenReturn(Optional.of(new WoringMode()));
        
        basicInfo.setJoinTypeId(1);
        when(joiningAsRepository.findById(1)).thenReturn(Optional.of(new JoiningAs()));
        
        basicInfo.setModeOfHiringId(1);
        when(modeOfHiringRepository.findById(1)).thenReturn(Optional.of(new ModeOfHiring()));
        
        validationService.validateBasicInfo(basicInfo, "TEMP123");
    }

    @Test
    void testValidateBasicInfo_Failures() {
        // Required fields
        basicInfo.setFirstName(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        basicInfo.setFirstName("A".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        basicInfo.setFirstName("John");
        basicInfo.setLastName(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        basicInfo.setLastName("A".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        basicInfo.setLastName("Doe");
        basicInfo.setDateOfJoin(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        basicInfo.setDateOfJoin(new Date(System.currentTimeMillis()));
        basicInfo.setPrimaryMobileNo(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        basicInfo.setPrimaryMobileNo(9876543210L);
        basicInfo.setEmail("A".repeat(51));
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));

        // Lookups
        basicInfo.setEmail(null);
        when(genderRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        when(genderRepository.findById(anyInt())).thenReturn(Optional.of(new Gender()));
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
        
        // Join Type Replacement in Basic Info
        when(categoryRepository.findById(anyInt())).thenReturn(Optional.of(new Category()));
        when(joiningAsRepository.findById(3)).thenReturn(Optional.of(new JoiningAs()));
        basicInfo.setJoinTypeId(3);
        basicInfo.setReplacedByEmpId(null);
        assertThrows(ResourceNotFoundException.class, () -> validationService.validateBasicInfo(basicInfo, null));
    }
}
