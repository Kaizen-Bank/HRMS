package HRMS.app.data.Enum;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

/** Exhaustive parameterized behavior checks: EnumSource fails to silently omit a newly added value. */
class EnumBehaviorTest {
    @ParameterizedTest @EnumSource(EmployeeStatus.class)
    void employeeStatusTransitions(EmployeeStatus value) {
        EmployeeStatus next = switch (value) { case ACTIVE -> EmployeeStatus.ON_LEAVE; case ON_LEAVE -> EmployeeStatus.ACTIVE; case SUSPENDED -> EmployeeStatus.EXITED; case EXITED -> EmployeeStatus.ACTIVE; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value != EmployeeStatus.EXITED);
    }
    @ParameterizedTest @EnumSource(EmploymentType.class)
    void employmentTypesValidatePeriods(EmploymentType value) {
        assertThat(value.isValidPeriod(LocalDate.now(), value == EmploymentType.PERMANENT ? null : LocalDate.now().plusDays(1))).isTrue();
        assertThat(value.isValidPeriod(LocalDate.now(), null)).isEqualTo(value == EmploymentType.PERMANENT);
    }
    @ParameterizedTest @EnumSource(DocumentType.class)
    void documentTypesValidateFileExtensions(DocumentType value) {
        assertThat(value.acceptsFileName("file.pdf")).isTrue();
        assertThat(value.acceptsFileName("file.exe")).isFalse();
    }
    @ParameterizedTest @EnumSource(LeaveStatus.class)
    void leaveStatusCanOnlyLeavePending(LeaveStatus value) {
        assertThat(value.canTransitionTo(LeaveStatus.APPROVED)).isEqualTo(value == LeaveStatus.PENDING);
    }
    @ParameterizedTest @EnumSource(AttendanceStatus.class)
    void attendanceClassifiesEveryStatus(AttendanceStatus value) {
        AttendanceStatus actual = switch (value) { case PRESENT -> AttendanceStatus.fromClockIn(LocalTime.of(9,0), LocalTime.of(9,0), false); case LATE -> AttendanceStatus.fromClockIn(LocalTime.of(9,1), LocalTime.of(9,0), false); case ABSENT -> AttendanceStatus.fromClockIn(null, LocalTime.of(9,0), false); case ON_LEAVE -> AttendanceStatus.fromClockIn(null, LocalTime.of(9,0), true); };
        assertThat(actual).isEqualTo(value);
    }
    @ParameterizedTest @EnumSource(MovementType.class)
    void movementTypesEnforcePositionReferences(MovementType value) {
        assertThat(value.changesPosition()).isEqualTo(value != MovementType.SALARY_CHANGE);
        assertThat(value.hasValidPositionReferences(value.changesPosition() ? 1L : null, value.changesPosition() ? 2L : null)).isTrue();
    }
    @ParameterizedTest @EnumSource(ApplicationStatus.class)
    void applicationStatusesRejectOrAdvanceInOrder(ApplicationStatus value) {
        ApplicationStatus next = switch (value) { case SUBMITTED -> ApplicationStatus.SHORTLISTED; case SHORTLISTED -> ApplicationStatus.INTERVIEWED; case INTERVIEWED -> ApplicationStatus.OFFERED; case OFFERED, REJECTED -> ApplicationStatus.REJECTED; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value != ApplicationStatus.REJECTED);
    }
    @ParameterizedTest @EnumSource(ExitType.class)
    void exitTypesDetermineEffectiveDate(ExitType value) {
        assertThat(value.isEffectiveOn(LocalDate.now().plusDays(1), LocalDate.now())).isEqualTo(value == ExitType.TERMINATION);
    }
    @ParameterizedTest @EnumSource(CalcType.class)
    void calculationTypesCalculateAmounts(CalcType value) {
        BigDecimal actual = value.calculate(new BigDecimal("20"), new BigDecimal("100"));
        assertThat(actual).isEqualByComparingTo(value == CalcType.FIXED ? "20" : "20.00");
    }
    @ParameterizedTest @EnumSource(LineType.class)
    void lineTypesApplySign(LineType value) {
        assertThat(value.signedAmount(new BigDecimal("12"))).isEqualByComparingTo(value == LineType.EARNING ? "12" : "-12");
    }
    @ParameterizedTest @EnumSource(PayrollStatus.class)
    void payrollTransitionsFollowApprovalFlow(PayrollStatus value) {
        PayrollStatus next = switch (value) { case DRAFT -> PayrollStatus.PENDING_APPROVAL; case PENDING_APPROVAL -> PayrollStatus.APPROVED; case APPROVED -> PayrollStatus.LOCKED; case LOCKED, REVERSED -> PayrollStatus.REVERSED; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value == PayrollStatus.DRAFT || value == PayrollStatus.PENDING_APPROVAL || value == PayrollStatus.APPROVED || value == PayrollStatus.LOCKED);
    }
    @ParameterizedTest @EnumSource(AdjustmentType.class)
    void adjustmentTypesApplyToPayroll(AdjustmentType value) {
        BigDecimal actual = value.apply(new BigDecimal("100"), new BigDecimal("25"));
        assertThat(actual).isEqualByComparingTo(value == AdjustmentType.CORRECTION ? "25" : "125");
    }
    @ParameterizedTest @EnumSource(LoanStatus.class)
    void loanTransitionsFollowRepaymentFlow(LoanStatus value) {
        LoanStatus next = switch (value) { case REQUESTED -> LoanStatus.APPROVED; case APPROVED -> LoanStatus.ACTIVE; case ACTIVE -> LoanStatus.CLEARED; case CLEARED, REJECTED -> LoanStatus.REJECTED; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value == LoanStatus.REQUESTED || value == LoanStatus.APPROVED || value == LoanStatus.ACTIVE);
    }
    @ParameterizedTest @EnumSource(ActionType.class)
    void disciplinaryActionsEscalateOneLevel(ActionType value) {
        assertThat(value.canEscalateTo(value.ordinal() < ActionType.values().length - 1 ? ActionType.values()[value.ordinal() + 1] : value)).isEqualTo(value != ActionType.DISMISSAL);
    }
    @ParameterizedTest @EnumSource(ApprovalStatus.class)
    void approvalTransitionsAreControlled(ApprovalStatus value) {
        assertThat(value.canTransitionTo(ApprovalStatus.APPROVED)).isEqualTo(value == ApprovalStatus.PENDING || value == ApprovalStatus.ESCALATED);
    }
    @ParameterizedTest @EnumSource(AppraisalStatus.class)
    void appraisalTransitionsAreOrdered(AppraisalStatus value) {
        AppraisalStatus next = switch (value) { case DRAFT -> AppraisalStatus.SUBMITTED; case SUBMITTED -> AppraisalStatus.IN_REVIEW; case IN_REVIEW -> AppraisalStatus.COMPLETED; case COMPLETED -> AppraisalStatus.DRAFT; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value != AppraisalStatus.COMPLETED);
    }
    @ParameterizedTest @EnumSource(EmployeeBenefitStatus.class)
    void benefitTransitionsAreControlled(EmployeeBenefitStatus value) {
        EmployeeBenefitStatus next = value == EmployeeBenefitStatus.ENDED ? EmployeeBenefitStatus.ACTIVE : EmployeeBenefitStatus.ENDED;
        assertThat(value.canTransitionTo(next)).isEqualTo(value != EmployeeBenefitStatus.ENDED);
    }
    @ParameterizedTest @EnumSource(DisciplinaryCaseStatus.class)
    void disciplinaryCaseTransitionsAreControlled(DisciplinaryCaseStatus value) {
        DisciplinaryCaseStatus next = switch (value) { case OPEN -> DisciplinaryCaseStatus.UNDER_REVIEW; case UNDER_REVIEW -> DisciplinaryCaseStatus.RESOLVED; case RESOLVED -> DisciplinaryCaseStatus.CLOSED; case CLOSED -> DisciplinaryCaseStatus.OPEN; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value != DisciplinaryCaseStatus.CLOSED);
    }
    @ParameterizedTest @EnumSource(TrainingRecordStatus.class)
    void trainingTransitionsAreControlled(TrainingRecordStatus value) {
        TrainingRecordStatus next = switch (value) { case REQUESTED -> TrainingRecordStatus.ENROLLED; case ENROLLED -> TrainingRecordStatus.IN_PROGRESS; case IN_PROGRESS -> TrainingRecordStatus.COMPLETED; case COMPLETED, CANCELLED -> TrainingRecordStatus.CANCELLED; };
        assertThat(value.canTransitionTo(next)).isEqualTo(value != TrainingRecordStatus.COMPLETED && value != TrainingRecordStatus.CANCELLED);
    }
    @ParameterizedTest @EnumSource(VacancyStatus.class)
    void vacancyTransitionsAreControlled(VacancyStatus value) {
        VacancyStatus next = value == VacancyStatus.OPEN ? VacancyStatus.ON_HOLD : value == VacancyStatus.ON_HOLD ? VacancyStatus.CLOSED : VacancyStatus.OPEN;
        assertThat(value.canTransitionTo(next)).isEqualTo(value != VacancyStatus.CLOSED);
    }
}
