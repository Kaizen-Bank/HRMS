package HRMS.app.services;

import HRMS.app.dtos.request.RecordInterviewOutcomeRequest;
import HRMS.app.dtos.request.ScheduleInterviewRequest;
import HRMS.app.dtos.response.InterviewResponse;

import java.util.List;

public interface InterviewService {

    InterviewResponse schedule(Long applicationId, ScheduleInterviewRequest request);

    InterviewResponse recordOutcome(Long interviewId, RecordInterviewOutcomeRequest request);

    InterviewResponse getById(Long interviewId);

    List<InterviewResponse> getByApplication(Long applicationId);

    void delete(Long interviewId);
}
