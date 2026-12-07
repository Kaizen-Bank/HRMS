package HRMS.app.services;

import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.models.Department;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.Position;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.dtos.request.UpdateEmployeeRequest;
import HRMS.app.dtos.response.EmployeeResponse;
import HRMS.app.exceptions.DuplicateResourceException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.DepartmentRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private PositionRepository positionRepository;

    private EmployeeServiceImpl employeeService;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        employeeService = new EmployeeServiceImpl(
                employeeRepository, departmentRepository, positionRepository,
                config.employeeRequestMapper(), config.employeeResponseMapper());
    }

    @Test
    void testThatCreateSavesEmployeeAsActiveAndReturnsResponse() {
        CreateEmployeeRequest request = createRequest();
        Department department = department(10L);
        Position position = position(20L);

        when(employeeRepository.existsByStaffNumber(request.staffNumber())).thenReturn(false);
        when(employeeRepository.existsByEmail(request.email())).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(positionRepository.findById(20L)).thenReturn(Optional.of(position));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee saved = invocation.getArgument(0);
            saved.setId(30L);
            return saved;
        });

        EmployeeResponse response = employeeService.create(request);

        assertEquals(30L, response.id());
        assertEquals("E-100", response.staffNumber());
        assertEquals(EmployeeStatus.ACTIVE, response.status());
        assertEquals(10L, response.departmentId());
        assertEquals(20L, response.positionId());
        assertNull(response.supervisorId());
        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void testThatCreateRejectsDuplicateStaffNumberWithoutSaving() {
        CreateEmployeeRequest request = createRequest();
        when(employeeRepository.existsByStaffNumber(request.staffNumber())).thenReturn(true);

        assertThrows(DuplicateResourceException.class, () -> employeeService.create(request));

        verify(employeeRepository, never()).save(any(Employee.class));
        verify(departmentRepository, never()).findById(any());
    }

    @Test
    void testThatGetByIdThrowsWhenEmployeeDoesNotExist() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getById(99L));
    }

    @Test
    void testThatUpdateChangesFieldsAndPreservesCurrentStatus() {
        Employee employee = employee(30L, EmployeeStatus.ON_LEAVE);
        Department newDepartment = department(11L);
        Position newPosition = position(21L);
        UpdateEmployeeRequest request = updateRequest();

        when(employeeRepository.findById(30L)).thenReturn(Optional.of(employee));
        when(employeeRepository.existsByStaffNumberAndIdNot(request.staffNumber(), 30L)).thenReturn(false);
        when(employeeRepository.existsByEmailAndIdNot(request.email(), 30L)).thenReturn(false);
        when(departmentRepository.findById(11L)).thenReturn(Optional.of(newDepartment));
        when(positionRepository.findById(21L)).thenReturn(Optional.of(newPosition));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = employeeService.update(30L, request);

        assertEquals("Updated", response.firstName());
        assertEquals("updated@example.com", response.email());
        assertEquals(EmployeeStatus.ON_LEAVE, response.status());
        assertEquals(11L, response.departmentId());
        assertEquals(21L, response.positionId());
    }

    @Test
    void testThatChangeStatusUpdatesEmployee() {
        Employee employee = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(employee));
        when(employeeRepository.save(employee)).thenReturn(employee);

        EmployeeResponse response = employeeService.changeStatus(30L, EmployeeStatus.SUSPENDED);

        assertEquals(EmployeeStatus.SUSPENDED, response.status());
        verify(employeeRepository).save(employee);
    }

    @Test
    void testThatDeleteRemovesExistingEmployee() {
        Employee employee = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(employee));

        employeeService.delete(30L);

        verify(employeeRepository).delete(employee);
    }

    private static CreateEmployeeRequest createRequest() {
        return new CreateEmployeeRequest(
                "E-100", "Taylor", "Morgan", LocalDate.of(1990, 1, 2),
                "taylor@example.com", LocalDate.of(2020, 3, 4), 10L, 20L, null
        );
    }

    private static UpdateEmployeeRequest updateRequest() {
        return new UpdateEmployeeRequest(
                "E-100", "Updated", "Morgan", LocalDate.of(1990, 1, 2),
                "updated@example.com", LocalDate.of(2020, 3, 4), 11L, 21L, null
        );
    }

    private static Employee employee(Long id, EmployeeStatus status) {
        Employee employee = new Employee();
        employee.setId(id);
        employee.setStaffNumber("E-100");
        employee.setFirstName("Taylor");
        employee.setLastName("Morgan");
        employee.setEmail("taylor@example.com");
        employee.setDateOfBirth(LocalDate.of(1990, 1, 2));
        employee.setHireDate(LocalDate.of(2020, 3, 4));
        employee.setStatus(status);
        employee.setDepartment(department(10L));
        employee.setPosition(position(20L));
        return employee;
    }

    private static Department department(Long id) {
        Department department = new Department();
        department.setId(id);
        return department;
    }

    private static Position position(Long id) {
        Position position = new Position();
        position.setId(id);
        return position;
    }
}
