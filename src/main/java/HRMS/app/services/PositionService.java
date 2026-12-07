package HRMS.app.services;

import HRMS.app.dtos.request.CreatePositionRequest;
import HRMS.app.dtos.request.UpdatePositionRequest;
import HRMS.app.dtos.response.PositionResponse;

import java.util.List;

public interface PositionService {
    PositionResponse create(CreatePositionRequest request);
    PositionResponse getById(Long id);
    List<PositionResponse> getAll();
    PositionResponse update(Long id, UpdatePositionRequest request);
    void delete(Long id);
}
