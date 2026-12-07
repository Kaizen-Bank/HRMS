package HRMS.app.services;

import HRMS.app.data.models.TrainingProgramme;
import HRMS.app.dtos.request.CreateTrainingProgrammeRequest;
import HRMS.app.dtos.request.UpdateTrainingProgrammeRequest;
import HRMS.app.dtos.response.TrainingProgrammeResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.TrainingProgramNotFoundException;
import HRMS.app.repository.TrainingProgrammeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TrainingProgrammeServiceImpl implements TrainingProgrammeService {

    private final TrainingProgrammeRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public TrainingProgrammeServiceImpl(
            TrainingProgrammeRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public TrainingProgrammeResponse create(CreateTrainingProgrammeRequest request) {
        TrainingProgramme trainingProgramme = requestMapper.map(request, TrainingProgramme.class);
        return toResponse(repository.save(trainingProgramme));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('training:read')")
    public TrainingProgrammeResponse getById(Long id) {
        return toResponse(findTrainingProgramme(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('training:read')")
    public List<TrainingProgrammeResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public TrainingProgrammeResponse update(Long id, UpdateTrainingProgrammeRequest request) {
        TrainingProgramme trainingProgramme = findTrainingProgramme(id);
        requestMapper.map(request, trainingProgramme);
        return toResponse(repository.save(trainingProgramme));
    }

    @Override
    @PreAuthorize("hasAuthority('training:manage')")
    public void delete(Long id) {
        repository.delete(findTrainingProgramme(id));
    }

    private TrainingProgramme findTrainingProgramme(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new TrainingProgramNotFoundException("TrainingProgramme not found: " + id));
    }

    private TrainingProgrammeResponse toResponse(TrainingProgramme trainingProgramme) {
        return responseMapper.map(trainingProgramme, TrainingProgrammeResponse.class);
    }
}
