package HRMS.app.services;

import HRMS.app.repository.InterviewRepository;
import HRMS.app.repository.ApplicationRepository;
import HRMS.app.config.ModelMapperConfig;
import HRMS.app.exceptions.ResourceNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;


@ExtendWith(MockitoExtension.class)
class InterviewServiceTest {

    @Mock
    private InterviewRepository interviewRepository;

    @Mock
    private ApplicationRepository applicationRepository;

    private InterviewServiceImpl service;

    @BeforeEach
    void setUp() {
        ModelMapperConfig config = new ModelMapperConfig();
        service = new InterviewServiceImpl(
                interviewRepository,
                applicationRepository,
                config.employeeRequestMapper(),
                config.employeeResponseMapper()
        );
    }

    @Test
    void getByIdThrowsWhenInterviewDoesNotExist() {
        when(interviewRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(HRMS.app.exceptions.InterviewNotFoundException.class, () -> service.getById(999L));

        verify(interviewRepository).findById(999L);
    }
}
