package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.*;
import com.employee.entity.*;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.*;
import org.springframework.test.util.ReflectionTestUtils;

@ExtendWith(MockitoExtension.class)
public class GetEmpDetailsServiceTest {

    @Mock
    private EmpQualificationRepository empQualificationRepository;
    @Mock
    private EmpFamilyDetailsRepository empFamilyDetailsRepo;
    @Mock
    private EmpExperienceDetailsRepository empExperienceDetailsRepo;
    @Mock
    private EmployeeRepository employeeRepo;
    @Mock
    private BankDetailsRepository bankDetailsRepository;
    @Mock
    private EmpSubjectRepository empSubjectRepository;
    @Mock
    private EmployeeProfileViewRepository profileRepo;
    @Mock
    private EmployeeOnboardingRepository employeeOnboardingRepo;
    @Mock
    private SkillTestResultRepository skillTestResultRepository;
    @Mock
    private EmpChequeDetailsRepository empChequeDetailsRepository;
    @Mock
    private SkillTestApprovalRepository skillTestApprovalRepository;
    @Mock
    private EmpDocumentsRepository empDocumentsRepository;
    @Mock
    private EmpaddressInfoRepository empAddressInfoRepo;
    @Mock
    private EmpOnboardingStatusViewRepository empOnboardingStatusViewRepository;
    @Mock
    private EmpPfDetailsRepository empPfDetailsRepository;
    @Mock
    private EmpDetailsRepository empDetailsRepository;

    @InjectMocks
    private GetEmpDetailsService getEmpDetailsService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(getEmpDetailsService, "empFamilyDetailsRepo", empFamilyDetailsRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "empExperienceDetailsRepo", empExperienceDetailsRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "employeeRepo", employeeRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "bankDetailsRepository", bankDetailsRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empSubjectRepository", empSubjectRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "profileRepo", profileRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "employeeOnboardingRepo", employeeOnboardingRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "skillTestResultRepository", skillTestResultRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empChequeDetailsRepository", empChequeDetailsRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "skillTestApprovalRepository", skillTestApprovalRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empDocumentsRepository", empDocumentsRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empAddressInfoRepo", empAddressInfoRepo);
        ReflectionTestUtils.setField(getEmpDetailsService, "empOnboardingStatusViewRepository", empOnboardingStatusViewRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empPfDetailsRepository", empPfDetailsRepository);
        ReflectionTestUtils.setField(getEmpDetailsService, "empDetailsRepository", empDetailsRepository);
    }

