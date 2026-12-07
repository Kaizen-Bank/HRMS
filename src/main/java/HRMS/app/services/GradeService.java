package HRMS.app.services;

import HRMS.app.dtos.request.CreateGradeRequest;
import HRMS.app.dtos.request.UpdateGradeRequest;
import HRMS.app.dtos.response.GradeResponse;

import java.util.List;

public interface GradeService {
    GradeResponse create(CreateGradeRequest request);
    GradeResponse getById(Long id);
    List<GradeResponse> getAll();
    GradeResponse update(Long id, UpdateGradeRequest request);
    void delete(Long id);
}
