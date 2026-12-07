package HRMS.app.services;

import HRMS.app.data.models.DisciplinaryCase;
import HRMS.app.data.models.Employee;
import HRMS.app.data.Enum.ActionType;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import HRMS.app.data.Enum.EmployeeStatus;
import HRMS.app.dtos.request.CreateDisciplinaryActionRequest;
import HRMS.app.dtos.request.CreateDisciplinaryCaseRequest;
import HRMS.app.dtos.request.UpdateDisciplinaryCaseRequest;
import HRMS.app.dtos.response.DisciplinaryActionResponse;
import HRMS.app.dtos.response.DisciplinaryCaseResponse;
import HRMS.app.exceptions.DisciplinaryCaseHasNoEmployeeException;
import HRMS.app.exceptions.EmployeeHasExitedException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.DisciplinaryCaseRepository;
import HRMS.app.repository.EmployeeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DisciplinaryCaseServiceImpl implements DisciplinaryCaseService {

    private final DisciplinaryCaseRepository caseRepository;
    private final EmployeeRepository employeeRepository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public DisciplinaryCaseServiceImpl(
            DisciplinaryCaseRepository caseRepository,
            EmployeeRepository employeeRepository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.caseRepository = caseRepository;
        this.employeeRepository = employeeRepository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public DisciplinaryCaseResponse create(CreateDisciplinaryCaseRequest request) {
        DisciplinaryCase disciplinaryCase = requestMapper.map(request, DisciplinaryCase.class);
        disciplinaryCase.setEmployee(findEmployee(request.employeeId()));
        disciplinaryCase.setStatus(DisciplinaryCaseStatus.OPEN);
        return toResponse(caseRepository.save(disciplinaryCase));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public DisciplinaryCaseResponse getById(Long id) {
        return toResponse(findCase(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public List<DisciplinaryCaseResponse> getAll() {
        return caseRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public DisciplinaryCaseResponse update(Long id, UpdateDisciplinaryCaseRequest request) {
        DisciplinaryCase disciplinaryCase = findCase(id);
        requestMapper.map(request, disciplinaryCase);
        disciplinaryCase.setEmployee(findEmployee(request.employeeId()));
        return toResponse(caseRepository.save(disciplinaryCase));
    }

    @Override
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public void delete(Long id) {
        caseRepository.delete(findCase(id));
    }

    @Override
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public DisciplinaryActionResponse recordAction(Long caseId, CreateDisciplinaryActionRequest request) {
        DisciplinaryCase disciplinaryCase = findCase(caseId);
        Employee employee = disciplinaryCase.getEmployee();
        if (employee == null) {
            throw new DisciplinaryCaseHasNoEmployeeException("The disciplinary case has no employee");
        }

        ActionType currentAction = disciplinaryCase.getActionType();
        if (currentAction == null && request.actionType() != ActionType.QUERY ||
                currentAction != null && !currentAction.canEscalateTo(request.actionType())) {
            throw new InvalidRequestException("Disciplinary actions must escalate QUERY, WARNING, SUSPENSION, DISMISSAL in order");
        }

        disciplinaryCase.setActionType(request.actionType());
        disciplinaryCase.setIssuedDate(request.issuedDate());
        disciplinaryCase.setExpiryDate(request.expiryDate());

        if (request.actionType() == ActionType.QUERY) {
            disciplinaryCase.setStatus(DisciplinaryCaseStatus.UNDER_REVIEW);
        } else if (request.actionType() == ActionType.WARNING) {
            disciplinaryCase.setStatus(DisciplinaryCaseStatus.UNDER_REVIEW);
        } else if (request.actionType() == ActionType.SUSPENSION) {
            if (!employee.getStatus().canTransitionTo(EmployeeStatus.SUSPENDED)) {
                throw new InvalidRequestException("Employee cannot be suspended from status " + employee.getStatus());
            }
            employee.setStatus(EmployeeStatus.SUSPENDED);
            employeeRepository.save(employee);
            disciplinaryCase.setStatus(DisciplinaryCaseStatus.UNDER_REVIEW);
        } else if (request.actionType() == ActionType.DISMISSAL) {
            if (!employee.getStatus().canTransitionTo(EmployeeStatus.EXITED)) {
                throw new EmployeeHasExitedException("Employee has already exited");
            }
            employee.setStatus(EmployeeStatus.EXITED);
            employeeRepository.save(employee);
            disciplinaryCase.setStatus(DisciplinaryCaseStatus.CLOSED);
        }

        caseRepository.save(disciplinaryCase);
        return new DisciplinaryActionResponse(
                disciplinaryCase.getId(), disciplinaryCase.getActionType(),
                disciplinaryCase.getIssuedDate(), disciplinaryCase.getExpiryDate());
    }

    @Override
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public DisciplinaryCaseResponse changeStatus(Long caseId, DisciplinaryCaseStatus status) {
        DisciplinaryCase disciplinaryCase = findCase(caseId);
        if (!disciplinaryCase.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid disciplinary case status transition from " +
                    disciplinaryCase.getStatus() + " to " + status);
        }
        disciplinaryCase.setStatus(status);
        return toResponse(caseRepository.save(disciplinaryCase));
    }

    private DisciplinaryCase findCase(Long id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Disciplinary case not found: " + id));
    }

    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
    }

    private DisciplinaryCaseResponse toResponse(DisciplinaryCase disciplinaryCase) {
        return responseMapper.map(disciplinaryCase, DisciplinaryCaseResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public List<DisciplinaryCaseResponse> getAllByStatus(DisciplinaryCaseStatus value) {
        return caseRepository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('disciplinary:manage')")
    public List<DisciplinaryCaseResponse> getAllByActionType(ActionType value) {
        return caseRepository.findAllByActionType(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
