package HRMS.app.services;

import HRMS.app.data.models.Position;
import HRMS.app.dtos.request.CreatePositionRequest;
import HRMS.app.dtos.request.UpdatePositionRequest;
import HRMS.app.dtos.response.PositionResponse;
import HRMS.app.exceptions.PositionNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.PositionRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class PositionServiceImpl implements PositionService {
    private final PositionRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public PositionServiceImpl(
            PositionRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public PositionResponse create(CreatePositionRequest request) {
        Position position = requestMapper.map(request, Position.class);
        return toResponse(repository.save(position));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public PositionResponse getById(Long id) {
        return toResponse(findPosition(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public List<PositionResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public PositionResponse update(Long id, UpdatePositionRequest request) {
        Position position = findPosition(id);
        requestMapper.map(request, position);
        return toResponse(repository.save(position));
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public void delete(Long id) { repository.delete(findPosition(id)); }

    private Position findPosition(Long id) {
        return repository.findById(id).orElseThrow(() -> new PositionNotFoundException("Position not found: " + id));
    }

    private PositionResponse toResponse(Position position) {
        return responseMapper.map(position, PositionResponse.class);
    }
}
