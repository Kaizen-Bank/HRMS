package HRMS.app.services;

import HRMS.app.config.PostgresTestConfiguration;
import HRMS.app.data.models.Department;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.Position;
import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.dtos.request.UpdateEmployeeRequest;
import HRMS.app.exceptions.DepartmentNotFoundException;
import HRMS.app.exceptions.EmployeeNotFoundException;
import HRMS.app.exceptions.EmailAlreadyInUseException;
import HRMS.app.exceptions.PositionNotFoundException;
import HRMS.app.exceptions.StaffNumberAlreadyInUseException;
import HRMS.app.repository.DepartmentRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.PositionRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import(PostgresTestConfiguration.class)
@Transactional
@WithMockUser(authorities = {"employee:manage", "employee:read:all"})
class EmployeeServiceIntegrationTest {
    @Autowired EmployeeService employeeService;
    @Autowired EmployeeRepository employeeRepository;
    @Autowired DepartmentRepository departmentRepository;
    @Autowired PositionRepository positionRepository;
    @Autowired JdbcTemplate jdbcTemplate;
    @Autowired EntityManager entityManager;

    @Test
    @WithMockUser(authorities = "employee:manage")
    void should_persist_employee_and_relations_when_create_is_valid() {
        Department department = createDepartment("QA", "Quality Assurance");
        Position position = createPosition("Tester");

        CreateEmployeeRequest request = new CreateEmployeeRequest("E-IT-001", "Rae", "Park",
                LocalDate.of(1992, 2, 29), "rae.park@example.test", LocalDate.of(2020, 1, 1),
                department.getId(), position.getId(), null);

        var response = employeeService.create(request);
        Employee persisted = employeeRepository.findById(response.id()).orElseThrow();

        assertThat(persisted.getStaffNumber()).isEqualTo("E-IT-001");
        assertThat(persisted.getDateOfBirth()).isEqualTo(LocalDate.of(1992, 2, 29));
        assertThat(persisted.getDepartment().getId()).isEqualTo(department.getId());
        assertThat(persisted.getPosition().getId()).isEqualTo(position.getId());
        assertThat(persisted.getSupervisor()).isNull();
        assertThat(persisted.getStatus().name()).isEqualTo("ACTIVE");
    }

    @Test
    void should_reject_duplicate_staff_number_and_email_when_creating_another_employee() {
        Department department = createDepartment("HR", "Human Resources");
        Position position = createPosition("Officer");
        employeeService.create(request("E-IT-002", "dupe@example.test", department.getId(), position.getId()));

        assertThatThrownBy(() -> employeeService.create(
                request("E-IT-002", "different@example.test", department.getId(), position.getId())))
                .isInstanceOf(HRMS.app.exceptions.StaffNumberAlreadyInUseException.class);
        assertThatThrownBy(() -> employeeService.create(
                request("E-IT-003", "dupe@example.test", department.getId(), position.getId())))
                .isInstanceOf(HRMS.app.exceptions.EmailAlreadyInUseException.class);
        assertThat(employeeRepository.count()).isEqualTo(1);
    }

    @Test
    void should_reject_missing_department_and_position_references() {
        Position position = createPosition("Assistant");
        Department department = createDepartment("OPS", "Operations");

        assertThatThrownBy(() -> employeeService.create(request("E-IT-004", "bad-dept@example.test", 999L, position.getId())))
                .isInstanceOf(HRMS.app.exceptions.DepartmentNotFoundException.class);
        assertThatThrownBy(() -> employeeService.create(request("E-IT-005", "bad-position@example.test", department.getId(), 999L)))
                .isInstanceOf(HRMS.app.exceptions.PositionNotFoundException.class);
        assertThat(employeeRepository.count()).isZero();
    }

