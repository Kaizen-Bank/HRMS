package HRMS.app.services;

import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.data.models.Department;
import HRMS.app.data.models.Employee;
import HRMS.app.data.models.Position;
import HRMS.app.dtos.request.CreateEmployeeRequest;
import HRMS.app.dtos.request.UpdateEmployeeRequest;
import HRMS.app.dtos.response.EmployeeResponse;
import HRMS.app.exceptions.*;
import HRMS.app.repository.DepartmentRepository;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.PositionRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.List;
import java.util.HashSet;
import java.util.Set;

@Service
@Transactional
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
    private final PositionRepository positionRepository;
    private final ModelMapper employeeRequestMapper;
    private final ModelMapper employeeResponseMapper;

    public EmployeeServiceImpl(
            EmployeeRepository employeeRepository,
            DepartmentRepository departmentRepository,
            PositionRepository positionRepository,
            @Qualifier("employeeRequestMapper") ModelMapper employeeRequestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper employeeResponseMapper
    ) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
        this.positionRepository = positionRepository;
        this.employeeRequestMapper = employeeRequestMapper;
        this.employeeResponseMapper = employeeResponseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public EmployeeResponse create(CreateEmployeeRequest request) {
        ensureUnique(request.staffNumber(), request.email(), null);

        Employee employee = employeeRequestMapper.map(request, Employee.class);
        applyReferences(employee, request.departmentId(), request.positionId(), request.supervisorId());
        employee.setStatus(EmployeeStatus.ACTIVE);
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public EmployeeResponse getById(Long id) {
        return toResponse(findEmployee(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public List<EmployeeResponse> getAll() {
        return employeeRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public EmployeeResponse update(Long id, UpdateEmployeeRequest request) {
        Employee employee = findEmployee(id);
        ensureUnique(request.staffNumber(), request.email(), id);
        employeeRequestMapper.map(request, employee);
        applyReferences(employee, request.departmentId(), request.positionId(), request.supervisorId());
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public EmployeeResponse changeStatus(Long id, EmployeeStatus status) {
        if (status == null) {
            throw new InvalidRequestException("Employee status is required");
        }
        Employee employee = findEmployee(id);
        if (!employee.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid employee status transition from " +
                    employee.getStatus() + " to " + status);
        }
        employee.setStatus(status);
        return toResponse(employeeRepository.save(employee));
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public void delete(Long id) {
        employeeRepository.delete(findEmployee(id));
    }

    private void applyReferences(
            Employee employee,
            Long departmentId,
            Long positionId,
            Long supervisorId
    ) {
        employee.setDepartment(findDepartment(departmentId));
        employee.setPosition(findPosition(positionId));
        Employee supervisor = supervisorId == null ? null : findEmployee(supervisorId);
        ensureNoSupervisorCycle(employee, supervisor);
        employee.setSupervisor(supervisor);
    }

    private void ensureNoSupervisorCycle(Employee employee, Employee supervisor) {
        if (employee.getId() == null || supervisor == null) {
            return;
        }
        Set<Long> visited = new HashSet<>();
        Employee current = supervisor;
        while (current != null) {
            if (employee.getId().equals(current.getId())) {
                throw new InvalidRequestException("Supervisor assignment would create a reporting cycle");
            }
            if (current.getId() != null && !visited.add(current.getId())) {
                return;
            }
            current = current.getSupervisor();
        }
    }

    private void ensureUnique(String staffNumber, String email, Long currentId) {
        boolean duplicateStaffNumber;
        if (currentId == null) {
            duplicateStaffNumber = employeeRepository.existsByStaffNumber(staffNumber);
        } else {
            duplicateStaffNumber = employeeRepository.existsByStaffNumberAndIdNot(staffNumber, currentId);
        }
        if (duplicateStaffNumber) {
            throw new StaffNumberAlreadyInUseException("Staff number is already in use: " + staffNumber);
        }

        boolean duplicateEmail;
        if (currentId == null) {
            duplicateEmail = employeeRepository.existsByEmail(email);
        } else {
            duplicateEmail = employeeRepository.existsByEmailAndIdNot(email, currentId);
        }
        if (duplicateEmail) {
            throw new EmailAlreadyInUseException("Email is already in use: " + email);
        }
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + id));
    }

    private Department findDepartment(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() -> new DepartmentNotFoundException("Department not found: " + id));
    }

    private Position findPosition(Long id) {
        return positionRepository.findById(id)
                .orElseThrow(() -> new PositionNotFoundException("Position not found: " + id));
    }

    private EmployeeResponse toResponse(Employee employee) {
        return employeeResponseMapper.map(employee, EmployeeResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public List<EmployeeResponse> getAllByStatus(EmployeeStatus value) {
        return employeeRepository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
