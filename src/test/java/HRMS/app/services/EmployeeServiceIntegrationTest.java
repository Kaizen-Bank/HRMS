package HRMS.app.services;

import HRMS.app.config.PostgresTestConfiguration;
import HRMS.app.data.models.Department;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.Position;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.repository.DepartmentRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.PositionRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=validate")
@Import(PostgresTestConfiguration.class)
@Transactional
class EmployeeServiceIntegrationTest {
    @Autowired EmployeeService employeeService;
    @Autowired EmployeeRepository employeeRepository;
    @Autowired DepartmentRepository departmentRepository;
    @Autowired PositionRepository positionRepository;

    @Test
    @WithMockUser(authorities = "employee:manage")
    void should_persist_employee_and_relations_when_create_is_valid() {
        Department department = new Department();
        department.setCode("QA");
        department.setName("Quality Assurance");
        department = departmentRepository.saveAndFlush(department);
        Position position = new Position();
        position.setTitle("Tester");
        position.setManagerial(false);
        position = positionRepository.saveAndFlush(position);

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
}
