package HRMS.app.repository;

import HRMS.app.data.Enum.ActionType;
import HRMS.app.data.Enum.DisciplinaryCaseStatus;
import HRMS.app.data.models.DisciplinaryCase;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DisciplinaryCaseRepository extends JpaRepository<DisciplinaryCase, Long> {

    List<DisciplinaryCase> findAllByStatus(DisciplinaryCaseStatus value);

    List<DisciplinaryCase> findAllByActionType(ActionType value);
}
