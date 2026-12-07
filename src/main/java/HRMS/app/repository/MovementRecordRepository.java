package HRMS.app.repository;

import HRMS.app.data.Enum.MovementType;
import HRMS.app.data.models.MovementRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MovementRecordRepository extends JpaRepository<MovementRecord, Long> {

    List<MovementRecord> findAllByMovementType(MovementType value);
}
