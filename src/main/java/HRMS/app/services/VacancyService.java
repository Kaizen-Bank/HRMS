package HRMS.app.services;

import HRMS.app.data.Enum.VacancyStatus;
import HRMS.app.dtos.request.CreateVacancyRequest;
import HRMS.app.dtos.request.UpdateVacancyRequest;
import HRMS.app.dtos.response.VacancyResponse;

import java.util.List;

public interface VacancyService {
    VacancyResponse create(CreateVacancyRequest request);
    VacancyResponse getById(Long id);
    List<VacancyResponse> getAll();
    VacancyResponse update(Long id, UpdateVacancyRequest request);
    void delete(Long id);

    List<VacancyResponse> getAllByStatus(VacancyStatus value);

    VacancyResponse changeStatus(Long id, VacancyStatus status);
}
