package HRMS.app.services;

import HRMS.app.data.models.TrainingRecord;
import HRMS.app.data.Enum.TrainingRecordStatus;
import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.response.TrainingRecordResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.TrainingRecordNotFoundException;
import HRMS.app.repository.TrainingRecordRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrainingRecordServiceImpl implements TrainingRecordService {

    private final TrainingRecordRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public TrainingRecordServiceImpl(
            TrainingRecordRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage') or (hasAuthority('training:request') and @employeeAccess.isCurrentEmployee(#request.employeeId()))")
    public TrainingRecordResponse create(TrainingRecordRequest request) {
        TrainingRecord trainingRecord = requestMapper.map(request, TrainingRecord.class);
        trainingRecord.setStatus(TrainingRecordStatus.REQUESTED);
        return toResponse(repository.save(trainingRecord));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('training:manage')")
    public TrainingRecordResponse getById(Long id) {
        return toResponse(findTrainingRecord(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('training:manage')")
    public List<TrainingRecordResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public TrainingRecordResponse update(Long id, TrainingRecordRequest request) {
        TrainingRecord trainingRecord = findTrainingRecord(id);
        requestMapper.map(request, trainingRecord);
        return toResponse(repository.save(trainingRecord));
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public void delete(Long id) {
        repository.delete(findTrainingRecord(id));
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public TrainingRecordResponse changeStatus(Long id, TrainingRecordStatus status) {
        TrainingRecord record = findTrainingRecord(id);
        if (!record.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid training status transition from " + record.getStatus() + " to " + status);
        }
        record.setStatus(status);
        return toResponse(repository.save(record));
    }

    private TrainingRecord findTrainingRecord(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TrainingRecordNotFoundException("TrainingRecord not found: " + id));
    }

    private TrainingRecordResponse toResponse(TrainingRecord trainingRecord) {
        return responseMapper.map(trainingRecord, TrainingRecordResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('training:manage')")
    public List<TrainingRecordResponse> getAllByStatus(TrainingRecordStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
