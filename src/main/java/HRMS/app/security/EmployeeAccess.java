package HRMS.app.security;

import HRMS.app.data.models.Employee;
import HRMS.app.data.models.User;
import HRMS.app.repository.EmployeeRepository;
import HRMS.app.repository.LeaveRequestRepository;
import HRMS.app.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component("employeeAccess")
public class EmployeeAccess {

    private final UserRepository userRepository;
    private final EmployeeRepository employeeRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    public EmployeeAccess(UserRepository userRepository, EmployeeRepository employeeRepository,
                          LeaveRequestRepository leaveRequestRepository) {
        this.userRepository = userRepository;
        this.employeeRepository = employeeRepository;
        this.leaveRequestRepository = leaveRequestRepository;
    }

    public boolean isCurrentEmployee(Long employeeId) {
        Long currentEmployeeId = currentEmployeeId();
        return currentEmployeeId != null && currentEmployeeId.equals(employeeId);
    }

    public boolean managesEmployee(Long employeeId) {
        Long currentEmployeeId = currentEmployeeId();
        if (currentEmployeeId == null || employeeId == null) {
            return false;
        }
        return employeeRepository.findById(employeeId)
                .map(Employee::getSupervisor)
                .map(Employee::getId)
                .filter(currentEmployeeId::equals)
                .isPresent();
    }

    public boolean managesLeaveRequest(Long leaveRequestId) {
        if (leaveRequestId == null) {
            return false;
        }
        return leaveRequestRepository.findById(leaveRequestId)
                .map(leaveRequest -> managesEmployee(leaveRequest.getEmployeeId()))
                .orElse(false);
    }

    private Long currentEmployeeId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getName())) {
            return null;
        }
        return userRepository.findByUsername(authentication.getName())
                .map(User::getEmployeeId)
                .orElse(null);
    }
}
