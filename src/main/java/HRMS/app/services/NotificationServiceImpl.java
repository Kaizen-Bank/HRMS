package HRMS.app.services;

import HRMS.app.data.models.Notification;
import HRMS.app.dtos.request.NotificationRequest;
import HRMS.app.dtos.request.NotificationRequest;
import HRMS.app.dtos.response.NotificationResponse;
import HRMS.app.exceptions.NotificationNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.NotificationRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public NotificationServiceImpl(
            NotificationRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationResponse create(NotificationRequest request) {
        Notification notification = requestMapper.map(request, Notification.class);
        return toResponse(repository.save(notification));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationResponse getById(Long id) {
        return toResponse(findNotification(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('security:manage')")
    public List<NotificationResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public NotificationResponse update(Long id, NotificationRequest request) {
        Notification notification = findNotification(id);
        requestMapper.map(request, notification);
        return toResponse(repository.save(notification));
    }

    @Override
    @PreAuthorize("hasAuthority('security:manage')")
    public void delete(Long id) {
        repository.delete(findNotification(id));
    }

    private Notification findNotification(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NotificationNotFoundException("Notification not found: " + id));
    }

    private NotificationResponse toResponse(Notification notification) {
        return responseMapper.map(notification, NotificationResponse.class);
    }
}
