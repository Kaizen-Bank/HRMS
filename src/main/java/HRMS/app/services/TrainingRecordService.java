package HRMS.app.services;

import HRMS.app.data.Enum.TrainingRecordStatus;
import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.response.TrainingRecordResponse;

import java.util.List;

public interface TrainingRecordService {
    TrainingRecordResponse create(TrainingRecordRequest request);
    TrainingRecordResponse getById(Long id);
    List<TrainingRecordResponse> getAll();
    TrainingRecordResponse update(Long id, TrainingRecordRequest request);
    void delete(Long id);

    List<TrainingRecordResponse> getAllByStatus(TrainingRecordStatus value);

    TrainingRecordResponse changeStatus(Long id, TrainingRecordStatus status);
}
