package com.employee.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.sql.Date;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import com.employee.dto.EmpExamDataDTO;
import com.employee.dto.ExamResultDTO;
import com.employee.entity.*;
import com.employee.repository.SkillTestApprovalStatusRepository;
import com.employee.repository.SkillTestDetailsRepository;
import com.employee.repository.SkillTestResultRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.ObjectWriter;

@ExtendWith(MockitoExtension.class)
public class EmpExamIntegrationServiceTest {

    @Mock
    private RestTemplate restTemplate;

    @Mock
    private ObjectMapper objectMapper;

    @Mock
    private SkillTestDetailsRepository skillTestRepository;

    @Mock
    private SkillTestResultRepository skillTestResultRepository;

    @Mock
    private SkillTestApprovalStatusRepository skillTestApprovalStatusRepository;

    @InjectMocks
    private EmpExamIntegrationService empExamIntegrationService;

    private SkillTestDetails skillTestDetails;
    private ExamResultDTO examResultDTO;

    @BeforeEach
    void setUp() {
        skillTestDetails = new SkillTestDetails();
        skillTestDetails.setTempPayrollId("TEMP123");
        skillTestDetails.setFirstName("John");
        skillTestDetails.setLastName("Doe");
        skillTestDetails.setDob(LocalDate.of(1990, 1, 1));
        skillTestDetails.setContact_number(1234567890L);
        skillTestDetails.setEmail("john.doe@example.com");
        skillTestDetails.setPassword("pass123");

        Gender gender = new Gender();
        gender.setGenderName("MALE");
        skillTestDetails.setGender(gender);

        Subject subject = new Subject();
        subject.setSubject_name("Java");
        skillTestDetails.setSubject(subject);

        EmployeeLevel level = new EmployeeLevel();
        level.setLevel_name("Senior");
        skillTestDetails.setEmployeeLevel(level);

        Campus campus = new Campus();
        campus.setCampusId(1);
        campus.setCampusName("Main Campus");
        skillTestDetails.setCampus(campus);

        City city = new City();
        city.setCityId(101);
        city.setCityName("CityA");
        skillTestDetails.setCity(city);

        OrientationGroup group = new OrientationGroup();
        group.setGroupName("Mpc");
        skillTestDetails.setOrientationGroup(group);

        examResultDTO = new ExamResultDTO();
        examResultDTO.setPayrollId("TEMP123");
        examResultDTO.setTotalQuestions("10");
        examResultDTO.setAttempted("8");
        examResultDTO.setUnAttempted("2");
        examResultDTO.setCorrect("6");
        examResultDTO.setWrong("2");
        examResultDTO.setTotalMarks("60.0");
        examResultDTO.setExamDate("15-02-2026");
    }

