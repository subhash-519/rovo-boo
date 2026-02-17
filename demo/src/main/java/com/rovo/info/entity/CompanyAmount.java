package com.rovo.info.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UuidGenerator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "company_amount")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyAmount {

    @Id
    @GeneratedValue
    @UuidGenerator
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "sr_no")
    private Integer srNo;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "amount", precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "entry_date")
    private LocalDate entryDate;
}
