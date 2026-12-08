package HRMS.app.services;

import HRMS.app.config.ModelMapperConfig;
import HRMS.app.data.models.Department;
import HRMS.app.dtos.request.CreateDepartmentRequest;
import HRMS.app.dtos.request.UpdateDepartmentRequest;
import HRMS.app.dtos.response.DepartmentResponse;
import HRMS.app.exceptions.DepartmentNotFoundException;
import HRMS.app.repository.DepartmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {
    @Mock DepartmentRepository repository;
    @InjectMocks DepartmentServiceImpl service;

    @BeforeEach
    void configureMappers() {
        ModelMapperConfig config = new ModelMapperConfig();
        org.springframework.test.util.ReflectionTestUtils.setField(service, "requestMapper", config.employeeRequestMapper());
        org.springframework.test.util.ReflectionTestUtils.setField(service, "responseMapper", config.employeeResponseMapper());
    }

    @Test
    void should_create_department_with_mapped_fields_when_request_is_valid() {
        var request = new CreateDepartmentRequest("FIN", "Finance", 7L, 2L);
        when(repository.save(any(Department.class))).thenAnswer(invocation -> {
            Department department = invocation.getArgument(0);
            department.setId(11L);
            return department;
        });
        ArgumentCaptor<Department> captor = ArgumentCaptor.forClass(Department.class);

        DepartmentResponse response = service.create(request);

        assertThat(response).isEqualTo(new DepartmentResponse(11L, "FIN", "Finance", 7L, 2L));
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getCode()).isEqualTo("FIN");
    }

    @Test
    void should_read_department_when_id_exists() {
        when(repository.findById(11L)).thenReturn(Optional.of(department(11L, "FIN", "Finance")));

        assertThat(service.getById(11L)).isEqualTo(new DepartmentResponse(11L, "FIN", "Finance", null, null));
        verify(repository).findById(11L);
    }

    @Test
    void should_throw_not_found_when_reading_unknown_department() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(404L)).isInstanceOf(HRMS.app.exceptions.DepartmentNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void should_return_all_departments_when_repository_has_rows() {
        when(repository.findAll()).thenReturn(List.of(department(1L, "HR", "Human Resources"), department(2L, "IT", "Technology")));

        assertThat(service.getAll()).extracting(DepartmentResponse::code).containsExactly("HR", "IT");
    }

    @Test
    void should_return_empty_list_when_no_departments_exist() {
        when(repository.findAll()).thenReturn(List.of());

        assertThat(service.getAll()).isEmpty();
    }

    @Test
    void should_update_department_when_id_exists() {
        Department existing = department(11L, "FIN", "Finance");
        when(repository.findById(11L)).thenReturn(Optional.of(existing));
        when(repository.save(existing)).thenReturn(existing);

        DepartmentResponse response = service.update(11L, new UpdateDepartmentRequest("ACC", "Accounting", 9L, null));

        assertThat(response).isEqualTo(new DepartmentResponse(11L, "ACC", "Accounting", 9L, null));
        verify(repository).save(existing);
    }

    @Test
    void should_throw_not_found_and_not_save_when_updating_unknown_department() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(404L, new UpdateDepartmentRequest("X", "X", null, null)))
                .isInstanceOf(HRMS.app.exceptions.DepartmentNotFoundException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void should_delete_department_when_id_exists() {
        Department existing = department(11L, "FIN", "Finance");
        when(repository.findById(11L)).thenReturn(Optional.of(existing));

        service.delete(11L);

        verify(repository).delete(existing);
    }

    @Test
    void should_throw_not_found_and_not_delete_when_deleting_unknown_department() {
        when(repository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(404L)).isInstanceOf(HRMS.app.exceptions.DepartmentNotFoundException.class);
        verify(repository, never()).delete(any(Department.class));
    }

    private static Department department(Long id, String code, String name) {
        Department department = new Department();
        department.setId(id);
        department.setCode(code);
        department.setName(name);
        return department;
    }
}
