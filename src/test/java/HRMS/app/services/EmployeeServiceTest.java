package HRMS.app.services;

import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.models.Department;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.Position;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.dtos.request.UpdateEmployeeRequest;
import HRMS.app.dtos.response.EmployeeResponse;
import HRMS.app.exceptions.DepartmentNotFoundException;
import HRMS.app.exceptions.EmailAlreadyInUseException;
import HRMS.app.exceptions.EmployeeNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.PositionNotFoundException;
import HRMS.app.exceptions.StaffNumberAlreadyInUseException;
import HRMS.app.repository.DepartmentRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.PositionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {
    @Mock EmployeeRepository employeeRepository;
    @Mock DepartmentRepository departmentRepository;
    @Mock PositionRepository positionRepository;
    @Mock(name = "employeeRequestMapper") ModelMapper employeeRequestMapper;
    @Mock(name = "employeeResponseMapper") ModelMapper employeeResponseMapper;
    @InjectMocks EmployeeServiceImpl employeeService;

    private final ModelMapperConfig mapperConfig = new ModelMapperConfig();

    @BeforeEach
    void configureMappers() {
        // Mockito constructor injection cannot disambiguate the two same-typed mapper parameters.
        ReflectionTestUtils.setField(employeeService, "employeeRequestMapper", employeeRequestMapper);
        ReflectionTestUtils.setField(employeeService, "employeeResponseMapper", employeeResponseMapper);
        lenient().when(employeeRequestMapper.map(any(Object.class), eq(Employee.class)))
                .thenAnswer(invocation -> mapperConfig.employeeRequestMapper()
                        .map(invocation.getArgument(0), Employee.class));
        lenient().doAnswer(invocation -> {
            Object source = invocation.getArgument(0);
            Object destination = invocation.getArgument(1);
            mapperConfig.employeeRequestMapper().map(source, destination);
            return null;
        }).when(employeeRequestMapper).map(any(Object.class), any(Employee.class));
        lenient().when(employeeResponseMapper.map(any(Object.class), eq(EmployeeResponse.class)))
                .thenAnswer(invocation -> mapperConfig.employeeResponseMapper()
                        .map(invocation.getArgument(0), EmployeeResponse.class));
    }

    @Test
    void should_create_active_employee_with_references_when_request_is_valid() {
        var request = createRequest("E-100", "taylor@example.com", null);
        Department department = department(10L);
        Position position = position(20L);
        when(employeeRepository.existsByStaffNumber("E-100")).thenReturn(false);
        when(employeeRepository.existsByEmail("taylor@example.com")).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department));
        when(positionRepository.findById(20L)).thenReturn(Optional.of(position));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> {
            Employee saved = invocation.getArgument(0);
            saved.setId(30L);
            return saved;
        });
        ArgumentCaptor<Employee> savedEmployee = ArgumentCaptor.forClass(Employee.class);

        EmployeeResponse response = employeeService.create(request);

        assertThat(response.id()).isEqualTo(30L);
        assertThat(response.staffNumber()).isEqualTo("E-100");
        assertThat(response.status()).isEqualTo(EmployeeStatus.ACTIVE);
        assertThat(response.departmentId()).isEqualTo(10L);
        assertThat(response.positionId()).isEqualTo(20L);
        assertThat(response.supervisorId()).isNull();
        verify(employeeRepository).save(savedEmployee.capture());
        assertThat(savedEmployee.getValue().getDepartment()).isSameAs(department);
        assertThat(savedEmployee.getValue().getPosition()).isSameAs(position);
        assertThat(savedEmployee.getValue().getSupervisor()).isNull();
    }

    @Test
    void should_create_employee_with_supervisor_when_supervisor_exists() {
        var request = createRequest("E-101", "new@example.com", 40L);
        when(employeeRepository.existsByStaffNumber("E-101")).thenReturn(false);
        when(employeeRepository.existsByEmail("new@example.com")).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department(10L)));
        when(positionRepository.findById(20L)).thenReturn(Optional.of(position(20L)));
        Employee supervisor = employee(40L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(40L)).thenReturn(Optional.of(supervisor));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        employeeService.create(request);

        ArgumentCaptor<Employee> captor = ArgumentCaptor.forClass(Employee.class);
        verify(employeeRepository).save(captor.capture());
        assertThat(captor.getValue().getSupervisor()).isSameAs(supervisor);
    }

    @Test
    void should_throw_staff_number_duplicate_when_another_employee_uses_it() {
        when(employeeRepository.existsByStaffNumber("E-100")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(createRequest("E-100", "unused@example.com", null)))
                .isInstanceOf(HRMS.app.exceptions.StaffNumberAlreadyInUseException.class);

        verify(employeeRepository, never()).existsByEmail(any());
        verify(employeeRepository, never()).save(any(Employee.class));
        verify(departmentRepository, never()).findById(any());
    }

    @Test
    void should_throw_email_duplicate_when_another_employee_uses_it() {
        when(employeeRepository.existsByStaffNumber("E-101")).thenReturn(false);
        when(employeeRepository.existsByEmail("taylor@example.com")).thenReturn(true);

        assertThatThrownBy(() -> employeeService.create(createRequest("E-101", "taylor@example.com", null)))
                .isInstanceOf(HRMS.app.exceptions.EmailAlreadyInUseException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
        verify(departmentRepository, never()).findById(any());
    }

    @Test
    void should_throw_not_found_when_create_references_missing_department() {
        when(employeeRepository.existsByStaffNumber("E-101")).thenReturn(false);
        when(employeeRepository.existsByEmail("taylor@example.com")).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(createRequest("E-101", "taylor@example.com", null)))
                .isInstanceOf(HRMS.app.exceptions.DepartmentNotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
        verify(positionRepository, never()).findById(any());
    }

    @Test
    void should_throw_not_found_when_create_references_missing_position() {
        when(employeeRepository.existsByStaffNumber("E-101")).thenReturn(false);
        when(employeeRepository.existsByEmail("taylor@example.com")).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department(10L)));
        when(positionRepository.findById(20L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(createRequest("E-101", "taylor@example.com", null)))
                .isInstanceOf(HRMS.app.exceptions.PositionNotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_throw_not_found_when_create_references_missing_supervisor() {
        when(employeeRepository.existsByStaffNumber("E-101")).thenReturn(false);
        when(employeeRepository.existsByEmail("taylor@example.com")).thenReturn(false);
        when(departmentRepository.findById(10L)).thenReturn(Optional.of(department(10L)));
        when(positionRepository.findById(20L)).thenReturn(Optional.of(position(20L)));
        when(employeeRepository.findById(40L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.create(createRequest("E-101", "taylor@example.com", 40L)))
                .isInstanceOf(HRMS.app.exceptions.EmployeeNotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_reject_self_or_circular_supervisor_assignment_without_saving() {
        Employee current = employee(30L, EmployeeStatus.ACTIVE);
        Employee supervisor = employee(40L, EmployeeStatus.ACTIVE);
        supervisor.setSupervisor(current);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));
        when(employeeRepository.existsByStaffNumberAndIdNot("E-101", 30L)).thenReturn(false);
        when(employeeRepository.existsByEmailAndIdNot("other@example.com", 30L)).thenReturn(false);
        when(departmentRepository.findById(11L)).thenReturn(Optional.of(department(11L)));
        when(positionRepository.findById(21L)).thenReturn(Optional.of(position(21L)));
        when(employeeRepository.findById(40L)).thenReturn(Optional.of(supervisor));

        assertThatThrownBy(() -> employeeService.update(30L,
                updateRequest("E-101", "other@example.com", 11L, 21L, 40L)))
                .isInstanceOf(InvalidRequestException.class)
                .hasMessageContaining("cycle");
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_throw_not_found_when_get_by_id_uses_unknown_id() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.getById(999L)).isInstanceOf(HRMS.app.exceptions.EmployeeNotFoundException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_update_employee_and_keep_own_unique_values_and_status() {
        Employee current = employee(30L, EmployeeStatus.ON_LEAVE);
        Department department = department(11L);
        Position position = position(21L);
        var request = updateRequest("E-100", "taylor@example.com", 11L, 21L, null);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));
        when(employeeRepository.existsByStaffNumberAndIdNot("E-100", 30L)).thenReturn(false);
        when(employeeRepository.existsByEmailAndIdNot("taylor@example.com", 30L)).thenReturn(false);
        when(departmentRepository.findById(11L)).thenReturn(Optional.of(department));
        when(positionRepository.findById(21L)).thenReturn(Optional.of(position));
        when(employeeRepository.save(any(Employee.class))).thenAnswer(invocation -> invocation.getArgument(0));

        EmployeeResponse response = employeeService.update(30L, request);

        assertThat(response.firstName()).isEqualTo("Updated");
        assertThat(response.email()).isEqualTo("taylor@example.com");
        assertThat(response.status()).isEqualTo(EmployeeStatus.ON_LEAVE);
        assertThat(response.departmentId()).isEqualTo(11L);
        assertThat(response.positionId()).isEqualTo(21L);
        verify(employeeRepository).existsByStaffNumberAndIdNot("E-100", 30L);
        verify(employeeRepository).existsByEmailAndIdNot("taylor@example.com", 30L);
        verify(employeeRepository).save(current);
    }

    @Test
    void should_reject_update_when_staff_number_belongs_to_another_employee() {
        Employee current = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));
        when(employeeRepository.existsByStaffNumberAndIdNot("E-101", 30L)).thenReturn(true);

        assertThatThrownBy(() -> employeeService.update(30L,
                updateRequest("E-101", "other@example.com", 11L, 21L, null)))
                .isInstanceOf(HRMS.app.exceptions.StaffNumberAlreadyInUseException.class);

        verify(employeeRepository, never()).existsByEmailAndIdNot(any(), eq(30L));
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_reject_update_when_email_belongs_to_another_employee() {
        Employee current = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));
        when(employeeRepository.existsByStaffNumberAndIdNot("E-101", 30L)).thenReturn(false);
        when(employeeRepository.existsByEmailAndIdNot("other@example.com", 30L)).thenReturn(true);

        assertThatThrownBy(() -> employeeService.update(30L,
                updateRequest("E-101", "other@example.com", 11L, 21L, null)))
                .isInstanceOf(HRMS.app.exceptions.EmailAlreadyInUseException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_throw_not_found_when_update_employee_id_does_not_exist() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.update(999L,
                updateRequest("E-101", "other@example.com", 11L, 21L, null)))
                .isInstanceOf(HRMS.app.exceptions.EmployeeNotFoundException.class);

        verify(employeeRepository, never()).existsByStaffNumberAndIdNot(any(), any());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_transition_employee_status_when_transition_is_allowed() {
        Employee current = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));
        when(employeeRepository.save(current)).thenReturn(current);

        EmployeeResponse response = employeeService.changeStatus(30L, EmployeeStatus.ON_LEAVE);

        assertThat(response.status()).isEqualTo(EmployeeStatus.ON_LEAVE);
        verify(employeeRepository).save(current);
    }

    @Test
    void should_reject_status_transition_from_exited_without_saving() {
        Employee current = employee(30L, EmployeeStatus.EXITED);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(current));

        assertThatThrownBy(() -> employeeService.changeStatus(30L, EmployeeStatus.ACTIVE))
                .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class);

        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @Test
    void should_reject_null_employee_status_without_loading_or_saving() {
        assertThatThrownBy(() -> employeeService.changeStatus(30L, null))
                .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class);

        verify(employeeRepository, never()).findById(any());
        verify(employeeRepository, never()).save(any(Employee.class));
    }

    @ParameterizedTest(name = "should_process {0} to {1} according to employee transition rules")
    @MethodSource("employeeStatusTransitions")
    void should_follow_employee_status_transition_rules_when_statuses_are_requested(
            EmployeeStatus currentStatus, EmployeeStatus requestedStatus) {
        Employee employee = employee(30L, currentStatus);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(employee));
        lenient().when(employeeRepository.save(employee)).thenReturn(employee);

        if (currentStatus.canTransitionTo(requestedStatus)) {
            assertThatCode(() -> employeeService.changeStatus(30L, requestedStatus)).doesNotThrowAnyException();
            assertThat(employee.getStatus()).isEqualTo(requestedStatus);
            verify(employeeRepository).save(employee);
        } else {
            assertThatThrownBy(() -> employeeService.changeStatus(30L, requestedStatus))
                    .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class);
            verify(employeeRepository, never()).save(any(Employee.class));
        }
    }

    static Stream<Arguments> employeeStatusTransitions() {
        return Stream.of(EmployeeStatus.values())
                .flatMap(current -> Stream.of(EmployeeStatus.values())
                        .map(next -> Arguments.of(current, next)));
    }

    @Test
    void should_return_empty_employee_list_when_repository_has_no_rows() {
        when(employeeRepository.findAll()).thenReturn(List.of());

        assertThat(employeeService.getAll()).isEmpty();

        verify(employeeRepository).findAll();
    }

    @Test
    void should_filter_employees_by_status() {
        Employee employee = employee(30L, EmployeeStatus.SUSPENDED);
        when(employeeRepository.findAllByStatus(EmployeeStatus.SUSPENDED)).thenReturn(List.of(employee));

        assertThat(employeeService.getAllByStatus(EmployeeStatus.SUSPENDED))
                .extracting(EmployeeResponse::status).containsExactly(EmployeeStatus.SUSPENDED);

        verify(employeeRepository).findAllByStatus(EmployeeStatus.SUSPENDED);
    }

    @Test
    void should_delete_employee_when_id_exists() {
        Employee employee = employee(30L, EmployeeStatus.ACTIVE);
        when(employeeRepository.findById(30L)).thenReturn(Optional.of(employee));

        employeeService.delete(30L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void should_throw_not_found_when_delete_uses_unknown_id() {
        when(employeeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> employeeService.delete(999L)).isInstanceOf(HRMS.app.exceptions.EmployeeNotFoundException.class);

        verify(employeeRepository, never()).delete(any(Employee.class));
    }

    private static CreateEmployeeRequest createRequest(String staffNumber, String email, Long supervisorId) {
        return EmployeeFixtures.createRequest(staffNumber, email, supervisorId);
    }

    private static UpdateEmployeeRequest updateRequest(String staffNumber, String email,
                                                       Long departmentId, Long positionId, Long supervisorId) {
        return EmployeeFixtures.updateRequest(staffNumber, email, departmentId, positionId, supervisorId);
    }

    private static Employee employee(Long id, EmployeeStatus status) {
        return EmployeeFixtures.employee(id, status);
    }

    private static Department department(Long id) {
        return EmployeeFixtures.department(id);
    }

    private static Position position(Long id) {
        return EmployeeFixtures.position(id);
    }
}
