package HRMS.app.services;

import HRMS.app.dtos.request.KPIRequest;
import HRMS.app.dtos.request.KPIRequest;
import HRMS.app.dtos.response.KPIResponse;

import java.util.List;

public interface KPIService {
    KPIResponse create(KPIRequest request);
    KPIResponse getById(Long id);
    List<KPIResponse> getAll();
    KPIResponse update(Long id, KPIRequest request);
    void delete(Long id);
}
