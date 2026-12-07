package HRMS.app.services;

import HRMS.app.data.models.KPI;
import HRMS.app.dtos.request.KPIRequest;
import HRMS.app.dtos.request.KPIRequest;
import HRMS.app.dtos.response.KPIResponse;
import HRMS.app.exceptions.KPINotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.KPIRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class KPIServiceImpl implements KPIService {

    private final KPIRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public KPIServiceImpl(
            KPIRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('kpi:manage:reports')")
    public KPIResponse create(KPIRequest request) {
        KPI kPI = requestMapper.map(request, KPI.class);
        return toResponse(repository.save(kPI));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('kpi:manage:reports')")
    public KPIResponse getById(Long id) {
        return toResponse(findKPI(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('kpi:manage:reports')")
    public List<KPIResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('kpi:manage:reports')")
    public KPIResponse update(Long id, KPIRequest request) {
        KPI kPI = findKPI(id);
        requestMapper.map(request, kPI);
        return toResponse(repository.save(kPI));
    }

    @Override
    @PreAuthorize("hasAuthority('kpi:manage:reports')")
    public void delete(Long id) {
        repository.delete(findKPI(id));
    }

    private KPI findKPI(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new KPINotFoundException("KPI not found: " + id));
    }

    private KPIResponse toResponse(KPI kPI) {
        return responseMapper.map(kPI, KPIResponse.class);
    }
}
