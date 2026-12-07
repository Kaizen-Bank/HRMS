package HRMS.app.services;

import HRMS.app.data.Enum.EmploymentType;
import HRMS.app.data.models.EmployeeRecord;
import HRMS.app.dtos.request.CreateEmployeeRecordRequest;
import HRMS.app.dtos.request.UpdateEmployeeRecordRequest;
import HRMS.app.dtos.response.EmployeeRecordResponse;
import HRMS.app.exceptions.EmployeeRecordNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.EmployeeRecordRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class EmployeeRecordServiceImpl implements EmployeeRecordService {

    private final EmployeeRecordRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public EmployeeRecordServiceImpl(
            EmployeeRecordRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public EmployeeRecordResponse create(CreateEmployeeRecordRequest request) {
        if (!request.employmentType().isValidPeriod(request.startDate(), request.endDate())) {
            throw new InvalidRequestException("Employment type requires a valid employment period");
        }
        EmployeeRecord employeeRecord = requestMapper.map(request, EmployeeRecord.class);
        employeeRecord.setEmploymentType(request.employmentType());
        return toResponse(repository.save(employeeRecord));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public EmployeeRecordResponse getById(Long id) {
        return toResponse(findEmployeeRecord(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public List<EmployeeRecordResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public EmployeeRecordResponse update(Long id, UpdateEmployeeRecordRequest request) {
        if (!request.employmentType().isValidPeriod(request.startDate(), request.endDate())) {
            throw new InvalidRequestException("Employment type requires a valid employment period");
        }
        EmployeeRecord employeeRecord = findEmployeeRecord(id);
        requestMapper.map(request, employeeRecord);
        employeeRecord.setEmploymentType(request.employmentType());
        return toResponse(repository.save(employeeRecord));
    }

    @Override
    @PreAuthorize("hasAuthority('employee:manage')")
    public void delete(Long id) {
        repository.delete(findEmployeeRecord(id));
    }

    private EmployeeRecord findEmployeeRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EmployeeRecordNotFoundException("EmployeeRecord not found: " + id));
    }

    private EmployeeRecordResponse toResponse(EmployeeRecord employeeRecord) {
        return responseMapper.map(employeeRecord, EmployeeRecordResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('employee:read:all')")
    public List<EmployeeRecordResponse> getAllByEmploymentType(EmploymentType value) {
        return repository.findAllByEmploymentType(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
