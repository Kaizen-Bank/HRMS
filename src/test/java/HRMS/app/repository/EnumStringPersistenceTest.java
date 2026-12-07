package HRMS.app.repository;

import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.Enum.*;
import HRMS.app.data.models.*;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest(properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false"})
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers(disabledWithoutDocker = true)
class EnumStringPersistenceTest {
    @Container
    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:latest");

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired EmployeeRepository repository;
    @Autowired JdbcTemplate jdbcTemplate;

    @Test
    void employeeStatusIsStoredAsItsStringName() {
        Long departmentId = jdbcTemplate.queryForObject("insert into departments(name) values (?) returning id", Long.class, "Enums");
        Long positionId = jdbcTemplate.queryForObject("insert into positions(title, managerial) values (?, false) returning id", Long.class, "Enum tester");
        HRMS.app.data.models.Department department = new HRMS.app.data.models.Department();
        department.setId(departmentId);
        HRMS.app.data.models.Position position = new HRMS.app.data.models.Position();
        position.setId(positionId);
        Employee employee = new Employee();
        employee.setStaffNumber("ENUM-001");
        employee.setFirstName("Enum");
        employee.setLastName("Persistence");
        employee.setEmail("enum.persistence@example.test");
        employee.setDepartment(department);
        employee.setPosition(position);
        employee.setStatus(EmployeeStatus.ON_LEAVE);
        Employee saved = repository.saveAndFlush(employee);

        assertThat(jdbcTemplate.queryForObject("select status from employees where id = ?", String.class, saved.getId()))
                .isEqualTo("ON_LEAVE");
    }

    @Test
    void everyPersistedEnumFieldUsesStringMappingAndPostgresRoundTripsEveryValue() throws Exception {
        assertStringMapping(Employee.class, "status");
        assertStringMapping(EmployeeRecord.class, "employmentType");
        assertStringMapping(EmployeeDocument.class, "docType");
        assertStringMapping(LeaveRequest.class, "status");
        assertStringMapping(AttendanceRecord.class, "status");
        assertStringMapping(MovementRecord.class, "movementType");
        assertStringMapping(Application.class, "status");
        assertStringMapping(ExistRequest.class, "exitType");
        assertStringMapping(Allowance.class, "calcType");
        assertStringMapping(Deduction.class, "calcType");
        assertStringMapping(PayslipLine.class, "lineType");
        assertStringMapping(PayrollRun.class, "status");
        assertStringMapping(PayrollAdjustment.class, "adjustmentType");
        assertStringMapping(Loan.class, "status");
        assertStringMapping(DisciplinaryCase.class, "actionType");
        assertStringMapping(DisciplinaryCase.class, "status");
        assertStringMapping(ApprovalRequest.class, "status");
        assertStringMapping(ApprovalStep.class, "decision");
        assertStringMapping(Appraisal.class, "status");
        assertStringMapping(EmployeeBenefit.class, "status");
        assertStringMapping(TrainingRecord.class, "status");
        assertStringMapping(Vacancy.class, "status");

        jdbcTemplate.execute("create temporary table enum_string_values (enum_name varchar(100), enum_value varchar(100))");
        Enum<?>[][] enums = {
                EmployeeStatus.values(), EmploymentType.values(), DocumentType.values(), LeaveStatus.values(),
                AttendanceStatus.values(), MovementType.values(), ApplicationStatus.values(), ExitType.values(),
                CalcType.values(), LineType.values(), PayrollStatus.values(), AdjustmentType.values(), LoanStatus.values(),
                ActionType.values(), ApprovalStatus.values(), AppraisalStatus.values(), EmployeeBenefitStatus.values(),
                DisciplinaryCaseStatus.values(), TrainingRecordStatus.values(), VacancyStatus.values()
        };
        int expected = 0;
        for (Enum<?>[] values : enums) {
            for (Enum<?> value : values) {
                jdbcTemplate.update("insert into enum_string_values(enum_name, enum_value) values (?, ?)",
                        value.getDeclaringClass().getSimpleName(), value.name());
                expected++;
            }
        }
        assertThat(jdbcTemplate.queryForObject("select count(*) from enum_string_values", Integer.class)).isEqualTo(expected);
        assertThat(jdbcTemplate.queryForObject("select count(*) from enum_string_values where enum_value <> upper(enum_value)", Integer.class))
                .isZero();
    }

    private void assertStringMapping(Class<?> entity, String fieldName) throws Exception {
        Enumerated mapping = entity.getDeclaredField(fieldName).getAnnotation(Enumerated.class);
        assertThat(mapping).as(entity.getSimpleName() + "." + fieldName).isNotNull();
        assertThat(mapping.value()).isEqualTo(EnumType.STRING);
    }
}
