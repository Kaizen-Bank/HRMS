package HRMS.app.services;

import HRMS.app.data.models.Benefit;
import HRMS.app.dtos.request.CreateBenefitRequest;
import HRMS.app.dtos.request.UpdateBenefitRequest;
import HRMS.app.dtos.response.BenefitResponse;
import HRMS.app.exceptions.BenefitNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.BenefitRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class BenefitServiceImpl implements BenefitService {

    private final BenefitRepository repository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public BenefitServiceImpl(
            BenefitRepository repository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.repository = repository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public BenefitResponse create(CreateBenefitRequest request) {
        Benefit benefit = requestMapper.map(request, Benefit.class);
        return toResponse(repository.save(benefit));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('benefit:manage')")
    public BenefitResponse getById(Long id) {
        return toResponse(findBenefit(id));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('benefit:manage')")
    public List<BenefitResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public BenefitResponse update(Long id, UpdateBenefitRequest request) {
        Benefit benefit = findBenefit(id);
        requestMapper.map(request, benefit);
        return toResponse(repository.save(benefit));
    }

    @Override
    @PreAuthorize("hasAuthority('benefit:manage')")
    public void delete(Long id) {
        repository.delete(findBenefit(id));
    }

    private Benefit findBenefit(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new BenefitNotFoundException("Benefit not found: " + id));
    }

    private BenefitResponse toResponse(Benefit benefit) {
        return responseMapper.map(benefit, BenefitResponse.class);
    }
}
