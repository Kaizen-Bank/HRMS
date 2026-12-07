package HRMS.app.services;

import HRMS.app.data.models.Application;
import HRMS.app.data.models.Interview;
import HRMS.app.dtos.request.RecordInterviewOutcomeRequest;
import HRMS.app.dtos.request.ScheduleInterviewRequest;
import HRMS.app.dtos.response.InterviewResponse;
import HRMS.app.exceptions.ApplicationNotFoundException;
import HRMS.app.exceptions.InterviewNotFoundException;
import HRMS.app.exceptions.ResourceNotFoundException;
import HRMS.app.repository.ApplicationRepository;
import HRMS.app.repository.InterviewRepository;
import org.modelmapper.ModelMapper;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class InterviewServiceImpl implements InterviewService {

    private final InterviewRepository interviewRepository;
    private final ApplicationRepository applicationRepository;
    private final ModelMapper requestMapper;
    private final ModelMapper responseMapper;

    public InterviewServiceImpl(
            InterviewRepository interviewRepository,
            ApplicationRepository applicationRepository,
            @Qualifier("employeeRequestMapper") ModelMapper requestMapper,
            @Qualifier("employeeResponseMapper") ModelMapper responseMapper
    ) {
        this.interviewRepository = interviewRepository;
        this.applicationRepository = applicationRepository;
        this.requestMapper = requestMapper;
        this.responseMapper = responseMapper;
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public InterviewResponse schedule(Long applicationId, ScheduleInterviewRequest request) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new ApplicationNotFoundException("Application not found: " + applicationId));
        Interview interview = requestMapper.map(request, Interview.class);
        interview.setApplication(application);
        interview.setOutcome("PENDING");
        return toResponse(interviewRepository.save(interview));
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public InterviewResponse recordOutcome(Long interviewId, RecordInterviewOutcomeRequest request) {
        Interview interview = findInterview(interviewId);
        interview.setOutcome(request.outcome());
        interview.setScore(request.score());
        return toResponse(interviewRepository.save(interview));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public InterviewResponse getById(Long interviewId) {
        return toResponse(findInterview(interviewId));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('recruitment:read')")
    public List<InterviewResponse> getByApplication(Long applicationId) {
        if (!applicationRepository.existsById(applicationId)) {
            throw new ApplicationNotFoundException("Application not found: " + applicationId);
        }
        return interviewRepository.findAllByApplicationId(applicationId)
                .stream().map(this::toResponse).toList();
    }

    @Override
    @PreAuthorize("hasAuthority('recruitment:manage')")
    public void delete(Long interviewId) {
        interviewRepository.delete(findInterview(interviewId));
    }

    private Interview findInterview(Long id) {
        return interviewRepository.findById(id)
                .orElseThrow(() -> new InterviewNotFoundException("Interview not found: " + id));
    }

    private InterviewResponse toResponse(Interview interview) {
        return responseMapper.map(interview, InterviewResponse.class);
    }
}
