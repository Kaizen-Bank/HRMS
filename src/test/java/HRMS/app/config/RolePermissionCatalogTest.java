package HRMS.app.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RolePermissionCatalogTest {

    @Test
    void employeeReceivesOnlySelfServiceCapabilities() {
        var permissions = RolePermissionCatalog.ROLE_PERMISSIONS.get(RolePermissionCatalog.EMPLOYEE);

        assertTrue(permissions.contains("leave:apply"));
        assertTrue(permissions.contains("payslip:self:read"));
        assertTrue(permissions.contains("loan:request"));
        assertTrue(!permissions.contains("employee:manage"));
        assertTrue(!permissions.contains("payroll:approve"));
    }

    @Test
    void financeReceivesApprovalButNotPayrollRunPermission() {
        var permissions = RolePermissionCatalog.ROLE_PERMISSIONS.get(RolePermissionCatalog.FINANCE);

        assertTrue(permissions.contains("payroll:approve"));
        assertTrue(permissions.contains("loan:approve"));
        assertTrue(!permissions.contains("payroll:run"));
    }

    @Test
    void applicantHasNoAuthenticatedPermissionsBecauseSubmissionIsPublic() {
        assertNull(RolePermissionCatalog.ROLE_PERMISSIONS.get(RolePermissionCatalog.APPLICANT));
    }
}
