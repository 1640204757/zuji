package com.zuji.zuji.modules.reservation.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class CreateReservationRequest {

    @NotNull @Min(1) @Max(50)
    private Integer personCount;

    @NotBlank
    private String contactName;

    @NotBlank
    private String contactPhone;

    @NotBlank
    private String bookerName;

    @NotBlank
    private String bookerPhone;

    /** 格式 YYYY-MM-DD */
    @NotBlank @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}")
    private String visitDate;
}
