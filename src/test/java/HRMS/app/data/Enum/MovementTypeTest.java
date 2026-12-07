package HRMS.app.data.Enum;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class MovementTypeTest {

    @Test
    void containsExpectedMovementTypes() {
        assertArrayEquals(
                new MovementType[]{
                        MovementType.PROMOTION,
                        MovementType.TRANSFER,
                        MovementType.DEMOTION,
                        MovementType.SALARY_CHANGE,
                        MovementType.REASSIGNMENT
                },
                MovementType.values()
        );
    }
}
