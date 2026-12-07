package HRMS.app.services;

import HRMS.app.data.Enum.ApplicationStatus;
import HRMS.app.dtos.request.CreateApplicationRequest;
import HRMS.app.dtos.request.UpdateApplicationRequest;
import HRMS.app.dtos.response.ApplicationResponse;

import java.util.List;

public interface ApplicationService {

    ApplicationResponse create(CreateApplicationRequest request);

    ApplicationResponse getById(Long id);

    List<ApplicationResponse> getAll();

    ApplicationResponse update(Long id, UpdateApplicationRequest request);

    void delete(Long id);

    List<ApplicationResponse> getAllByStatus(ApplicationStatus value);

    ApplicationResponse changeStatus(Long id, ApplicationStatus status);
}
