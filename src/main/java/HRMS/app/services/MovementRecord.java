package HRMS.app.services;

import HRMS.app.dtos.request.CreateMovementRecordRequest;
import HRMS.app.dtos.request.UpdateMovementRecordRequest;
import HRMS.app.dtos.response.MovementRecordResponse;

import java.util.List;

public interface MovementRecord {

    MovementRecordResponse create(CreateMovementRecordRequest request);

    MovementRecordResponse getById(Long id);

    List<MovementRecordResponse> getAll();

    MovementRecordResponse update(Long id, UpdateMovementRecordRequest request);

    void delete(Long id);
}
