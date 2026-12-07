package HRMS.app.services;

import HRMS.app.dtos.request.CreateNotificationTemplateRequest;
import HRMS.app.dtos.request.UpdateNotificationTemplateRequest;
import HRMS.app.dtos.response.NotificationTemplateResponse;

import java.util.List;

public interface NotificationTemplateService {
    NotificationTemplateResponse create(CreateNotificationTemplateRequest request);
    NotificationTemplateResponse getById(Long id);
    List<NotificationTemplateResponse> getAll();
    NotificationTemplateResponse update(Long id, UpdateNotificationTemplateRequest request);
    void delete(Long id);
}
