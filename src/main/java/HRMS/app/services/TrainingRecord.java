package HRMS.app.services;

import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.request.TrainingRecordRequest;
import HRMS.app.dtos.response.TrainingRecordResponse;

import java.util.List;

public interface TrainingRecord {

    TrainingRecordResponse create(TrainingRecordRequest request);

    TrainingRecordResponse getById(Long id);

    List<TrainingRecordResponse> getAll();

    TrainingRecordResponse update(Long id, TrainingRecordRequest request);

    void delete(Long id);
}