    @Test
    void testGetFamilyDetailsByEmpId() {
        int empId = 1;
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setEmp_family_detl_id(1);
        family.setFullName("John Doe");
        family.setAdhaarNo(123456789012L);
        family.setOccupation("Worker");
        
        Gender gender = new Gender(); gender.setGenderName("Male");
        family.setGender_id(gender);
        
        BloodGroup bloodGroup = new BloodGroup(); bloodGroup.setBloodGroupName("O+");
        family.setBlood_group_id(bloodGroup);
        
        Relation relation = new Relation(); relation.setStudentRelationType("Father");
        family.setRelation_id(relation);
        
        family.setIs_dependent(1);
        family.setIs_late("N");
        family.setEmail("john@example.com");
        family.setContact_no(9876543210L);
        family.setDate_of_birth(Date.valueOf(LocalDate.of(1970, 1, 1)));
        family.setIs_sri_chaitanya_emp(0);

        when(empFamilyDetailsRepo.findFamilyDetailsByEmpId(empId)).thenReturn(List.of(family));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("path/to/photo.jpg");
        when(empDocumentsRepository.findByEmpIdAndDocName(empId, "Family Group Photo")).thenReturn(List.of(doc));

        List<EmpFamilyDetailsDTO> result = getEmpDetailsService.getFamilyDetailsByEmpId(empId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("John Doe", result.get(0).getFullName());
        assertEquals("Male", result.get(0).getGender());
        assertEquals("O+", result.get(0).getBloodGroup());
        assertEquals("Father", result.get(0).getRelation());
        assertEquals("path/to/photo.jpg", result.get(0).getFamilyPhotoPath());
    }

    @Test
    void testGetFamilyDetailsByEmpId_NullFields() {
        int empId = 1;
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setEmp_family_detl_id(1);
        family.setGender_id(null);
        family.setBlood_group_id(null);
        family.setRelation_id(null);
        family.setParent_emp_id(null);

        when(empFamilyDetailsRepo.findFamilyDetailsByEmpId(empId)).thenReturn(List.of(family));
        when(empDocumentsRepository.findByEmpIdAndDocName(empId, "Family Group Photo")).thenReturn(new ArrayList<>());

        List<EmpFamilyDetailsDTO> result = getEmpDetailsService.getFamilyDetailsByEmpId(empId);

        assertNotNull(result);
        assertNull(result.get(0).getGender());
        assertNull(result.get(0).getBloodGroup());
        assertNull(result.get(0).getRelation());
        assertNull(result.get(0).getParentEmpPayrollId());
        assertNull(result.get(0).getFamilyPhotoPath());
    }

    @Test
    void testGetExperienceByTempPayrollId() {
        String tempPayrollId = "TEMP001";
        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmp_exp_detl_id(1);
        exp.setPre_organigation_name("Old Corp");
        exp.setDesignation("Developer");
        exp.setDate_of_join(Date.valueOf(LocalDate.of(2020, 1, 1)));
        exp.setDate_of_leave(Date.valueOf(LocalDate.of(2022, 1, 1)));
        exp.setLeaving_reason("Better opportunity");
        exp.setCompany_addr("123 Street");
        exp.setNature_of_duties("Coding");
        exp.setGross_salary(50000);

        when(empExperienceDetailsRepo.findExperienceByTempPayrollId(tempPayrollId)).thenReturn(List.of(exp));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("doc/path");
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type_id(1);
        doc.setEmp_doc_type_id(docType);
        
        when(empDocumentsRepository.findByExperienceId(1)).thenReturn(List.of(doc));

        List<EmpExperienceDetailsDTO> result = getEmpDetailsService.getExperienceByTempPayrollId(tempPayrollId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Old Corp", result.get(0).getCompanyName());
        assertEquals(new BigDecimal("50000"), result.get(0).getGrossSalaryPerMonth());
        assertEquals(1, result.get(0).getDocuments().size());
        assertEquals(1, result.get(0).getDocuments().size());
        assertEquals(1, result.get(0).getDocuments().get(0).getDocTypeId());
    }

    @Test
    void testGetExperienceByTempPayrollId_NoDocType() {
        String tempPayrollId = "TEMP001";
        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmp_exp_detl_id(1);
        exp.setPre_organigation_name("Old Corp");
        exp.setDesignation("Developer");
        exp.setDate_of_join(Date.valueOf(LocalDate.of(2020, 1, 1)));
        exp.setDate_of_leave(Date.valueOf(LocalDate.of(2022, 1, 1)));
        exp.setNature_of_duties("Coding");

        when(empExperienceDetailsRepo.findExperienceByTempPayrollId(tempPayrollId)).thenReturn(List.of(exp));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("doc/path");
        doc.setEmp_doc_type_id(null);
        
        when(empDocumentsRepository.findByExperienceId(1)).thenReturn(List.of(doc));

        List<EmpExperienceDetailsDTO> result = getEmpDetailsService.getExperienceByTempPayrollId(tempPayrollId);

        assertNotNull(result);
        assertNull(result.get(0).getDocuments().get(0).getDocTypeId());
    }

    @Test
    void testGetExperienceByPayrollId() {
        String payrollId = "EMP001";
        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmp_exp_detl_id(1);
        exp.setPre_organigation_name("Old Corp");
        exp.setDesignation("Developer");
        exp.setDate_of_join(Date.valueOf(LocalDate.of(2020, 1, 1)));
        exp.setDate_of_leave(Date.valueOf(LocalDate.of(2022, 1, 1)));
        exp.setLeaving_reason("Better opportunity");
        exp.setCompany_addr("123 Street");
        exp.setNature_of_duties("Coding");
        exp.setGross_salary(50000);

        when(empExperienceDetailsRepo.findExperienceByPayrollId(payrollId)).thenReturn(List.of(exp));
        when(empDocumentsRepository.findByExperienceId(anyInt())).thenReturn(new ArrayList<>());

        List<EmpExperienceDetailsDTO> result = getEmpDetailsService.getExperienceByPayrollId(payrollId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Old Corp", result.get(0).getCompanyName());
    }

    @Test
    void testGetCategoryInfo() {
        String tempPayrollId = "TEMP001";
        CategoryInfoDTO1 dto = new CategoryInfoDTO1();
        dto.setEmployeeType("FullTime");
        dto.setDepartment("Academic");
        dto.setSubject("Maths");
        when(empSubjectRepository.findCategoryInfoByPayrollId(tempPayrollId)).thenReturn(List.of(dto));

        List<CategoryInfoDTO1> result = getEmpDetailsService.getCategoryInfo(tempPayrollId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("FullTime", result.get(0).getEmployeeType());
    }

    @Test
    void testGetBankDetailsByTempPayrollId_Personal() {
        String tempPayrollId = "TEMP001";
        Employee employee = new Employee();
        employee.setEmp_id(1);
        
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(employee));
        
        BankDetails bd = new BankDetails();
        bd.setBankName("HDFC");
        bd.setBankBranch("Main");
        bd.setBankHolderName("John Doe");
        bd.setAccNo(12345L);
        bd.setIfscCode("HDFC001");
        bd.setAccType("PERSONAL");
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1)).thenReturn(List.of(bd));

        EmployeeBankDetailsResponseDTO result = getEmpDetailsService.getBankDetailsByTempPayrollId(tempPayrollId);

        assertNotNull(result);
        assertNotNull(result.getPersonalBankInfo());
        assertEquals("HDFC", result.getPersonalBankInfo().getBankName());
    }

    @Test
    void testGetBankDetailsByTempPayrollId_Salary() {
        String tempPayrollId = "TEMP001";
        Employee employee = new Employee();
        employee.setEmp_id(1);
        
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(employee));
        
        BankDetails bd = new BankDetails();
        bd.setBankName("SBI");
        bd.setAccType("SALARY");
        EmpPaymentType pt = new EmpPaymentType();
        pt.setPayment_type("Bank Transfer");
        bd.setEmpPaymentType(pt);
        bd.setPayableAt("City1");
        bd.setBankManagerName("Manager1");

        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1)).thenReturn(List.of(bd));

        EmployeeBankDetailsResponseDTO result = getEmpDetailsService.getBankDetailsByTempPayrollId(tempPayrollId);

        assertNotNull(result);
        assertNotNull(result.getSalaryAccountInfo());
        assertEquals("SBI", result.getSalaryAccountInfo().getBankName());
        assertEquals("Bank Transfer", result.getSalaryAccountInfo().getPaymentType());
        assertEquals("Manager1", result.getSalaryAccountInfo().getBankManagerName());
    }

    @Test
    void testGetBankDetailsByTempPayrollId_SalaryNoPaymentType() {
        String tempPayrollId = "TEMP001";
        Employee employee = new Employee();
        employee.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(employee));
        
        BankDetails bd = new BankDetails();
        bd.setAccType("SALARY");
        bd.setEmpPaymentType(null);

        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1)).thenReturn(List.of(bd));

        EmployeeBankDetailsResponseDTO result = getEmpDetailsService.getBankDetailsByTempPayrollId(tempPayrollId);

        assertNotNull(result);
        assertEquals("N/A", result.getSalaryAccountInfo().getPaymentType());
    }

    @Test
    void testGetBankDetailsByTempPayrollId_NotFound() {
        when(employeeRepo.findByTempPayrollId("NONE")).thenReturn(Optional.empty());
        assertThrows(RuntimeException.class, () -> getEmpDetailsService.getBankDetailsByTempPayrollId("NONE"));
    }

    @Test
    void testGetBankDetailsByTempPayrollId_NoBankDetails() {
        Employee employee = new Employee();
        employee.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1)).thenReturn(new ArrayList<>());
        assertThrows(RuntimeException.class, () -> getEmpDetailsService.getBankDetailsByTempPayrollId("EMP1"));
    }

    @Test
    void testGetProfileByPayrollId() {
        EmpProfileView view = new EmpProfileView();
        when(profileRepo.findByPayrollId("EMP1")).thenReturn(Optional.of(view));
        Optional<EmpProfileView> result = getEmpDetailsService.getProfileByPayrollId("EMP1");
        assertTrue(result.isPresent());
    }

    @Test
    void testGetEmployeeOnboardingByTempPayrollId() {
        EmployeeOnboardingView view = new EmployeeOnboardingView();
        when(employeeOnboardingRepo.findByTempPayrollId("TEMP1")).thenReturn(Optional.of(view));
        Optional<EmployeeOnboardingView> result = getEmpDetailsService.getEmployeeOnboardingByTempPayrollId("TEMP1");
        assertTrue(result.isPresent());
    }

    @Test
    void testGetManagerDetailsByTempPayrollId() {
        Employee emp = new Employee();
        Employee manager = new Employee();
        manager.setFirst_name("Boss");
        manager.setLast_name("Man");
        manager.setEmail("boss@example.com");
        manager.setPrimary_mobile_no(111L);
        Designation des = new Designation();
        des.setDesignation_name("VP");
        manager.setDesignation(des);
        manager.setTempPayrollId("MGR1");
        emp.setEmployee_manager_id(manager);

        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));

        ManagerDTO result = getEmpDetailsService.getManagerDetailsByTempPayrollId("EMP1");

        assertNotNull(result);
        assertEquals("Boss Man", result.getName());
        assertEquals("VP", result.getDesignation());
    }

    @Test
    void testGetManagerDetailsByTempPayrollId_NoManager() {
        Employee emp = new Employee();
        emp.setEmployee_manager_id(null);
        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));
        ManagerDTO result = getEmpDetailsService.getManagerDetailsByTempPayrollId("EMP1");
        assertNull(result);
    }
    
    @Test
    void testGetManagerDetailsByTempPayrollId_NoDesignation() {
        Employee emp = new Employee();
        Employee manager = new Employee();
        manager.setFirst_name("Boss");
        manager.setLast_name("Man");
        manager.setDesignation(null);
        emp.setEmployee_manager_id(manager);
        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));
        ManagerDTO result = getEmpDetailsService.getManagerDetailsByTempPayrollId("EMP1");
        assertNotNull(result);
        assertNull(result.getDesignation());
    }

    @Test
    void testGetReferenceDetailsByTempPayrollId() {
        Employee emp = new Employee();
        Employee ref = new Employee();
        ref.setFirst_name("Ref");
        ref.setLast_name("One");
        ref.setEmail("ref@example.com");
        ref.setPrimary_mobile_no(222L);
        Designation des = new Designation();
        des.setDesignation_name("Staff");
        ref.setDesignation(des);
        ref.setTempPayrollId("REF1");
        emp.setEmployee_reference(ref);

        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));

        ReferenceDTO result = getEmpDetailsService.getReferenceDetailsByTempPayrollId("EMP1");

        assertNotNull(result);
        assertEquals("Ref One", result.getName());
    }

    @Test
    void testGetReferenceDetailsByTempPayrollId_NoReference() {
        Employee emp = new Employee();
        emp.setEmployee_reference(null);
        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));
        ReferenceDTO result = getEmpDetailsService.getReferenceDetailsByTempPayrollId("EMP1");
        assertNull(result);
    }

    @Test
    void testGetReferenceDetailsByTempPayrollId_NoDesignation() {
        Employee emp = new Employee();
        Employee ref = new Employee();
        ref.setFirst_name("Ref");
        ref.setLast_name("One");
        ref.setDesignation(null);
        emp.setEmployee_reference(ref);
        when(employeeRepo.findByTempPayrollId("EMP1")).thenReturn(Optional.of(emp));
        ReferenceDTO result = getEmpDetailsService.getReferenceDetailsByTempPayrollId("EMP1");
        assertNotNull(result);
        assertNull(result.getDesignation());
    }

    @Test
    void testGetAgreementChequeInfo() {
        String tempPayrollId = "TEMP1";
        Employee emp = new Employee();
        emp.setEmp_id(1);
        emp.setAgreement_type("Type A");
        Organization org = new Organization();
        org.setOrganizationName("Org1");
        emp.setAgreement_org_id(org);

        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(emp));

        EmpChequeDetails cheque = new EmpChequeDetails();
        cheque.setEmpChequeDetailsId(10);
        cheque.setChequeNo(111111111L);
        cheque.setChequeBankName("Bank1");
        cheque.setChequeBankIfscCode("IFSC1");
        when(empChequeDetailsRepository.findByEmpId_emp_id(1)).thenReturn(List.of(cheque));

        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("CHEQUE_LINK_10_actual/path.pdf");
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), anyString())).thenReturn(Optional.of(doc));
        
        EmpDocuments agreementDoc = new EmpDocuments();
        agreementDoc.setDoc_path("ag/path.pdf");
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement")).thenReturn(List.of(agreementDoc));

        EmployeeAgreementDetailsDto result = getEmpDetailsService.getAgreementChequeInfo(tempPayrollId);

        assertNotNull(result);
        assertEquals("Org1", result.getAgreementCompany());
        assertEquals(1, result.getNoOfCheques());
        assertEquals("actual/path.pdf", result.getCheques().get(0).getChequePath());
    }

    @Test
    void testGetAgreementChequeInfo_ChequeNoPrefix() {
        String tempPayrollId = "TEMP1";
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(emp));
        EmpChequeDetails cheque = new EmpChequeDetails(); cheque.setEmpChequeDetailsId(10);
        when(empChequeDetailsRepository.findByEmpId_emp_id(1)).thenReturn(List.of(cheque));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("plain/path.pdf"); // No prefix
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), anyString())).thenReturn(Optional.of(doc));
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement")).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(new ArrayList<>());

        EmployeeAgreementDetailsDto result = getEmpDetailsService.getAgreementChequeInfo(tempPayrollId);
        assertEquals("plain/path.pdf", result.getCheques().get(0).getChequePath());
    }

    @Test
    void testGetAgreementChequeInfo_AgreementFallback() {
        String tempPayrollId = "TEMP1";
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(emp));
        when(empChequeDetailsRepository.findByEmpId_emp_id(1)).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement")).thenReturn(new ArrayList<>());
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("fallback/agreement.pdf");
        EmpDocType type = new EmpDocType(); type.setDoc_name("Special AGREEMENT");
        doc.setEmp_doc_type_id(type);
        doc.setCreated_date(LocalDateTime.now());
        
        EmpDocuments docOld = new EmpDocuments();
        docOld.setDoc_path("old/agreement.pdf");
        docOld.setEmp_doc_type_id(type);
        docOld.setCreated_date(LocalDateTime.now().minusDays(1));
        
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(docOld, doc));

        EmployeeAgreementDetailsDto result = getEmpDetailsService.getAgreementChequeInfo(tempPayrollId);
        assertEquals("fallback/agreement.pdf", result.getAgreementPath());
    }

    @Test
    void testGetAgreementChequeInfo_DocTypeNulls() {
        String tempPayrollId = "TEMP1";
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(emp));
        when(empChequeDetailsRepository.findByEmpId_emp_id(1)).thenReturn(new ArrayList<>());
        
        EmpDocuments doc1 = new EmpDocuments(); doc1.setEmp_doc_type_id(null);
        EmpDocuments doc2 = new EmpDocuments(); 
        EmpDocType type = new EmpDocType(); type.setDoc_name(null);
        doc2.setEmp_doc_type_id(type);
        
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(doc1, doc2));
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement")).thenReturn(new ArrayList<>());

        EmployeeAgreementDetailsDto result = getEmpDetailsService.getAgreementChequeInfo(tempPayrollId);
        assertNull(result.getAgreementPath());
    }

    @Test
    void testGetAgreementChequeInfo_ReduceElse() {
        String tempPayrollId = "TEMP1";
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId(tempPayrollId)).thenReturn(Optional.of(emp));
        when(empChequeDetailsRepository.findByEmpId_emp_id(1)).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement")).thenReturn(new ArrayList<>());

        EmpDocType type = new EmpDocType(); type.setDoc_name("AGREEMENT");
        EmpDocuments docOld = new EmpDocuments();
        docOld.setDoc_path("old.pdf");
        docOld.setEmp_doc_type_id(type);
        docOld.setCreated_date(LocalDateTime.now().minusDays(2));
        
        EmpDocuments docOlder = new EmpDocuments();
        docOlder.setDoc_path("older.pdf");
        docOlder.setEmp_doc_type_id(type);
        docOlder.setCreated_date(LocalDateTime.now().minusDays(5));
        
        // docOld.isAfter(docOlder) will be true, but what if they are reversed?
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(docOlder, docOld));

        EmployeeAgreementDetailsDto result = getEmpDetailsService.getAgreementChequeInfo(tempPayrollId);
        assertEquals("old.pdf", result.getAgreementPath());
    }

    @Test
    void testGetSkillTestApprovalDetails() {
        SkillTestApproval approval = new SkillTestApproval();
        when(skillTestApprovalRepository.findById("EMP1")).thenReturn(Optional.of(approval));
        Optional<SkillTestApproval> result = getEmpDetailsService.getSkillTestApprovalDetails("EMP1");
        assertTrue(result.isPresent());
    }

    @Test
    void testGetAllDocumentsByTempPayrollId() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        emp.setPayRollId("P1");
        emp.setTempPayrollId("T1");
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));

        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_id(100);
        EmpDocType type = new EmpDocType();
        type.setDoc_type_id(1);
        type.setDoc_name("ID");
        type.setDoc_type("National ID");
        doc.setEmp_doc_type_id(type);
        doc.setDoc_path("QUAL_LINK_1_actualpath.pdf");
        doc.setIs_verified(1);
        doc.setIs_active(1);

        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(doc));

        AllDocumentsDTO result = getEmpDetailsService.getAllDocumentsByTempPayrollId("T1");

        assertNotNull(result);
        assertEquals(1, result.getDocuments().size());
        assertEquals("1_actualpath.pdf", result.getDocuments().get(0).getDocPath());
    }

    @Test
    void testGetAllDocumentsByTempPayrollId_ChequePrefix() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("CHEQUE_LINK_22_cheque.pdf");
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(doc));

        AllDocumentsDTO result = getEmpDetailsService.getAllDocumentsByTempPayrollId("T1");
        assertEquals("22_cheque.pdf", result.getDocuments().get(0).getDocPath());
    }

    @Test
    void testGetAllDocumentsByTempPayrollId_NoPrefix() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("normal/path.pdf");
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(doc));

        AllDocumentsDTO result = getEmpDetailsService.getAllDocumentsByTempPayrollId("T1");
        assertEquals("normal/path.pdf", result.getDocuments().get(0).getDocPath());
    }

    @Test
    void testGetAllDocumentsByTempPayrollId_NullType() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_type_id(null);
        when(empDocumentsRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(doc));

        AllDocumentsDTO result = getEmpDetailsService.getAllDocumentsByTempPayrollId("T1");
        assertNull(result.getDocuments().get(0).getDocName());
    }

    @Test
    void testGetWorkingInfoByTempPayrollId() {
        Employee emp = new Employee();
        emp.setTempPayrollId("T1");
        emp.setDate_of_join(Date.valueOf(LocalDate.now()));
        
        Campus campus = new Campus();
        campus.setCampusName("C1");
        campus.setCmps_code("CC1");
        campus.setCmps_type("CT1");
        City city = new City(); city.setCityName("City1");
        campus.setCity(city);
        emp.setCampus_id(campus);
        
        Building building = new Building(); building.setBuildingName("B1");
        emp.setBuilding_id(building);
        
        Employee manager = new Employee(); manager.setFirst_name("M"); manager.setLast_name("G");
        emp.setEmployee_manager_id(manager);
        
        WoringMode wm = new WoringMode(); wm.setWork_mode_type("Hybrid");
        emp.setWorkingMode_id(wm);
        
        JoiningAs jt = new JoiningAs(); jt.setJoin_type("FullTime");
        emp.setJoin_type_id(jt);
        
        ModeOfHiring moh = new ModeOfHiring(); moh.setMode_of_hiring_name("Direct");
        emp.setModeOfHiring_id(moh);

        when(employeeRepo.findWorkingInfoByTempPayrollId("T1")).thenReturn(Optional.of(emp));

        WorkingInfoDTO result = getEmpDetailsService.getWorkingInfoByTempPayrollId("T1");

        assertNotNull(result);
        assertEquals("C1", result.getCampusName());
        assertEquals("B1", result.getBuildingName());
        assertEquals("M G", result.getManagerName());
        assertEquals("Hybrid", result.getWorkingModeType());
        assertEquals("Direct", result.getModeOfHiringType());
    }

    @Test
    void testGetHighestQualificationDetails() {
        Employee emp = new Employee();
        Qualification q = new Qualification();
        q.setQualification_name("PhD");
        emp.setQualification_id(q);
        
        EmpQualification eq = new EmpQualification();
        eq.setSpecialization("Physics");
        eq.setPassedout_year(2020);
        eq.setUniversity("Uni");
        eq.setInstitute("Inst");
        
        when(employeeRepo.findHighestQualificationDetailsByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        when(employeeRepo.findHighestEmpQualificationRecord("T1")).thenReturn(Optional.of(eq));

        QualificationInfoDTO result = getEmpDetailsService.getHighestQualificationDetails("T1");

        assertNotNull(result);
        assertEquals("PhD", result.getQualification());
        assertEquals("Physics", result.getSpecialisation());
    }

    @Test
    void testGetHighestQualificationDetails_NullFields() {
        Employee emp = new Employee();
        emp.setQualification_id(null);
        EmpQualification eq = new EmpQualification();
        eq.setQualification_degree_id(null);
        
        when(employeeRepo.findHighestQualificationDetailsByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        when(employeeRepo.findHighestEmpQualificationRecord("T1")).thenReturn(Optional.of(eq));

        QualificationInfoDTO result = getEmpDetailsService.getHighestQualificationDetails("T1");
        assertNull(result.getQualification());
        assertNull(result.getDegree());
    }

    @Test
    void testGetWorkingInfoByTempPayrollId_Comprehensive() {
        Employee emp = new Employee();
        emp.setTempPayrollId("T1");
        
        Campus campus = new Campus();
        campus.setCampusName("Main");
        City city = new City();
        city.setCityName("Hyd");
        campus.setCity(city);
        emp.setCampus_id(campus);
        
        Building building = new Building();
        building.setBuildingName("Block A");
        emp.setBuilding_id(building);
        
        WoringMode wm = new WoringMode();
        wm.setWork_mode_type("Remote");
        emp.setWorkingMode_id(wm);
        
        JoiningAs ja = new JoiningAs();
        ja.setJoin_type("Temporary");
        emp.setJoin_type_id(ja);
        
        ModeOfHiring moh = new ModeOfHiring();
        moh.setMode_of_hiring_name("Referral");
        emp.setModeOfHiring_id(moh);

        when(employeeRepo.findWorkingInfoByTempPayrollId("T1")).thenReturn(Optional.of(emp));

        WorkingInfoDTO result = getEmpDetailsService.getWorkingInfoByTempPayrollId("T1");
        assertEquals("Main", result.getCampusName());
        assertEquals("Hyd", result.getLocation());
        assertEquals("Block A", result.getBuildingName());
        assertEquals("Remote", result.getWorkingModeType());
        assertEquals("Temporary", result.getJoiningAsType());
        assertEquals("Referral", result.getModeOfHiringType());
    }

    @Test
    void testGetWorkingInfoByTempPayrollId_Nulls() {
        Employee emp = new Employee();
        emp.setCampus_id(null);
        emp.setBuilding_id(null);
        emp.setWorkingMode_id(null);
        emp.setJoin_type_id(null);
        emp.setModeOfHiring_id(null);

        when(employeeRepo.findWorkingInfoByTempPayrollId("T1")).thenReturn(Optional.of(emp));

        WorkingInfoDTO result = getEmpDetailsService.getWorkingInfoByTempPayrollId("T1");
        assertNull(result.getCampusName());
        assertNull(result.getBuildingName());
        assertNull(result.getWorkingModeType());
    }

    @Test
    void testGetEmpStatus() {
        EmpOnboardingStatusView view = new EmpOnboardingStatusView();
        when(empOnboardingStatusViewRepository.findAllDistinct()).thenReturn(List.of(view));
        List<EmpOnboardingStatusView> result = getEmpDetailsService.getEmpStatus();
        assertEquals(1, result.size());
    }

    @Test
    void testGetEmpStatusByCategoryName() {
        EmpOnboardingStatusView view = new EmpOnboardingStatusView();
        when(empOnboardingStatusViewRepository.findByCategoryName("Admin")).thenReturn(List.of(view));
        List<EmpOnboardingStatusView> result = getEmpDetailsService.getEmpStatusByCategoryName("Admin");
        assertEquals(1, result.size());
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        emp.setPayRollId("P1");
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setFullName("Member1");
        family.setIs_late("Y");
        family.setIs_dependent(1);
        family.setIs_sri_chaitanya_emp(1);
        family.setParent_emp_id(emp);
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(List.of(family));
        
        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setAddrs_type("PERM");
        State state = new State(); state.setStateName("ST1"); state.setStateId(1);
        Country country = new Country(); country.setCountryName("CN1"); country.setCountryId(1);
        addr.setState_id(state);
        addr.setCountry_id(country);
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(List.of(addr));

        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");

        assertNotNull(result);
        assertEquals(1, result.getFamilyMembers().size());
        assertEquals("ST1", result.getFamilyMembers().get(0).getState());
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo_CurrentOnly() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(new ArrayList<>());
        
        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setAddrs_type("CURR");
        State state = new State(); state.setStateName("ST_CURR");
        Country country = new Country(); country.setCountryName("CN_CURR");
        addr.setState_id(state);
        addr.setCountry_id(country);
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(List.of(addr));

        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");
        assertEquals(0, result.getFamilyMembers().size()); // No members but address check
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo_NullFields() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setRelation_id(null);
        family.setBlood_group_id(null);
        family.setGender_id(null);
        family.setIs_late("N");
        family.setIs_dependent(null);
        family.setIs_sri_chaitanya_emp(null);
        family.setParent_emp_id(null);
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(List.of(family));
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(new ArrayList<>());

        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");
        assertNull(result.getFamilyMembers().get(0).getRelation());
        assertNull(result.getFamilyMembers().get(0).getBloodGroup());
        assertNull(result.getFamilyMembers().get(0).getGenderId());
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo_ParentPayRollId() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setIs_late("Y");
        family.setIs_dependent(1);
        family.setIs_sri_chaitanya_emp(1);
        
        Employee parent = new Employee();
        parent.setEmp_id(2);
        parent.setPayRollId("PR1");
        family.setParent_emp_id(parent);
        
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(List.of(family));
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(new ArrayList<>());

        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");
        assertTrue(result.getFamilyMembers().get(0).getIsLate());
        assertTrue(result.getFamilyMembers().get(0).getIsDependent());
        assertEquals("PR1", result.getFamilyMembers().get(0).getParentEmpPayrollId());
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo_ParentPayRollIdEmpty() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setIs_sri_chaitanya_emp(1);
        Employee parent = new Employee();
        parent.setEmp_id(2);
        parent.setPayRollId(""); // Empty
        parent.setTempPayrollId("TR1");
        family.setParent_emp_id(parent);
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(List.of(family));
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(new ArrayList<>());
        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");
        assertEquals("TR1", result.getFamilyMembers().get(0).getParentEmpPayrollId());
    }

    @Test
    void testGetFamilyDetailsWithAddressInfo_ParentTempPayrollId() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setIs_sri_chaitanya_emp(1);
        Employee parent = new Employee();
        parent.setEmp_id(3);
        parent.setPayRollId(null);
        parent.setTempPayrollId("TR1");
        family.setParent_emp_id(parent);
        
        when(empFamilyDetailsRepo.findByEmployeeEntity(emp)).thenReturn(List.of(family));
        when(empAddressInfoRepo.findByEmployeeEntity(emp)).thenReturn(new ArrayList<>());

        FamilyInfoResponseDTO result = getEmpDetailsService.getFamilyDetailsWithAddressInfo("T1");
        assertEquals("TR1", result.getFamilyMembers().get(0).getParentEmpPayrollId());
    }

    @Test
    void testGetEmployeeDetailsByTempPayrollId() {
        FullBasicInfoDto dto = new FullBasicInfoDto();
        when(employeeRepo.findFullEmployeeDetailsByTempPayrollId("T1")).thenReturn(Optional.of(dto));
        FullBasicInfoDto result = getEmpDetailsService.getEmployeeDetailsByTempPayrollId("T1");
        assertNotNull(result);
    }

    @Test
    void testGetEmployeeAddresses() {
        AddressResponseDTO addr = new AddressResponseDTO();
        addr.setAddressType("PERM");
        when(empAddressInfoRepo.findAddressesByTempPayrollId("T1")).thenReturn(List.of(addr));
        Map<String, List<AddressResponseDTO>> result = getEmpDetailsService.getEmployeeAddresses("T1");
        assertTrue(result.containsKey("PERM"));
    }

    @Test
    void testGetQualificationsByTempPayrollId() {
        EmpQualification q = new EmpQualification();
        q.setEmp_qualification_id(1);
        Employee emp = new Employee(); emp.setEmp_id(1);
        q.setEmp_id(emp);
        Qualification qual = new Qualification(); qual.setQualification_id(10); qual.setQualification_name("BTech");
        q.setQualification_id(qual);
        
        when(empQualificationRepository.findByEmp_id_TempPayrollIdAndIsActive("T1", 1)).thenReturn(List.of(q));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("cert/path");
        EmpDocType type = new EmpDocType(); type.setDoc_type("Educational Document");
        doc.setEmp_doc_type_id(type);
        when(empDocumentsRepository.findByEmpIdAndDocTypeId(1, 10)).thenReturn(List.of(doc));

        List<QualificationDetailsDto> result = getEmpDetailsService.getQualificationsByTempPayrollId("T1");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("cert/path", result.get(0).getCertificatePath());
    }

    @Test
    void testGetQualificationsByTempPayrollId_NullEmpOrQual() {
        EmpQualification q = new EmpQualification();
        q.setEmp_qualification_id(1);
        q.setEmp_id(null); // Simulate null employee
        q.setQualification_id(null); // Simulate null qualification
        when(empQualificationRepository.findByEmp_id_TempPayrollIdAndIsActive("T1", 1)).thenReturn(List.of(q));
        
        List<QualificationDetailsDto> result = getEmpDetailsService.getQualificationsByTempPayrollId("T1");
        assertNotNull(result);
        assertEquals(1, result.size());
        assertNull(result.get(0).getQualificationName());
        assertNull(result.get(0).getCertificatePath());
    }

    @Test
    void testGetEmployeesWithSameInstitute() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        Qualification q = new Qualification(); q.setQualification_id(10); q.setQualification_name("PhD");
        emp.setQualification_id(q);
        when(employeeRepo.findByPayRollId("P1")).thenReturn(Optional.of(emp));
        
        EmpQualification eq = new EmpQualification();
        eq.setQualification_id(q);
        eq.setInstitute("IIT");
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(eq));
        
        Employee peer = new Employee();
        peer.setEmp_id(2);
        peer.setFirst_name("Peer");
        when(empQualificationRepository.findEmployeesByInstituteAndQualification("IIT", 10, 1)).thenReturn(List.of(peer));

        SameInstituteEmployeesDTO result = getEmployeesWithSameInstituteProxy("P1");

        assertNotNull(result);
        assertEquals("IIT", result.getInstitute());
        assertEquals(1, result.getEmployees().size());
    }

    @Test
    void testGetEmployeesWithSameInstitute_NoQualification() {
        Employee emp = new Employee(); emp.setQualification_id(null);
        when(employeeRepo.findByPayRollId("P1")).thenReturn(Optional.of(emp));
        assertThrows(ResourceNotFoundException.class, () -> getEmpDetailsService.getEmployeesWithSameInstitute("P1"));
    }

    @Test
    void testGetEmployeesWithSameInstitute_NoInstitute() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        Qualification q = new Qualification(); q.setQualification_id(10);
        emp.setQualification_id(q);
        when(employeeRepo.findByPayRollId("P1")).thenReturn(Optional.of(emp));
        
        EmpQualification eq = new EmpQualification();
        eq.setQualification_id(q);
        eq.setInstitute(null);
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(eq));
        
        assertThrows(ResourceNotFoundException.class, () -> getEmpDetailsService.getEmployeesWithSameInstitute("P1"));
    }

    @Test
    void testGetEmployeesWithSameInstitute_Limit4() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        Qualification q = new Qualification(); q.setQualification_id(10);
        emp.setQualification_id(q);
        when(employeeRepo.findByPayRollId("P1")).thenReturn(Optional.of(emp));
        EmpQualification eq = new EmpQualification(); eq.setQualification_id(q); eq.setInstitute("IIT");
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(List.of(eq));
        
        List<Employee> peers = new ArrayList<>();
        for(int i=0; i<6; i++) {
            Employee p = new Employee(); p.setEmp_id(i+2); p.setDesignation(null);
            peers.add(p);
        }
        when(empQualificationRepository.findEmployeesByInstituteAndQualification("IIT", 10, 1)).thenReturn(peers);

        SameInstituteEmployeesDTO result = getEmpDetailsService.getEmployeesWithSameInstitute("P1");
        assertEquals(4, result.getEmployees().size());
    }
    
    // Proxy method because the original might have private parts or complex logic
    private SameInstituteEmployeesDTO getEmployeesWithSameInstituteProxy(String pId) {
        return getEmpDetailsService.getEmployeesWithSameInstitute(pId);
    }

    @Test
    void testGetPfEsiDetailsByTempPayrollId() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        
        EmpDetails details = new EmpDetails();
        details.setUanNo(12345L);
        when(empDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(details));
        
        EmpPfDetails pf = new EmpPfDetails();
        pf.setEsi_no(8888L);
        pf.setPf_no("PF1");
        when(empPfDetailsRepository.findByEmployeeIdAndIsActive(1, 1)).thenReturn(Optional.of(pf));

        EmpPfEsiResponseDTO result = getEmpDetailsService.getPfEsiDetailsByTempPayrollId("T1");

        assertNotNull(result);
        assertEquals(12345L, result.getUanNo());
        assertEquals(8888L, result.getEsiNo());
    }

    @Test
    void testGetPfEsiDetailsByTempPayrollId_NoDetails() {
        Employee emp = new Employee(); emp.setEmp_id(1);
        when(employeeRepo.findByTempPayrollId("T1")).thenReturn(Optional.of(emp));
        when(empDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(empPfDetailsRepository.findByEmployeeIdAndIsActive(1, 1)).thenReturn(Optional.empty());

        EmpPfEsiResponseDTO result = getEmpDetailsService.getPfEsiDetailsByTempPayrollId("T1");
        assertNull(result.getUanNo());
        assertNull(result.getPfNo());
    }
}
