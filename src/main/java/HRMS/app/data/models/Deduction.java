package HRMS.app.data.models;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import HRMS.app.data.Enum.CalcType;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter

@Entity
@Table(name = "deductions")
public class Deduction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    private CalcType calcType;
    private BigDecimal amount;
    private boolean statutory;
}
