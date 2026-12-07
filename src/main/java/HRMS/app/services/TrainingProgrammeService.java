package HRMS.app.services;

import HRMS.app.dtos.request.CreateTrainingProgrammeRequest;
import HRMS.app.dtos.request.UpdateTrainingProgrammeRequest;
import HRMS.app.dtos.response.TrainingProgrammeResponse;

import java.util.List;

public interface TrainingProgrammeService {
    TrainingProgrammeResponse create(CreateTrainingProgrammeRequest request);
    TrainingProgrammeResponse getById(Long id);
    List<TrainingProgrammeResponse> getAll();
    TrainingProgrammeResponse update(Long id, UpdateTrainingProgrammeRequest request);
    void delete(Long id);
}
