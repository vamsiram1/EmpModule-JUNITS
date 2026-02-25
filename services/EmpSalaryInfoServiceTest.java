package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.employee.dto.BackToCampusDTO;
import com.employee.dto.CheckListUpdateDTO;
import com.employee.dto.ForwardToCentralOfficeResponseDTO;
import com.employee.dto.SalaryInfoDTO;
import com.employee.dto.SalaryInfoSaveAtCODTO;
import com.employee.entity.BankDetails;
import com.employee.entity.CostCenter;
import com.employee.entity.EmpGrade;
import com.employee.entity.EmpPaymentType;
import com.employee.entity.EmpPfDetails;
import com.employee.entity.EmpSalaryInfo;
import com.employee.entity.EmpStructure;
import com.employee.entity.Employee;
import com.employee.entity.EmployeeCheckListStatus;
import com.employee.entity.Organization;
import com.employee.exception.ResourceNotFoundException;
import com.employee.repository.BankDetailsRepository;
import com.employee.repository.CostCenterRepository;
import com.employee.repository.DecryptedSalaryInfoProjection;
import com.employee.repository.EmpAppCheckListDetlRepository;
import com.employee.repository.EmpGradeRepository;
import com.employee.repository.EmpPaymentTypeRepository;
import com.employee.repository.EmpPfDetailsRepository;
import com.employee.repository.EmpSalaryInfoRepository;
import com.employee.repository.EmpStructureRepository;
import com.employee.repository.EmployeeCheckListStatusRepository;
import com.employee.repository.EmployeeRepository;
import com.employee.repository.OrganizationRepository;

@ExtendWith(MockitoExtension.class)
class EmpSalaryInfoServiceTest {

    @Mock
    private EmpSalaryInfoRepository empSalaryInfoRepository;
    @Mock
    private EmployeeRepository employeeRepository;
    @Mock
    private BankDetailsRepository bankDetailsRepository;
    @Mock
    private EmpPaymentTypeRepository empPaymentTypeRepository;
    @Mock
    private EmpStructureRepository empStructureRepository;
    @Mock
    private CostCenterRepository costCenterRepository;
    @Mock
    private EmpGradeRepository empGradeRepository;
    @Mock
    private EmpPfDetailsRepository empPfDetailsRepository;
    @Mock
    private EmployeeCheckListStatusRepository employeeCheckListStatusRepository;
    @Mock
    private OrganizationRepository organizationRepository;
    @Mock
    private EmpAppCheckListDetlRepository empAppCheckListDetlRepository;

    @InjectMocks
    private EmpSalaryInfoService empSalaryInfoService;

    private Employee employee;
    private EmployeeCheckListStatus status;
    private SalaryInfoDTO salaryInfoDTO;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setEmp_id(1);
        employee.setTempPayrollId("TEMP001");
        employee.setIs_active(1);

        status = new EmployeeCheckListStatus();
        status.setCheck_app_status_name("Pending at DO");
        employee.setEmp_check_list_status_id(status);

