package HRMS.app.config;

import java.util.Map;
import java.util.Set;

/** The initial access matrix for the HRMS roles. Permission codes are also Spring authorities. */
public final class RolePermissionCatalog {

    private RolePermissionCatalog() {}

    public static final String APPLICANT = "APPLICANT";
    public static final String EMPLOYEE = "EMPLOYEE";
    public static final String LINE_MANAGER = "LINE_MANAGER";
    public static final String HR_OFFICER = "HR_OFFICER";
    public static final String PAYROLL_OFFICER = "PAYROLL_OFFICER";
    public static final String FINANCE = "FINANCE";
    public static final String SYSTEM_ADMIN = "SYSTEM_ADMIN";
    public static final String AUDITOR = "AUDITOR";

    public static final Map<String, String> PERMISSIONS = Map.ofEntries(
            Map.entry("application:submit", "Submit a job application"),
            Map.entry("employee:self:read", "View own employee profile"),
            Map.entry("leave:apply", "Apply for leave"),
            Map.entry("attendance:clock", "Clock in and out"),
            Map.entry("exit:request", "Submit own resignation"),
            Map.entry("payslip:self:read", "View own payslips"),
            Map.entry("loan:request", "Request a staff loan"),
            Map.entry("appraisal:self:submit", "Submit own self-appraisal"),
            Map.entry("training:request", "Request training"),
            Map.entry("query:respond", "Respond to a staff query"),
            Map.entry("leave:approve:reports", "Approve or reject leave for direct reports"),
            Map.entry("kpi:manage:reports", "Set KPIs for direct reports"),
            Map.entry("appraisal:manage:reports", "Appraise direct reports"),
            Map.entry("query:raise:reports", "Raise a query for a direct report"),
            Map.entry("employee:manage", "Manage employee profiles and onboarding"),
            Map.entry("employee:read:all", "View employee profiles"),
            Map.entry("document:manage", "Manage employee documents"),
            Map.entry("document:self:manage", "Manage own employee documents"),
            Map.entry("organization:manage", "Manage departments, branches, positions and grades"),
            Map.entry("attendance:manage", "Manage attendance records"),
            Map.entry("recruitment:manage", "Manage vacancies, applications and interviews"),
            Map.entry("exit:process", "Process employee exits"),
            Map.entry("movement:manage", "Process promotions and transfers"),
            Map.entry("disciplinary:manage", "Manage disciplinary cases"),
            Map.entry("training:manage", "Manage training programmes"),
            Map.entry("benefit:manage", "Manage staff benefits"),
            Map.entry("salary:manage", "Define salary structures"),
            Map.entry("payroll:run", "Run monthly payroll"),
            Map.entry("payroll:adjust", "Process payroll adjustments"),
            Map.entry("payroll:approve", "Approve payroll"),
            Map.entry("loan:approve", "Approve staff loans"),
            Map.entry("security:manage", "Manage users, roles and permissions"),
            Map.entry("workflow:manage", "Configure approval workflows"),
            Map.entry("audit:read", "View audit logs"),
            Map.entry("report:read", "View management reports"),
            Map.entry("leave:manage", "Manage leave requests and balances"),
            Map.entry("appraisal:manage", "Manage appraisals and cycles"),
            Map.entry("training:read", "View training programmes"),
            Map.entry("payroll:read", "View payroll data"),
            Map.entry("loan:read", "View staff loan data"),
            Map.entry("recruitment:read", "View recruitment data"),
            Map.entry("employee:read:reports", "View direct reports"),
            Map.entry("attendance:read:reports", "View attendance for direct reports"),
            Map.entry("leave:read:reports", "View leave for direct reports"),
            Map.entry("appraisal:read:reports", "View appraisals for direct reports")
    );

    public static final Map<String, Set<String>> ROLE_PERMISSIONS = Map.ofEntries(
            Map.entry(EMPLOYEE, Set.of("employee:self:read", "leave:apply", "attendance:clock",
                    "exit:request", "payslip:self:read", "loan:request", "appraisal:self:submit",
                    "training:request", "query:respond", "document:self:manage")),
            Map.entry(LINE_MANAGER, Set.of("employee:self:read", "leave:apply", "attendance:clock",
                    "exit:request", "payslip:self:read", "loan:request", "appraisal:self:submit",
                    "training:request", "query:respond", "leave:approve:reports", "kpi:manage:reports",
                    "appraisal:manage:reports", "query:raise:reports", "employee:read:reports",
                    "attendance:read:reports", "leave:read:reports", "appraisal:read:reports",
                    "document:self:manage")),
            Map.entry(HR_OFFICER, Set.of("employee:manage", "employee:read:all", "document:manage",
                    "organization:manage", "attendance:manage", "recruitment:manage", "exit:process",
                    "movement:manage", "disciplinary:manage", "training:manage", "training:read",
                    "benefit:manage", "leave:manage", "appraisal:manage", "recruitment:read")),
            Map.entry(PAYROLL_OFFICER, Set.of("salary:manage", "payroll:run", "payroll:adjust",
                    "payroll:read", "benefit:manage")),
            Map.entry(FINANCE, Set.of("payroll:approve", "loan:approve", "payroll:read", "loan:read")),
            Map.entry(SYSTEM_ADMIN, Set.of("security:manage", "workflow:manage")),
            Map.entry(AUDITOR, Set.of("audit:read", "report:read"))
    );
}
