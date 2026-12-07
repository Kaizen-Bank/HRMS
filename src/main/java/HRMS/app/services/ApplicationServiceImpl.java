package HRMS.app.services;

import HRMS.app.data.Enum.ApplicationStatus;
import HRMS.app.data.models.Application;
import HRMS.app.data.models.Vacancy;
import HRMS.app.dtos.request.CreateApplicationRequest;
import HRMS.app.dtos.request.UpdateApplicationRequest;
import HRMS.app.dtos.response.ApplicationResponse;
import HRMS.app.exceptions.ApplicationNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.exceptions.InvalidRequestException;
import HRMS.app.exceptions.VacancyNotFoundException;
import HRMS.app.repository.ApplicationRepository;
import HRMS.app.repository.VacancyRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ApplicationServiceImpl implements ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final VacancyRepository vacancyRepository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ApplicationServiceImpl(
            ApplicationRepository applicationRepository,
            VacancyRepository vacancyRepository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.applicationRepository = applicationRepository;
        this.vacancyRepository = vacancyRepository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    public ApplicationResponse create(CreateApplicationRequest request) {
        Application application = requestMapper.map(request, Application.class);
        application.setVacancy(findVacancy(request.vacancyId()));
        application.setStatus(ApplicationStatus.SUBMITTED);
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public ApplicationResponse getById(Long id) {
        return toResponse(findApplication(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public List<ApplicationResponse> getAll() {
        return applicationRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public ApplicationResponse update(Long id, UpdateApplicationRequest request) {
        Application application = findApplication(id);
        requestMapper.map(request, application);
        application.setVacancy(findVacancy(request.vacancyId()));
        return toResponse(applicationRepository.save(application));
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public void delete(Long id) {
        applicationRepository.delete(findApplication(id));
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public ApplicationResponse changeStatus(Long id, ApplicationStatus status) {
        Application application = findApplication(id);
        if (!application.getStatus().canTransitionTo(status)) {
            throw new InvalidRequestException("Invalid application status transition from " +
                    application.getStatus() + " to " + status);
        }
        application.setStatus(status);
        return toResponse(applicationRepository.save(application));
    }

    private Application findApplication(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + id));
    }

    private Vacancy findVacancy(Long id) {
        return vacancyRepository.findById(id)
                .orElseThrow(() -> new VacancyNotFoundException("Vacancy not found: " + id));
    }

    private ApplicationResponse toResponse(Application application) {
        return responseMapper.map(application, ApplicationResponse.class);
    }
    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public List<ApplicationResponse> getAllByStatus(ApplicationStatus value) {
        return applicationRepository.findAllByStatus(value).stream()
                .map(this::toResponse)
                .toList();
    }
}
