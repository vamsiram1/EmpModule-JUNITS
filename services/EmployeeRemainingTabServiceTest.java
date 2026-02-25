package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Collections;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.employee.dto.AgreementInfoDTO;
import com.employee.dto.BankInfoDTO;
import com.employee.dto.CategoryInfoDTO;
import com.employee.dto.DocumentDTO;
import com.employee.dto.ForwardToDivisionalOfficeResponseDTO;
import com.employee.dto.QualificationDTO;
import com.employee.entity.*;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.*;

/**
 * Comprehensive JUnit tests for EmployeeRemainingTabService
 * Tests all 7 public APIs and covers all helper methods and branches
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
public class EmployeeRemainingTabServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private QualificationRepository qualificationRepository;
    @Mock
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
    @Mock
    private EmpQualificationRepository empQualificationRepository;
    @Mock
    private QualificationDegreeRepository qualificationDegreeRepository;
    @Mock
    private EmpDocumentsRepository empDocumentsRepository;
    @Mock
    private EmpDocTypeRepository empDocTypeRepository;
    @Mock
    private DepartmentRepository departmentRepository;
    @Mock
    private DesignationRepository designationRepository;
    @Mock
    private EmployeeTypeRepository employeeTypeRepository;
    @Mock
    private BankDetailsRepository bankDetailsRepository;
    @Mock
    private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Mock
    private OrgBankRepository orgBankRepository;
    @Mock
    private OrgBankBranchRepository orgBankBranchRepository;
    @Mock
    private EmpChequeDetailsRepository empChequeDetailsRepository;
    @Mock
    private SubjectRepository subjectRepository;
    @Mock
    private com.employee.repository.EmpSubjectRepository empSubjectRepository;
    @Mock
    private OrientationRepository orientationRepository;
    @Mock
    private EmpSalaryInfoRepository empSalaryInfoRepository;
    @Mock
    private EmpPfDetailsRepository empPfDetailsRepository;
    @Mock
    private EmpStructureRepository empStructureRepository;
    @Mock
    private EmpGradeRepository empGradeRepository;
    @Mock
    private CostCenterRepository costCenterRepository;
    @Mock
    private OrganizationRepository organizationRepository;

    @InjectMocks
    private EmployeeRemainingTabService service;

    private Employee testEmployee;
    private EmployeeCheckListStatus pendingStatus;

    @BeforeEach
    void setUp() {
        // Setup common test data
        testEmployee = new Employee();
        testEmployee.setEmp_id(1);
        testEmployee.setTempPayrollId("TEMP001");
        testEmployee.setPayRollId("PAY001");
        testEmployee.setFirst_name("John");
        testEmployee.setLast_name("Doe");
        testEmployee.setIs_active(1);
        testEmployee.setCreated_by(1);
        testEmployee.setCreated_date(LocalDateTime.now());

        pendingStatus = new EmployeeCheckListStatus();
        pendingStatus.setEmp_app_status_id(2);
        pendingStatus.setCheck_app_status_name("Pending at DO");

        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setEmp_app_status_id(1);
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
    }

    // ============================================================================
    // API 1: saveQualification Tests
    // ============================================================================

    @Test
    void testSaveQualification_Success_NewQualification() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(new com.employee.entity.Qualification()));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QualificationDTO result = service.saveQualification("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empQualificationRepository, atLeastOnce()).save(any(EmpQualification.class));
    }

    @Test
    void testSaveQualification_EmployeeNotFound() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveQualification("TEMP001", dto);
        });
    }

    @Test
    void testSaveQualification_EmployeeInactive() {
        // Arrange
        testEmployee.setIs_active(0);
        QualificationDTO dto = createValidQualificationDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveQualification("TEMP001", dto);
        });
    }

    @Test
    void testSaveQualification_NullDTO() {
        // Arrange
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            service.saveQualification("TEMP001", null);
        });
    }

    @Test
    void testSaveQualification_QualificationNotFound() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveQualification("TEMP001", dto);
        });
    }

    @Test
    void testSaveQualification_UpdateExisting() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        EmpQualification existing = new EmpQualification();
        existing.setEmp_qualification_id(1);
        existing.setEmp_id(testEmployee);
        com.employee.entity.Qualification qual = new com.employee.entity.Qualification();
        qual.setQualification_id(1);
        existing.setQualification_id(qual);
        existing.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(qual));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(List.of(existing));
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QualificationDTO result = service.saveQualification("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empQualificationRepository, atLeastOnce()).save(any(EmpQualification.class));
    }

    @Test
    void testSaveQualification_WithCertificate() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("certificate.pdf");
        
        com.employee.entity.Qualification qualEntity = new com.employee.entity.Qualification();
        qualEntity.setQualification_id(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(qualEntity));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QualificationDTO result = service.saveQualification("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveQualification_CertificateWithoutQualificationId() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setQualificationId(null);
        dto.getQualifications().get(0).setCertificateFile("certificate.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveQualification("TEMP001", dto);
        });
    }

    @Test
    void testSaveQualification_CertificateDocTypeNotFound() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("certificate.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(new com.employee.entity.Qualification()));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveQualification("TEMP001", dto);
        });
    }

    @Test
    void testSaveQualification_SkipStringCertificate() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("string");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(new com.employee.entity.Qualification()));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QualificationDTO result = service.saveQualification("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveQualification_DeactivateRemovedQualifications() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        
        // Create existing qualification with different ID
        EmpQualification existing = new EmpQualification();
        existing.setEmp_qualification_id(99);
        existing.setEmp_id(testEmployee);
        com.employee.entity.Qualification qual = new com.employee.entity.Qualification();
        qual.setQualification_id(99); // Different from DTO
        existing.setQualification_id(qual);
        existing.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(new com.employee.entity.Qualification()));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(List.of(existing));
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        QualificationDTO result = service.saveQualification("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empQualificationRepository, atLeast(2)).save(any(EmpQualification.class));
    }

    @Test
    void testSaveQualification_CertificatePathAlreadyHasPrefix() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("QUAL_LINK_1_mycert.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        Qualification qual1 = new Qualification();
        qual1.setQualification_id(1);
        QualificationDegree deg1 = new QualificationDegree();
        deg1.setQualification_degree_id(1);
        
        when(qualificationRepository.findById(1)).thenReturn(Optional.of(qual1));
        when(qualificationDegreeRepository.findById(1)).thenReturn(Optional.of(deg1));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveQualification("TEMP001", dto);

        // Assert
        ArgumentCaptor<EmpDocuments> docCaptor = ArgumentCaptor.forClass(EmpDocuments.class);
        verify(empDocumentsRepository).save(docCaptor.capture());
        assertEquals("QUAL_LINK_1_mycert.pdf", docCaptor.getValue().getDoc_path());
    }

    @Test
    void testSaveQualification_UpdateExistingCertificate() {
        // Arrange
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("mycertificate.pdf");
        
        EmpDocuments existingDoc = new EmpDocuments();
        existingDoc.setEmp_doc_id(100);
        existingDoc.setDoc_path("QUAL_LINK_1_old.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        Qualification qual1 = new Qualification();
        qual1.setQualification_id(1);
        QualificationDegree deg1 = new QualificationDegree();
        deg1.setQualification_degree_id(1);
        
        when(qualificationRepository.findById(1)).thenReturn(Optional.of(qual1));
        when(qualificationDegreeRepository.findById(1)).thenReturn(Optional.of(deg1));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(List.of(existingDoc));
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveQualification("TEMP001", dto);

        // Assert
        verify(empDocumentsRepository).save(argThat(d -> d.getEmp_doc_id() == 100));
    }

    // ============================================================================
    // API 2: saveDocuments Tests
    // ============================================================================

    @Test
    void testSaveDocuments_Success_NewDocument() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_EmployeeNotFound() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveDocuments("TEMP001", dto);
        });
    }

    @Test
    void testSaveDocuments_NullDTO() {
        // Arrange
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            service.saveDocuments("TEMP001", null);
        });
    }

    @Test
    void testSaveDocuments_SkipSwaggerDefaultString() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        dto.getDocuments().get(0).setDocPath("string");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_DocTypeNotFound() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveDocuments("TEMP001", dto);
        });
    }

    @Test
    void testSaveDocuments_NullDocTypeId() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        dto.getDocuments().get(0).setDocTypeId(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveDocuments("TEMP001", dto);
        });
    }

    @Test
    void testSaveDocuments_SkipNullPath() {
        // Arrange
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO doc = new DocumentDTO.DocumentDetailsDTO();
        doc.setDocPath(null);
        doc.setDocTypeId(1);
        dto.setDocuments(List.of(doc));
        dto.setCreatedBy(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_SkipEmptyPath() {
        // Arrange
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO doc = new DocumentDTO.DocumentDetailsDTO();
        doc.setDocPath("");
        doc.setDocTypeId(1);
        dto.setDocuments(List.of(doc));
        dto.setCreatedBy(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_SkipStringPath() {
        // Arrange
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO doc = new DocumentDTO.DocumentDetailsDTO();
        doc.setDocPath("string");
        doc.setDocTypeId(1);
        dto.setDocuments(List.of(doc));
        dto.setCreatedBy(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_UpdateExisting() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        EmpDocuments existing = new EmpDocuments();
        existing.setEmp_doc_id(1);
        existing.setEmp_id(testEmployee);
        EmpDocType docType = new EmpDocType();
        docType.setDoc_type_id(1);
        existing.setEmp_doc_type_id(docType);
        existing.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(docType));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_PreserveQualificationDocuments() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        // Create existing qualification document
        EmpDocuments qualDoc = new EmpDocuments();
        qualDoc.setEmp_doc_id(99);
        qualDoc.setEmp_id(testEmployee);
        EmpDocType qualDocType = new EmpDocType();
        qualDocType.setDoc_type_id(99);
        qualDoc.setEmp_doc_type_id(qualDocType);
        qualDoc.setDoc_path("QUAL_LINK_99_cert.pdf");
        qualDoc.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(qualDoc));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        when(qualificationRepository.existsById(99)).thenReturn(true);

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        // Qualification document should not be deactivated
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_DeactivateNonQualificationDocuments() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        // Create existing general document that's not in the new list
        EmpDocuments generalDoc = new EmpDocuments();
        generalDoc.setEmp_doc_id(88);
        generalDoc.setEmp_id(testEmployee);
        EmpDocType generalDocType = new EmpDocType();
        generalDocType.setDoc_type_id(88);
        generalDoc.setEmp_doc_type_id(generalDocType);
        generalDoc.setDoc_path("old_doc.pdf");
        generalDoc.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(generalDoc));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        when(qualificationRepository.existsById(88)).thenReturn(false);

        // Act
        DocumentDTO result = service.saveDocuments("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, atLeast(2)).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveDocuments_SkipChequeLinkDeactivation() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        EmpDocuments chequeDoc = new EmpDocuments();
        chequeDoc.setEmp_doc_id(77);
        chequeDoc.setDoc_path("CHEQUE_LINK_123.pdf");
        chequeDoc.setIs_active(1);
        chequeDoc.setEmp_doc_type_id(new EmpDocType());
        chequeDoc.getEmp_doc_type_id().setDoc_type_id(77);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(List.of(chequeDoc)));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveDocuments("TEMP001", dto);

        // Assert
        // Cheque document should NOT be saved with is_active = 0
        verify(empDocumentsRepository, never()).save(argThat(d -> d.getEmp_doc_id() == 77 && d.getIs_active() == 0));
    }

    @Test
    void testSaveDocuments_SkipQualLinkDeactivation() {
        // Arrange
        DocumentDTO dto = createValidDocumentDTO();
        
        EmpDocuments qualDoc = new EmpDocuments();
        qualDoc.setEmp_doc_id(88);
        qualDoc.setDoc_path("QUAL_LINK_999.pdf");
        qualDoc.setIs_active(1);
        qualDoc.setEmp_doc_type_id(new EmpDocType());
        qualDoc.getEmp_doc_type_id().setDoc_type_id(88);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(List.of(qualDoc)));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        // Mock qualificationRepository.existsById to return false to test the branch that would normally deactivate it
        when(qualificationRepository.existsById(anyInt())).thenReturn(false);

        // Act
        service.saveDocuments("TEMP001", dto);

        // Assert
        // Qualification document should NOT be saved with is_active = 0 because of the QUAL_LINK_ prefix
        // emp_doc_id is primitive int, so no null check needed
        verify(empDocumentsRepository, never()).save(argThat(d -> d.getEmp_doc_id() == 88 && d.getIs_active() == 0));
    }

    // ============================================================================
    // API 3: saveCategoryInfo Tests
    // ============================================================================

    @Test
    void testSaveCategoryInfo_Success() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(employeeRepository, atLeastOnce()).save(any(Employee.class));
    }

    @Test
    void testSaveCategoryInfo_EmployeeNotFound() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveCategoryInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveCategoryInfo_NullDTO() {
        // Arrange
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            service.saveCategoryInfo("TEMP001", null);
        });
    }

    @Test
    void testSaveCategoryInfo_EmployeeTypeNotFound() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveCategoryInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveCategoryInfo_NonTeach_DeactivateExistingSubjects() {
        // Arrange
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setDepartmentId(1);
        dto.setDesignationId(1);
        dto.setEmployeeTypeId(2);
        
        EmployeeType nonTeachType = new EmployeeType();
        nonTeachType.setEmp_type_id(2);
        testEmployee.setEmployee_type_id(nonTeachType);
        
        com.employee.entity.EmpSubject existing = new com.employee.entity.EmpSubject();
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(2)).thenReturn(Optional.of(nonTeachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existing));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveCategoryInfo("TEMP001", dto);

        // Assert
        verify(empSubjectRepository).save(argThat(es -> es.getIs_active() == 0));
    }

    @Test
    void testSaveCategoryInfo_Teach_NoAgreedPeriods_ThrowsException() {
        // Arrange
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setDepartmentId(1);
        dto.setDesignationId(1);
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(null);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_Teach_NewSubject_WithOrientation() {
        // Arrange
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setDepartmentId(1);
        dto.setDesignationId(1);
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(20);
        dto.setOrientationId(5);
        dto.setCreatedBy(99);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        Subject subject = new Subject();
        subject.setSubject_id(10);
        Orientation orientation = new Orientation();
        orientation.setOrientationId(5);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());
        when(subjectRepository.findById(10)).thenReturn(Optional.of(subject));
        when(orientationRepository.findById(5)).thenReturn(Optional.of(orientation));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveCategoryInfo("TEMP001", dto);

        // Assert
        verify(empSubjectRepository).save(argThat(es -> 
            es.getSubject_id() != null && es.getSubject_id().getSubject_id() == 10 && 
            es.getOrientation_id() != null && es.getOrientation_id().getOrientationId() == 5 &&
            es.getCreated_by() == 99
        ));
    }

    @Test
    void testSaveCategoryInfo_Teach_UpdateSubject_MultipleExisting() {
        // Arrange
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setDepartmentId(1);
        dto.setDesignationId(1);
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(20);
        dto.setUpdatedBy(88);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        com.employee.entity.EmpSubject existing1 = new com.employee.entity.EmpSubject();
        existing1.setEmp_id(testEmployee);
        existing1.setIs_active(1);
        com.employee.entity.EmpSubject existing2 = new com.employee.entity.EmpSubject();
        existing2.setEmp_id(testEmployee);
        existing2.setIs_active(1);
        
        Subject subject = new Subject();
        subject.setSubject_id(10);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existing1, existing2));
        when(subjectRepository.findById(10)).thenReturn(Optional.of(subject));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveCategoryInfo("TEMP001", dto);

        // Assert
        verify(empSubjectRepository).save(argThat(es -> es == existing1 && es.getIs_active() == 1 && es.getUpdated_by() == 88));
        verify(empSubjectRepository).save(argThat(es -> es == existing2 && es.getIs_active() == 0 && es.getUpdated_by() == 88));
    }

    @Test
    void testSaveCategoryInfo_DepartmentNotFound() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveCategoryInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveCategoryInfo_DesignationNotFound() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveCategoryInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveCategoryInfo_WithSubject_TeachingEmployee() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(10);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1); // Teaching type
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, atLeastOnce()).save(any(com.employee.entity.EmpSubject.class));
    }

    @Test
    void testSaveCategoryInfo_SubjectWithoutAgreedPeriods() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(null); // Missing required field
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveCategoryInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveCategoryInfo_UpdateExistingSubject() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(10);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        com.employee.entity.EmpSubject existingSubject = new com.employee.entity.EmpSubject();
        existingSubject.setEmp_subject_id(1);
        existingSubject.setEmp_id(testEmployee);
        existingSubject.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existingSubject));
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, atLeastOnce()).save(any(com.employee.entity.EmpSubject.class));
    }

    @Test
    void testSaveCategoryInfo_NonTeaching_DeactivateSubjects() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        
        EmployeeType nonTeachType = new EmployeeType();
        nonTeachType.setEmp_type_id(2); // Non-teaching type
        testEmployee.setEmployee_type_id(nonTeachType);
        
        com.employee.entity.EmpSubject existingSubject = new com.employee.entity.EmpSubject();
        existingSubject.setEmp_subject_id(1);
        existingSubject.setEmp_id(testEmployee);
        existingSubject.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(nonTeachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existingSubject));
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, atLeastOnce()).save(any(com.employee.entity.EmpSubject.class));
    }

    @Test
    void testSaveCategoryInfo_Teach_NoSubjectId_ReturnsEarly() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(null);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, never()).save(any());
    }

    @Test
    void testSaveCategoryInfo_Teach_SubjectProvided_AgreedPeriodsNull_ThrowsException() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(null);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>()); 

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_UpdateExisting_OrientationNull() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(10);
        dto.setOrientationId(null);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        com.employee.entity.EmpSubject existing = new com.employee.entity.EmpSubject();
        existing.setEmp_subject_id(100);
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existing));
        when(empSubjectRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveCategoryInfo("TEMP001", dto);

        // Assert
        verify(empSubjectRepository).save(argThat(es -> es.getOrientation_id() == null));
    }

    @Test
    void testSaveCategoryInfo_WithOrientation() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(10);
        dto.setOrientationId(1);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(orientationRepository.findById(anyInt())).thenReturn(Optional.of(new Orientation()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, atLeastOnce()).save(any(com.employee.entity.EmpSubject.class));
    }

    @Test
    void testSaveCategoryInfo_MultipleExistingSubjects() {
        // Arrange
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(10);
        dto.setUpdatedBy(1);
        
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        com.employee.entity.EmpSubject existing1 = new com.employee.entity.EmpSubject();
        existing1.setEmp_subject_id(1);
        existing1.setEmp_id(testEmployee);
        existing1.setIs_active(1);
        
        com.employee.entity.EmpSubject existing2 = new com.employee.entity.EmpSubject();
        existing2.setEmp_subject_id(2);
        existing2.setEmp_id(testEmployee);
        existing2.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(teachType));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>(List.of(existing1, existing2)));
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empSubjectRepository, atLeast(2)).save(any(com.employee.entity.EmpSubject.class));
    }

    // Helper methods to create valid DTOs
    private QualificationDTO createValidQualificationDTO() {
        QualificationDTO dto = new QualificationDTO();
        QualificationDTO.QualificationDetailsDTO detail = new QualificationDTO.QualificationDetailsDTO();
        detail.setQualificationId(1);
        detail.setQualificationDegreeId(1);
        detail.setPassedOutYear(2020);
        detail.setUniversity("Test University");
        detail.setInstitute("Test Institute");
        detail.setSpecialization("Computer Science");
        dto.setQualifications(List.of(detail));
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    private DocumentDTO createValidDocumentDTO() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO doc = new DocumentDTO.DocumentDetailsDTO();
        doc.setDocTypeId(1);
        doc.setDocPath("document.pdf");
        doc.setIsVerified(false);
        dto.setDocuments(List.of(doc));
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    private CategoryInfoDTO createValidCategoryInfoDTO() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1);
        dto.setDepartmentId(1);
        dto.setDesignationId(1);
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    // ============================================================================
    // API 4: saveBankInfo Tests
    // ============================================================================

    @Test
    void testSaveBankInfo_Success_PersonalAccount() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_Success_SalaryAccount() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_Success_BothAccounts() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_Both();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeast(2)).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_EmployeeNotFound() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_NullDTO() {
        // Arrange
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(NullPointerException.class, () -> {
            service.saveBankInfo("TEMP001", null);
        });
    }

    @Test
    void testSaveBankInfo_PaymentTypeNotFound() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_PersonalAccount_NullAccountNumber() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchIdAndNameBothProvided_ThrowsException() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Duplicate Branch");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchNameDirectly() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Direct Branch Name");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(1)).thenReturn(Optional.of(new OrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> "Direct Branch Name".equals(b.getBankBranch())));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_IFSCFromOrgBankMaster() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null); // Missing in DTO
        dto.setBankId(1);
        
        OrgBank orgBank = createOrgBank();
        orgBank.setIfsc_code("MASTER_IFSC");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(1)).thenReturn(Optional.of(orgBank));
        when(orgBankBranchRepository.findById(1)).thenReturn(Optional.of(new OrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> "MASTER_IFSC".equals(b.getIfscCode())));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_IFSCMissingEverywhere_ThrowsException() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        dto.setBankId(1);
        
        OrgBank orgBank = createOrgBank();
        orgBank.setIfsc_code(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(1)).thenReturn(Optional.of(orgBank));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_HolderNameDefaultsToEmployeeName() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountHolderName(null);
        
        testEmployee.setFirst_name("John");
        testEmployee.setLast_name("Doe");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(1)).thenReturn(Optional.of(new OrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> "John Doe".equals(b.getBankHolderName())));
    }

    @Test
    void testSaveBankInfo_AccountNumberInvalidFormat_ThrowsException() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo("NotANumber");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_Update_DeactivateOldRecords() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setUpdatedBy(55);
        
        BankDetails oldBank = new BankDetails();
        oldBank.setEmpSalBankDetlId(1);
        oldBank.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(List.of(oldBank));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> b != null && b.getEmpSalBankDetlId() != null && b.getEmpSalBankDetlId() == 1 && b.getIsActive() == 0 && b.getUpdatedBy() == 55));
    }

    @Test
    void testSaveBankInfo_PersonalAccount_InvalidAccountNumber() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo("INVALID");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_PersonalAccount_NullIfscCode() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setIfscCode(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_OrgBankNotFound() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BothBranchIdAndName() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Branch Name");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchByName() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Custom Branch");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NullIfscCode() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        
        OrgBank orgBank = createOrgBank();
        orgBank.setIfsc_code(null); // No IFSC in org bank either
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(orgBank));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_IfscFromOrgBank() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        
        OrgBank orgBank = createOrgBank();
        orgBank.setIfsc_code("ORGBANK001");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(orgBank));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchIdAndName_ThrowsException() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Branch Name");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveBankInfo("TEMP001", dto);
        });
    }

    @Test
    void testSaveBankInfo_SalaryAccount_ManualBranchName() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(0);
        dto.setBankBranchName("Manual Branch");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_UpdateExistingPersonalAccount() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        
        BankDetails existingPersonal = new BankDetails();
        existingPersonal.setEmpSalBankDetlId(1);
        existingPersonal.setEmpId(testEmployee);
        existingPersonal.setAccType("PERSONAL");
        existingPersonal.setIsActive(Integer.valueOf(1));
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(List.of(existingPersonal));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_DeactivateRemovedAccount() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly(); // Only personal, no salary
        
        BankDetails existingSalary = new BankDetails();
        existingSalary.setEmpSalBankDetlId(2);
        existingSalary.setEmpId(testEmployee);
        existingSalary.setAccType("SALARY");
        existingSalary.setIsActive(Integer.valueOf(1));
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(List.of(existingSalary));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeast(2)).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_BothBranchIdAndName_ThrowsException() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Branch X");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_OnlyBranchName() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Direct Branch Name");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository).save(argThat(b -> "Direct Branch Name".equals(b.getBankBranch())));
    }

    @Test
    void testSaveBankInfo_IfscFallbackToOrgBank() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        dto.setBankId(10);
        
        OrgBank orgBank = createOrgBank();
        orgBank.setIfsc_code("FALLBACK_IFSC");

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(10)).thenReturn(Optional.of(orgBank));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> "FALLBACK_IFSC".equals(b.getIfscCode())));
    }

    @Test
    void testSaveBankInfo_HolderNameFallbackToEmployee() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountHolderName(null);
        testEmployee.setFirst_name("John");
        testEmployee.setLast_name("Doe");

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveBankInfo("TEMP001", dto);

        // Assert
        verify(bankDetailsRepository).save(argThat(b -> "John Doe".equals(b.getBankHolderName())));
    }

    @Test
    void testSaveBankInfo_PersonalOnly_PaymentTypeAssigned() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setSalaryAccount(null); // Only personal account
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(any(BankDetails.class));
    }

    @Test
    void testSaveBankInfo_BothAccounts_PaymentTypeOnSalary() {
        // Arrange
        BankInfoDTO dto = createValidBankInfoDTO_Both();
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(bankDetailsRepository, atLeast(2)).save(any(BankDetails.class));
    }

    // Helper methods for BankInfo DTOs
    private BankInfoDTO createValidBankInfoDTO_PersonalOnly() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPaymentTypeId(1);
        
        BankInfoDTO.PersonalAccountDTO personal = new BankInfoDTO.PersonalAccountDTO();
        personal.setAccountNo("1234567890");
        personal.setIfscCode("IFSC0001");
        personal.setAccountHolderName("John Doe");
        personal.setBankName("Test Bank");
        personal.setBankBranch("Test Branch");
        dto.setPersonalAccount(personal);
        
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    private BankInfoDTO createValidBankInfoDTO_SalaryOnly() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPaymentTypeId(1);
        dto.setBankId(1);
        dto.setBankBranchId(1);
        
        BankInfoDTO.SalaryAccountDTO salary = new BankInfoDTO.SalaryAccountDTO();
        salary.setAccountNo("9876543210");
        salary.setIfscCode("IFSC0002");
        salary.setAccountHolderName("John Doe");
        salary.setPayableAt("Head Office");
        dto.setSalaryAccount(salary);
        
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    private BankInfoDTO createValidBankInfoDTO_Both() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setBankId(1);
        dto.setBankBranchId(1);
        
        BankInfoDTO.SalaryAccountDTO salary = new BankInfoDTO.SalaryAccountDTO();
        salary.setAccountNo("9876543210");
        salary.setIfscCode("IFSC0002");
        salary.setAccountHolderName("John Doe");
        salary.setPayableAt("Head Office");
        dto.setSalaryAccount(salary);
        
        return dto;
    }

    private OrgBank createOrgBank() {
        OrgBank bank = new OrgBank();
        bank.setOrg_bank_id(1);
        bank.setBank_name("Organization Bank");
        bank.setIfsc_code("ORGIFSC001");
        return bank;
    }

    private OrgBankBranch createOrgBankBranch() {
        OrgBankBranch branch = new OrgBankBranch();
        branch.setOrg_bank_branch_id(1);
        branch.setBranch_name("Main Branch");
        return branch;
    }

    // ============================================================================
    // API 5: saveAgreementInfo Tests
    // ============================================================================

    @Test
    void testSaveAgreementInfo_Success_CollegeCategory() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("college");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(employeeRepository, atLeastOnce()).save(any(Employee.class));
    }

    @Test
    void testSaveAgreementInfo_CollegeCategory_Success() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("college");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(employeeRepository, atLeastOnce()).save(any(Employee.class));
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_SeniorLecturer_Success() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Senior Lecturer");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_Cashier_Success() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("CASHIER");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_VicePrincipal_Success() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Vice Principal");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_NotAllowedRole() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Teacher"); // Not in allowed list
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(testEmployee.getEmp_check_list_status_id());
        assertEquals("Incompleted", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_WithCheques_IsCheckSubmitFalse_DeactivateAll() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(false);
        
        EmpChequeDetails existing = new EmpChequeDetails();
        existing.setEmpChequeDetailsId(10);
        existing.setIsActive(1);
        existing.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findAll()).thenReturn(List.of(existing));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        verify(empChequeDetailsRepository).save(argThat(c -> c != null && c.getIsActive() == 0));
    }

    @Test
    void testSaveAgreementInfo_WithCheques_IsCheckSubmitNull_DoNothing() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        verify(empChequeDetailsRepository, never()).findActiveChequesByEmpId(anyInt());
        verify(empChequeDetailsRepository, never()).findAll();
    }

    @Test
    void testSaveAgreementInfo_UpdateCheques_WithMultipleExisting() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk1 = new AgreementInfoDTO.ChequeDetailDTO();
        chk1.setChequeNo(111L); chk1.setChequeBankName("B1"); chk1.setChequeBankIfscCode("IF1");
        dto.setChequeDetails(List.of(chk1));
        
        EmpChequeDetails existing1 = new EmpChequeDetails();
        existing1.setEmpChequeDetailsId(1); existing1.setChequeNo(101L);
        existing1.setEmpId(testEmployee);
        EmpChequeDetails existing2 = new EmpChequeDetails();
        existing2.setEmpChequeDetailsId(2); existing2.setChequeNo(102L);
        existing2.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existing1, existing2));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        verify(empChequeDetailsRepository).save(argThat(c -> c != null && c.getEmpChequeDetailsId() != null && c.getEmpChequeDetailsId() == 1 && Long.valueOf(111L).equals(c.getChequeNo())));
        verify(empChequeDetailsRepository).save(argThat(c -> c != null && c.getEmpChequeDetailsId() != null && c.getEmpChequeDetailsId() == 2 && c.getIsActive() == 0));
    }

    @Test
    void testSaveAgreementInfo_SaveChequeDocument_InvalidDocType() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk1 = new AgreementInfoDTO.ChequeDetailDTO();
        chk1.setChequeNo(111L); chk1.setChequeBankName("B1"); chk1.setChequeBankIfscCode("IF1");
        chk1.setChequePath("doc.pdf");
        dto.setChequeDetails(List.of(chk1));
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName("Employee_Cheque")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findAll()).thenReturn(new ArrayList<>());
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> {
            EmpChequeDetails c = (EmpChequeDetails)i.getArguments()[0];
            c.setEmpChequeDetailsId(1);
            return c;
        });
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        // Document not saved because docType not found
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveAgreementInfo_SaveChequeDocument_PathPrefixAlreadyExists() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk1 = new AgreementInfoDTO.ChequeDetailDTO();
        chk1.setChequeNo(111L); chk1.setChequeBankName("B1"); chk1.setChequeBankIfscCode("IF1");
        chk1.setChequePath("CHEQUE_LINK_1_doc.pdf");
        dto.setChequeDetails(List.of(chk1));
        
        EmpDocType chkType = new EmpDocType();
        chkType.setDoc_name("Employee_Cheque");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName("Employee_Cheque")).thenReturn(Optional.of(chkType));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> {
            EmpChequeDetails c = (EmpChequeDetails)i.getArguments()[0];
            c.setEmpChequeDetailsId(1);
            return c;
        });
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.saveAgreementInfo("TEMP001", dto);

        // Assert
        verify(empDocumentsRepository).save(argThat(d -> d != null && "CHEQUE_LINK_1_doc.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testSaveAgreementInfo_WithCheques_IsCheckSubmitTrue() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        
        AgreementInfoDTO.ChequeDetailDTO cheque = new AgreementInfoDTO.ChequeDetailDTO();
        cheque.setChequeNo(1001L);
        cheque.setChequeBankName("Test Bank");
        cheque.setChequeBankIfscCode("IFSC001");
        cheque.setChequePath("cheque.pdf");
        dto.setChequeDetails(List.of(cheque));
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocTypeRepository.findByDocName("Employee_Cheque")).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empChequeDetailsRepository, atLeastOnce()).save(any(EmpChequeDetails.class));
    }

    @Test
    void testSaveAgreementInfo_WithCheques_IsCheckSubmitFalse() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(false);
        
        // Create existing cheque
        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(1);
        existingCheque.setEmpId(testEmployee);
        existingCheque.setIsActive(Integer.valueOf(1));
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findAll()).thenReturn(List.of(existingCheque));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empChequeDetailsRepository, atLeastOnce()).save(any(EmpChequeDetails.class));
    }

    @Test
    void testSaveAgreementInfo_UpdateExistingCheque() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        
        AgreementInfoDTO.ChequeDetailDTO cheque = new AgreementInfoDTO.ChequeDetailDTO();
        cheque.setChequeNo(1001L);
        cheque.setChequeBankName("Test Bank");
        cheque.setChequeBankIfscCode("IFSC001");
        dto.setChequeDetails(List.of(cheque));
        
        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(1);
        existingCheque.setEmpId(testEmployee);
        existingCheque.setIsActive(Integer.valueOf(1));
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existingCheque));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empChequeDetailsRepository, atLeastOnce()).save(any(EmpChequeDetails.class));
    }

    @Test
    void testSaveAgreementInfo_WithAgreementPath() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("agreement.pdf");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empDocumentsRepository.findByEmpIdAndDocName(anyInt(), eq("Agreement"))).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName("Agreement")).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);

        // Assert
        assertNotNull(result);
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
    }

    @Test
    void testSaveAgreementInfo_NullDTO() {
        // Arrange
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", null);

        // Assert
        assertNotNull(result);
    }

    @Test
    void testSaveAgreementInfo_EmployeeNotFound() {
        // Arrange
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.saveAgreementInfo("TEMP001", dto);
        });
    }



    // ============================================================================
    // API 6: pendingAtDO Tests
    // ============================================================================

    @Test
    void testPendingAtDO_Success_FromIncompleted() {
        // Arrange
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        testEmployee.setRemarks("Some remarks");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        String result = service.pendingAtDO("TEMP001", 1);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("successfully"));
        verify(employeeRepository, atLeastOnce()).save(any(Employee.class));
    }

    @Test
    void testPendingAtDO_Success_FromBackToCampus() {
        // Arrange
        EmployeeCheckListStatus backToCampusStatus = new EmployeeCheckListStatus();
        backToCampusStatus.setEmp_app_status_id(3);
        backToCampusStatus.setCheck_app_status_name("Back to Campus");
        testEmployee.setEmp_check_list_status_id(backToCampusStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        String result = service.pendingAtDO("TEMP001", 1);

        // Assert
        assertNotNull(result);
        assertTrue(result.contains("successfully"));
    }

    @Test
    void testPendingAtDO_NullTempPayrollId() {
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.pendingAtDO(null, 1);
        });
    }

    @Test
    void testPendingAtDO_EmptyTempPayrollId() {
        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.pendingAtDO("  ", 1);
        });
    }

    @Test
    void testPendingAtDO_EmployeeNotFound() {
        // Arrange
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.pendingAtDO("TEMP001", 1);
        });
    }

    @Test
    void testPendingAtDO_NoStatusSet() {
        // Arrange
        testEmployee.setEmp_check_list_status_id(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.pendingAtDO("TEMP001", 1);
        });
    }

    @Test
    void testPendingAtDO_InvalidCurrentStatus() {
        // Arrange
        EmployeeCheckListStatus approvedStatus = new EmployeeCheckListStatus();
        approvedStatus.setEmp_app_status_id(5);
        approvedStatus.setCheck_app_status_name("Approved");
        testEmployee.setEmp_check_list_status_id(approvedStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.pendingAtDO("TEMP001", 1);
        });
    }

    // ============================================================================
    // API 7: forwardEmployeeToDivisionalOffice Tests
    // ============================================================================

    @Test
    void testForwardToDO_Success_FromIncompleted() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(1);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Pending at DO", result.getNewStatus());
        assertEquals("Incompleted", result.getPreviousStatus());
    }

    @Test
    void testForwardToDO_WithSalaryInfo() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(1);
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setGradeId(1);
        dto.setCostCenterId(1);
        dto.setIsPfEligible(true);
        dto.setIsEsiEligible(false);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(new EmpPfDetails()));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(empSalaryInfoRepository, atLeastOnce()).save(any(EmpSalaryInfo.class));
    }

    @Test
    void testForwardToDO_NullTempPayrollId() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId(null);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_EmptyTempPayrollId() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("  ");

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_EmployeeNotFound() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_InvalidStatus_ThrowsException() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        EmployeeCheckListStatus invalidStatus = new EmployeeCheckListStatus();
        invalidStatus.setCheck_app_status_name("Verified");
        testEmployee.setEmp_check_list_status_id(invalidStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardToDO_Success_FromBackToCampus() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to Campus");
        testEmployee.setEmp_check_list_status_id(backStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertEquals("Pending at DO", result.getNewStatus());
        assertEquals("Back to Campus", result.getPreviousStatus());
    }

    @Test
    void testForwardToDO_WithSalary_OptionalMastersNotFound_ThrowsException() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setGradeId(999);
        
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(backStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empGradeRepository.findByIdAndIsActive(999, 1)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardToDO_WithPfInfo_MissingPfDetailsInDB_CreatesNew() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setPfNo("PF123");
        dto.setEmpStructureId(1); // To enter salary/PF block
        
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(backStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(eq(1), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        verify(empPfDetailsRepository).save(argThat(pf -> "PF123".equals(pf.getPf_no())));
    }

    @Test
    void testForwardToDO_EmployeeInactive() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        testEmployee.setIs_active(0);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_NoStatusSet() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        testEmployee.setEmp_check_list_status_id(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_InvalidCurrentStatus() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        EmployeeCheckListStatus approvedStatus = new EmployeeCheckListStatus();
        approvedStatus.setEmp_app_status_id(5);
        approvedStatus.setCheck_app_status_name("Approved");
        testEmployee.setEmp_check_list_status_id(approvedStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> {
            service.forwardEmployeeToDivisionalOffice(dto);
        });
    }

    @Test
    void testForwardToDO_WithOrgId() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(1);
        dto.setOrgId(1);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(organizationRepository, atLeastOnce()).findById(anyInt());
    }

    @Test
    void testForwardToDO_UpdateExistingSalaryInfo() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(1);
        dto.setMonthlyTakeHome(60000.0);
        dto.setYearlyCtc(720000.0);
        dto.setEmpStructureId(1);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        EmpSalaryInfo existingSalary = new EmpSalaryInfo();
        existingSalary.setEmpSalInfoId(1);
        existingSalary.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existingSalary));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(new EmpPfDetails()));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(empSalaryInfoRepository, atLeastOnce()).save(any(EmpSalaryInfo.class));
    }

    @Test
    void testForwardToDO_WithPfDetails() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(1);
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setIsPfEligible(true);
        dto.setPfNo("PF12345");
        dto.setPfJoinDate(java.sql.Date.valueOf(LocalDate.now()));
        dto.setEsiNo(123456L);
        dto.setUanNo(789012L);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(new EmpPfDetails()));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(empPfDetailsRepository, atLeastOnce()).save(any(EmpPfDetails.class));
    }

    @Test
    void testForwardToDO_BackToCampus_FullDetails() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setUpdatedBy(1);
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setCtcWords("Six Lakhs");
        dto.setEmpStructureId(1);
        dto.setGradeId(1);
        dto.setCostCenterId(1);
        dto.setIsPfEligible(true);
        dto.setIsEsiEligible(true);
        dto.setOrgId(1);
        
        EmployeeCheckListStatus backToCampusStatus = new EmployeeCheckListStatus();
        backToCampusStatus.setEmp_app_status_id(4);
        backToCampusStatus.setCheck_app_status_name("Back to Campus");
        testEmployee.setEmp_check_list_status_id(backToCampusStatus);
        
        BankDetails salaryAccount = new BankDetails();
        salaryAccount.setAccType("SALARY");
        salaryAccount.setEmpPaymentType(new EmpPaymentType());
        salaryAccount.getEmpPaymentType().setEmp_payment_type_id(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(List.of(salaryAccount));
        when(empPaymentTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.empty());
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        assertEquals("Pending at DO", result.getNewStatus());
    }

    @Test
    void testForwardToDO_UseCreatedByWhenUpdatedByNull() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCreatedBy(99);
        dto.setUpdatedBy(null);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        // Act
        service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        verify(employeeRepository).save(argThat(e -> e.getUpdated_by() == 99));
    }

    @Test
    void testForwardToDO_NoBankDetails() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setEmp_app_status_id(1);
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(null);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpPaymentType() == null));
    }

    @Test
    void testForwardToDO_UpdateExistingSalaryAndPF() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(60000.0);
        dto.setPfNo("NEW_PF_456");

        EmpSalaryInfo existingSalary = new EmpSalaryInfo();
        existingSalary.setEmpSalInfoId(500);
        existingSalary.setIsActive(1);
        
        EmpPfDetails existingPF = new EmpPfDetails();
        existingPF.setEmp_pf_esi_uan_info_id(600);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existingSalary));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(existingPF));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        assertNotNull(result);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpSalInfoId() != null && s.getEmpSalInfoId() == 500));
        verify(empPfDetailsRepository).save(argThat(p -> "NEW_PF_456".equals(p.getPf_no())));
    }

    @Test
    void testForwardToDO_WithUpdatedBy() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setUpdatedBy(55);
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        verify(employeeRepository).save(argThat(e -> e.getUpdated_by() != null && e.getUpdated_by() == 55));
    }

    @Test
    void testForwardToDO_WithBankDetails_NoSalaryAccount() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(45000.0);
        
        EmpPaymentType pType = new EmpPaymentType();
        pType.setEmp_payment_type_id(5);
        
        BankDetails personalBank = new BankDetails();
        personalBank.setAccType("PERSONAL");
        personalBank.setEmpPaymentType(pType);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(List.of(personalBank));
        when(empPaymentTypeRepository.findById(5)).thenReturn(Optional.of(pType));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpPaymentType() != null && s.getEmpPaymentType().getEmp_payment_type_id() == 5));
    }

    @Test
    void testForwardToDO_OptionalFieldsNull() {
        // Arrange
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setGradeId(null);
        dto.setCostCenterId(null);
        dto.setIsPfEligible(null);
        dto.setIsEsiEligible(null);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        service.forwardEmployeeToDivisionalOffice(dto);

        // Assert
        verify(empSalaryInfoRepository).save(argThat(s -> 
            s.getGrade() == null && 
            s.getCostCenter() == null && 
            (s.getIsPfEligible() == null || s.getIsPfEligible() == 0) &&
            (s.getIsEsiEligible() == null || s.getIsEsiEligible() == 0)
        ));
    }

    // Helper method for AgreementInfo DTO
    private AgreementInfoDTO createValidAgreementInfoDTO() {
        AgreementInfoDTO dto = new AgreementInfoDTO();
        dto.setAgreementOrgId(1);
        dto.setAgreementType("Permanent");
        dto.setCategory("college");
        dto.setRole("Lecturer");
        dto.setCreatedBy(1);
        dto.setUpdatedBy(1);
        return dto;
    }

    // ============================================================================
    // Additional Coverage Tests
    // ============================================================================

    @Test
    void testSaveQualification_NullQualificationsList() {
        QualificationDTO dto = new QualificationDTO();
        dto.setQualifications(null);
        assertThrows(ResourceNotFoundException.class, () -> service.saveQualification("TEMP001", dto));
    }

    @Test
    void testSaveQualification_EmptyQualificationsList() {
        QualificationDTO dto = new QualificationDTO();
        dto.setQualifications(new ArrayList<>());
        assertThrows(ResourceNotFoundException.class, () -> service.saveQualification("TEMP001", dto));
    }

    @Test
    void testSaveDocuments_NullDocumentsList() {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(null);
        assertThrows(ResourceNotFoundException.class, () -> service.saveDocuments("TEMP001", dto));
    }

    @Test
    void testSaveDocuments_EmptyDocumentsList() {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(new ArrayList<>());
        assertThrows(ResourceNotFoundException.class, () -> service.saveDocuments("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_NullEmployeeTypeInDB() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        testEmployee.setEmployee_type_id(null);
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_NullPaymentTypeId() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setPaymentTypeId(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(argThat(b -> b.getEmpPaymentType() == null));
    }

    @Test
    void testSaveBankInfo_ZeroPaymentTypeId() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setPaymentTypeId(0);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(new ArrayList<>());
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        BankInfoDTO result = service.saveBankInfo("TEMP001", dto);
        assertNotNull(result);
        verify(bankDetailsRepository, atLeastOnce()).save(argThat(b -> b.getEmpPaymentType() == null));
    }

    @Test
    void testSaveBankInfo_PersonalAccount_EmptyAccountNumber() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo("");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_EmptyAccountNumber() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountNo("");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testForwardToDO_UpdatedByZero() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setUpdatedBy(0);
        dto.setCreatedBy(100);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(employeeRepository).save(argThat(e -> e.getUpdated_by() != null && e.getUpdated_by() == 100));
    }

    @Test
    void testForwardToDO_WithSalary_NoBankDetails() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(null);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpPaymentType() == null));
    }

    @Test
    void testForwardToDO_WithSalary_ExistingSalaryInfo_WithPayrollId() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        
        EmpSalaryInfo existing = new EmpSalaryInfo();
        existing.setPayrollId("PAY123");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existing));
        when(empSalaryInfoRepository.save(any(EmpSalaryInfo.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> "PAY123".equals(s.getPayrollId())));
    }

    @Test
    void testForwardToDO_WithSalary_NewPF_NullCreatedBy() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setEmpStructureId(1);
        dto.setPfNo("PF999");
        dto.setCreatedBy(null);
        dto.setUpdatedBy(null);
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empPfDetailsRepository).save(argThat(p -> p.getCreated_by() != null && p.getCreated_by() == 1));
    }

    @Test
    void testUpdateOrCreateDocumentEntities_DeactivateNonQualNonCheque() {
        DocumentDTO dto = createValidDocumentDTO();
        dto.getDocuments().get(0).setDocTypeId(1); // Document type 1
        
        EmpDocuments existing1 = new EmpDocuments();
        EmpDocType type2 = new EmpDocType(); type2.setDoc_type_id(2);
        existing1.setEmp_doc_type_id(type2);
        existing1.setDoc_path("aadhar.pdf");
        existing1.setIs_active(1);
        
        EmpDocuments existingQual = new EmpDocuments();
        EmpDocType type3 = new EmpDocType(); type3.setDoc_type_id(3);
        existingQual.setEmp_doc_type_id(type3);
        existingQual.setDoc_path("QUAL_LINK_1_degree.pdf");
        existingQual.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing1, existingQual));
        when(qualificationRepository.existsById(2)).thenReturn(false);
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        
        verify(empDocumentsRepository).save(argThat(d -> d.getDoc_path().equals("aadhar.pdf") && d.getIs_active() == 0));
        verify(empDocumentsRepository, never()).save(argThat(d -> d.getDoc_path().startsWith("QUAL_LINK_") && d.getIs_active() == 0));
    }

    @Test
    void testSaveCategoryInfo_SubjectIdZero_NoActionOnSubject() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setEmployeeTypeId(1); // Teach
        dto.setSubjectId(0);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(new EmployeeType()));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository, never()).save(any());
    }

    @Test
    void testSaveCategoryInfo_DepartmentNotFound_ThrowsException() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_DesignationNotFound_ThrowsException() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_SubjectNotFound_ThrowsException() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setSubjectId(1);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveCategoryInfo_OrientationNotFound_ThrowsException() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setOrientationId(1);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(orientationRepository.findById(anyInt())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveCategoryInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_OrgBankBranchNotFound_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(orgBankBranchRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveAgreementInfo_OrganizationNotFound_ThrowsException() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementOrgId(999);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveAgreementInfo("TEMP001", dto));
    }

    @Test
    void testSaveAgreementInfo_PendingStatusNotFound_ThrowsException() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveAgreementInfo("TEMP001", dto));
    }

    @Test
    void testForwardToDO_EmpStructureNotFound_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setEmpStructureId(1);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardToDO_CostCenterNotFound_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCostCenterId(1);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(costCenterRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testSaveAgreementChequeDetails_WithNullChequeDTO() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        List<AgreementInfoDTO.ChequeDetailDTO> cheques = new ArrayList<>();
        cheques.add(null);
        dto.setChequeDetails(cheques);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        AgreementInfoDTO result = service.saveAgreementInfo("TEMP001", dto);
        assertNotNull(result);
        verify(empChequeDetailsRepository, never()).save(any());
    }

    @Test
    void testSaveQualification_UpdateExisting_MatchFound() {
        QualificationDTO dto = new QualificationDTO();
        QualificationDTO.QualificationDetailsDTO qualDTO = new QualificationDTO.QualificationDetailsDTO();
        qualDTO.setQualificationId(10);
        qualDTO.setUniversity("New University"); // Different from existing → triggers change
        dto.setQualifications(List.of(qualDTO));

        EmpQualification existing = new EmpQualification();
        existing.setEmp_qualification_id(10);

        Qualification q = new Qualification();
        q.setQualification_id(10);
        q.setQualification_name("Old");
        existing.setQualification_id(q);

        existing.setUniversity("Old University"); // Different from incoming → ensures changed=true
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);

        // Use a mutable list to allow remove() operation in service
        List<EmpQualification> existingList = new ArrayList<>();
        existingList.add(existing);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empQualificationRepository.findAll()).thenReturn(existingList);
        when(empQualificationRepository.save(any(EmpQualification.class))).thenAnswer(i -> i.getArguments()[0]);
        when(empDocTypeRepository.findByDocName(anyString())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());

        // Mock Qualification repo potentially needed if finding by ID
        when(qualificationRepository.findById(10)).thenReturn(Optional.of(q));

        service.saveQualification("TEMP001", dto);

        // Verification: service should save the existing record with the updated university
        verify(empQualificationRepository).save(argThat(eql -> java.util.Objects.equals(eql.getEmp_qualification_id(), 10)));
    }

    @Test
    void testSaveDocuments_DeactivateOldGeneralDocuments() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO docDTO = new DocumentDTO.DocumentDetailsDTO();
        docDTO.setDocTypeId(1);
        docDTO.setDocPath("new_doc.pdf");
        dto.setDocuments(List.of(docDTO));
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(2);
        existing.setEmp_doc_type_id(type);
        existing.setDoc_path("old_doc.pdf");
        existing.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(qualificationRepository.existsById(anyInt())).thenReturn(false);
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> "old_doc.pdf".equals(d.getDoc_path()) && d.getIs_active() == 0));
    }

    @Test
    void testForwardToDO_WithPfRecordExists_Updated() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setPfNo("PF_NEW");
        dto.setUanNo(1234567890L);
        dto.setMonthlyTakeHome(50000.0); // Required to reach PF logic
        
        EmpPfDetails existingPF = new EmpPfDetails();
        existingPF.setEmp_pf_esi_uan_info_id(100);
        existingPF.setPf_no("PF_OLD");
        
        EmployeeCheckListStatus incompleteStatus = new EmployeeCheckListStatus();
        incompleteStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(incompleteStatus);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(existingPF));
        when(empPfDetailsRepository.save(any(EmpPfDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empPfDetailsRepository).save(argThat(p -> p.getEmp_pf_esi_uan_info_id() == 100 && "PF_NEW".equals(p.getPf_no())));
    }

    @Test
    void testSaveCategoryInfo_OrientationUpdate() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setOrientationId(5);
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(5);
        
        testEmployee.setEmployee_type_id(new EmployeeType(1, "Teach", 1));
        
        Orientation orientation = new Orientation();
        orientation.setOrientationId(5);
        
        com.employee.entity.EmpSubject existingSubject = new com.employee.entity.EmpSubject();
        existingSubject.setEmp_id(testEmployee);
        existingSubject.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(new EmployeeType(1, "Teach", 1))); // Mock missing employee type
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(10)).thenReturn(Optional.of(new com.employee.entity.Subject()));
        when(orientationRepository.findById(5)).thenReturn(Optional.of(orientation));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existingSubject));
        when(empSubjectRepository.save(any(com.employee.entity.EmpSubject.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        CategoryInfoDTO result = service.saveCategoryInfo("TEMP001", dto);
        assertNotNull(result);
        verify(empSubjectRepository).save(argThat(s -> s.getOrientation_id() != null && s.getOrientation_id().getOrientationId() == 5));
    }

    @Test
    void testUpdateOrCreateBankEntities_EmptyNewList_DeactivateAll() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPersonalAccount(null);
        dto.setSalaryAccount(null);
        
        BankDetails existing = new BankDetails();
        existing.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(List.of(existing));
        when(bankDetailsRepository.save(any(BankDetails.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getIsActive() == 0));
    }

    @Test
    void testSaveOrUpdateEmpSubject_NonTeachingEmployee() {
        CategoryInfoDTO dto = createValidCategoryInfoDTO();
        dto.setEmployeeTypeId(2); // Non-Teaching
        dto.setSubjectId(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(2)).thenReturn(Optional.of(new EmployeeType(2, "Non-Teaching", 1)));
        when(departmentRepository.findById(anyInt())).thenReturn(Optional.of(new Department()));
        when(designationRepository.findById(anyInt())).thenReturn(Optional.of(new Designation()));
        when(subjectRepository.findById(1)).thenReturn(Optional.of(new com.employee.entity.Subject())); // Mock missing subject
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository, never()).save(any());
    }

    @Test
    void testSaveAgreementChequeDetails_UpdateExistingCheque() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(777L);
        chk.setChequeBankName("New Bank");
        chk.setChequeBankIfscCode("IFSCNEW");
        dto.setChequeDetails(List.of(chk));
        
        EmpChequeDetails existing = new EmpChequeDetails();
        existing.setEmpChequeDetailsId(101);
        existing.setChequeNo(111L);
        existing.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empChequeDetailsRepository).save(argThat(c -> c.getEmpChequeDetailsId() == 101 && Long.valueOf(777L).equals(c.getChequeNo())));
    }

    @Test
    void testSaveOrUpdateAgreementDocument_PathIsString() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("string");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository, never()).save(any());
    }

    @Test
    void testSaveOrUpdateAgreementDocument_DocTypeNotFound() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("agreement.pdf");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empDocumentsRepository.findByEmpIdAndDocName(anyInt(), eq("Agreement"))).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName("Agreement")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findAll()).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> d.getEmp_doc_type_id() == null));
    }


    @Test
    void testSaveAgreementInfo_School_Teacher_StatusNotChanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Teacher");
        
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // Mock pending status just in case, but it shouldn't be used
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));

        service.saveAgreementInfo("TEMP001", dto);
        
        assertEquals("Incompleted", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_School_SeniorLecturer_StatusChanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Senior Lecturer");
        
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_College_StatusChanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("college");
        dto.setRole("Lecturer");
        
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_IsCheckSubmitFalse_NoChequesSaved() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(false);
        // Even if details are provided
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(123456L);
        dto.setChequeDetails(List.of(chk));
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        verify(empChequeDetailsRepository, never()).save(any());
    }

    @Test
    void testSaveAgreementInfo_IsCheckSubmitTrue_EmptyCheques_NoChequesSaved() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        dto.setChequeDetails(new ArrayList<>()); // Empty list
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        verify(empChequeDetailsRepository, never()).save(any());
    }

    @Test
    void testSaveAgreementInfo_CheckSubmitTrue_ChequeDocTypeNotFound_GracefulFallback() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(123456L);
        chk.setChequeBankName("HDFC");
        chk.setChequeBankIfscCode("HDFC001");
        chk.setChequePath("cheque.pdf");
        dto.setChequeDetails(List.of(chk));
        
        EmpChequeDetails savedCheque = new EmpChequeDetails();
        savedCheque.setEmpChequeDetailsId(10);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenReturn(savedCheque);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // DocType NOT found
        when(empDocTypeRepository.findByDocName("Employee_Cheque")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findAll()).thenReturn(new ArrayList<>());

        service.saveAgreementInfo("TEMP001", dto);
        
        // Should verify that cheque IS saved, but document saving is skipped because doc type not found
        verify(empChequeDetailsRepository).save(any(EmpChequeDetails.class));
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));

    }

    @Test
    void testSaveBankInfo_PersonalAccount_NonNumeric_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo("ABC");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NonNumeric_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountNo("XYZ");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBankBranch()));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_BranchIdAndName_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Duplicate Branch Name");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveAgreementInfo_ChequePathString_DeactivatesDocument() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(123456L);
        chk.setChequePath("string"); // Should trigger deactivation
        dto.setChequeDetails(List.of(chk));
        
        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(1);
        existingCheque.setEmpId(testEmployee);
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_id(100);
        existingCheque.setEmpDocId(doc);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existingCheque));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenAnswer(i -> i.getArguments()[0]);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        
        EmpDocuments linkedDoc = new EmpDocuments();
        linkedDoc.setEmp_doc_id(100);
        linkedDoc.setIs_active(1);
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(List.of(linkedDoc));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        // Verify doc deactivated
        verify(empDocumentsRepository).save(argThat(d -> d.getIs_active() == 0));
        // Verify cheque saved twice: once for update, once for clearing emp_doc_id
        verify(empChequeDetailsRepository, times(2)).save(argThat(c -> java.util.Objects.equals(c.getEmpChequeDetailsId(), 1)));
    }

    @Test
    void testSaveAgreementInfo_ChequeDocTypeFallback() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(123456L);
        chk.setChequePath("cheque.pdf");
        dto.setChequeDetails(List.of(chk));
        
        EmpChequeDetails savedCheque = new EmpChequeDetails();
        savedCheque.setEmpChequeDetailsId(10);
        savedCheque.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenReturn(savedCheque);
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);
        
        // Direct lookup fails
        when(empDocTypeRepository.findByDocName("Employee_Cheque")).thenReturn(Optional.empty());
        
        // Fallback finds it
        EmpDocType fallbackType = new EmpDocType();
        fallbackType.setDoc_type_id(99);
        fallbackType.setDoc_name("employee_cheque_v2");
        when(empDocTypeRepository.findAll()).thenReturn(List.of(fallbackType));
        when(empDocumentsRepository.save(any(EmpDocuments.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        verify(empDocumentsRepository).save(argThat(d -> d.getEmp_doc_type_id().getDoc_type_id() == 99));
    }

    @Test
    void testSaveAgreementInfo_AgreementPathString_NoAction() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("string");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        
        // Should NOT interact with documents repo for agreement
        verify(empDocumentsRepository, never()).save(any(EmpDocuments.class));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_InactiveEmployee() {
        testEmployee.setIs_active(0);
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_NoStatus() {
        testEmployee.setEmp_check_list_status_id(null);
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_InvalidStatus() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Approved");
        testEmployee.setEmp_check_list_status_id(status);
        
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testPendingAtDO_Success() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenReturn(testEmployee);
        
        String result = service.pendingAtDO("TEMP001", 1);
        assertTrue(result.contains("successfully"));
        verify(employeeRepository).save(any());
    }

    @Test
    void testPendingAtDO_EmptyId() {
        assertThrows(ResourceNotFoundException.class, () -> service.pendingAtDO("", 1));
    }

    @Test
    void testPendingAtDO_NotFound() {
        when(employeeRepository.findByTempPayrollId(anyString())).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.pendingAtDO("MISSING", 1));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryOnly_BankBranchName() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(10000.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Back to Campus");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpPaymentType pt = new EmpPaymentType(); pt.setEmp_payment_type_id(1);
        BankDetails bd = new BankDetails();
        bd.setEmpPaymentType(pt);
        bd.setAccType("SALARY");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(List.of(bd));
        when(empPaymentTypeRepository.findById(anyInt())).thenReturn(Optional.of(pt));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.empty());

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(any());
    }

    @Test
    void testSaveAgreementInfo_School_CASHIER_StatusChanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("CASHIER");
        
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        
        service.saveAgreementInfo("TEMP001", dto);
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveAgreementInfo_NullCategory_StatusChanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory(null);
        
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setEmp_app_status_id(1);
        initialStatus.setCheck_app_status_name("Incompleted");
        initialStatus.setIs_active(1);
        testEmployee.setEmp_check_list_status_id(initialStatus);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        
        service.saveAgreementInfo("TEMP001", dto);
        assertEquals("Pending at DO", testEmployee.getEmp_check_list_status_id().getCheck_app_status_name());
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NoOrgBank_Success() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(null);
        dto.setBankBranchId(null);
        dto.getSalaryAccount().setIfscCode("IFSC123");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(any());
    }

    @Test
    void testUpdateOrCreateBankEntities_ExistingMatchesType() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        BankDetails existing = new BankDetails();
        existing.setAccType("PERSONAL");
        existing.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(List.of(existing));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(existing); // Should update existing
    }

    @Test
    void testUpdateOrCreateBankEntities_ExistingMatchesSalary() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        BankDetails existing = new BankDetails();
        existing.setAccType("SALARY");
        existing.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(List.of(existing));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBankBranch()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(existing);
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NoIfsc_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        dto.setBankId(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveQualification_EmptyList() {
        QualificationDTO dto = new QualificationDTO();
        dto.setQualifications(new ArrayList<>());
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        
        service.saveQualification("TEMP001", dto);
        verify(empQualificationRepository, never()).save(any());
    }

    @Test
    void testSaveDocuments_EmptyList() {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(new ArrayList<>());
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());
        
        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository, never()).save(any());
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_MissingTempPayrollId_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId(null);
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
        
        dto.setTempPayrollId("   ");
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_NoStatus_ThrowsException() {
        testEmployee.setEmp_check_list_status_id(null);
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_InvalidStatusName_ThrowsException() {
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Approved");
        testEmployee.setEmp_check_list_status_id(status);
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_FullValidation_Branches() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setGradeId(1);
        dto.setCostCenterId(1);
        dto.setIsPfEligible(true);
        dto.setIsEsiEligible(true);
        dto.setPfNo("PF123");
        dto.setEsiNo(123L);
        dto.setUanNo(456L);
        dto.setCreatedBy(100);

        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpGrade()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));

        ForwardToDivisionalOfficeResponseDTO response = service.forwardEmployeeToDivisionalOffice(dto);
        assertNotNull(response);
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchNameProvided_Success() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Custom Branch Name");
        dto.getSalaryAccount().setAccountHolderName(null); // Fallback to employee name
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(any());
    }

    @Test
    void testSaveCategoryInfo_NonTeach_DeactivateExistingSubject() {
        EmployeeType nonTeachType = new EmployeeType();
        nonTeachType.setEmp_type_id(2);
        testEmployee.setEmployee_type_id(nonTeachType);
        
        CategoryInfoDTO dto = new CategoryInfoDTO();
        
        EmpSubject existing = new EmpSubject();
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empSubjectRepository.findAll()).thenReturn(Arrays.asList(existing));
        
        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository).save(existing);
        assertEquals(0, existing.getIs_active());
    }

    @Test
    void testSaveCategoryInfo_Teach_UpdateMultipleExistingSubjects() {
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(1);
        dto.setAgreedPeriodsPerWeek(15);
        dto.setOrientationId(1);
        dto.setUpdatedBy(1);
        
        EmpSubject s1 = new EmpSubject();
        s1.setEmp_id(testEmployee);
        s1.setIs_active(1);
        EmpSubject s2 = new EmpSubject();
        s2.setEmp_id(testEmployee);
        s2.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empSubjectRepository.findAll()).thenReturn(Arrays.asList(s1, s2));
        when(subjectRepository.findById(anyInt())).thenReturn(Optional.of(new Subject()));
        when(orientationRepository.findById(anyInt())).thenReturn(Optional.of(new Orientation()));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));
        
        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository, times(2)).save(any());
        assertEquals(0, s2.getIs_active());
    }

    @Test
    void testSaveCategoryInfo_Teach_NoSubject_DoNothing() {
        EmployeeType teachType = new EmployeeType();
        teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));
        
        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository, never()).save(any());
    }

    @Test
    void testSaveBankInfo_PersonalAccount_NoAccountNo_ThrowsException() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPersonalAccount(new BankInfoDTO.PersonalAccountDTO());
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_PersonalAccount_NoIfsc_ThrowsException() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPersonalAccount(new BankInfoDTO.PersonalAccountDTO());
        dto.getPersonalAccount().setAccountNo("12345");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_BankBranchIdAndName_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Branch Name");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_OrgBankBranch_EmptyName() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName(null);
        OrgBankBranch branch = new OrgBankBranch();
        branch.setBranch_name("");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(branch));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(any());
    }

    @Test
    void testSaveBankInfo_OrgBank_EmptyName() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(1);
        OrgBank bank = new OrgBank();
        bank.setBank_name("  ");
        bank.setIfsc_code("IFSC001");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(bank));
        // Add missing mock for branch
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBankBranch()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(any());
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NoIfscInOrgBank_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(1);
        dto.getSalaryAccount().setIfscCode(null);
        OrgBank bank = new OrgBank();
        bank.setIfsc_code(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(bank));
        
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveDocuments_UpdateExisting_SpecialPaths() {
        DocumentDTO.DocumentDetailsDTO d1 = new DocumentDTO.DocumentDetailsDTO();
        d1.setDocTypeId(1);
        d1.setDocPath("QUAL_LINK_1_actual_path.pdf");
        
        DocumentDTO.DocumentDetailsDTO d2 = new DocumentDTO.DocumentDetailsDTO();
        d2.setDocTypeId(2);
        d2.setDocPath("CHEQUE_LINK_1_actual_path.pdf");

        DocumentDTO.DocumentDetailsDTO d3 = new DocumentDTO.DocumentDetailsDTO();
        d3.setDocTypeId(3);
        d3.setDocPath("NORMAL_PATH.pdf");
        
        DocumentDTO.DocumentDetailsDTO d4 = new DocumentDTO.DocumentDetailsDTO();
        d4.setDocTypeId(4);
        d4.setDocPath("QUAL_LINK_BAD"); // No second underscore

        DocumentDTO.DocumentDetailsDTO d5 = new DocumentDTO.DocumentDetailsDTO();
        d5.setDocTypeId(5);
        d5.setDocPath(null);

        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(Arrays.asList(d1, d2, d3, d4, d5));
        
        EmpDocuments existing1 = new EmpDocuments();
        existing1.setEmp_doc_type_id(new EmpDocType());
        existing1.getEmp_doc_type_id().setDoc_type_id(1);

        EmpDocuments existing2 = new EmpDocuments();
        existing2.setEmp_doc_type_id(new EmpDocType());
        existing2.getEmp_doc_type_id().setDoc_type_id(2);

        EmpDocuments existing3 = new EmpDocuments();
        existing3.setEmp_doc_type_id(new EmpDocType());
        existing3.getEmp_doc_type_id().setDoc_type_id(3);

        EmpDocuments existing4 = new EmpDocuments();
        existing4.setEmp_doc_type_id(new EmpDocType());
        existing4.getEmp_doc_type_id().setDoc_type_id(4);

        EmpDocuments existing5 = new EmpDocuments();
        existing5.setEmp_doc_type_id(new EmpDocType());
        existing5.getEmp_doc_type_id().setDoc_type_id(5);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(Arrays.asList(existing1, existing2, existing3, existing4, existing5)));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));

        service.saveDocuments("TEMP001", dto);
        
        verify(empDocumentsRepository, atLeastOnce()).save(any());
    }
    @Test
    void testForwardEmployeeToDivisionalOffice_UpdateExisting() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setUpdatedBy(100);
        dto.setOrgId(1);
        dto.setIsPfEligible(true); // Trigger PF save
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Back to Campus");
        testEmployee.setEmp_check_list_status_id(status);
        testEmployee.setCreated_by(1);

        EmpSalaryInfo existingSalary = new EmpSalaryInfo();
        existingSalary.setEmpSalInfoId(500);
        existingSalary.setPayrollId("OLD_PAYROLL_ID");
        
        EmpPfDetails existingPf = new EmpPfDetails();
        existingPf.setEmp_pf_esi_uan_info_id(600);
        
        EmpPaymentType pt = new EmpPaymentType(); pt.setEmp_payment_type_id(1);
        BankDetails bd = new BankDetails();
        bd.setAccType("PERSONAL"); // Not Salary to cover more branches
        bd.setEmpPaymentType(pt);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(List.of(bd));
        when(empPaymentTypeRepository.findById(anyInt())).thenReturn(Optional.of(pt));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(existingSalary));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(existingPf));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmployeeType()));

        service.forwardEmployeeToDivisionalOffice(dto);
        
        verify(empSalaryInfoRepository).save(existingSalary);
        verify(empPfDetailsRepository).save(any(EmpPfDetails.class));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoBank_Success() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setSalaryAccount(new BankInfoDTO.SalaryAccountDTO());
        dto.getSalaryAccount().setAccountNo("12345");
        dto.getSalaryAccount().setIfscCode("IFSC123");
        dto.setBankBranchName("Branch Name");

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(any());
    }

    @Test
    void testPrepareBankEntities_PersonalOnly_NoCreatedBy() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setCreatedBy(null); 
        dto.setUpdatedBy(null);
        testEmployee.setCreated_by(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        
        service.saveBankInfo("TEMP001", dto);
        // Entity default for createdBy is 1
        verify(bankDetailsRepository).save(argThat(b -> Integer.valueOf(1).equals(b.getCreatedBy())));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_BranchId_NoNameInBranch_Fallback() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName(null);
        
        OrgBankBranch branch = new OrgBankBranch();
        branch.setBranch_name("   "); // Empty string after trim
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(branch));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getBankBranch() == null));
    }

    @Test
    void testSaveAgreementChequeDetails_PathString_DeactivatesDocument() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(123456L);
        chk.setChequePath("string");
        dto.setChequeDetails(List.of(chk));

        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(1);
        existingCheque.setChequeNo(123456L);
        existingCheque.setEmpId(testEmployee);

        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_id(100);
        existingCheque.setEmpDocId(doc);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existingCheque));
        when(empChequeDetailsRepository.save(any(EmpChequeDetails.class))).thenReturn(existingCheque);
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(List.of(doc));

        service.saveAgreementInfo("TEMP001", dto);
        
        verify(empDocumentsRepository, atLeastOnce()).save(any(EmpDocuments.class));
        verify(empChequeDetailsRepository, atLeastOnce()).save(any(EmpChequeDetails.class));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_BothBranchIdAndName_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Branch Name");

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_EmptyBranchMasterName_NoUpdate() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName(null);

        OrgBankBranch branch = new OrgBankBranch();
        branch.setBranch_name(null); // Empty name in master

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(orgBankBranchRepository.findById(1)).thenReturn(Optional.of(branch));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getBankBranch() == null));
    }

    @Test
    void testSaveOrUpdateChequeDocument_EmptyPath_Deactivates() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(true);
        AgreementInfoDTO.ChequeDetailDTO chk = new AgreementInfoDTO.ChequeDetailDTO();
        chk.setChequeNo(1L);
        chk.setChequePath("   "); // Triggers deactivation
        dto.setChequeDetails(List.of(chk));

        EmpChequeDetails existing = new EmpChequeDetails();
        existing.setEmpChequeDetailsId(1);
        existing.setChequeNo(1L);
        existing.setEmpId(testEmployee);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empChequeDetailsRepository.save(any())).thenReturn(existing);

        service.saveAgreementInfo("TEMP001", dto);
        // Verify deactivation logic reached
        verify(empDocumentsRepository, atLeastOnce()).findMultipleByEmpIdAndPathPattern(anyInt(), anyString());
    }

    @Test
    void testPrepareBankEntities_PersonalAccount_InvalidAccountNo_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo("INVALID");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_PersonalAccount_NoAccountNo_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_PersonalAccount_NoIfsc_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setIfscCode(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_BranchNameProvidedDirectly() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Direct Branch");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "Direct Branch".equals(b.getBankBranch())));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoBankId_IfscProvidedInAccount() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(null);
        dto.setBankBranchId(null);
        dto.setBankBranchName("Some Branch");
        dto.getSalaryAccount().setIfscCode("MANUAL_IFSC");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "MANUAL_IFSC".equals(b.getIfscCode())));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoIfsc_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(null);
        dto.getSalaryAccount().setIfscCode(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoAccountHolderName_UsesEmployeeName() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Some Branch");
        dto.getSalaryAccount().setAccountHolderName(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBank()));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "John Doe".equals(b.getBankHolderName())));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoBankId_NoIfscInAccount_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(null);
        dto.getSalaryAccount().setIfscCode("");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveDocuments_UpdateExisting_NormalPath() {
        DocumentDTO.DocumentDetailsDTO d1 = new DocumentDTO.DocumentDetailsDTO();
        d1.setDocTypeId(1);
        d1.setDocPath("NORMAL.pdf");
        
        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(List.of(d1));
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType();
        type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);
        existing.setDoc_path("OLD.pdf");

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(type));

        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> "NORMAL.pdf".equals(d.getDoc_path())));
    }
    @Test
    void testPrepareBankEntities_PersonalAccount_AccountNoNull_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountNo(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_PersonalAccount_IfscNull_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setIfscCode(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_BothIdAndName_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(1);
        dto.setBankBranchName("Some Name");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_BankNotFound_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(999);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(orgBankRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testPrepareBankEntities_SalaryAccount_NoIfscInDtoOrBank_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(""); // Empty in DTO
        OrgBank bank = new OrgBank();
        bank.setIfsc_code(""); // Empty in Bank Master
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(bank));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testUpdateDocumentFields_WithQualPrefix_Cleanup() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("new.pdf");
        dto.setDocuments(List.of(detail));

        EmpDocuments existing = new EmpDocuments();
        existing.setDoc_path("QUAL_LINK_1_old.pdf");
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));

        service.saveDocuments("TEMP001", dto);
        // Input is "new.pdf", no prefix to clean, so output is "new.pdf"
        verify(empDocumentsRepository).save(argThat(d -> "new.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testUpdateDocumentFields_WithChequePrefix_Cleanup() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("CHEQUE_LINK_1_new.pdf");
        dto.setDocuments(List.of(detail));

        EmpDocuments existing = new EmpDocuments();
        existing.setDoc_path("CHEQUE_LINK_1_old.pdf");
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));

        service.saveDocuments("TEMP001", dto);
        // Path "CHEQUE_LINK_1_new.pdf" gets cleaned to "1_new.pdf" (everything after 2nd underscore)
        verify(empDocumentsRepository).save(argThat(d -> "1_new.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_SeniorLecturer_ChangesStatus() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Senior Lecturer");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));

        service.saveAgreementInfo("TEMP001", dto);
        assertEquals(pendingStatus, testEmployee.getEmp_check_list_status_id());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_Cashier_ChangesStatus() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("CASHIER");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));

        service.saveAgreementInfo("TEMP001", dto);
        assertEquals(pendingStatus, testEmployee.getEmp_check_list_status_id());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_VicePrincipal_ChangesStatus() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Vice Principal");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));

        service.saveAgreementInfo("TEMP001", dto);
        assertEquals(pendingStatus, testEmployee.getEmp_check_list_status_id());
    }

    @Test
    void testSaveAgreementInfo_SchoolCategory_OtherRole_StatusUnchanged() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setCategory("school");
        dto.setRole("Teacher");  
        EmployeeCheckListStatus initialStatus = new EmployeeCheckListStatus();
        initialStatus.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(initialStatus);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        service.saveAgreementInfo("TEMP001", dto);
        assertEquals(initialStatus, testEmployee.getEmp_check_list_status_id());
    }
    @Test
    void testForwardEmployeeToDivisionalOffice_OtherAuditUser() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setUpdatedBy(null);
        dto.setCreatedBy(200);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        // auditUser should be createdBy (200) since updatedBy is null
        verify(employeeRepository).save(argThat(e -> java.util.Objects.equals(e.getUpdated_by(), 200)));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_WithSalary_PaymentTypeFromPersonal() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpPaymentType pt = new EmpPaymentType(); pt.setEmp_payment_type_id(5);
        BankDetails bd = new BankDetails();
        bd.setAccType("PERSONAL");
        bd.setEmpPaymentType(pt);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(List.of(bd));
        when(empPaymentTypeRepository.findById(5)).thenReturn(Optional.of(pt));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpPaymentType() != null && s.getEmpPaymentType().getEmp_payment_type_id() == 5));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_NoSalaryInfoInDb_PopulateFromRequest() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(77000.0);
        dto.setCtcWords("Seventy Seven Thousand");
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.empty());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        ForwardToDivisionalOfficeResponseDTO result = service.forwardEmployeeToDivisionalOffice(dto);
        
        assertEquals(77000.0, result.getMonthlyTakeHome());
        assertEquals("Seventy Seven Thousand", result.getCtcWords());
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_ExistingPfDetails_Updated() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setPfNo("PF_UPDATED");
        dto.setPfJoinDate(java.sql.Date.valueOf(LocalDate.of(2023, 1, 1)));
        dto.setEsiNo(111L);
        dto.setUanNo(222L);
        dto.setCreatedBy(500);
        dto.setMonthlyTakeHome(1.0); // Mandatory to enter the salary block
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpPfDetails existing = new EmpPfDetails();
        existing.setEmp_pf_esi_uan_info_id(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(existing));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        
        verify(empPfDetailsRepository).save(argThat(p -> 
            p.getEmp_pf_esi_uan_info_id() == 1 &&
            "PF_UPDATED".equals(p.getPf_no()) &&
            java.util.Objects.equals(p.getUpdated_by(), 500)
        ));
    }

    @Test
    void testUpdateDocumentFields_QualLinkFormat_Short() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("QUAL_LINK_99_myfile.pdf"); // Correct format
        dto.setDocuments(List.of(detail));
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        
        // Code strips twice: first underscore is at 4, second is at 9. 
        // substring(9+1) is "99_myfile.pdf"
        verify(empDocumentsRepository).save(argThat(d -> "99_myfile.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testUpdateDocumentFields_QualLinkFormat_NoSecondUnderscore() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("QUAL_LINK_99"); // No second underscore? Wait, QUAL_LINK_ has 2 underscores.
        // first at 4, second at 9.
        dto.setDocuments(List.of(detail));
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        
        // "QUAL_LINK_99" -> first at 4, second at 9. substring(10) is "99"
        verify(empDocumentsRepository).save(argThat(d -> "99".equals(d.getDoc_path())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryInfo_PopulateResponse() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(5000.0);
        dto.setCtcWords("Five Thousand");
        dto.setIsPfEligible(true);
        dto.setIsEsiEligible(true);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpSalaryInfo info = new EmpSalaryInfo();
        info.setEmpSalInfoId(1);
        info.setMonthlyTakeHomeFromDouble(5000.0);
        info.setCtcWordsFromString("Five Thousand");
        info.setIsPfEligible(1);
        info.setIsEsiEligible(1);
        info.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(info));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        ForwardToDivisionalOfficeResponseDTO res = service.forwardEmployeeToDivisionalOffice(dto);
        
        assertEquals(5000.0, res.getMonthlyTakeHome());
        assertEquals("Five Thousand", res.getCtcWords());
        assertTrue(res.getIsPfEligible());
        assertTrue(res.getIsEsiEligible());
    }

    @Test
    void testSaveCategoryInfo_Teach_OrientationIdNull() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1); // Teach
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(5);
        dto.setOrientationId(null);
        
        EmployeeType teachType = new EmployeeType(); teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        EmpSubject existing = new EmpSubject();
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);
        Orientation oldOrientation = new Orientation(); oldOrientation.setOrientationId(99);
        existing.setOrientation_id(oldOrientation);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(teachType));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existing));
        when(subjectRepository.findById(10)).thenReturn(Optional.of(new Subject()));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        
        verify(empSubjectRepository).save(argThat(s -> s.getOrientation_id() == null));
    }

    @Test
    void testUpdateOrCreateDocumentEntities_ExistingMatch_AuditFields() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("new_path.pdf");
        dto.setDocuments(List.of(detail));
        dto.setUpdatedBy(888);
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);
        existing.setDoc_path("old_path.pdf");
        existing.setIs_active(1);
        existing.setEmp_doc_id(10);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(List.of(existing)));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        
        verify(empDocumentsRepository).save(argThat(d -> 
            d.getEmp_doc_id() == 10 && 
            "new_path.pdf".equals(d.getDoc_path()) &&
            java.util.Objects.equals(d.getUpdated_by(), 888)
        ));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_NoIfscInOrgBank_ManualIfscInDto() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(1);
        dto.getSalaryAccount().setIfscCode("MANUAL_IFSC");
        
        OrgBank bank = new OrgBank(); bank.setIfsc_code(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(1)).thenReturn(Optional.of(bank));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBankBranch()));

        service.saveBankInfo("TEMP001", dto);
        
        verify(bankDetailsRepository).save(argThat(b -> "MANUAL_IFSC".equals(b.getIfscCode())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryInfoExisting_KeepAttributes() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpSalaryInfo existing = new EmpSalaryInfo();
        existing.setEmpSalInfoId(100);
        existing.setPayrollId("PAY-99");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existing));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        
        verify(empSalaryInfoRepository).save(argThat(s -> "PAY-99".equals(s.getPayrollId())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_GradeAndCostCenter_NotFound() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(1.0);
        dto.setGradeId(99);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empGradeRepository.findByIdAndIsActive(99, 1)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_CostCenter_NotFound() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(1.0);
        dto.setCostCenterId(88);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(costCenterRepository.findById(88)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }
    @Test
    void testForwardEmployeeToDivisionalOffice_StructureNotFound() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setEmpStructureId(999);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empStructureRepository.findById(999)).thenReturn(Optional.empty());
        
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_OrgId_Present() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setOrgId(55);
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        Organization org = new Organization(); org.setOrganizationId(55);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(55)).thenReturn(Optional.of(org));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(employeeRepository).save(argThat(e -> e.getOrg_id() != null && e.getOrg_id().getOrganizationId() == 55));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_IsPfEligible_False() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setIsPfEligible(false);
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getIsPfEligible() == 0));
    }

    @Test
    void testUpdateDocumentFields_ChequeLinkFormat() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("CHEQUE_LINK_88_void.jpg");
        dto.setDocuments(List.of(detail));
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(List.of(existing));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        
        // Similar to QUAL_LINK, CHEQUE_LINK_ has 2 underscores. substring(11+1) is "88_void.jpg"
        verify(empDocumentsRepository).save(argThat(d -> "88_void.jpg".equals(d.getDoc_path())));
    }

    @Test
    void testSaveCategoryInfo_OrientationId_NotNull() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1);
        dto.setSubjectId(10);
        dto.setOrientationId(5);
        dto.setAgreedPeriodsPerWeek(5);
        
        EmployeeType teachType = new EmployeeType(); teachType.setEmp_type_id(1);
        testEmployee.setEmployee_type_id(teachType);
        
        Orientation orientation = new Orientation(); orientation.setOrientationId(5);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(teachType));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());
        when(subjectRepository.findById(10)).thenReturn(Optional.of(new Subject()));
        when(orientationRepository.findById(5)).thenReturn(Optional.of(orientation));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository).save(argThat(s -> s.getOrientation_id() != null && s.getOrientation_id().getOrientationId() == 5));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_OrgBankIfsc_Present() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(1);
        dto.getSalaryAccount().setIfscCode(null); // Must be null to use OrgBank IFSC
        
        OrgBank bank = new OrgBank(); bank.setIfsc_code("ORG_IFSC");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(1)).thenReturn(Optional.of(bank));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(new OrgBankBranch()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "ORG_IFSC".equals(b.getIfscCode())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_IsEsiEligible_False() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setIsEsiEligible(false);
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getIsEsiEligible() == 0));
    }

    @Test
    void testSaveDocuments_NewDocument_CreatedByNull() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("test.pdf");
        dto.setDocuments(List.of(detail));
        dto.setCreatedBy(null); // Test null createdBy
        
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>());
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> d.getCreated_by() == 1)); // Default value
    }

    @Test
    void testSaveBankInfo_BothAccounts_PersonalHasPaymentType() {
        BankInfoDTO dto = new BankInfoDTO();
        dto.setPaymentTypeId(1);
        
        // Only personal account, no salary account
        BankInfoDTO.PersonalAccountDTO personal = new BankInfoDTO.PersonalAccountDTO();
        personal.setAccountHolderName("John Doe");
        personal.setAccountNo("1234567890");
        personal.setIfscCode("IFSC0001");
        dto.setPersonalAccount(personal);
        dto.setSalaryAccount(null); // No salary account
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpPaymentType()));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getEmpPaymentType() != null));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BankBranchName_Provided() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankId(1);
        dto.setBankBranchId(null);
        dto.setBankBranchName("Main Branch");
        
        OrgBank bank = new OrgBank();
        bank.setBank_name("Test Bank");
        bank.setIfsc_code("IFSC123");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(1)).thenReturn(Optional.of(bank));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "Main Branch".equals(b.getBankBranch())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryInfo_UpdateExisting() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(8000.0);
        dto.setCtcWords("Eight Thousand");
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpSalaryInfo existing = new EmpSalaryInfo();
        existing.setEmpSalInfoId(99);
        existing.setEmpId(testEmployee);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existing));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpSalInfoId() == 99));
    }

    @Test
    void testSaveDocuments_ExistingDocument_Deactivate() {
        DocumentDTO dto = new DocumentDTO();
        dto.setDocuments(new ArrayList<>()); // Empty list
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);
        existing.setIs_active(1);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(List.of(existing)));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> d.getIs_active() == 0));
    }

    @Test
    void testSaveBankInfo_ExistingBankAccount_Update() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountNo("9999999999");
        
        BankDetails existing = new BankDetails();
        existing.setEmpSalBankDetlId(50);
        existing.setAccType("SALARY");
        existing.setIsActive(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(orgBankBranchRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBankBranch()));
        when(bankDetailsRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(List.of(existing));

        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> java.util.Objects.equals(b.getEmpSalBankDetlId(), Integer.valueOf(50))));
    }

    @Test
    void testSaveQualification_ExistingQualification_Update() {
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setUniversity("Updated University");
        
        EmpQualification existing = new EmpQualification();
        existing.setEmp_qualification_id(10);
        existing.setIs_active(1);
        existing.setEmp_id(testEmployee);
        com.employee.entity.Qualification qual = new com.employee.entity.Qualification();
        qual.setQualification_id(1);
        existing.setQualification_id(qual);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(qual));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(List.of(existing));
        when(empQualificationRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveQualification("TEMP001", dto);
        verify(empQualificationRepository).save(argThat(q -> "Updated University".equals(q.getUniversity())));
    }

    @Test
    void testSaveCategoryInfo_NonTeach_DeactivateExisting() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(2); // Non-Teach
        
        EmployeeType nonTeachType = new EmployeeType(); nonTeachType.setEmp_type_id(2);
        testEmployee.setEmployee_type_id(nonTeachType);
        
        EmpSubject existing = new EmpSubject();
        existing.setEmp_id(testEmployee);
        existing.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(2)).thenReturn(Optional.of(nonTeachType));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existing));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository).save(argThat(s -> s.getIs_active() == 0));
    }

    @Test
    void testSaveAgreementInfo_CategorySchool_SpecificRole() {
        AgreementInfoDTO dto = new AgreementInfoDTO();
        dto.setAgreementOrgId(1);
        dto.setAgreementType("Contract");
        
        Category schoolCategory = new Category();
        schoolCategory.setCategory_id(1);
        schoolCategory.setCategory_name("school");
        testEmployee.setCategory(schoolCategory);
        
        Designation specificDesignation = new Designation();
        specificDesignation.setDesignation_id(1);
        specificDesignation.setDesignation_name("Principal");
        testEmployee.setDesignation(specificDesignation);
        
        Organization org = new Organization();
        org.setOrganizationId(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(1)).thenReturn(Optional.of(org));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(employeeRepository).save(argThat(e -> e.getEmp_check_list_status_id().getCheck_app_status_name().equals("Pending at DO")));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_GradeId_Present() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setGradeId(5);
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        EmpGrade grade = new EmpGrade();
        grade.setEmpGradeId(5);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empGradeRepository.findByIdAndIsActive(5, 1)).thenReturn(Optional.of(grade));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getGrade() != null));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_CostCenterId_Present() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCostCenterId(3);
        dto.setMonthlyTakeHome(1.0);
        
        EmployeeCheckListStatus status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Incompleted");
        testEmployee.setEmp_check_list_status_id(status);
        
        CostCenter costCenter = new CostCenter();
        costCenter.setCostCenterId(3);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(costCenterRepository.findById(3)).thenReturn(Optional.of(costCenter));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getCostCenter() != null));
    }

    @Test
    void testSaveDocuments_UpdatedBy_NotNull() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO detail = new DocumentDTO.DocumentDetailsDTO();
        detail.setDocTypeId(1);
        detail.setDocPath("updated.pdf");
        dto.setDocuments(List.of(detail));
        dto.setUpdatedBy(999);
        
        EmpDocuments existing = new EmpDocuments();
        EmpDocType type = new EmpDocType(); type.setDoc_type_id(1);
        existing.setEmp_doc_type_id(type);
        existing.setIs_active(1);
        existing.setEmp_doc_id(20);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empDocTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(empDocumentsRepository.findGeneralDocumentsByEmpId(anyInt())).thenReturn(new ArrayList<>(List.of(existing)));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveDocuments("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> java.util.Objects.equals(d.getUpdated_by(), 999)));
    }

    @Test
    void testSaveQualification_MultipleQualifications_DeactivateOld() {
        QualificationDTO dto = createValidQualificationDTO();
        
        EmpQualification existing1 = new EmpQualification();
        existing1.setEmp_qualification_id(1);
        existing1.setIs_active(1);
        existing1.setEmp_id(testEmployee);
        com.employee.entity.Qualification qual1 = new com.employee.entity.Qualification();
        qual1.setQualification_id(1);
        existing1.setQualification_id(qual1);
        
        EmpQualification existing2 = new EmpQualification();
        existing2.setEmp_qualification_id(2);
        existing2.setIs_active(1);
        existing2.setEmp_id(testEmployee);
        com.employee.entity.Qualification qual2 = new com.employee.entity.Qualification();
        qual2.setQualification_id(2); // Different qualification
        existing2.setQualification_id(qual2);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(qual1));
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(List.of(existing1, existing2));
        when(empQualificationRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveQualification("TEMP001", dto);
        verify(empQualificationRepository, atLeast(2)).save(any());
    }

    @Test
    void testSaveBankInfo_PersonalAccount_HolderNameMissing_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.getPersonalAccount().setAccountHolderName(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_AccountNumberMissing_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountNo(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_InvalidAccountNumber_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setAccountNo("ABC");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_IfscMissingAndNoBankId_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.getSalaryAccount().setIfscCode(null);
        dto.setBankId(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_BranchIdProvided_BranchNotFound_ThrowsException() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(999);
        dto.setBankBranchName(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankBranchRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.saveBankInfo("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_EmptyStringBranchName_StillWorks() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("  "); // Blank string
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(bankDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getBankBranch() == null));
    }


    @Test
    void testSaveDocuments_DocTypeIdMissing_ThrowsException() {
        DocumentDTO dto = new DocumentDTO();
        DocumentDTO.DocumentDetailsDTO doc = new DocumentDTO.DocumentDetailsDTO();
        doc.setDocPath("valid_path.pdf");
        doc.setDocTypeId(null);
        dto.setDocuments(List.of(doc));
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.saveDocuments("TEMP001", dto));
    }

    @Test
    void testSaveBankInfo_NoSalaryAccount_PaymentTypeAssignedFromDTO() {
        BankInfoDTO dto = createValidBankInfoDTO_PersonalOnly();
        dto.setPaymentTypeId(5);
        EmpPaymentType pt = new EmpPaymentType();
        pt.setEmp_payment_type_id(5);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(5, 1)).thenReturn(Optional.of(pt));
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> b.getEmpPaymentType() != null && b.getEmpPaymentType().getEmp_payment_type_id() == 5));
    }

    @Test
    void testSaveBankInfo_SalaryAccount_BranchNameProvided_NotUsingBranchId() {
        BankInfoDTO dto = createValidBankInfoDTO_SalaryOnly();
        dto.setBankBranchId(null);
        dto.setBankBranchName("Custom Branch");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(empPaymentTypeRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpPaymentType()));
        when(orgBankRepository.findById(anyInt())).thenReturn(Optional.of(createOrgBank()));
        when(bankDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        service.saveBankInfo("TEMP001", dto);
        verify(bankDetailsRepository).save(argThat(b -> "Custom Branch".equals(b.getBankBranch())));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryInfoExisting_KeepPayrollId() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(1.0);
        
        testEmployee.getEmp_check_list_status_id().setCheck_app_status_name("Incompleted");
        testEmployee.setTempPayrollId("INITIAL_TEMP_ID");
        
        EmpSalaryInfo existing = new EmpSalaryInfo();
        existing.setEmpSalInfoId(1);
        existing.setPayrollId("EXISTING_PAYROLL_ID");
        existing.setEmpId(testEmployee);

        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(existing));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> "EXISTING_PAYROLL_ID".equals(s.getPayrollId()) && "INITIAL_TEMP_ID".equals(s.getTempPayrollId())));
    }

    @Test
    void testSaveAgreementInfo_WithCheques_PathHasPrefix() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        AgreementInfoDTO.ChequeDetailDTO cheque = new AgreementInfoDTO.ChequeDetailDTO();
        cheque.setChequePath("CHEQUE_LINK_0_test.pdf"); // Has prefix
        cheque.setChequeNo(12345L);
        cheque.setChequeBankName("Bank");
        cheque.setChequeBankIfscCode("IFSC001");
        dto.setChequeDetails(List.of(cheque));
        dto.setIsCheckSubmit(true);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(empDocTypeRepository.findByDocName(anyString())).thenReturn(Optional.of(new EmpDocType()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository, atLeastOnce()).save(argThat(d -> d.getDoc_path() != null && d.getDoc_path().contains("CHEQUE_LINK_0_test.pdf")));
    }

    @Test
    void testSaveAgreementInfo_WithCheques_UpdateExistingChequeDoc() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        AgreementInfoDTO.ChequeDetailDTO chequeDto = new AgreementInfoDTO.ChequeDetailDTO();
        chequeDto.setChequePath("new_cheque.pdf");
        chequeDto.setChequeNo(12345L);
        chequeDto.setChequeBankName("Bank");
        chequeDto.setChequeBankIfscCode("IFSC001");
        dto.setChequeDetails(List.of(chequeDto));
        dto.setIsCheckSubmit(true);
        
        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(10);
        existingCheque.setEmpId(testEmployee);
        
        EmpDocuments existingDoc = new EmpDocuments();
        existingDoc.setEmp_doc_id(500);
        existingDoc.setDoc_path("CHEQUE_LINK_10_old.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(empDocTypeRepository.findByDocName(anyString())).thenReturn(Optional.of(new EmpDocType()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findActiveChequesByEmpId(anyInt())).thenReturn(List.of(existingCheque));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(List.of(existingDoc));
        when(empChequeDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository, atLeastOnce()).save(argThat(d -> d.getEmp_doc_id() == 500 && d.getDoc_path().contains("CHEQUE_LINK_10_new_cheque.pdf")));
    }

    @Test
    void testSaveAgreementInfo_UpdateExistingAgreementDoc() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("new_agreement.pdf");
        
        EmpDocuments existingDoc = new EmpDocuments();
        existingDoc.setEmp_doc_id(600);
        existingDoc.setDoc_path("old_agreement.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empDocumentsRepository.findByEmpIdAndDocName(anyInt(), eq("Agreement"))).thenReturn(List.of(existingDoc));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository, atLeastOnce()).save(argThat(d -> d.getEmp_doc_id() == 600 && "new_agreement.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testSaveAgreementInfo_DocTypeFallbackSearch() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setAgreementPath("agreement.pdf");
        
        EmpDocType specificType = new EmpDocType();
        specificType.setDoc_name("Employee Agreement");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empDocumentsRepository.findByEmpIdAndDocName(anyInt(), eq("Agreement"))).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName("Agreement")).thenReturn(Optional.empty());
        when(empDocTypeRepository.findAll()).thenReturn(List.of(specificType));
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empDocumentsRepository, atLeastOnce()).save(argThat(d -> d.getEmp_doc_type_id() == specificType));
    }

    @Test
    void testDeactivateChequeDocument_WithEmpDocId() {
        AgreementInfoDTO dto = createValidAgreementInfoDTO();
        dto.setIsCheckSubmit(false); // Triggers deactivation branch using findAll()
        
        EmpChequeDetails existingCheque = new EmpChequeDetails();
        existingCheque.setEmpChequeDetailsId(15);
        existingCheque.setEmpId(testEmployee);
        existingCheque.setIsActive(1);
        
        EmpDocuments doc = new EmpDocuments();
        doc.setEmp_doc_id(100);
        existingCheque.setEmpDocId(doc);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(organizationRepository.findById(anyInt())).thenReturn(Optional.of(new Organization()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empChequeDetailsRepository.findAll()).thenReturn(List.of(existingCheque));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(List.of(doc));
        when(empChequeDetailsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveAgreementInfo("TEMP001", dto);
        verify(empChequeDetailsRepository, atLeastOnce()).save(argThat(c -> c.getEmpDocId() == null));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_TempPayrollIdMissing_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId(null);
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
        
        dto.setTempPayrollId("  ");
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_EmployeeInactive_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        testEmployee.setIs_active(0);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_NoStatusSet_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        testEmployee.setEmp_check_list_status_id(null);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_InvalidStatus_ThrowsException() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        EmployeeCheckListStatus otherStatus = new EmployeeCheckListStatus();
        otherStatus.setCheck_app_status_name("Active");
        testEmployee.setEmp_check_list_status_id(otherStatus);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        assertThrows(ResourceNotFoundException.class, () -> service.forwardEmployeeToDivisionalOffice(dto));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_NoBankDetails_Works() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        
        testEmployee.setEmp_check_list_status_id(new EmployeeCheckListStatus());
        testEmployee.getEmp_check_list_status_id().setCheck_app_status_name("Incompleted");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.forwardEmployeeToDivisionalOffice(dto);
        verify(empSalaryInfoRepository).save(argThat(s -> s.getEmpPaymentType() == null));
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_SalaryInfoNotPresent_UseRequestData() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(60000.0);
        dto.setCtcWords("Sixty Thousand");
        dto.setGradeId(5);
        
        testEmployee.getEmp_check_list_status_id().setCheck_app_status_name("Incompleted");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        ForwardToDivisionalOfficeResponseDTO response = service.forwardEmployeeToDivisionalOffice(dto);
        
        assertEquals(60000.0, response.getMonthlyTakeHome());
        assertEquals("Sixty Thousand", response.getCtcWords());
        assertEquals(5, response.getGradeId());
    }

    @Test
    void testForwardEmployeeToDivisionalOffice_WithPfDetails_Present() {
        ForwardToDivisionalOfficeResponseDTO dto = new ForwardToDivisionalOfficeResponseDTO();
        dto.setTempPayrollId("TEMP001");
        
        testEmployee.getEmp_check_list_status_id().setCheck_app_status_name("Incompleted");
        
        EmpSalaryInfo salary = new EmpSalaryInfo();
        salary.setMonthlyTakeHomeFromDouble(50000.0);
        
        EmpPfDetails pf = new EmpPfDetails();
        pf.setPf_no("PF123");
        pf.setEsi_no(456L);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(bankDetailsRepository.findByEmpId_Emp_id(anyInt())).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(salary));
        when(empPfDetailsRepository.findByEmployeeId(anyInt())).thenReturn(Optional.of(pf));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at DO")).thenReturn(Optional.of(pendingStatus));
        when(empGradeRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpGrade()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), eq(1))).thenReturn(Optional.of(new EmpStructure()));
        when(costCenterRepository.findById(anyInt())).thenReturn(Optional.of(new CostCenter()));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empSalaryInfoRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        ForwardToDivisionalOfficeResponseDTO response = service.forwardEmployeeToDivisionalOffice(dto);
        
        assertEquals("PF123", response.getPfNo());
        assertEquals(456L, response.getEsiNo());
    }

    @Test
    void testSaveQualification_PathAlreadyHasPrefix() {
        QualificationDTO dto = createValidQualificationDTO();
        dto.getQualifications().get(0).setCertificateFile("QUAL_LINK_1_test.pdf");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        
        com.employee.entity.Qualification qual = new com.employee.entity.Qualification();
        qual.setQualification_id(1);
        when(qualificationRepository.findById(anyInt())).thenReturn(Optional.of(qual));
        
        when(qualificationDegreeRepository.findById(anyInt())).thenReturn(Optional.of(new QualificationDegree()));
        when(empQualificationRepository.findAll()).thenReturn(new ArrayList<>());
        when(empDocTypeRepository.findByDocName(anyString())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocTypeRepository.findById(anyInt())).thenReturn(Optional.of(new EmpDocType()));
        when(empDocumentsRepository.findMultipleByEmpIdAndPathPattern(anyInt(), anyString())).thenReturn(new ArrayList<>());
        when(empQualificationRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);
        when(empDocumentsRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveQualification("TEMP001", dto);
        verify(empDocumentsRepository).save(argThat(d -> "QUAL_LINK_1_test.pdf".equals(d.getDoc_path())));
    }

    @Test
    void testSaveCategoryInfo_Teaching_WithSubjects() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(1); // 1 = Teaching
        dto.setSubjectId(10);
        dto.setAgreedPeriodsPerWeek(15);
        
        EmployeeType type = new EmployeeType();
        type.setEmp_type_id(1);
        type.setEmp_type("Teaching");
        testEmployee.setEmployee_type_id(type);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(1)).thenReturn(Optional.of(type));
        when(subjectRepository.findById(10)).thenReturn(Optional.of(new Subject()));
        when(empSubjectRepository.findAll()).thenReturn(new ArrayList<>());
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository).save(any());
    }

    @Test
    void testSaveCategoryInfo_NonTeaching_DeactivatesSubjects() {
        CategoryInfoDTO dto = new CategoryInfoDTO();
        dto.setEmployeeTypeId(2); // 2 = Non-Teaching
        
        EmployeeType type = new EmployeeType();
        type.setEmp_type_id(2);
        type.setEmp_type("Non-Teaching");
        testEmployee.setEmployee_type_id(type);
        
        com.employee.entity.EmpSubject existingSubject = new com.employee.entity.EmpSubject();
        existingSubject.setEmp_id(testEmployee);
        existingSubject.setIs_active(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(testEmployee));
        when(employeeTypeRepository.findById(2)).thenReturn(Optional.of(type));
        when(empSubjectRepository.findAll()).thenReturn(List.of(existingSubject));
        when(employeeRepository.save(any())).thenAnswer(i -> i.getArguments()[0]);

        service.saveCategoryInfo("TEMP001", dto);
        verify(empSubjectRepository).save(argThat(s -> s.getIs_active() == 0));
    }
}
