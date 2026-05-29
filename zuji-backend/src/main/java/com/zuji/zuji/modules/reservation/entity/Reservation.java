package com.zuji.zuji.modules.reservation.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 预约记录
 */
@Data
@Accessors(chain = true)
@TableName("reservation")
public class Reservation {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 预约用户ID（未登录为 null） */
    private Long userId;

    /** 预约人数 */
    private Integer personCount;

    /** 校内联系人姓名 */
    private String contactName;

    /** 校内联系人电话 */
    private String contactPhone;

    /** 预约人姓名 */
    private String bookerName;

    /** 预约人联系电话 */
    private String bookerPhone;

    /** 到访日期 */
    private LocalDate visitDate;

    /** 0=待核销 1=已核销 2=已取消 */
    private Byte status;

    /** 核销管理员ID */
    private Long verifyAdminId;

    /** 核销时间 */
    private LocalDateTime verifyTime;

    private String remark;

    private LocalDateTime createTime;
}
