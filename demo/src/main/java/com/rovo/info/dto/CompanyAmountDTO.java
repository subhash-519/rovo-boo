package com.rovo.info.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class CompanyAmountDTO {

    private UUID id;

    private Integer srNo;

    private String companyName;

    private BigDecimal amount;

    private LocalDate entryDate;
}
