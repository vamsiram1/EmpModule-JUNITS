package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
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

@ExtendWith(MockitoExtension.class)
class HREmpDetlServiceTest {

    @InjectMocks
    private HREmpDetlService hrEmpDetlService;

    @Mock private EmpFamilyDetailsRepository empFamilyDetailsRepository;
    @Mock private EmpaddressInfoRepository empAddressInfoRepository;
    @Mock private EmployeeRepository employeeRepository;
    @Mock private BankDetailsRepository bankDetailsRepository;
    @Mock private EmpSubjectRepository empSubjectRepository;
    @Mock private EmpExperienceDetailsRepository empExperienceDetailsRepository;
    @Mock private CampusContactRepository campusContactRepository;
    @Mock private EmpBasicInfoViewRepo employeeBasicInfoRepository;
    @Mock private EmpChequeDetailsRepository empChequeDetailsRepository;
    @Mock private EmpQualificationRepository empQualificationRepository;
    @Mock private OrganizationRepository organizationRepository;
    @Mock private EmpDocumentsRepository empDocumentsRepository;
    @Mock private EmpDocTypeRepository empDocTypeRepository;

    private Employee employee;
    private String payrollId = "EMP123";

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmp_id(1);
        employee.setPayRollId(payrollId);
        employee.setFirst_name("John");
        employee.setLast_name("Doe");
    }

    @Test
    void testGetFamilyMembersByPayrollId_Success() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("photo.jpg");
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Family Group Photo"))
            .thenReturn(Collections.singletonList(doc));

        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setEmp_family_detl_id(1);
        family.setFullName("Jane Doe");
        family.setAdhaarNo(1234L);
        family.setOccupation("Engineer");
        family.setIs_sri_chaitanya_emp(1);
        
        Gender gender = new Gender();
        gender.setGenderName("Female");
        gender.setGender_id(2);
        family.setGender_id(gender);

        BloodGroup bg = new BloodGroup();
        bg.setBloodGroupName("O+");
        bg.setBloodGroupId(1);
        family.setBlood_group_id(bg);

        Relation relation = new Relation();
        relation.setStudentRelationType("Spouse");
        relation.setStudentRelationId(1);
        family.setRelation_id(relation);

        Employee parent = new Employee();
        parent.setPayRollId("EMP124");
        family.setParent_emp_id(parent);
        
        when(empFamilyDetailsRepository.findByEmp_id_PayrollIdAndIsActive(payrollId, 1))
            .thenReturn(Collections.singletonList(family));

        List<EmpFamilyDetailsDTO> result = hrEmpDetlService.getFamilyMembersByPayrollId(payrollId);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Jane Doe", result.get(0).getFullName());
        assertEquals("photo.jpg", result.get(0).getFamilyPhotoPath());
        assertEquals("EMP124", result.get(0).getParentEmpPayrollId());
    }

    @Test
    void testGetFamilyMembersByPayrollId_Success_ParentTempPayrollId() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Family Group Photo"))
                .thenReturn(Collections.emptyList());
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setFullName("Child");
        
        Employee parent = new Employee();
        parent.setPayRollId(null);
        parent.setTempPayrollId("TEMP124");
        family.setParent_emp_id(parent);
        
        when(empFamilyDetailsRepository.findByEmp_id_PayrollIdAndIsActive(payrollId, 1))
            .thenReturn(Collections.singletonList(family));
            
        List<EmpFamilyDetailsDTO> result = hrEmpDetlService.getFamilyMembersByPayrollId(payrollId);
        assertEquals("TEMP124", result.get(0).getParentEmpPayrollId());
    }
    
    @Test
    void testGetFamilyMembersByPayrollId_EmployeeNotFound() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> hrEmpDetlService.getFamilyMembersByPayrollId(payrollId));
    }

    @Test
    void testGetAddressByPayrollIdGrouped() {
        EmpaddressInfo addr1 = new EmpaddressInfo();
        addr1.setAddrs_type("Permanent");
        addr1.setHouse_no("123");
        City city = new City(); city.setCityName("Hyd"); addr1.setCity_id(city);
        
        EmpaddressInfo addr2 = new EmpaddressInfo();
        addr2.setAddrs_type("Current");
        addr2.setHouse_no("456");

        when(empAddressInfoRepository.findByEmpId_PayrollId(payrollId))
            .thenReturn(Arrays.asList(addr1, addr2));

        Map<String, List<AddressResponseDTO>> result = hrEmpDetlService.getAddressByPayrollIdGrouped(payrollId);

        assertNotNull(result);
        assertTrue(result.containsKey("Permanent"));
        assertTrue(result.containsKey("Current"));
        assertEquals("123", result.get("Permanent").get(0).getHouseNo());
    }

    @Test
    void testGetFamilyMembersInOrganization() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        EmpFamilyDetails fam1 = new EmpFamilyDetails();
        fam1.setIs_sri_chaitanya_emp(1);
        Employee parent = new Employee();
        parent.setFirst_name("P");
        parent.setLast_name("Surname");
        Designation desig = new Designation(); desig.setDesignation_name("Driver");
        parent.setDesignation(desig);
        fam1.setParent_emp_id(parent);

        EmpFamilyDetails fam2 = new EmpFamilyDetails(); // Not eligible
        fam2.setIs_sri_chaitanya_emp(0);

        when(empFamilyDetailsRepository.findByEmp_id_EmpId(1))
            .thenReturn(Arrays.asList(fam1, fam2));

        List<FamilyMemberInOrgDTO> result = hrEmpDetlService.getFamilyMembersInOrganization(payrollId);

        assertEquals(1, result.size());
        assertEquals("P Surname", result.get(0).getName());
        assertEquals("Driver", result.get(0).getDesignation());
    }

    @Test
    void testGetManagerDetails() {
        Employee manager = new Employee();
        manager.setFirst_name("Manager");
        manager.setLast_name("One");
        employee.setEmployee_manager_id(manager);

        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        EmployeeRelationDTO result = hrEmpDetlService.getManagerDetails(payrollId);
        assertNotNull(result);
        assertEquals("Manager One", result.getName());
    }
    
    @Test
    void testGetManagerDetails_Null() {
        employee.setEmployee_manager_id(null);
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        assertNull(hrEmpDetlService.getManagerDetails(payrollId));
    }

    @Test
    void testGetReferenceDetails() {
        Employee ref = new Employee();
        ref.setFirst_name("Ref");
        ref.setLast_name("Two");
        employee.setEmployee_reference(ref);

        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        EmployeeRelationDTO result = hrEmpDetlService.getReferenceDetails(payrollId);
        assertNotNull(result);
        assertEquals("Ref Two", result.getName());
    }

    @Test
    void testGetHiredByDetails() {
        Employee hired = new Employee();
        hired.setFirst_name("HR");
        hired.setLast_name("Three");
        employee.setEmployee_hired(hired);

        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        EmployeeRelationDTO result = hrEmpDetlService.getHiredByDetails(payrollId);
        assertNotNull(result);
        assertEquals("HR Three", result.getName());
    }

    @Test
    void testGetReportingManagerDetails() {
        Employee rm = new Employee();
        rm.setFirst_name("RM");
        rm.setLast_name("Four");
        employee.setEmployee_reporting_id(rm);

        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        EmployeeRelationDTO result = hrEmpDetlService.getReportingManagerDetails(payrollId);
        assertNotNull(result);
        assertEquals("RM Four", result.getName());
    }

    @Test
    void testGetBankContactsByPayrollId() {
        BankDetails bd = new BankDetails();
        bd.setBankHolderName("Holder");
        when(bankDetailsRepository.findByEmployeePayrollId(payrollId)).thenReturn(Collections.singletonList(bd));

        List<BankContactDTO> result = hrEmpDetlService.getBankContactsByPayrollId(payrollId);
        assertFalse(result.isEmpty());
        assertEquals("Holder", result.get(0).getBankHolderName());
    }

    @Test
    void testGetBankDetailsByPayrollId_Success() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));

        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setBankName("SBI");
        EmpPaymentType pt = new EmpPaymentType(); pt.setPayment_type("Online");
        salaryBank.setEmpPaymentType(pt);

        BankDetails personalBank = new BankDetails();
        personalBank.setAccType("SAVINGS");
        personalBank.setBankName("HDFC");

        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Arrays.asList(salaryBank, personalBank));

        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);

        assertNotNull(result.getSalaryAccountInfo());
        assertEquals("SBI", result.getSalaryAccountInfo().getBankName());
        assertEquals("Yes", result.getSalaryAccountInfo().getIsSalaryLessThan40000()); // hardcoded "Yes" logic in service

        assertNotNull(result.getPersonalBankInfo());
        assertEquals("HDFC", result.getPersonalBankInfo().getBankName());
        assertEquals("N/A", result.getPersonalBankInfo().getIsSalaryLessThan40000());
    }
    
    @Test
    void testGetBankDetailsByPayrollId_NoBanks() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1)).thenReturn(Collections.emptyList());
        
        assertThrows(RuntimeException.class, () -> hrEmpDetlService.getBankDetailsByPayrollId(payrollId));
    }

    @Test
    void testGetCurrentInfoByPayrollId_Success() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpSubject sub = new EmpSubject();
        Subject s = new Subject(); s.setSubject_name("Maths");
        sub.setSubject_id(s);
        sub.setAgree_no_period(10);
        
        when(empSubjectRepository.findActiveSubjectsByEmpId(1)).thenReturn(Collections.singletonList(sub));
        
        EmployeeCurrentInfoDTO result = hrEmpDetlService.getCurrentInfoByPayrollId(payrollId);
        
        assertEquals("John Doe", result.getEmployeeName());
        assertEquals("Maths", result.getSubjectName());
        assertEquals(10, result.getAgreedPerWeek());
    }
    

    @Test
    void testGetEmployeeExperienceByPayrollId_Success() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmp_exp_detl_id(100);
        exp.setPre_organigation_name("ABC Corp");
        exp.setDate_of_join(java.sql.Date.valueOf(LocalDate.of(2020, 1, 1)));
        exp.setDate_of_leave(java.sql.Date.valueOf(LocalDate.of(2022, 1, 1)));
        exp.setGross_salary(50000);
        
        when(empExperienceDetailsRepository.findActiveByEmployeeId(1)).thenReturn(Collections.singletonList(exp));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("exp.pdf");
        when(empDocumentsRepository.findByExperienceId(100)).thenReturn(Collections.singletonList(doc));
        
        List<EmpExperienceDetailsDTO> result = hrEmpDetlService.getEmployeeExperienceByPayrollId(payrollId);
        
        assertFalse(result.isEmpty());
        // 50000 is treated as monthly in service logic map
        assertEquals(BigDecimal.valueOf(50000), result.get(0).getGrossSalaryPerMonth());
        assertEquals(BigDecimal.valueOf(600000), result.get(0).getCtc());
        assertEquals("exp.pdf", result.get(0).getDocuments().get(0).getDocPath());
    }

    @Test
    void testGetBasicInfoByPayrollId() {
        EmployeeBasicInfoView view = new EmployeeBasicInfoView();
        when(employeeBasicInfoRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(view));
        
        assertTrue(hrEmpDetlService.getBasicInfoByPayrollId(payrollId).isPresent());
    }

    @Test
    void testGetChequeDetailsByPayrollId() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpChequeDetails chq = new EmpChequeDetails();
        chq.setEmpChequeDetailsId(500);
        chq.setChequeNo(123456L);
        
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1)).thenReturn(Collections.singletonList(chq));
        
        Organization org = new Organization();
        org.setOrganizationName("Org1");
        employee.setAgreement_org_id(org);
        employee.setAgreement_type("Bond");
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("agreement.pdf");
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement"))
            .thenReturn(Collections.singletonList(doc));
            
        // Mocking cheque doc link
        EmpDocuments chqDoc = new EmpDocuments();
        chqDoc.setDoc_path("CHEQUE_LINK_500_path.jpg");
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), contains("CHEQUE_LINK_500_")))
            .thenReturn(Optional.of(chqDoc));

        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals("Org1", result.getAgreementCompany());
        assertEquals("Bond", result.getAgreementType());
        assertEquals("path.jpg", result.getCheques().get(0).getChequePath());
        assertEquals("agreement.pdf", result.getAgreementPath());
    }

    @Test
    void testGetEmployeeCampusInfo() {
        Campus c = new Campus();
        c.setCampusName("Main Campus");
        c.setCmps_code("101");
        employee.setCampus_id(c);
        
        Designation desig = new Designation(); desig.setDesignation_name("Lecturer");
        employee.setDesignation(desig);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        CampusContact principal = new CampusContact();
        principal.setEmpName("Principal Name");
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.of(principal));
            
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        
        assertEquals("Main Campus", result.getCampusName());
        assertEquals("Principal Name", result.getPrincipalInfo().getPrincipalName());
    }
    
    @Test
     void testGetEducationalDocumentsStatusByPayrollId_BasicFlow() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        // Qualification setup
        EmpQualification qual = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_id(2);
        q.setQualification_name("Degree");
        qual.setQualification_id(q);
        
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(Collections.singletonList(qual));
        
        // Doc Types
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(2);
        dt.setDoc_name("Degree Cert");
        dt.setDoc_type("Educational Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Educational Document"))
            .thenReturn(new ArrayList<>(Collections.singletonList(dt)));
            
        // Uploaded Docs
        EmpDocuments upDoc = new EmpDocuments();
        upDoc.setEmp_doc_type_id(dt);
        upDoc.setDoc_path("path/to/doc");
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(upDoc));
            
        EducationalDocumentStatusDTO result = hrEmpDetlService.getEducationalDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getUploadedDocuments().size());
        assertEquals("path/to/doc", result.getUploadedDocuments().get(0).getDocPath());
    }
    
    @Test
     void testGetQualificationNamesByPayrollId() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification eq = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_name("B.Tech");
        eq.setQualification_id(q);
        
        when(empQualificationRepository.findActiveQualificationsByEmployee(Optional.of(employee)))
            .thenReturn(Collections.singletonList(eq));
            
        List<String> names = hrEmpDetlService.getQualificationNamesByPayrollId(payrollId);
        assertEquals(1, names.size());
        assertEquals("B.Tech", names.get(0));
    }
    
    @Test
    void testGetQualificationsByPayrollId_FormatName() {
         EmpQualification eq = new EmpQualification();
         eq.setEmp_qualification_id(10);
         Qualification q = new Qualification();
         q.setQualification_id(1);
         q.setQualification_name("10TH_SSC_MATRICULATION");
         eq.setQualification_id(q);
         
         when(empQualificationRepository.findByEmployeePayrollId(payrollId)).thenReturn(Collections.singletonList(eq));
         
         List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
         
         assertEquals("SSC", result.get(0).getQualificationName());
    }
    
    @Test
    void testGetEducationalDocumentsStatus_NoQualifications() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(Collections.emptyList());
        
        assertThrows(ResourceNotFoundException.class,
            () -> hrEmpDetlService.getEducationalDocumentsStatusByPayrollId(payrollId));
    }
    
    @Test
    void testGetIdProofDocumentsStatusByPayrollId() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type_id(10);
        docType.setDoc_name("Aadhaar");
        docType.setDoc_type("ID Proof");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("ID Proof"))
            .thenReturn(Collections.singletonList(docType));
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = hrEmpDetlService.getIdProofDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getMissingDocuments().size());
        assertEquals("Aadhaar", result.getMissingDocuments().get(0).getDocName());
    }
    
    @Test
    void testGetSpecificDocumentsStatusByPayrollId() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType personalDoc = new EmpDocType();
        personalDoc.setDoc_type_id(20);
        personalDoc.setDoc_name("Personal");
        personalDoc.setDoc_type("Personal Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.singletonList(personalDoc));
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From"))
            .thenReturn(Optional.empty());
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = hrEmpDetlService.getSpecificDocumentsStatusByPayrollId(payrollId);
        
        assertNotNull(result);
        assertEquals(1, result.getMissingDocuments().size());
    }
    
    @Test
    void testGetUploadedEducationalDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification qual = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_id(2);
        qual.setQualification_id(q);
        
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(Collections.singletonList(qual));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(2);
        dt.setDoc_name("Degree");
        dt.setDoc_type("Educational Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Educational Document"))
            .thenReturn(Collections.singletonList(dt));
        
        EmpDocuments upDoc = new EmpDocuments();
        upDoc.setEmp_doc_type_id(dt);
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(upDoc));
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getUploadedEducationalDocuments(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetMissingEducationalDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification qual = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_id(3);
        qual.setQualification_id(q);
        
        when(empQualificationRepository.findByEmpIdAndIsActive(1)).thenReturn(Collections.singletonList(qual));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(3);
        dt.setDoc_name("Masters");
        dt.setDoc_type("Educational Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Educational Document"))
            .thenReturn(Collections.singletonList(dt));
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getMissingEducationalDocuments(payrollId);
        
        assertEquals(1, result.size());
        assertEquals("Masters", result.get(0).getDocName());
    }
    
    @Test
    void testGetUploadedIdProofDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(11);
        dt.setDoc_name("PAN");
        dt.setDoc_type("ID Proof");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("ID Proof"))
            .thenReturn(Collections.singletonList(dt));
        
        EmpDocuments upDoc = new EmpDocuments();
        upDoc.setEmp_doc_type_id(dt);
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(upDoc));
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getUploadedIdProofDocuments(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetMissingIdProofDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(12);
        dt.setDoc_name("Voter ID");
        dt.setDoc_type("ID Proof");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("ID Proof"))
            .thenReturn(Collections.singletonList(dt));
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getMissingIdProofDocuments(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetUploadedSpecificDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(21);
        dt.setDoc_name("Resume");
        dt.setDoc_type("Personal Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.singletonList(dt));
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From")).thenReturn(Optional.empty());
        
        EmpDocuments upDoc = new EmpDocuments();
        upDoc.setEmp_doc_type_id(dt);
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(upDoc));
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getUploadedSpecificDocuments(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetMissingSpecificDocuments() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(22);
        dt.setDoc_name("Photo");
        dt.setDoc_type("Personal Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.singletonList(dt));
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From")).thenReturn(Optional.empty());
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        List<EducationalDocumentStatusDTO.DocumentStatusDTO> result = 
            hrEmpDetlService.getMissingSpecificDocuments(payrollId);
        
        assertEquals(1, result.size());
    }
    
    // Additional tests for branch coverage
    
    @Test
    void testGetFamilyMembersByPayrollId_NullRelations() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Family Group Photo"))
            .thenReturn(Collections.emptyList());
        
        EmpFamilyDetails family = new EmpFamilyDetails();
        family.setFullName("Test");
        family.setGender_id(null);
        family.setBlood_group_id(null);
        family.setRelation_id(null);
        family.setParent_emp_id(null);
        
        when(empFamilyDetailsRepository.findByEmp_id_PayrollIdAndIsActive(payrollId, 1))
            .thenReturn(Collections.singletonList(family));
        
        List<EmpFamilyDetailsDTO> result = hrEmpDetlService.getFamilyMembersByPayrollId(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetAddressByPayrollIdGrouped_NullCity() {
        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setAddrs_type("Permanent");
        addr.setHouse_no("123");
        addr.setCity_id(null);
        
        when(empAddressInfoRepository.findByEmpId_PayrollId(payrollId))
            .thenReturn(Collections.singletonList(addr));
        
        Map<String, List<AddressResponseDTO>> result = hrEmpDetlService.getAddressByPayrollIdGrouped(payrollId);
        
        assertNotNull(result);
    }
    
    @Test
    void testGetFamilyMembersInOrganization_NullDesignation() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpFamilyDetails fam = new EmpFamilyDetails();
        fam.setIs_sri_chaitanya_emp(1);
        Employee parent = new Employee();
        parent.setFirst_name("P");
        parent.setLast_name("S");
        parent.setDesignation(null);
        fam.setParent_emp_id(parent);
        
        when(empFamilyDetailsRepository.findByEmp_id_EmpId(1))
            .thenReturn(Collections.singletonList(fam));
        
        List<FamilyMemberInOrgDTO> result = hrEmpDetlService.getFamilyMembersInOrganization(payrollId);
        
        assertEquals(1, result.size());
    }
    
    @Test
    void testGetBankDetailsByPayrollId_OnlySalaryAccount() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setBankName("SBI");
        EmpPaymentType pt = new EmpPaymentType();
        pt.setPayment_type("Online");
        salaryBank.setEmpPaymentType(pt);
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Collections.singletonList(salaryBank));
        
        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);
        
        assertNotNull(result.getSalaryAccountInfo());
        assertNull(result.getPersonalBankInfo());
    }
    
    @Test
    void testGetBankDetailsByPayrollId_OnlyPersonalAccount() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        BankDetails personalBank = new BankDetails();
        personalBank.setAccType("SAVINGS");
        personalBank.setBankName("HDFC");
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Collections.singletonList(personalBank));
        
        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);
        
        assertNull(result.getSalaryAccountInfo());
        assertNotNull(result.getPersonalBankInfo());
    }
    
    @Test
    void testGetEmployeeExperienceByPayrollId_NoExperience() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(empExperienceDetailsRepository.findActiveByEmployeeId(1))
            .thenReturn(Collections.emptyList());
        
        assertThrows(RuntimeException.class,
            () -> hrEmpDetlService.getEmployeeExperienceByPayrollId(payrollId));
    }
    
    @Test
    void testGetEmployeeExperienceByPayrollId_NoDocs() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpExperienceDetails exp = new EmpExperienceDetails();
        exp.setEmp_exp_detl_id(100);
        exp.setPre_organigation_name("Corp");
        exp.setDate_of_join(java.sql.Date.valueOf(LocalDate.of(2020, 1, 1)));
        exp.setDate_of_leave(java.sql.Date.valueOf(LocalDate.of(2022, 1, 1)));
        exp.setGross_salary(50000);
        
        when(empExperienceDetailsRepository.findActiveByEmployeeId(1))
            .thenReturn(Collections.singletonList(exp));
        when(empDocumentsRepository.findByExperienceId(100))
            .thenReturn(Collections.emptyList());
        
        List<EmpExperienceDetailsDTO> result = hrEmpDetlService.getEmployeeExperienceByPayrollId(payrollId);
        
        assertFalse(result.isEmpty());
        assertTrue(result.get(0).getDocuments().isEmpty());
    }
    
    @Test
    void testGetChequeDetailsByPayrollId_NullOrganization() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpChequeDetails chq = new EmpChequeDetails();
        chq.setEmpChequeDetailsId(500);
        chq.setChequeNo(123456L);
        
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1))
            .thenReturn(Collections.singletonList(chq));
        
        employee.setAgreement_org_id(null);
        
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement"))
            .thenReturn(Collections.emptyList());
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), anyString()))
            .thenReturn(Optional.empty());
        
        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals("N/A", result.getAgreementCompany());
    }
    
    @Test
    void testGetChequeDetailsByPayrollId_NoCheques() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1))
            .thenReturn(Collections.emptyList());
        
        employee.setAgreement_org_id(null);
        
        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals(0, result.getNoOfCheques());
    }
    
    @Test
    void testGetEmployeeCampusInfo_NoCampus() {
        employee.setCampus_id(null);
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        assertThrows(RuntimeException.class,
            () -> hrEmpDetlService.getEmployeeCampusInfo(payrollId));
    }
    
    @Test
    void testGetEmployeeCampusInfo_NoPrincipal() {
        Campus c = new Campus();
        c.setCampusName("Main Campus");
        c.setCmps_code("101");
        employee.setCampus_id(c);
        employee.setDesignation(null);
        employee.setWorkingMode_id(null);
        employee.setJoin_type_id(null);
        employee.setEmployee_replaceby_id(null);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.empty());
        
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        
        assertEquals("Main Campus", result.getCampusName());
        assertNull(result.getPrincipalInfo());
    }
    
    @Test
    void testGetQualificationsByPayrollId_WithDegree() {
        EmpQualification eq = new EmpQualification();
        eq.setEmp_qualification_id(10);
        eq.setPassedout_year(2020);
        eq.setSpecialization("CS");
        eq.setInstitute("MIT");
        eq.setUniversity("State");
        eq.setIs_active(1);
        
        Qualification q = new Qualification();
        q.setQualification_id(1);
        q.setQualification_name("DEGREE_GRADUATE");
        eq.setQualification_id(q);
        
        QualificationDegree qd = new QualificationDegree();
        qd.setQualification_degree_id(5);
        qd.setDegree_name("B.Tech");
        eq.setQualification_degree_id(qd);
        
        Employee emp = new Employee();
        emp.setEmp_id(1);
        eq.setEmp_id(emp);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        when(empDocumentsRepository.findByEmpIdAndDocTypeId(eq(1), eq(1)))
            .thenReturn(Collections.emptyList());
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals(1, result.size());
        assertEquals("Degree", result.get(0).getQualificationName());
        assertEquals("B.Tech", result.get(0).getQualificationDegree());
    }
    
    @Test
    void testGetQualificationsByPayrollId_WithCertificate() {
        EmpQualification eq = new EmpQualification();
        eq.setEmp_qualification_id(10);
        
        Qualification q = new Qualification();
        q.setQualification_id(2);
        q.setQualification_name("+2_INTERMEDIATE_PUC");
        eq.setQualification_id(q);
        
        Employee emp = new Employee();
        emp.setEmp_id(1);
        eq.setEmp_id(emp);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type("Educational Document");
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("cert.pdf");
        doc.setEmp_doc_type_id(docType);
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeId(eq(1), eq(2)))
            .thenReturn(Collections.singletonList(doc));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals(1, result.size());
        assertEquals("Intermediate", result.get(0).getQualificationName());
        assertEquals("cert.pdf", result.get(0).getCertificatePath());
    }
    
    @Test
    void testGetEducationalDocumentsStatus_NoDocTypes() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification qual = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_id(99);
        qual.setQualification_id(q);
        
        when(empQualificationRepository.findByEmpIdAndIsActive(1))
            .thenReturn(Collections.singletonList(qual));
        when(empDocTypeRepository.findByDocTypeAndIsActive("Educational Document"))
            .thenReturn(Collections.emptyList());
        when(empDocTypeRepository.findByDocType("Educational Document"))
            .thenReturn(Collections.emptyList());
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getEducationalDocumentsStatusByPayrollId(payrollId);
        
        assertTrue(result.getRequiredDocuments().isEmpty());
    }
    
    @Test
    void testGetIdProofDocumentsStatus_NoDocTypes() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        when(empDocTypeRepository.findByDocTypeAndIsActive("ID Proof"))
            .thenReturn(Collections.emptyList());
        when(empDocTypeRepository.findByDocType("ID Proof"))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getIdProofDocumentsStatusByPayrollId(payrollId);
        
        assertTrue(result.getRequiredDocuments().isEmpty());
    }
    
    @Test
    void testFormatQualificationName_AllCases() {
        EmpQualification eq1 = new EmpQualification();
        Qualification q1 = new Qualification();
        q1.setQualification_id(1);
        q1.setQualification_name("MASTER DEGREE_PG");
        eq1.setQualification_id(q1);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq1));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        assertEquals("Master Degree", result.get(0).getQualificationName());
        
        // Test DIPLOMA
        Qualification q2 = new Qualification();
        q2.setQualification_id(2);
        q2.setQualification_name("DIPLOMA");
        eq1.setQualification_id(q2);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq1));
        
        result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        assertEquals("Diploma", result.get(0).getQualificationName());
    }
    
    @Test
    void testGetSpecificDocumentsStatus_WithGratuity() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType personalDoc = new EmpDocType();
        personalDoc.setDoc_type_id(20);
        personalDoc.setDoc_name("Personal");
        personalDoc.setDoc_type("Personal Document");
        
        EmpDocType gratuityDoc = new EmpDocType();
        gratuityDoc.setDoc_type_id(30);
        gratuityDoc.setDoc_name("Gratuity");
        gratuityDoc.setDoc_type("Gratuity");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.singletonList(personalDoc));
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.of(gratuityDoc));
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getSpecificDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(2, result.getMissingDocuments().size());
    }
    
    @Test
    void testGetSpecificDocumentsStatus_WithPrevEmployee() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType prevEmpDoc = new EmpDocType();
        prevEmpDoc.setDoc_type_id(25);
        prevEmpDoc.setDoc_name("PrevEmployeeDoc");
        prevEmpDoc.setDoc_type("Previous Employment");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.emptyList());
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.of(prevEmpDoc));
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From"))
            .thenReturn(Optional.empty());
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getSpecificDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getMissingDocuments().size());
        assertEquals("PrevEmployeeDoc", result.getMissingDocuments().get(0).getDocName());
    }
    
    // Final comprehensive branch coverage tests
    
    @Test
    void testGetCurrentInfoByPayrollId_NoSubjects() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        Employee hiredBy = new Employee();
        hiredBy.setFirst_name("Hired");
        hiredBy.setLast_name("Person");
        employee.setEmployee_hired(hiredBy);
        
        Employee referredBy = new Employee();
        referredBy.setFirst_name("Referred");
        referredBy.setLast_name("Person");
        employee.setEmployee_reference(referredBy);
        
        when(empSubjectRepository.findActiveSubjectsByEmpId(1)).thenReturn(Collections.emptyList());
        
        EmployeeCurrentInfoDTO result = hrEmpDetlService.getCurrentInfoByPayrollId(payrollId);
        
        assertNotNull(result);
        assertNull(result.getSubjectName());
    }
    
    @Test
    void testGetBankContactsByPayrollId_NullManager() {
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setBankHolderName("Holder");
        
        when(bankDetailsRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(salaryBank));
        
        List<BankContactDTO> result = hrEmpDetlService.getBankContactsByPayrollId(payrollId);
        
        assertEquals(1, result.size());
        assertEquals("SALARY", result.get(0).getAccType());
    }
    
    @Test
    void testGetBankContactsByPayrollId_WithManagerAndCRO() {
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setBankHolderName("Holder");
        salaryBank.setBankManagerName("Manager");
        salaryBank.setBankManagerContactNo(9876543210L);
        salaryBank.setBankManagerEmail("mgr@bank.com");
        salaryBank.setCustomerRelationshipOfficerName("CRO");
        salaryBank.setCustomerRelationshipOfficerContactNo(9123456780L);
        salaryBank.setCustomerRelationshipOfficerEmail("cro@bank.com");
        
        when(bankDetailsRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(salaryBank));
        
        List<BankContactDTO> result = hrEmpDetlService.getBankContactsByPayrollId(payrollId);
        
        assertEquals(1, result.size());
        assertEquals("Manager", result.get(0).getBankManagerName());
        assertEquals("CRO", result.get(0).getCustomerRelationshipOfficerName());
    }
    
    @Test
    void testGetBasicInfoByPayrollId_AllFields() {
        EmployeeBasicInfoView view = new EmployeeBasicInfoView();
        view.setPayrollId(payrollId);
        view.setEmployeeName("John Doe");
        
        when(employeeBasicInfoRepository.findByPayrollId(payrollId))
            .thenReturn(Optional.of(view));
        
        Optional<EmployeeBasicInfoView> result = hrEmpDetlService.getBasicInfoByPayrollId(payrollId);
        
        assertTrue(result.isPresent());
        assertEquals("John Doe", result.get().getEmployeeName());
    }
    
    @Test
    void testGetAddressByPayrollIdGrouped_WithCityAndState() {
        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setAddrs_type("Permanent");
        addr.setHouse_no("123");
        
        City city = new City();
        city.setCityName("Bangalore");
        addr.setCity_id(city);
        
        State state = new State();
        state.setStateName("Karnataka");
        addr.setState_id(state);
        
        when(empAddressInfoRepository.findByEmpId_PayrollId(payrollId))
            .thenReturn(Collections.singletonList(addr));
        
        Map<String, List<AddressResponseDTO>> result = hrEmpDetlService.getAddressByPayrollIdGrouped(payrollId);
        
        assertTrue(result.containsKey("Permanent"));
        assertEquals("Bangalore", result.get("Permanent").get(0).getCityName());
        assertEquals("Karnataka", result.get("Permanent").get(0).getStateName());
    }
    
    @Test
    void testGetFamilyMembersInOrganization_NotInOrg() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpFamilyDetails fam = new EmpFamilyDetails();
        fam.setIs_sri_chaitanya_emp(0);
        
        when(empFamilyDetailsRepository.findByEmp_id_EmpId(1))
            .thenReturn(Collections.singletonList(fam));
        
        List<FamilyMemberInOrgDTO> result = hrEmpDetlService.getFamilyMembersInOrganization(payrollId);
        
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetChequeDetailsByPayrollId_WithOrganization() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        Organization org = new Organization();
        org.setOrganizationName("Company");
        employee.setAgreement_org_id(org);
        
        EmpChequeDetails chq = new EmpChequeDetails();
        chq.setEmpChequeDetailsId(500);
        chq.setChequeNo(123456L);
        chq.setChequeBankName("SBI");
        chq.setChequeBankIfscCode("SBIN0001234");
        
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1)).thenReturn(Collections.singletonList(chq));
        
        EmpDocuments doc = new EmpDocuments();
        doc.setDoc_path("agreement.pdf");
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement"))
            .thenReturn(Collections.singletonList(doc));
        
        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals("Company", result.getAgreementCompany());
        assertEquals("agreement.pdf", result.getAgreementPath());
    }
    
    @Test
    void testGetChequeDetailsByPayrollId_WithChequeDoc() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpChequeDetails chq = new EmpChequeDetails();
        chq.setEmpChequeDetailsId(500);
        chq.setChequeNo(123456L);
        
        EmpDocuments chequeDoc = new EmpDocuments();
        chequeDoc.setDoc_path("cheque.jpg");
        chq.setEmpDocId(chequeDoc);
        
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1))
            .thenReturn(Collections.singletonList(chq));
        
        employee.setAgreement_org_id(null);
        
        when(empDocumentsRepository.findByEmpIdAndDocName(1, "Agreement"))
            .thenReturn(Collections.emptyList());
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), anyString()))
            .thenReturn(Optional.of(chequeDoc));
        
        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals(1, result.getCheques().size());
        assertEquals("cheque.jpg", result.getCheques().get(0).getChequePath());
    }
    
    @Test
    void testGetEmployeeCampusInfo_WithAllDetails() {
        Campus c = new Campus();
        c.setCampusName("Main Campus");
        c.setCmps_code("101");
        
        employee.setCampus_id(c);
        
        Designation desig = new Designation();
        desig.setDesignation_name("Teacher");
        employee.setDesignation(desig);
        
        WoringMode wm = new WoringMode();
        wm.setWork_mode_type("Full-Time");
        employee.setWorkingMode_id(wm);
        
        JoiningAs jt = new JoiningAs();
        jt.setJoin_type("Direct");
        employee.setJoin_type_id(jt);
        
        Employee replacedBy = new Employee();
        replacedBy.setFirst_name("Replace");
        replacedBy.setLast_name("Person");
        employee.setEmployee_replaceby_id(replacedBy);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        CampusContact principal = new CampusContact();
        principal.setEmpName("Principal Name");
        principal.setEmail("prin@campus.com");
        principal.setContactNo(9876543210L);
        
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.of(principal));
        
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        
        assertEquals("Main Campus", result.getCampusName());
        assertEquals("Teacher", result.getDesignationName());
        assertEquals("Full-Time", result.getWorkMode());
        assertEquals("Direct", result.getJoiningAs());
        assertEquals("Replace Person", result.getReplacementEmployeeName());
        assertEquals("Principal Name", result.getPrincipalInfo().getPrincipalName());
    }
    
    @Test
    void testGetQualificationNamesByPayrollId_EmptyQualifications() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(empQualificationRepository.findActiveQualificationsByEmployee(Optional.of(employee)))
            .thenReturn(Collections.emptyList());
        
        List<String> result = hrEmpDetlService.getQualificationNamesByPayrollId(payrollId);
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetQualificationNamesByPayrollId_MultipleQualifications() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification eq1 = new EmpQualification();
        Qualification q1 = new Qualification();
        q1.setQualification_name("10TH_SSC_MATRICULATION");
        eq1.setQualification_id(q1);
        
        EmpQualification eq2 = new EmpQualification();
        Qualification q2 = new Qualification();
        q2.setQualification_name("+2_INTERMEDIATE_PUC");
        eq2.setQualification_id(q2);
        
        when(empQualificationRepository.findActiveQualificationsByEmployee(Optional.of(employee)))
            .thenReturn(Arrays.asList(eq1, eq2));
        
        List<String> result = hrEmpDetlService.getQualificationNamesByPayrollId(payrollId);
        
        assertEquals(2, result.size());
        assertTrue(result.contains("10TH_SSC_MATRICULATION"));
        assertTrue(result.contains("+2_INTERMEDIATE_PUC"));
    }
    
    @Test
    void testGetEducationalDocumentsStatus_WithUploadedDocs() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpQualification qual = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_id(1);
        qual.setQualification_id(q);
        
        when(empQualificationRepository.findByEmpIdAndIsActive(1))
            .thenReturn(Collections.singletonList(qual));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(1);
        dt.setDoc_name("10th Certificate");
        dt.setDoc_type("Educational Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Educational Document"))
            .thenReturn(Collections.singletonList(dt));
        
        EmpDocuments uploadedDoc = new EmpDocuments();
        uploadedDoc.setEmp_doc_type_id(dt);
        uploadedDoc.setDoc_path("10th.pdf");
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(uploadedDoc));
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getEducationalDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getUploadedDocuments().size());
        assertEquals(0, result.getMissingDocuments().size());
    }
    
    @Test
    void testGetIdProofDocumentsStatus_WithUploadedDocs() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(10);
        dt.setDoc_name("Aadhaar");
        dt.setDoc_type("ID Proof");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("ID Proof"))
            .thenReturn(Collections.singletonList(dt));
        
        EmpDocuments uploadedDoc = new EmpDocuments();
        uploadedDoc.setEmp_doc_type_id(dt);
        uploadedDoc.setDoc_path("aadhaar.pdf");
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(uploadedDoc));
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getIdProofDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getUploadedDocuments().size());
        assertEquals(0, result.getMissingDocuments().size());
    }
    
    @Test
    void testGetSpecificDocumentsStatus_WithUploadedDocs() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType dt = new EmpDocType();
        dt.setDoc_type_id(20);
        dt.setDoc_name("Resume");
        dt.setDoc_type("Personal Document");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.singletonList(dt));
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From"))
            .thenReturn(Optional.empty());
        
        EmpDocuments uploadedDoc = new EmpDocuments();
        uploadedDoc.setEmp_doc_type_id(dt);
        uploadedDoc.setDoc_path("resume.pdf");
        
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.singletonList(uploadedDoc));
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getSpecificDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getUploadedDocuments().size());
        assertEquals(0, result.getMissingDocuments().size());
    }
    
    @Test
    void testGetQualificationsByPayrollId_EmptyList() {
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.emptyList());
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertTrue(result.isEmpty());
    }
    
    @Test
    void testGetSpecificDocumentsStatus_WithGratuityFrom() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpDocType gratuityFromDoc = new EmpDocType();
        gratuityFromDoc.setDoc_type_id(31);
        gratuityFromDoc.setDoc_name("Gratuity From");
        gratuityFromDoc.setDoc_type("Gratuity");
        
        when(empDocTypeRepository.findByDocTypeAndIsActive("Personal Document"))
            .thenReturn(Collections.emptyList());
        when(empDocTypeRepository.findByDocNameAndIsActive("PrevEmployeeDoc", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("PrevEmployeeDoc"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocNameAndIsActive("Gratuity", 1))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity"))
            .thenReturn(Optional.empty());
        when(empDocTypeRepository.findByDocName("Gratuity From"))
            .thenReturn(Optional.of(gratuityFromDoc));
        when(empDocumentsRepository.findByEmpIdAndDocTypeIds(eq(1), anyList()))
            .thenReturn(Collections.emptyList());
        
        EducationalDocumentStatusDTO result = 
            hrEmpDetlService.getSpecificDocumentsStatusByPayrollId(payrollId);
        
        assertEquals(1, result.getMissingDocuments().size());
        assertEquals("Gratuity From", result.getMissingDocuments().get(0).getDocName());
    }

    @Test
    void testGetChequeDetailsByPayrollId_ChequePathWithPrefix() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        EmpChequeDetails chq = new EmpChequeDetails();
        chq.setEmpChequeDetailsId(500);
        
        EmpDocuments chequeDoc = new EmpDocuments();
        // Path starts with prefix "CHEQUE_LINK_500_"
        chequeDoc.setDoc_path("CHEQUE_LINK_500_actual_path.jpg");
        
        when(empChequeDetailsRepository.findActiveChequesByEmpId(1))
            .thenReturn(Collections.singletonList(chq));
        
        when(empDocumentsRepository.findByEmpIdAndPathPattern(eq(1), anyString()))
            .thenReturn(Optional.of(chequeDoc));
            
        EmployeeAgreementDetailsDto result = hrEmpDetlService.getChequeDetailsByPayrollId(payrollId);
        
        assertEquals("actual_path.jpg", result.getCheques().get(0).getChequePath());
    }

    @Test
    void testGetBankDetailsByPayrollId_NullPaymentType() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setEmpPaymentType(null); // NULL payment type
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Collections.singletonList(salaryBank));
            
        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);
        
        assertNotNull(result.getSalaryAccountInfo());
        assertNull(result.getSalaryAccountInfo().getPaymentType());
    }

    @Test
    void testGetMissingEducationalDocuments_NoQualsThrows() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        when(empQualificationRepository.findByEmpIdAndIsActive(1))
            .thenReturn(Collections.emptyList());
            
        assertThrows(ResourceNotFoundException.class, 
            () -> hrEmpDetlService.getMissingEducationalDocuments(payrollId));
    }

    @Test
    void testGetUploadedEducationalDocuments_NoQualsThrows() {
        when(employeeRepository.findByPayrollId(payrollId)).thenReturn(Optional.of(employee));
        when(empQualificationRepository.findByEmpIdAndIsActive(1))
            .thenReturn(Collections.emptyList());
            
        assertThrows(ResourceNotFoundException.class, 
            () -> hrEmpDetlService.getUploadedEducationalDocuments(payrollId));
    }

    @Test
    void testGetEmployeeCampusInfo_NullCampusThrows() {
        employee.setCampus_id(null);
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        assertThrows(RuntimeException.class,
            () -> hrEmpDetlService.getEmployeeCampusInfo(payrollId));
    }

    @Test
    void testGetEmployeeCampusInfo_NullDesignation() {
        Campus c = new Campus();
        c.setCampusName("Campus");
        employee.setCampus_id(c);
        employee.setDesignation(null);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.empty());
        
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        assertNull(result.getDesignationName());
    }

    @Test
    void testGetEmployeeCampusInfo_NullWorkModeAndJoiningType() {
        Campus c = new Campus();
        c.setCampusName("Campus");
        employee.setCampus_id(c);
        employee.setWorkingMode_id(null);
        employee.setJoin_type_id(null);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.empty());
        
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        assertNull(result.getWorkMode());
        assertNull(result.getJoiningAs());
    }

    @Test
    void testGetBankDetailsByPayrollId_BothAccountTypes() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY");
        salaryBank.setBankName("SBI");
        
        BankDetails personalBank = new BankDetails();
        personalBank.setAccType("SAVINGS");
        personalBank.setBankName("HDFC");
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Arrays.asList(salaryBank, personalBank));
        
        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);
        
        assertNotNull(result.getSalaryAccountInfo());
        assertNotNull(result.getPersonalBankInfo());
        assertEquals("SBI", result.getSalaryAccountInfo().getBankName());
        assertEquals("HDFC", result.getPersonalBankInfo().getBankName());
    }

    @Test
    void testGetAddressByPayrollIdGrouped_NullDistrictAndCountry() {
        EmpaddressInfo addr = new EmpaddressInfo();
        addr.setAddrs_type("Permanent");
        addr.setHouse_no("123");
        addr.setDistrict_id(null);
        addr.setCountry_id(null);
        
        when(empAddressInfoRepository.findByEmpId_PayrollId(payrollId))
            .thenReturn(Collections.singletonList(addr));
        
        Map<String, List<AddressResponseDTO>> result = hrEmpDetlService.getAddressByPayrollIdGrouped(payrollId);
        
        assertNotNull(result.get("Permanent"));
        assertNull(result.get("Permanent").get(0).getDistrictName());
        assertNull(result.get("Permanent").get(0).getCountryName());
    }

    @Test
    void testGetBankDetailsByPayrollId_SalaryAccountVariant() {
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        
        BankDetails salaryBank = new BankDetails();
        salaryBank.setAccType("SALARY ACCOUNT"); // Variant with space
        salaryBank.setBankName("ICICI");
        
        when(bankDetailsRepository.findActiveBankDetailsByEmpId(1))
            .thenReturn(Collections.singletonList(salaryBank));
        
        EmployeeBankDetailsResponseDTO result = hrEmpDetlService.getBankDetailsByPayrollId(payrollId);
        
        assertNotNull(result.getSalaryAccountInfo());
        assertEquals("ICICI", result.getSalaryAccountInfo().getBankName());
        assertEquals("Yes", result.getSalaryAccountInfo().getIsSalaryLessThan40000());
    }



    @Test
    void testGetEmployeeCampusInfo_NullReplaceBy() {
        Campus c = new Campus();
        c.setCampusName("Campus");
        employee.setCampus_id(c);
        employee.setEmployee_replaceby_id(null);
        
        when(employeeRepository.findByPayRollId(payrollId)).thenReturn(Optional.of(employee));
        when(campusContactRepository.findByCmpsIdAndDesignation(c, "PRINCIPAL"))
            .thenReturn(Optional.empty());
        
        EmployeeCampusInfoDTO result = hrEmpDetlService.getEmployeeCampusInfo(payrollId);
        assertNull(result.getReplacementEmployeeName());
    }

    @Test
    void testGetQualificationsByPayrollId_NullQualificationDegree() {
        EmpQualification eq = new EmpQualification();
        eq.setEmp_qualification_id(10);
        Qualification q = new Qualification();
        q.setQualification_id(1);
        q.setQualification_name("DEGREE_GRADUATE");
        eq.setQualification_id(q);
        eq.setQualification_degree_id(null); // NULL degree
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals(1, result.size());
        assertNull(result.get(0).getQualificationDegreeId());
        assertEquals("Degree", result.get(0).getQualificationName());
    }

    @Test
    void testGetQualificationsByPayrollId_VariousQualificationFormats() {
        EmpQualification eq1 = new EmpQualification();
        Qualification q1 = new Qualification();
        q1.setQualification_name("UNDER GRADUATE");
        eq1.setQualification_id(q1);
        
        EmpQualification eq2 = new EmpQualification();
        Qualification q2 = new Qualification();
        q2.setQualification_name("MASTER DEGREE_PG");
        eq2.setQualification_id(q2);
        
        EmpQualification eq3 = new EmpQualification();
        Qualification q3 = new Qualification();
        q3.setQualification_name("DIPLOMA");
        eq3.setQualification_id(q3);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Arrays.asList(eq1, eq2, eq3));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals(3, result.size());
        assertEquals("Under Graduate", result.get(0).getQualificationName());
        assertEquals("Master Degree", result.get(1).getQualificationName());
        assertEquals("Diploma", result.get(2).getQualificationName());
    }

    @Test
    void testGetQualificationsByPayrollId_MoreQualificationFormats() {
        EmpQualification eq1 = new EmpQualification();
        Qualification q1 = new Qualification();
        q1.setQualification_name("M.PHIL");
        eq1.setQualification_id(q1);
        
        EmpQualification eq2 = new EmpQualification();
        Qualification q2 = new Qualification();
        q2.setQualification_name("P.H.D");
        eq2.setQualification_id(q2);
        
        EmpQualification eq3 = new EmpQualification();
        Qualification q3 = new Qualification();
        q3.setQualification_name("DOCTORATE");
        eq3.setQualification_id(q3);
        
        EmpQualification eq4 = new EmpQualification();
        Qualification q4 = new Qualification();
        q4.setQualification_name("OTHERS");
        eq4.setQualification_id(q4);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Arrays.asList(eq1, eq2, eq3, eq4));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals(4, result.size());
        assertEquals("M.Phil", result.get(0).getQualificationName());
        assertEquals("Ph.D", result.get(1).getQualificationName());
        assertEquals("Doctorate", result.get(2).getQualificationName());
        assertEquals("Others", result.get(3).getQualificationName());
    }

    @Test
    void testGetQualificationsByPayrollId_DefaultFormatting() {
        EmpQualification eq = new EmpQualification();
        Qualification q = new Qualification();
        q.setQualification_name("SOME_UNKNOWN_QUALIFICATION");
        eq.setQualification_id(q);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals("SOME UNKNOWN QUALIFICATION", result.get(0).getQualificationName());
    }

    @Test
    void testGetQualificationsByPayrollId_NullEmployee() {
        EmpQualification eq = new EmpQualification();
        eq.setEmp_id(null); // NULL employee
        Qualification q = new Qualification();
        q.setQualification_id(1);
        eq.setQualification_id(q);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertNull(result.get(0).getCertificatePath());
    }

    @Test
    void testGetQualificationsByPayrollId_WithDocumentFiltering() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        
        EmpQualification eq = new EmpQualification();
        eq.setEmp_id(emp);
        Qualification q = new Qualification();
        q.setQualification_id(2);
        eq.setQualification_id(q);
        
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type("Educational Document");
        
        EmpDocuments doc1 = new EmpDocuments();
        doc1.setEmp_doc_type_id(docType);
        doc1.setDoc_path("cert.pdf");
        
        EmpDocuments doc2 = new EmpDocuments();
        doc2.setEmp_doc_type_id(null); // NULL doc type
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        when(empDocumentsRepository.findByEmpIdAndDocTypeId(1, 2))
            .thenReturn(Arrays.asList(doc1, doc2));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertEquals("cert.pdf", result.get(0).getCertificatePath());
    }

    @Test
    void testGetQualificationsByPayrollId_NoEducationalDocuments() {
        Employee emp = new Employee();
        emp.setEmp_id(1);
        
        EmpQualification eq = new EmpQualification();
        eq.setEmp_id(emp);
        Qualification q = new Qualification();
        q.setQualification_id(2);
        eq.setQualification_id(q);
        
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type("ID Proof"); // Different type
        
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_type_id(docType);
        
        when(empQualificationRepository.findByEmployeePayrollId(payrollId))
            .thenReturn(Collections.singletonList(eq));
        when(empDocumentsRepository.findByEmpIdAndDocTypeId(1, 2))
            .thenReturn(Collections.singletonList(doc));
        
        List<QualificationDetailsDto> result = hrEmpDetlService.getQualificationsByPayrollId(payrollId);
        
        assertNull(result.get(0).getCertificatePath());
    }
}
