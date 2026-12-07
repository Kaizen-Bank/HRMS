package HRMS.app.services;

import HRMS.app.data.Enum.ExitType;
import HRMS.app.dtos.request.CreateExitRequestRequest;
import HRMS.app.dtos.request.UpdateExitRequestRequest;
import HRMS.app.dtos.response.ExitRequestResponse;

import java.util.List;

public interface ExitRequestService {
    ExitRequestResponse create(CreateExitRequestRequest request);
    ExitRequestResponse getById(Long id);
    List<ExitRequestResponse> getAll();
    ExitRequestResponse update(Long id, UpdateExitRequestRequest request);
    void delete(Long id);

    List<ExitRequestResponse> getAllByExitType(ExitType value);
}
