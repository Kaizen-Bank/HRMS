package HRMS.app.services;

import HRMS.app.data.Enum.ExitType;
import HRMS.app.data.models.ExistRequest;
import HRMS.app.data.Enum.ApprovalStatus;
import HRMS.app.dtos.request.CreateExitRequestRequest;
import HRMS.app.dtos.request.UpdateExitRequestRequest;
import HRMS.app.dtos.response.ExitRequestResponse;
import HRMS.app.exceptions.ExistRequestNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ExistRequestRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ExitRequestServiceImpl implements ExitRequestService {

    private final ExistRequestRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ExitRequestServiceImpl(
            ExistRequestRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process') or (hasAuthority('exit:request') and @employeeAccess.isCurrentEmployee(#request.employeeId()))")
    public ExitRequestResponse create(CreateExitRequestRequest request) {
        ExistRequest existRequest = requestMapper.map(request, ExistRequest.class);
        existRequest.setExitType(request.exitType());
        existRequest.setStatus(ApprovalStatus.PENDING);
        return toResponse(repository.save(existRequest));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('exit:process')")
    public ExitRequestResponse getById(Long id) {
        return toResponse(findExistRequest(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('exit:process')")
    public List<ExitRequestResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process')")
    public ExitRequestResponse update(Long id, UpdateExitRequestRequest request) {
        ExistRequest existRequest = findExistRequest(id);
        requestMapper.map(request, existRequest);
        existRequest.setExitType(request.exitType());
        return toResponse(repository.save(existRequest));
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process')")
    public void delete(Long id) {
        repository.delete(findExistRequest(id));
    }

    private ExistRequest findExistRequest(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ExistRequestNotFoundException("ExistRequest not found: " + id));
    }

    private ExitRequestResponse toResponse(ExistRequest existRequest) {
        return responseMapper.map(existRequest, ExitRequestResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('exit:process')")
    public List<ExitRequestResponse> getAllByExitType(ExitType value) {
        return repository.findAllByExitType(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
