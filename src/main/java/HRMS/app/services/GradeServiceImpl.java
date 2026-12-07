package HRMS.app.services;

import HRMS.app.data.models.Grade;
import HRMS.app.dtos.request.CreateGradeRequest;
import HRMS.app.dtos.request.UpdateGradeRequest;
import HRMS.app.dtos.response.GradeResponse;
import HRMS.app.exceptions.GradeNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.GradeRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GradeServiceImpl implements GradeService {

    private final GradeRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public GradeServiceImpl(
            GradeRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public GradeResponse create(CreateGradeRequest request) {
        Grade grade = requestMapper.map(request, Grade.class);
        return toResponse(repository.save(grade));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public GradeResponse getById(Long id) {
        return toResponse(findGrade(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('organization:manage')")
    public List<GradeResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public GradeResponse update(Long id, UpdateGradeRequest request) {
        Grade grade = findGrade(id);
        requestMapper.map(request, grade);
        return toResponse(repository.save(grade));
    }

    @Override
    @PreAuthorize("hasAuthority('organization:manage')")
    public void delete(Long id) {
        repository.delete(findGrade(id));
    }

    private Grade findGrade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new GradeNotFoundException("Grade not found: " + id));
    }

    private GradeResponse toResponse(Grade grade) {
        return responseMapper.map(grade, GradeResponse.class);
    }
}
