package HRMS.app.services;

import HRMS.app.dtos.request.ClearanceItemRequest;
import HRMS.app.dtos.request.ClearanceItemRequest;
import HRMS.app.dtos.response.ClearanceItemResponse;

import java.util.List;

public interface ClearanceItemService {

    ClearanceItemResponse create(ClearanceItemRequest request);

    ClearanceItemResponse getById(Long id);

    List<ClearanceItemResponse> getAll();

    ClearanceItemResponse update(Long id, ClearanceItemRequest request);

    void delete(Long id);
}