        salaryInfoDTO = new SalaryInfoDTO();
        salaryInfoDTO.setTempPayrollId("TEMP001");
        salaryInfoDTO.setMonthlyTakeHome(50000.0);
        salaryInfoDTO.setYearlyCtc(600000.0);
        salaryInfoDTO.setEmpStructureId(1);
    }

    @Test
    void testCreateSalaryInfo_Success() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        
        EmpStructure structure = new EmpStructure();
        structure.setEmpStructureId(1);
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(structure));
        
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        pendingAtCO.setCheck_app_status_name("Pending at CO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));

        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);

        assertNotNull(result);
        verify(empSalaryInfoRepository).save(any());
        verify(employeeRepository).save(any());
    }

    @Test
    void testCreateSalaryInfo_Success_UpdateExisting() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        BankDetails bd = new BankDetails();
        bd.setAccType("SALARY");
        EmpPaymentType pt = new EmpPaymentType();
        pt.setEmp_payment_type_id(5);
        bd.setEmpPaymentType(pt);
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(Collections.singletonList(bd));
        when(empPaymentTypeRepository.findById(5)).thenReturn(Optional.of(pt));
        
        EmpSalaryInfo existing = new EmpSalaryInfo();
        existing.setEmpSalInfoId(100);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(existing));
        
        EmpStructure structure = new EmpStructure();
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(structure));
        
        EmpPfDetails pf = new EmpPfDetails();
        pf.setEmp_pf_esi_uan_info_id(10);
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(pf));
        
        Organization org = new Organization();
        org.setOrganizationId(101);
        when(organizationRepository.findById(101)).thenReturn(Optional.of(org));
        
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));

        salaryInfoDTO.setOrgId(101);
        salaryInfoDTO.setPfNo("PF123");
        salaryInfoDTO.setUanNo(123456789L);
        salaryInfoDTO.setIsPfEligible(true);
        salaryInfoDTO.setCheckListIds("55,66");
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);

        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);

        assertNotNull(result);
        assertEquals(101, employee.getOrg_id().getOrganizationId());
    }

    @Test
    void testCreateSalaryInfo_EmployeeStatusRejection() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        status.setCheck_app_status_name("Completed");
        
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testCreateSalaryInfo_InactiveEmployee() {
        employee.setIs_active(0);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testForwardToCentralOffice() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        ForwardToCentralOfficeResponseDTO result = empSalaryInfoService.forwardToCentralOffice(salaryInfoDTO);
        assertNotNull(result);
    }

    @Test
    void testGetSalaryInfoByTempPayrollId_Success() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));

        EmpSalaryInfo result = empSalaryInfoService.getSalaryInfoByTempPayrollId("TEMP001");
        assertNotNull(result);
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_Success_WithProjection() {
        DecryptedSalaryInfoProjection projection = mock(DecryptedSalaryInfoProjection.class);
        when(projection.getEmp_id()).thenReturn(1);
        when(projection.getMonthly_take_home()).thenReturn("50000");
        when(projection.getYearly_ctc()).thenReturn("600000");
        
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(projection));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertEquals(50000.0, result.getMonthlyTakeHome());
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_Fallback() {
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenThrow(new RuntimeException("Decryption failed"));
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo entity = new EmpSalaryInfo();
        entity.setMonthlyTakeHomeFromDouble(40000.0);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(entity));
        
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertEquals(40000.0, result.getMonthlyTakeHome());
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_Success() {
        DecryptedSalaryInfoProjection projection = mock(DecryptedSalaryInfoProjection.class);
        when(projection.getEmp_id()).thenReturn(1);
        when(projection.getMonthly_take_home()).thenReturn("50000");
        when(projection.getYearly_ctc()).thenReturn("600000");
        
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P001")).thenReturn(Optional.of(projection));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P001");
        assertEquals(50000.0, result.getMonthlyTakeHome());
    }

    @Test
    void testBackToCampus_Success() {
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Need correction");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to Campus");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to Campus")).thenReturn(Optional.of(backStatus));

        BackToCampusDTO result = empSalaryInfoService.backToCampus(dto);
        assertNotNull(result);
        assertEquals("Need correction", employee.getRemarks());
    }

    @Test
    void testBackToCampus_ValidationFailures() {
        BackToCampusDTO dto = new BackToCampusDTO();
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
        
        dto.setTempPayrollId("T1");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
        
        dto.setRemarks("  ");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
        
        StringBuilder longRemarks = new StringBuilder();
        for(int i=0; i<251; i++) longRemarks.append("a");
        dto.setRemarks(longRemarks.toString());
        assertThrows(IllegalArgumentException.class, () -> empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testUpdateCheckListIds_Success() {
        CheckListUpdateDTO dto = new CheckListUpdateDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCheckListIds("1,2,3");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(anyInt(), anyInt())).thenReturn(true);
        
        EmployeeCheckListStatus coStatus = new EmployeeCheckListStatus();
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(coStatus));

        CheckListUpdateDTO result = empSalaryInfoService.updateCheckListIds(dto);
        assertEquals("1,2,3", employee.getEmp_app_check_list_detl_id());
    }

    @Test
    void testSaveSalaryInfoAtCO_Success() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(55000.0);
        dto.setYearlyCtc(660000.0);
        dto.setEmpStructureId(1);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        
        EmpStructure structure = new EmpStructure();
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(structure));
        
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO result = empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertNotNull(result);
        verify(empSalaryInfoRepository).save(any());
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_Projection_FullData() {
        DecryptedSalaryInfoProjection projection = mock(DecryptedSalaryInfoProjection.class);
        when(projection.getEmp_id()).thenReturn(1);
        when(projection.getMonthly_take_home()).thenReturn("50000");
        when(projection.getYearly_ctc()).thenReturn("600000");
        when(projection.getEmp_structure_id()).thenReturn(1);
        when(projection.getGrade_id()).thenReturn(1);
        when(projection.getCost_center_id()).thenReturn(1);
        when(projection.getIs_pf_eligible()).thenReturn(1);
        when(projection.getIs_esi_eligible()).thenReturn(1);
        
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P001")).thenReturn(Optional.of(projection));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(new EmpPfDetails()));

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P001");
        assertTrue(result.getIsPfEligible());
        assertTrue(result.getIsEsiEligible());
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_Fallback_FullData() {
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P001")).thenReturn(Optional.empty());
        when(employeeRepository.findByPayRollId("P001")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo entity = new EmpSalaryInfo();
        entity.setMonthlyTakeHomeFromDouble(40000.0);
        EmpStructure structure = new EmpStructure();
        structure.setEmpStructureId(1);
        entity.setEmpStructure(structure);
        EmpGrade grade = new EmpGrade();
        grade.setEmpGradeId(1);
        entity.setGrade(grade);
        CostCenter cc = new CostCenter();
        cc.setCostCenterId(1);
        entity.setCostCenter(cc);
        entity.setIsPfEligible(1);
        entity.setIsEsiEligible(1);
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(entity));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P001");
        assertNotNull(result.getEmpStructureId());
        assertNotNull(result.getGradeId());
        assertNotNull(result.getCostCenterId());
    }

    @Test
    void testSaveSalaryInfoAtCO_MasterDataNotFound() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(999);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(999, 1)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.saveSalaryInfoAtCO(dto));
        
        dto.setEmpStructureId(1);
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        dto.setGradeId(999);
        when(empGradeRepository.findByIdAndIsActive(999, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.saveSalaryInfoAtCO(dto));
        
        dto.setGradeId(null);
        dto.setCostCenterId(999);
        when(costCenterRepository.findById(999)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.saveSalaryInfoAtCO(dto));
    }

    @Test
    void testBackToCampus_StatusChecks() {
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Back");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        // Status null
        employee.setEmp_check_list_status_id(null);
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
        
        // Status wrong
        EmployeeCheckListStatus wrongStatus = new EmployeeCheckListStatus();
        wrongStatus.setCheck_app_status_name("Joined");
        employee.setEmp_check_list_status_id(wrongStatus);
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testCreateSalaryInfo_MasterDataNotFound() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        
        salaryInfoDTO.setEmpStructureId(999);
        when(empStructureRepository.findByIdAndIsActive(999, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
        
        salaryInfoDTO.setEmpStructureId(1);
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        salaryInfoDTO.setGradeId(999);
        when(empGradeRepository.findByIdAndIsActive(999, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testCreateSalaryInfo_StatusPendingAtCO() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testBankDetailsParsing() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        BankDetails bd1 = new BankDetails();
        bd1.setAccType("OTHER");
        EmpPaymentType pt1 = new EmpPaymentType();
        pt1.setEmp_payment_type_id(10);
        bd1.setEmpPaymentType(pt1);
        
        BankDetails bd2 = new BankDetails();
        bd2.setAccType("SALARY");
        EmpPaymentType pt2 = new EmpPaymentType();
        pt2.setEmp_payment_type_id(20);
        bd2.setEmpPaymentType(pt2);
        
        List<BankDetails> list = new ArrayList<>();
        list.add(bd1);
        list.add(bd2);
        
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(list);
        when(empPaymentTypeRepository.findById(10)).thenReturn(Optional.of(pt1));
        when(empPaymentTypeRepository.findById(20)).thenReturn(Optional.of(pt2));
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);
        assertNotNull(result);
        // Should have broken after SALARY
        verify(empPaymentTypeRepository, times(2)).findById(anyInt());
    }

    @Test
    void testSaveSalaryInfoAtCO_Success_NewSalary() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setIsPfEligible(true);
        dto.setIsEsiEligible(true);
        dto.setPfNo("PF123");
        dto.setEsiNo(99L);
        dto.setUanNo(88L);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO result = empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertNotNull(result);
    }

    @Test
    void testSaveSalaryInfoAtCO_UpdateExistingPf() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setIsPfEligible(true);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        
        EmpPfDetails pf = new EmpPfDetails();
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(pf));

        SalaryInfoSaveAtCODTO result = empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertNotNull(result);
    }

    @Test
    void testUpdateCheckListIds_NoCheckList() {
        CheckListUpdateDTO dto = new CheckListUpdateDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCheckListIds(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        CheckListUpdateDTO result = empSalaryInfoService.updateCheckListIds(dto);
        assertNotNull(result);
    }

    @Test
    void testValidateCheckListIds_Empty() {
        CheckListUpdateDTO dto = new CheckListUpdateDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setCheckListIds(" , ");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        CheckListUpdateDTO result = empSalaryInfoService.updateCheckListIds(dto);
        assertNotNull(result);
    }

    @Test
    void testBackToCampus_ValidStatus_PendingAtDO() {
        status.setCheck_app_status_name("Pending at DO");
        testBackToCampus_Success_Parameterized();
    }

    @Test
    void testBackToCampus_ValidStatus_BackToDO() {
        status.setCheck_app_status_name("Back to DO");
        testBackToCampus_Success_Parameterized();
    }

    @Test
    void testBackToCampus_ValidStatus_PendingAtCO() {
        status.setCheck_app_status_name("Pending at CO");
        testBackToCampus_Success_Parameterized();
    }

    private void testBackToCampus_Success_Parameterized() {
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Back");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to Campus")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        BackToCampusDTO result = empSalaryInfoService.backToCampus(dto);
        assertNotNull(result);
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_Projection_Nulls() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertNotNull(result);
    }

    @Test
    void testCreateSalaryInfo_Exceptions() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        salaryInfoDTO.setEmpStructureId(1);
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
        
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        salaryInfoDTO.setGradeId(1);
        when(empGradeRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
        
        salaryInfoDTO.setGradeId(null);
        salaryInfoDTO.setCostCenterId(1);
        when(costCenterRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
        
        salaryInfoDTO.setCostCenterId(null);
        salaryInfoDTO.setOrgId(1);
        when(organizationRepository.findById(1)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testCreateSalaryInfo_LambdaError_PendingStatus() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testBackToCampus_LambdaError_Status() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        status.setCheck_app_status_name("Pending at DO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to Campus")).thenReturn(Optional.empty());
        
        BackToCampusDTO btc = new BackToCampusDTO();
        btc.setTempPayrollId("TEMP001");
        btc.setRemarks("R");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(btc));
    }

    @Test
    void testUpdateCheckListIds_LambdaError_Status() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.empty());
        
        CheckListUpdateDTO clu = new CheckListUpdateDTO();
        clu.setTempPayrollId("TEMP001");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
    }

    @Test
    void testSaveSalaryInfoAtCO_LambdaError_Org() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(organizationRepository.findById(1)).thenReturn(Optional.empty());
        
        SalaryInfoSaveAtCODTO ssc = new SalaryInfoSaveAtCODTO();
        ssc.setTempPayrollId("TEMP001");
        ssc.setOrgId(1);
        ssc.setMonthlyTakeHome(50000.0);
        ssc.setYearlyCtc(600000.0);
        ssc.setEmpStructureId(1);
        
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.saveSalaryInfoAtCO(ssc));
    }

    @Test
    void testCreateSalaryInfo_FullPF_ESI_UAN() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        salaryInfoDTO.setIsPfEligible(true);
        salaryInfoDTO.setIsEsiEligible(true);
        salaryInfoDTO.setPfNo("P1");
        salaryInfoDTO.setEsiNo(99L);
        salaryInfoDTO.setUanNo(88L);
        
        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);
        assertNotNull(result);
    }

    @Test
    void testSaveSalaryInfoAtCO_UpdateOrg() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setOrgId(101);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        
        Organization org = new Organization();
        org.setOrganizationId(101);
        when(organizationRepository.findById(101)).thenReturn(Optional.of(org));

        SalaryInfoSaveAtCODTO result = empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertEquals(101, employee.getOrg_id().getOrganizationId());
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_EmployeeNotFound() {
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("T1")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("T1"));
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_EmptyPayrollId() {
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO(null));
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO(" "));
    }

    @Test
    void testCreateSalaryInfo_OnlyPF() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(new EmpPfDetails()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        salaryInfoDTO.setIsPfEligible(true);
        salaryInfoDTO.setPfNo("P1");
        salaryInfoDTO.setEsiNo(null);
        salaryInfoDTO.setUanNo(null);
        
        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);
        assertNotNull(result);
    }

    @Test
    void testCreateSalaryInfo_OnlyESI_UAN() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(new EmpPfDetails()));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        salaryInfoDTO.setIsPfEligible(false);
        salaryInfoDTO.setIsEsiEligible(true);
        salaryInfoDTO.setEsiNo(99L);
        salaryInfoDTO.setUanNo(88L);
        
        SalaryInfoDTO result = empSalaryInfoService.createSalaryInfo(salaryInfoDTO);
        assertNotNull(result);
    }

    @Test
    void testSaveSalaryInfoAtCO_NoPF_ESI() {
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setPfNo(null);
        dto.setEsiNo(null);
        dto.setUanNo(null);
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO result = empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertNotNull(result);
    }

    @Test
    void testLambdasAndOptionals() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.getSalaryInfoByTempPayrollId("TEMP001"));
        
        when(employeeRepository.findByPayRollId("P1")).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1"));
    }

    @Test
    void testCreateSalaryInfo_BankDetailsNull() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(null);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        pendingAtCO.setCheck_app_status_name("Pending at CO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));
        
        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testCreateSalaryInfo_BankDetailsNoPaymentType() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        BankDetails bd = new BankDetails();
        bd.setEmpPaymentType(null);
        bd.setAccType("SAVINGS");
        List<BankDetails> list = Collections.singletonList(bd);
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(list);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        pendingAtCO.setCheck_app_status_name("Pending at CO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testSaveSalaryInfoAtCO_ComplexPFBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(new EmpPfDetails()));
        
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        
        // Scenario 1: No PF eligibility and no fields set -> pfSave False
        dto.setIsPfEligible(false);
        dto.setIsEsiEligible(false);
        empSalaryInfoService.saveSalaryInfoAtCO(dto);
        verify(empPfDetailsRepository, times(0)).save(any());

        // Scenario 2: isPfEligible true -> triggers PF save
        dto.setIsPfEligible(true);
        empSalaryInfoService.saveSalaryInfoAtCO(dto);
        verify(empPfDetailsRepository, times(1)).save(any());

        // Scenario 3: isEsiEligible true -> triggers PF save
        dto.setIsPfEligible(false);
        dto.setIsEsiEligible(true);
        empSalaryInfoService.saveSalaryInfoAtCO(dto);
        verify(empPfDetailsRepository, times(2)).save(any());
    }

    @Test
    void testSaveSalaryInfoAtCO_GradeAndCostCenter() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        when(empGradeRepository.findByIdAndIsActive(10, 1)).thenReturn(Optional.of(new EmpGrade()));
        when(costCenterRepository.findById(20)).thenReturn(Optional.of(new CostCenter()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setGradeId(10);
        dto.setCostCenterId(20);

        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(dto));
    }

    @Test
    void testValidateCheckListIds_MoreBranches() {
        CheckListUpdateDTO clu = new CheckListUpdateDTO();
        clu.setTempPayrollId("TEMP001");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        // Branch: idStr.isEmpty() inside the loop
        clu.setCheckListIds("1,,2");
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(1, 1)).thenReturn(true);
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(2, 1)).thenReturn(true);
        empSalaryInfoService.updateCheckListIds(clu);

        // Branch: NumberFormatException
        clu.setCheckListIds("abc");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
        
        // Branch: not found or inactive
        clu.setCheckListIds("999");
        when(empAppCheckListDetlRepository.existsByIdAndIsActive(999, 1)).thenReturn(false);
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_FallbackMoreBranches() {
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenThrow(new RuntimeException("Fail"));
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo entity = new EmpSalaryInfo();
        entity.setIsPfEligible(null);
        entity.setIsEsiEligible(null);
        // All these are null to cover False branches
        entity.setEmpStructure(null);
        entity.setGrade(null);
        entity.setCostCenter(null);
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(entity));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertNull(result.getEmpStructureId());
        assertFalse(result.getIsPfEligible());
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_FallbackMoreBranches() {
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P1")).thenThrow(new RuntimeException("Fail"));
        when(employeeRepository.findByPayRollId("P1")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo entity = new EmpSalaryInfo();
        entity.setIsPfEligible(1);
        entity.setIsEsiEligible(1);
        // All these are null to cover False branches
        entity.setEmpStructure(null);
        entity.setGrade(null);
        entity.setCostCenter(null);
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(entity));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertTrue(result.getIsPfEligible());
    }

    @Test
    void testCreateSalaryInfo_BankDetailsFullIteration() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        // Scenario: Iterate through multiple bank records but none match criteria or some have null payment types
        BankDetails bd1 = new BankDetails();
        bd1.setEmpPaymentType(null); // False branch for bankDetail.getEmpPaymentType() != null
        
        BankDetails bd2 = new BankDetails();
        EmpPaymentType pt2 = new EmpPaymentType();
        pt2.setEmp_payment_type_id(200);
        bd2.setEmpPaymentType(pt2);
        bd2.setAccType("SAVINGS"); // False branch for "SALARY".equalsIgnoreCase
        
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(java.util.Arrays.asList(bd1, bd2));
        when(empPaymentTypeRepository.findById(200)).thenReturn(Optional.empty()); // False branch for empPaymentType != null
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        pendingAtCO.setCheck_app_status_name("Pending at CO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testSaveSalaryInfoAtCO_ExistingRecordBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        // Scenario: existingSalaryInfoOpt is False branch already covered by testSaveSalaryInfoAtCO_Success
        // Let's cover True branch with specific createdBy check
        EmpSalaryInfo existing = new EmpSalaryInfo();
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(existing));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(dto));
    }

    @Test
    void testPopulateRelatedSalaryInfo_NullOrg() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(p));
        
        employee.setOrg_id(null);
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertNull(result.getOrgId());
    }

    @Test
    void testBackToCampus_EmptyCheckList() {
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Back");
        dto.setCheckListIds(""); 
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to Campus");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to Campus")).thenReturn(Optional.of(backStatus));
        
        assertNotNull(empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testBackToCampus_NullCheckList() {
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Back");
        dto.setCheckListIds(null); 
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        EmployeeCheckListStatus backStatus = new EmployeeCheckListStatus();
        backStatus.setCheck_app_status_name("Back to Campus");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Back to Campus")).thenReturn(Optional.of(backStatus));
        
        assertNotNull(empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testCreateSalaryInfo_BankDetailsEmptyList() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>()); // Empty list branch
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testSaveSalaryInfoAtCO_BankDetailsIterationBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        BankDetails bd = new BankDetails();
        bd.setEmpPaymentType(new EmpPaymentType());
        bd.setAccType("SAVINGS");
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(Collections.singletonList(bd));
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO ssd = new SalaryInfoSaveAtCODTO();
        ssd.setTempPayrollId("TEMP001");
        ssd.setMonthlyTakeHome(50000.0);
        ssd.setYearlyCtc(600000.0);
        ssd.setEmpStructureId(1);
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(ssd));
    }

    @Test
    void testSaveSalaryInfoAtCO_UpdatePfExisting() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        
        EmpPfDetails existingPf = new EmpPfDetails();
        existingPf.setEmp_pf_esi_uan_info_id(1234); // Non-zero triggers update path
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(existingPf));
        
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setPfNo("NEW_PF"); // triggers pfSave = true
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(dto));
        assertEquals("NEW_PF", existingPf.getPf_no());
        assertNotNull(existingPf.getUpdated_date());
    }

    @Test
    void testCreateSalaryInfo_CreatedByNull() {
        employee.setCreated_by(null); // Triggers createdBy fallback to 1 logic
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        EmployeeCheckListStatus pendingAtCO = new EmployeeCheckListStatus();
        pendingAtCO.setCheck_app_status_name("Pending at CO");
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(pendingAtCO));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_NullEmpIdBranch() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(null); // Triggers if (empId != null) False branch
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(p));
        
        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertNotNull(result);
        verify(empPfDetailsRepository, times(0)).findByEmployeeId(any());
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_ProjectionPfEsiBranches() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        // Coverage: getIs_pf_eligible() == null, getIs_esi_eligible() != null but != 1
        when(p.getIs_pf_eligible()).thenReturn(null);
        when(p.getIs_esi_eligible()).thenReturn(0);
        SalaryInfoDTO res1 = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertFalse(res1.getIsPfEligible());
        assertFalse(res1.getIsEsiEligible());

        // Coverage: is_pf_eligible == 1, is_esi_eligible already covered as true in other tests
        when(p.getIs_pf_eligible()).thenReturn(1);
        SalaryInfoDTO res2 = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertTrue(res2.getIsPfEligible());
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_ProjectionPfEsiBranches() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P1")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        // Coverage: getIs_pf_eligible() == null, getIs_esi_eligible() != null but != 1
        when(p.getIs_pf_eligible()).thenReturn(null);
        when(p.getIs_esi_eligible()).thenReturn(0);
        SalaryInfoDTO res1 = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertFalse(res1.getIsPfEligible());
        assertFalse(res1.getIsEsiEligible());

        // Coverage: is_pf_eligible == 1
        when(p.getIs_pf_eligible()).thenReturn(1);
        SalaryInfoDTO res2 = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertTrue(res2.getIsPfEligible());
    }

    @Test
    void testSaveSalaryInfoAtCO_PfEsiEligibilityBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO ssd = new SalaryInfoSaveAtCODTO();
        ssd.setTempPayrollId("TEMP001");
        ssd.setMonthlyTakeHome(50000.0);
        ssd.setYearlyCtc(600000.0);
        ssd.setEmpStructureId(1);

        // Branch: pfSave=false, isPfEligible=1, isEsiEligible=0
        ssd.setIsPfEligible(true);
        ssd.setIsEsiEligible(false);
        empSalaryInfoService.saveSalaryInfoAtCO(ssd);
        verify(empPfDetailsRepository, times(1)).save(any());

        // Branch: pfSave=false, isPfEligible=0, isEsiEligible=1
        ssd.setIsPfEligible(false);
        ssd.setIsEsiEligible(true);
        empSalaryInfoService.saveSalaryInfoAtCO(ssd);
        verify(empPfDetailsRepository, times(2)).save(any());
    }

    @Test
    void testBackToCampus_InvalidStatus() {
        // Covering: Current status is not Pending at DO, Back to DO, or Pending at CO
        EmployeeCheckListStatus otherStatus = new EmployeeCheckListStatus();
        otherStatus.setCheck_app_status_name("OTHER");
        employee.setEmp_check_list_status_id(otherStatus);
        
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Back");
        
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testUpdateCheckListIds_InvalidInputs() {
        CheckListUpdateDTO clu = new CheckListUpdateDTO();
        
        // Branch: tempPayrollId is null
        clu.setTempPayrollId(null);
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
        
        // Branch: tempPayrollId is empty
        clu.setTempPayrollId("  ");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
    }

    @Test
    void testSaveSalaryInfoAtCO_OrgIdSuccess() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(organizationRepository.findById(10)).thenReturn(Optional.of(new Organization()));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO ssd = new SalaryInfoSaveAtCODTO();
        ssd.setTempPayrollId("TEMP001");
        ssd.setOrgId(10);
        ssd.setEmpStructureId(1);
        ssd.setMonthlyTakeHome(50000.0);
        ssd.setYearlyCtc(600000.0);
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(ssd));
    }

    @Test
    void testCreateSalaryInfo_TernaryBranchesFixed() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        
        // Covering: isPresent = True
        EmpSalaryInfo existing = new EmpSalaryInfo();
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(existing));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testSaveSalaryInfoAtCO_Fixed() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        // Scenario 1: isPresent = False
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setEmpStructureId(1);
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setIsPfEligible(null); // Triggers null branch
        dto.setIsEsiEligible(false); // Triggers non-null false branch
        when(empStructureRepository.findByIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        empSalaryInfoService.saveSalaryInfoAtCO(dto);

        // Scenario 2: isPresent = True
        EmpSalaryInfo existing = new EmpSalaryInfo();
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(existing));
        dto.setIsPfEligible(true); // Triggers true branch
        dto.setUpdatedBy(1);
        empSalaryInfoService.saveSalaryInfoAtCO(dto);
        assertEquals(1, existing.getUpdatedBy());
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_ProjectionParsingErrors() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        // Cover null branches
        when(p.getMonthly_take_home()).thenReturn(null);
        when(p.getYearly_ctc()).thenReturn(null);
        
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        SalaryInfoDTO result = empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
        assertNull(result.getMonthlyTakeHome());
        assertNull(result.getYearlyCtc());

        // Cover NumberFormatException branches
        when(p.getMonthly_take_home()).thenReturn("not-a-number");
        when(p.getYearly_ctc()).thenReturn("not-a-number");
        empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001");
    }

    @Test
    void testSaveSalaryInfoAtCO_ExistingPfRecord_CreatedByNull() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        
        EmpPfDetails existingPf = new EmpPfDetails();
        existingPf.setEmp_pf_esi_uan_info_id(500);
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(existingPf));
        
        employee.setCreated_by(null); // Force default 1 in existing path
        
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        dto.setPfNo("PF123");
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(dto));
    }

    @Test
    void testForwardToCentralOffice_BackToDOSuccess() {
        status.setCheck_app_status_name("Back to DO");
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testCreateSalaryInfo_ComplexBankDetails() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        List<BankDetails> bankList = new ArrayList<>();
        
        // Detail 1: No payment type
        BankDetails b1 = new BankDetails();
        bankList.add(b1);
        
        // Detail 2: Payment type but not SALARY
        BankDetails b2 = new BankDetails();
        EmpPaymentType pt2 = new EmpPaymentType();
        pt2.setEmp_payment_type_id(2);
        b2.setEmpPaymentType(pt2);
        b2.setAccType("PERSONAL");
        bankList.add(b2);
        
        // Detail 3: Payment type, SALARY, but repo returns empty
        BankDetails b3 = new BankDetails();
        EmpPaymentType pt3 = new EmpPaymentType();
        pt3.setEmp_payment_type_id(3);
        b3.setEmpPaymentType(pt3);
        b3.setAccType("SALARY");
        bankList.add(b3);
        
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(bankList);
        when(empPaymentTypeRepository.findById(2)).thenReturn(Optional.of(pt2));
        when(empPaymentTypeRepository.findById(3)).thenReturn(Optional.empty());
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_EligibilityTernaryBranches() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P1")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        // Branch: is_pf_eligible != null but not 1
        when(p.getIs_pf_eligible()).thenReturn(2);
        when(p.getIs_esi_eligible()).thenReturn(null);
        SalaryInfoDTO res = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertFalse(res.getIsPfEligible());
        assertFalse(res.getIsEsiEligible());
    }

    @Test
    void testSaveSalaryInfoAtCO_EligibilityTernaryBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        SalaryInfoSaveAtCODTO ssd = new SalaryInfoSaveAtCODTO();
        ssd.setTempPayrollId("TEMP001");
        ssd.setMonthlyTakeHome(50000.0);
        ssd.setYearlyCtc(600000.0);
        ssd.setEmpStructureId(1);

        // Branch: isPfEligible = false (non-null)
        ssd.setIsPfEligible(false);
        ssd.setIsEsiEligible(true);
        empSalaryInfoService.saveSalaryInfoAtCO(ssd);
        
        // Covering isEsiEligible = null branch
        ssd.setIsEsiEligible(null);
        empSalaryInfoService.saveSalaryInfoAtCO(ssd);
    }

    @Test
    void testUpdateCheckListIds_NumberFormatException() {
        CheckListUpdateDTO clu = new CheckListUpdateDTO();
        clu.setTempPayrollId("TEMP001");
        clu.setCheckListIds("1,abc,3");
        assertThrows(ResourceNotFoundException.class, () -> empSalaryInfoService.updateCheckListIds(clu));
    }

    @Test
    void testBackToCampus_NullCheckListIds() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Need more info");
        dto.setCheckListIds(null); // Branch: checkListIds is null
        
        assertNotNull(empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testCreateSalaryInfo_CreatedByAndOrgBranches() {
        employee.setCreated_by(5);
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        when(employeeCheckListStatusRepository.findByCheck_app_status_name("Pending at CO")).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        // Branch: orgId is NOT null
        salaryInfoDTO.setOrgId(101);
        when(organizationRepository.findById(101)).thenReturn(Optional.of(new Organization()));

        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testGetSalaryInfoByPayrollIdAsDTO_EsiEligibilityBranches() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(empSalaryInfoRepository.findDecryptedByPayrollId("P1")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());

        // Cover is_esi_eligible permutations
        when(p.getIs_pf_eligible()).thenReturn(1);
        when(p.getIs_esi_eligible()).thenReturn(1);
        SalaryInfoDTO res1 = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertTrue(res1.getIsEsiEligible());

        when(p.getIs_esi_eligible()).thenReturn(0);
        SalaryInfoDTO res2 = empSalaryInfoService.getSalaryInfoByPayrollIdAsDTO("P1");
        assertFalse(res2.getIsEsiEligible());
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_FallbackException() {
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("TEMP001")).thenThrow(new RuntimeException("DB Error"));
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo esi = new EmpSalaryInfo();
        esi.setMonthlyTakeHomeFromDouble(50000.0);
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(esi));
        
        assertNotNull(empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("TEMP001"));
    }

    @Test
    void testBackToCampus_EmptyCheckListIds() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));
        
        BackToCampusDTO dto = new BackToCampusDTO();
        dto.setTempPayrollId("TEMP001");
        dto.setRemarks("Correction needed");
        dto.setCheckListIds("   "); // Branch: trim().isEmpty()
        assertNotNull(empSalaryInfoService.backToCampus(dto));
    }

    @Test
    void testCreateSalaryInfo_PfTriggersAndCheckListEmpty() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(bankDetailsRepository.findByEmpId_Emp_id(1)).thenReturn(new ArrayList<>());
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(new EmpSalaryInfo()));
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        
        EmpPfDetails existingPf = new EmpPfDetails();
        existingPf.setEmp_pf_esi_uan_info_id(101);
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.of(existingPf));
        when(employeeCheckListStatusRepository.findByCheck_app_status_name(anyString())).thenReturn(Optional.of(new EmployeeCheckListStatus()));

        // Triggers pfSave via different fields
        salaryInfoDTO.setPfJoinDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
        salaryInfoDTO.setEsiNo(123L);
        salaryInfoDTO.setUanNo(456L);
        salaryInfoDTO.setCheckListIds("  "); // Branch: trim().isEmpty()
        
        assertNotNull(empSalaryInfoService.createSalaryInfo(salaryInfoDTO));
    }

    @Test
    void testSaveSalaryInfoAtCO_PfTriggersAndNullBranches() {
        when(employeeRepository.findByTempPayrollId("TEMP001")).thenReturn(Optional.of(employee));
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.empty());
        when(empStructureRepository.findByIdAndIsActive(anyInt(), anyInt())).thenReturn(Optional.of(new EmpStructure()));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        SalaryInfoSaveAtCODTO dto = new SalaryInfoSaveAtCODTO();
        dto.setTempPayrollId("TEMP001");
        dto.setMonthlyTakeHome(50000.0);
        dto.setYearlyCtc(600000.0);
        dto.setEmpStructureId(1);
        
        // Triggers pfSave via ESI/UAN
        dto.setEsiNo(123L);
        dto.setUanNo(456L);
        dto.setPfJoinDate(java.sql.Date.valueOf(java.time.LocalDate.now()));
        employee.setCreated_by(null); // Fallback to 1 in PfDetails
        
        assertNotNull(empSalaryInfoService.saveSalaryInfoAtCO(dto));
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_MoreNullBranches() {
        DecryptedSalaryInfoProjection p = mock(DecryptedSalaryInfoProjection.class);
        when(p.getEmp_id()).thenReturn(1);
        when(p.getMonthly_take_home()).thenReturn(null);
        when(p.getYearly_ctc()).thenReturn(null);
        when(p.getIs_pf_eligible()).thenReturn(null);
        when(p.getIs_esi_eligible()).thenReturn(null);
        
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("T1")).thenReturn(Optional.of(p));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        assertNotNull(empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("T1"));
    }

    @Test
    void testGetSalaryInfoByTempPayrollIdAsDTO_FallbackNullBranches() {
        when(empSalaryInfoRepository.findDecryptedByTempPayrollId("T1")).thenThrow(new RuntimeException());
        when(employeeRepository.findByTempPayrollId("T1")).thenReturn(Optional.of(employee));
        
        EmpSalaryInfo esi = new EmpSalaryInfo();
        esi.setEmpStructure(null);
        esi.setGrade(null);
        esi.setCostCenter(null);
        esi.setIsPfEligible(null);
        esi.setIsEsiEligible(null);
        
        when(empSalaryInfoRepository.findByEmpIdAndIsActive(1, 1)).thenReturn(Optional.of(esi));
        when(employeeRepository.findById(1)).thenReturn(Optional.of(employee));
        when(empPfDetailsRepository.findByEmployeeId(1)).thenReturn(Optional.empty());
        
        assertNotNull(empSalaryInfoService.getSalaryInfoByTempPayrollIdAsDTO("T1"));
    }
}
