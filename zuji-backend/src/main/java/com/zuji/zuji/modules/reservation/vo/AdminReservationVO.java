package com.zuji.zuji.modules.reservation.vo;

import lombok.Data;

@Data
public class AdminReservationVO {
    private Long    id;
    private Long    userId;
    private String  userNickname;
    private Integer personCount;
    private String  contactName;
    private String  contactPhone;
    private String  bookerName;
    private String  bookerPhone;
    private String  visitDate;
    private Byte    status;
    private String  statusLabel;
    private String  verifyTime;
    private String  createTime;
}
