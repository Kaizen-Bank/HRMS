package HRMS.app.services;

import HRMS.app.data.Enum.MovementType;
import HRMS.app.data.models.MovementRecord;
import HRMS.app.dtos.request.CreateMovementRecordRequest;
import HRMS.app.dtos.request.UpdateMovementRecordRequest;
import HRMS.app.dtos.response.MovementRecordResponse;
import HRMS.app.exceptions.MovementRecordNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.MovementRecordRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class MovementRecordServiceImpl implements MovementRecordService {

    private final MovementRecordRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public MovementRecordServiceImpl(
            MovementRecordRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('movement:manage')")
    public MovementRecordResponse create(CreateMovementRecordRequest request) {
        if (!request.movementType().hasValidPositionReferences(request.fromPositionId(), request.toPositionId())) {
            throw new InvalidRequestException("Movement type requires valid source and target positions");
        }
        MovementRecord movementRecord = requestMapper.map(request, MovementRecord.class);
        movementRecord.setMovementType(request.movementType());
        return toResponse(repository.save(movementRecord));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('movement:manage')")
    public MovementRecordResponse getById(Long id) {
        return toResponse(findMovementRecord(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('movement:manage')")
    public List<MovementRecordResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('movement:manage')")
    public MovementRecordResponse update(Long id, UpdateMovementRecordRequest request) {
        if (!request.movementType().hasValidPositionReferences(request.fromPositionId(), request.toPositionId())) {
            throw new InvalidRequestException("Movement type requires valid source and target positions");
        }
        MovementRecord movementRecord = findMovementRecord(id);
        requestMapper.map(request, movementRecord);
        movementRecord.setMovementType(request.movementType());
        return toResponse(repository.save(movementRecord));
    }

    @Override
    @PreAuthorize("hasAuthority('movement:manage')")
    public void delete(Long id) {
        repository.delete(findMovementRecord(id));
    }

    private MovementRecord findMovementRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new MovementRecordNotFoundException("MovementRecord not found: " + id));
    }

    private MovementRecordResponse toResponse(MovementRecord movementRecord) {
        return responseMapper.map(movementRecord, MovementRecordResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('movement:manage')")
    public List<MovementRecordResponse> getAllByMovementType(MovementType value) {
        return repository.findAllByMovementType(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
