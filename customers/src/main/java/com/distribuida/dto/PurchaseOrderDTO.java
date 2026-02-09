package com.distribuida.dto;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@Builder
public class PurchaseOrderDTO {
    private Integer id;
    private LocalDate delivered_on;
    private LocalDate placed_on;
    private BigDecimal total;
    private Integer status;
}