    @Test
    void should_reject_reporting_cycle_when_existing_employee_is_assigned_under_its_descendant() {
        Department department = createDepartment("ORG", "Organization");
        Position position = createPosition("Manager");
        var manager = employeeService.create(request("E-ORG-001", "manager@example.test", department.getId(), position.getId()));
        CreateEmployeeRequest reportRequest = new CreateEmployeeRequest("E-ORG-002", "Report", "One",
                LocalDate.of(1990, 1, 1), "report@example.test", LocalDate.of(2021, 1, 1),
                department.getId(), position.getId(), manager.id());
        var report = employeeService.create(reportRequest);
        UpdateEmployeeRequest cyclicUpdate = new UpdateEmployeeRequest("E-ORG-001", "Test", "Employee",
                LocalDate.of(1990, 1, 1), "manager@example.test", LocalDate.of(2020, 1, 1),
                department.getId(), position.getId(), report.id());

        assertThatThrownBy(() -> employeeService.update(manager.id(), cyclicUpdate))
                .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class)
                .hasMessageContaining("cycle");
        assertThat(employeeRepository.findById(manager.id()).orElseThrow().getSupervisor()).isNull();
    }

    @Test
    void should_update_employee_status_and_delete_when_ids_are_valid() {
        Department department = createDepartment("IT", "Technology");
        Position position = createPosition("Engineer");
        var created = employeeService.create(request("E-IT-006", "update@example.test", department.getId(), position.getId()));
        UpdateEmployeeRequest update = new UpdateEmployeeRequest("E-IT-006", "Updated", "Name",
                LocalDate.of(2000, 2, 29), "update@example.test", LocalDate.of(2022, 1, 1),
                department.getId(), position.getId(), null);

        var changed = employeeService.update(created.id(), update);
        var onLeave = employeeService.changeStatus(created.id(), EmployeeStatus.ON_LEAVE);
        entityManager.flush();
        Employee persisted = employeeRepository.findById(created.id()).orElseThrow();

        assertThat(changed.firstName()).isEqualTo("Updated");
        assertThat(onLeave.status()).isEqualTo(EmployeeStatus.ON_LEAVE);
        assertThat(jdbcTemplate.queryForObject("select status from employees where id = ?", String.class, created.id()))
                .isEqualTo("ON_LEAVE");
        assertThat(persisted.getDateOfBirth()).isEqualTo(LocalDate.of(2000, 2, 29));

        employeeService.delete(created.id());
        assertThat(employeeRepository.findById(created.id())).isEmpty();
    }

    @Test
    void should_reject_invalid_status_transition_and_unknown_employee_id() {
        Department department = createDepartment("FIN", "Finance");
        Position position = createPosition("Accountant");
        var created = employeeService.create(request("E-IT-007", "exit@example.test", department.getId(), position.getId()));
        employeeService.changeStatus(created.id(), EmployeeStatus.EXITED);

        assertThatThrownBy(() -> employeeService.changeStatus(created.id(), EmployeeStatus.ACTIVE))
                .isInstanceOf(HRMS.app.exceptions.InvalidRequestException.class);
        assertThatThrownBy(() -> employeeService.getById(999L)).isInstanceOf(HRMS.app.exceptions.EmployeeNotFoundException.class);
        assertThat(employeeRepository.findById(created.id()).orElseThrow().getStatus()).isEqualTo(EmployeeStatus.EXITED);
    }

    @Test
    void should_query_empty_and_matching_employee_status_rows() {
        assertThat(employeeService.getAllByStatus(EmployeeStatus.SUSPENDED)).isEmpty();
        Department department = createDepartment("SALES", "Sales");
        Position position = createPosition("Representative");
        var created = employeeService.create(request("E-IT-008", "filter@example.test", department.getId(), position.getId()));
        employeeService.changeStatus(created.id(), EmployeeStatus.SUSPENDED);

        assertThat(employeeService.getAllByStatus(EmployeeStatus.SUSPENDED))
                .extracting(response -> response.staffNumber()).containsExactly("E-IT-008");
    }

    @Test
    void should_enforce_employee_unique_constraints_in_postgres() {
        Department department = createDepartment("LEGAL", "Legal");
        Position position = createPosition("Counsel");
        employeeService.create(request("E-IT-009", "constraint@example.test", department.getId(), position.getId()));
        Employee duplicate = employeeEntity("E-IT-010", "constraint@example.test", department, position);

        assertThatThrownBy(() -> employeeRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void should_enforce_employee_foreign_key_constraints_in_postgres() {
        assertThatThrownBy(() -> jdbcTemplate.update("""
                insert into employees (staff_number, first_name, last_name, email, status, department_id, position_id)
                values ('E-IT-BAD-FK', 'Bad', 'Reference', 'bad-fk@example.test', 'ACTIVE', 999999, 999999)
                """))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private Department createDepartment(String code, String name) {
        Department department = new Department();
        department.setCode(code);
        department.setName(name);
        return departmentRepository.saveAndFlush(department);
    }

    private Position createPosition(String title) {
        Position position = new Position();
        position.setTitle(title);
        position.setManagerial(false);
        return positionRepository.saveAndFlush(position);
    }

    private CreateEmployeeRequest request(String staffNumber, String email, Long departmentId, Long positionId) {
        return new CreateEmployeeRequest(staffNumber, "Test", "Employee", LocalDate.of(1990, 1, 1),
                email, LocalDate.of(2020, 1, 1), departmentId, positionId, null);
    }

    private Employee employeeEntity(String staffNumber, String email, Department department, Position position) {
        Employee employee = new Employee();
        employee.setStaffNumber(staffNumber);
        employee.setFirstName("Test");
        employee.setLastName("Duplicate");
        employee.setEmail(email);
        employee.setStatus(EmployeeStatus.ACTIVE);
        employee.setDepartment(department);
        employee.setPosition(position);
        return employee;
    }
}
