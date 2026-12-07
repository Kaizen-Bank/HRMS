package HRMS.app.services;

import HRMS.app.dtos.request.NotificationRequest;
import HRMS.app.dtos.request.NotificationRequest;
import HRMS.app.dtos.response.NotificationResponse;

import java.util.List;

public interface NotificationService {
    NotificationResponse create(NotificationRequest request);
    NotificationResponse getById(Long id);
    List<NotificationResponse> getAll();
    NotificationResponse update(Long id, NotificationRequest request);
    void delete(Long id);
}
