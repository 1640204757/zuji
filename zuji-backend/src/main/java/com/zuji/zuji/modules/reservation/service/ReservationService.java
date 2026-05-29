package com.zuji.zuji.modules.reservation.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.zuji.zuji.common.exception.BusinessException;
import com.zuji.zuji.framework.security.AdminContext;
import com.zuji.zuji.framework.security.UserContext;
import com.zuji.zuji.modules.reservation.dto.CreateReservationRequest;
import com.zuji.zuji.modules.reservation.entity.Reservation;
import com.zuji.zuji.modules.reservation.mapper.ReservationMapper;
import com.zuji.zuji.modules.reservation.vo.AdminReservationVO;
import com.zuji.zuji.modules.reservation.vo.ReservationVO;
import com.zuji.zuji.modules.user.entity.User;
import com.zuji.zuji.modules.user.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationMapper reservationMapper;
    private final UserMapper        userMapper;

    // ──────────────────────────── 用户端 ──────────────────────────────────

    /** 创建预约（不强制登录） */
    public void create(CreateReservationRequest req) {
        Long userId = UserContext.getUserId();
        Reservation r = new Reservation()
                .setUserId(userId)
                .setPersonCount(req.getPersonCount())
                .setContactName(req.getContactName())
                .setContactPhone(req.getContactPhone())
                .setBookerName(req.getBookerName())
                .setBookerPhone(req.getBookerPhone())
                .setVisitDate(LocalDate.parse(req.getVisitDate()))
                .setStatus((byte) 0)
                .setCreateTime(LocalDateTime.now());
        reservationMapper.insert(r);
    }

    /** 我的预约（需登录） */
    public List<ReservationVO> mine() {
        Long userId = UserContext.getUserId();
        if (userId == null) return Collections.emptyList();
        return reservationMapper.selectList(
                        new LambdaQueryWrapper<Reservation>()
                                .eq(Reservation::getUserId, userId)
                                .orderByDesc(Reservation::getCreateTime))
                .stream().map(this::toVO).collect(Collectors.toList());
    }

    /** 取消预约 */
    public void cancel(Long id) {
        Long userId = UserContext.getUserId();
        Reservation r = reservationMapper.selectById(id);
        if (r == null) throw new BusinessException("预约不存在");
        if (userId == null || !userId.equals(r.getUserId())) throw new BusinessException("无权操作");
        if (r.getStatus() == 2 || r.getStatus() == 3) throw new BusinessException("当前状态无法取消");
        r.setStatus((byte) 2);
        reservationMapper.updateById(r);
    }

    // ──────────────────────────── 管理端 ──────────────────────────────────

    /** 管理端：查询预约列表（按日期/状态过滤） */
    public List<AdminReservationVO> adminList(String date, Integer status) {
        LambdaQueryWrapper<Reservation> q = new LambdaQueryWrapper<Reservation>()
                .orderByDesc(Reservation::getCreateTime);
        if (date != null && !date.isBlank())
            q.eq(Reservation::getVisitDate, LocalDate.parse(date));
        if (status != null)
            q.eq(Reservation::getStatus, status.byteValue());

        List<Reservation> list = reservationMapper.selectList(q);
        if (list.isEmpty()) return Collections.emptyList();

        // 批量查用户昵称
        List<Long> userIds = list.stream()
                .filter(r -> r.getUserId() != null)
                .map(Reservation::getUserId).distinct().collect(Collectors.toList());
        Map<Long, String> nicknameMap = userIds.isEmpty()
                ? Collections.emptyMap()
                : userMapper.selectBatchIds(userIds).stream()
                        .collect(Collectors.toMap(User::getId, u -> u.getNickname() != null ? u.getNickname() : "未知用户"));

        return list.stream().map(r -> toAdminVO(r, nicknameMap)).collect(Collectors.toList());
    }

    /**
     * 管理端：同意预约（待审核 → 已同意/待核销）
     * 状态流：0=待审核 → 1=已同意(待核销) → 2=已核销 / 3=已取消
     */
    public void approve(Long id) {
        Reservation r = reservationMapper.selectById(id);
        if (r == null) throw new BusinessException("预约记录不存在");
        checkNotSelf(r);   // 不能处理自己的预约
        if (r.getStatus() != 0) throw new BusinessException("该预约不是待审核状态");
        r.setStatus((byte) 1);
        reservationMapper.updateById(r);
    }

    /** 管理端：核销预约（已同意 → 已核销） */
    public void verify(Long id) {
        Reservation r = reservationMapper.selectById(id);
        if (r == null) throw new BusinessException("预约记录不存在");
        checkNotSelf(r);   // 不能核销自己的预约，只能由其他管理员核销
        if (r.getStatus() != 1) throw new BusinessException("请先同意预约后再核销");
        r.setStatus((byte) 2)
         .setVerifyAdminId(AdminContext.getAdminId())
         .setVerifyTime(LocalDateTime.now());
        reservationMapper.updateById(r);
    }

    /**
     * 校验：管理员不能处理（同意/核销）自己提交的预约。
     * 小程序端管理员用 user token 操作，UserContext 里有自己的 userId；
     * 后台管理端用 admin token 操作，UserContext 为空，跳过该校验（后台管理员不是预约用户）。
     */
    private void checkNotSelf(Reservation r) {
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && currentUserId.equals(r.getUserId())) {
            throw new BusinessException("不能处理自己的预约，请由其他管理员核销");
        }
    }

    // ──────────────────────────── 工具方法 ────────────────────────────────

    private ReservationVO toVO(Reservation r) {
        ReservationVO vo = new ReservationVO();
        vo.setId(r.getId());
        vo.setPersonCount(r.getPersonCount());
        vo.setContactName(r.getContactName());
        vo.setBookerName(r.getBookerName());
        vo.setVisitDate(r.getVisitDate().toString());
        vo.setStatus(r.getStatus());
        vo.setStatusLabel(statusLabel(r.getStatus()));
        vo.setCreateTime(r.getCreateTime().toString());
        return vo;
    }

    private AdminReservationVO toAdminVO(Reservation r, Map<Long, String> nicknameMap) {
        AdminReservationVO vo = new AdminReservationVO();
        vo.setId(r.getId());
        vo.setUserId(r.getUserId());
        vo.setUserNickname(r.getUserId() != null ? nicknameMap.getOrDefault(r.getUserId(), "游客") : "游客");
        vo.setPersonCount(r.getPersonCount());
        vo.setContactName(r.getContactName());
        vo.setContactPhone(r.getContactPhone());
        vo.setBookerName(r.getBookerName());
        vo.setBookerPhone(r.getBookerPhone());
        vo.setVisitDate(r.getVisitDate().toString());
        vo.setStatus(r.getStatus());
        vo.setStatusLabel(statusLabel(r.getStatus()));
        vo.setVerifyTime(r.getVerifyTime() != null ? r.getVerifyTime().toString() : null);
        vo.setCreateTime(r.getCreateTime().toString());
        return vo;
    }

    private String statusLabel(byte status) {
        if (status == 0) return "待审核";
        if (status == 1) return "预约成功";
        if (status == 2) return "已核销";
        return "已取消";
    }
}
