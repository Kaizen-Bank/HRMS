package HRMS.app.services;

import HRMS.app.data.models.NotificationTemplate;
import HRMS.app.dtos.request.CreateNotificationTemplateRequest;
import HRMS.app.dtos.request.UpdateNotificationTemplateRequest;
import HRMS.app.dtos.response.NotificationTemplateResponse;
import HRMS.app.exceptions.NotificationTemplateNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.NotificationTemplateRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationTemplateServiceImpl implements NotificationTemplateService {

    private final NotificationTemplateRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public NotificationTemplateServiceImpl(
            NotificationTemplateRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationTemplateResponse create(CreateNotificationTemplateRequest request) {
        NotificationTemplate notificationTemplate = requestMapper.map(request, NotificationTemplate.class);
        return toResponse(repository.save(notificationTemplate));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationTemplateResponse getById(Long id) {
        return toResponse(findNotificationTemplate(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public List<NotificationTemplateResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationTemplateResponse update(Long id, UpdateNotificationTemplateRequest request) {
        NotificationTemplate notificationTemplate = findNotificationTemplate(id);
        requestMapper.map(request, notificationTemplate);
        return toResponse(repository.save(notificationTemplate));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        repository.delete(findNotificationTemplate(id));
    }

    private NotificationTemplate findNotificationTemplate(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotificationTemplateNotFoundException("NotificationTemplate not found: " + id));
    }

    private NotificationTemplateResponse toResponse(NotificationTemplate notificationTemplate) {
        return responseMapper.map(notificationTemplate, NotificationTemplateResponse.class);
    }
}
