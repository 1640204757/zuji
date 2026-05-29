package com.zuji.zuji.modules.reservation.vo;

import lombok.Data;

@Data
public class ReservationVO {
    private Long    id;
    private Integer personCount;
    private String  contactName;
    private String  bookerName;
    private String  visitDate;
    private Byte    status;
    private String  statusLabel;
    private String  createTime;
}