    @Test
    void testSyncEmployeeFromDb_Success() throws Exception {
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));
        
        ObjectWriter objectWriter = mock(ObjectWriter.class);
        when(objectMapper.writerWithDefaultPrettyPrinter()).thenReturn(objectWriter);
        when(objectWriter.writeValueAsString(any())).thenReturn("{}");

        ResponseEntity<String> responseEntity = new ResponseEntity<>("Success Body", HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(String.class)))
                .thenReturn(responseEntity);

        String result = empExamIntegrationService.syncEmployeeFromDb("TEMP123");

        assertTrue(result.contains("Success: Success Body"));
        verify(skillTestRepository).findByTempPayrollId("TEMP123");
    }

    @Test
    void testSyncEmployeeFromDb_NotFound() {
        when(skillTestRepository.findByTempPayrollId("UNKNOWN")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> empExamIntegrationService.syncEmployeeFromDb("UNKNOWN"));
    }

    @Test
    void testPreviewEmployeeData_Success() {
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        EmpExamDataDTO result = empExamIntegrationService.previewEmployeeData("TEMP123");

        assertNotNull(result);
        assertEquals("John", result.getName());
        assertEquals("Doe", result.getSurname());
        assertEquals("Doe John", result.getUserName());
        assertEquals("MALE", result.getGender());
    }

    @Test
    void testFetchExamResult_Success() {
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);
        
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        ExamResultDTO result = empExamIntegrationService.fetchExamResult("TEMP123");

        assertNotNull(result);
        assertEquals("TEMP123", result.getPayrollId());
        verify(skillTestResultRepository).save(any(SkillTestResult.class));
    }

    @Test
    void testFetchExamResult_422Error() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenThrow(org.springframework.web.client.HttpClientErrorException.create(org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY, "Unprocessable", null, null, null));

        ExamResultDTO result = empExamIntegrationService.fetchExamResult("TEMP123");

        assertNull(result);
    }

    @Test
    void testFetchExamResult_GeneralException() {
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenThrow(new RuntimeException("API Down"));

        ExamResultDTO result = empExamIntegrationService.fetchExamResult("TEMP123");

        assertNull(result);
    }

    @Test
    void testGetExamResultLocalOrExternal_LocalExists() {
        SkillTestResult localResult = new SkillTestResult();
        localResult.setSkillTestDetlId(skillTestDetails);
        localResult.setTotalMarks(50);
        localResult.setNoOfQuestion(10);
        
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.of(localResult));

        ExamResultDTO result = empExamIntegrationService.getExamResultLocalOrExternal("TEMP123");

        assertNotNull(result);
        assertEquals("TEMP123", result.getPayrollId());
        assertEquals("50", result.getTotalMarks());
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(ExamResultDTO.class));
    }

    @Test
    void testGetExamResultLocalOrExternal_FetchExternal() {
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        ExamResultDTO result = empExamIntegrationService.getExamResultLocalOrExternal("TEMP123");

        assertNotNull(result);
        verify(restTemplate).exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class));
    }

    @Test
    void testFetchAllResults_Empty() {
        when(skillTestRepository.findActiveWithoutResults()).thenReturn(new ArrayList<>());

        empExamIntegrationService.fetchAllResults();

        verify(skillTestRepository).findActiveWithoutResults();
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(ExamResultDTO.class));
    }

    @Test
    void testFetchAllResults_WithEmployees() {
        List<SkillTestDetails> list = new ArrayList<>();
        list.add(skillTestDetails);
        when(skillTestRepository.findActiveWithoutResults()).thenReturn(list);
        
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchAllResults();

        verify(skillTestRepository).findActiveWithoutResults();
    }

    @Test
    void testSaveExamResult_AlreadyExists() {
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.of(new SkillTestResult()));

        // This should trigger the return in saveExamResult
        empExamIntegrationService.fetchExamResult("TEMP123"); // Indirectly calls saveExamResult

        // verify exchange was called to get DTO, but save was not called due to presence of local result
        // Wait, fetchExamResult calls saveExamResult(dto) if dto != null.
        // I need to mock restTemplate to return dto first.
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);
        
        empExamIntegrationService.fetchExamResult("TEMP123");
        
        verify(skillTestResultRepository, never()).save(any(SkillTestResult.class));
    }

    @Test
    void testSaveExamResult_InactivationLogic() {
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));
        
        SkillTestResult oldResult = new SkillTestResult();
        oldResult.setIsActive(1);
        List<SkillTestResult> existing = new ArrayList<>();
        existing.add(oldResult);
        when(skillTestResultRepository.findBySkillTestDetlIdAndIsActive(skillTestDetails, 1)).thenReturn(existing);

        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");

        assertEquals(0, oldResult.getIsActive());
        verify(skillTestResultRepository).saveAll(anyList());
        verify(skillTestResultRepository).save(any(SkillTestResult.class));
    }

    @Test
    void testSaveExamResult_DateParseError() {
        examResultDTO.setExamDate("invalid-date");
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");

        verify(skillTestResultRepository).save(any(SkillTestResult.class));
    }

    @Test
    void testSaveExamResult_MissingDate() {
        examResultDTO.setExamDate(null);
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");

        verify(skillTestResultRepository).save(any(SkillTestResult.class));
    }

    @Test
    void testHelper_StaticNullsAndDefaults() {
        skillTestDetails.setLastName(null);
        skillTestDetails.setDob(null);
        skillTestDetails.setContact_number(null);
        skillTestDetails.setGender(null);
        skillTestDetails.setSubject(null);
        skillTestDetails.setEmployeeLevel(null);
        skillTestDetails.setCampus(null);
        skillTestDetails.setCity(null);
        skillTestDetails.setOrientationGroup(null);
        skillTestDetails.setPassword(null); // md5Hash(null)
        
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        EmpExamDataDTO result = empExamIntegrationService.previewEmployeeData("TEMP123");
        
        assertEquals("John", result.getUserName());
        assertNull(result.getDob());
        assertEquals(0L, result.getMobileNo());
        assertEquals("MALE", result.getGender());
        assertEquals("Mpc", result.getGroup());
        assertNull(result.getPassword());
    }

    @Test
    void testMapEntityToExamResultDto_Nulls() {
        SkillTestResult localResult = new SkillTestResult();
        localResult.setSkillTestDetlId(skillTestDetails);
        localResult.setExamDate(null);
        skillTestDetails.setSubject(null);
        
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.of(localResult));

        ExamResultDTO result = empExamIntegrationService.getExamResultLocalOrExternal("TEMP123");

        assertNull(result.getExamDate());
        assertNull(result.getSubject());
    }

    @Test
    void testSaveExamResult_NullDTO() {
        // fetchExamResult(null) should just return null and not crash
        // but it takes a String empId. saveExamResult is private.
        // It's called from fetchExamResult with dto.
        
        // Mock restTemplate to return null body
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(null, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        ExamResultDTO result = empExamIntegrationService.fetchExamResult("TEMP123");
        assertNull(result);
        verify(skillTestResultRepository, never()).save(any());
    }

    @Test
    void testSaveExamResult_NullPayrollId() {
        examResultDTO.setPayrollId(null);
        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");
        verify(skillTestResultRepository, never()).save(any());
    }

    @Test
    void testSaveExamResult_ApprovalStatusEmpty() {
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));
        when(skillTestApprovalStatusRepository.findById(1)).thenReturn(Optional.empty());

        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");
        verify(skillTestResultRepository).save(any(SkillTestResult.class));
    }

    @Test
    void testFetchAllResults_InvalidTempIds() {
        SkillTestDetails badEmp1 = new SkillTestDetails(); badEmp1.setTempPayrollId(null);
        SkillTestDetails badEmp2 = new SkillTestDetails(); badEmp2.setTempPayrollId("  ");
        List<SkillTestDetails> list = List.of(badEmp1, badEmp2);
        when(skillTestRepository.findActiveWithoutResults()).thenReturn(list);

        empExamIntegrationService.fetchAllResults();
        
        verify(restTemplate, never()).exchange(anyString(), any(), any(), eq(ExamResultDTO.class));
    }

    @Test
    void testHelpers_EdgeNumbers() {
        examResultDTO.setTotalQuestions("abc"); // parseInteger catch
        examResultDTO.setTotalMarks("xyz"); // parseDouble catch
        
        when(skillTestResultRepository.findLatestActiveByPayrollId("TEMP123")).thenReturn(Optional.empty());
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        ResponseEntity<ExamResultDTO> responseEntity = new ResponseEntity<>(examResultDTO, HttpStatus.OK);
        when(restTemplate.exchange(anyString(), eq(HttpMethod.GET), any(HttpEntity.class), eq(ExamResultDTO.class)))
                .thenReturn(responseEntity);

        empExamIntegrationService.fetchExamResult("TEMP123");
        verify(skillTestResultRepository).save(any());
    }
    @Test
    void testFetchAllResults_Null() {
        when(skillTestRepository.findActiveWithoutResults()).thenReturn(null);
        empExamIntegrationService.fetchAllResults();
        verify(skillTestRepository).findActiveWithoutResults();
    }

    @Test
    void testHelper_Md5Empty() {
        // Test md5 with empty string if possible
        skillTestDetails.setPassword("");
        
        when(skillTestRepository.findByTempPayrollId("TEMP123")).thenReturn(Optional.of(skillTestDetails));

        EmpExamDataDTO result = empExamIntegrationService.previewEmployeeData("TEMP123");
        assertNotNull(result.getPassword());
        assertEquals(32, result.getPassword().length());
    }
}
