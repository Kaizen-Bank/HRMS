package HRMS.app.services;

import HRMS.app.data.models.ClearanceItem;
import HRMS.app.dtos.request.ClearanceItemRequest;
import HRMS.app.dtos.request.ClearanceItemRequest;
import HRMS.app.dtos.response.ClearanceItemResponse;
import HRMS.app.exceptions.ClearanceItemNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ClearanceItemRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClearanceItemServiceImpl implements ClearanceItemService {

    private final ClearanceItemRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public ClearanceItemServiceImpl(
            ClearanceItemRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process')")
    public ClearanceItemResponse create(ClearanceItemRequest request) {
        ClearanceItem clearanceItem = requestMapper.map(request, ClearanceItem.class);
        return toResponse(repository.save(clearanceItem));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('exit:process')")
    public ClearanceItemResponse getById(Long id) {
        return toResponse(findClearanceItem(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('exit:process')")
    public List<ClearanceItemResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process')")
    public ClearanceItemResponse update(Long id, ClearanceItemRequest request) {
        ClearanceItem clearanceItem = findClearanceItem(id);
        requestMapper.map(request, clearanceItem);
        return toResponse(repository.save(clearanceItem));
    }

    @Override
    @PreAuthorize("hasAuthority('exit:process')")
    public void delete(Long id) {
        repository.delete(findClearanceItem(id));
    }

    private ClearanceItem findClearanceItem(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ClearanceItemNotFoundException("ClearanceItem not found: " + id));
    }

    private ClearanceItemResponse toResponse(ClearanceItem clearanceItem) {
        return responseMapper.map(clearanceItem, ClearanceItemResponse.class);
    }
}
