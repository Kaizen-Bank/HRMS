package HRMS.app.services;

import HRMS.app.data.models.Vacancy;
import HRMS.app.data.Enum.VacancyStatus;
import HRMS.app.dtos.request.CreateVacancyRequest;
import HRMS.app.dtos.request.UpdateVacancyRequest;
import HRMS.app.dtos.response.VacancyResponse;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.repository.VacancyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class VacancyServiceImpl implements VacancyService {
    private final VacancyRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public VacancyServiceImpl(
            VacancyRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public VacancyResponse create(CreateVacancyRequest request) {
        Vacancy vacancy = requestMapper.map(request, Vacancy.class);
        vacancy.setStatus(VacancyStatus.OPEN);
        vacancy.setOpeningDate(java.time.LocalDate.now());
        return toResponse(repository.save(vacancy));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public VacancyResponse getById(Long id) {
        return toResponse(findVacancy(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public List<VacancyResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public VacancyResponse update(Long id, UpdateVacancyRequest request) {
        Vacancy vacancy = findVacancy(id);
        requestMapper.map(request, vacancy);
        return toResponse(repository.save(vacancy));
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public void delete(Long id) { repository.delete(findVacancy(id)); }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public VacancyResponse changeStatus(Long id, VacancyStatus status) {
        Vacancy vacancy = findVacancy(id);
        if (!vacancy.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid vacancy status transition from " + vacancy.getStatus() + " to " + status);
        }
        vacancy.setStatus(status);
        return toResponse(repository.save(vacancy));
    }

    private Vacancy findVacancy(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Vacancy not found: " + id));
    }

    private VacancyResponse toResponse(Vacancy vacancy) {
        return responseMapper.map(vacancy, VacancyResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public List<VacancyResponse> getAllByStatus(VacancyStatus value) {
        return repository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
