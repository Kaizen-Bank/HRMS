package HRMS.app.services;

import HRMS.app.data.Enum.ActionType;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import HRMS.app.dtos.request.CreateDisciplinaryCaseRequest;
import HRMS.app.dtos.request.CreateDisciplinaryActionRequest;
import HRMS.app.dtos.request.UpdateDisciplinaryCaseRequest;
import HRMS.app.dtos.response.DisciplinaryCaseResponse;
import HRMS.app.dtos.response.DisciplinaryActionResponse;

import java.util.List;

public interface DisciplinaryCaseService {

    DisciplinaryCaseResponse create(CreateDisciplinaryCaseRequest request);

    DisciplinaryCaseResponse getById(Long id);

    List<DisciplinaryCaseResponse> getAll();

    DisciplinaryCaseResponse update(Long id, UpdateDisciplinaryCaseRequest request);

    void delete(Long id);

    DisciplinaryActionResponse recordAction(Long caseId, CreateDisciplinaryActionRequest request);

    DisciplinaryCaseResponse changeStatus(Long caseId, DisciplinaryCaseStatus status);

    List<DisciplinaryCaseResponse> getAllByStatus(DisciplinaryCaseStatus value);

    List<DisciplinaryCaseResponse> getAllByActionType(ActionType value);
}
