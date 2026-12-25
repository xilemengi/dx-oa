package com.ruoyi.oa.service.impl;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.oa.domain.OaLeaveRequest;
import com.ruoyi.oa.mapper.OaLeaveRequestMapper;
import com.ruoyi.oa.service.IOaLeaveService;

/**
 * 请假审批 业务实现
 *
 * @author oa
 */
@Service
public class OaLeaveServiceImpl implements IOaLeaveService
{
    @Autowired
    private OaLeaveRequestMapper leaveMapper;

    @Override
    public OaLeaveRequest selectLeaveById(Long leaveId)
    {
        return leaveMapper.selectLeaveById(leaveId);
    }

    @Override
    public List<OaLeaveRequest> selectLeaveList(OaLeaveRequest leave)
    {
        return leaveMapper.selectLeaveList(leave);
    }

    @Override
    public List<OaLeaveRequest> selectMine(Long userId, String leaveMonth, String status)
    {
        return leaveMapper.selectLeaveListByUser(userId, leaveMonth, status);
    }

    @Override
    public int apply(OaLeaveRequest leave)
    {
        if (leave.getStartTime() == null || leave.getEndTime() == null)
        {
            throw new ServiceException("请假开始/结束时间不能为空");
        }
        if (!leave.getEndTime().after(leave.getStartTime()))
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        if (leaveMapper.countOverlapping(leave.getUserId(),
                DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, leave.getStartTime()),
                DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD_HH_MM_SS, leave.getEndTime()), null) > 0)
        {
            throw new ServiceException("该时间段已有待审批或已通过的请假申请，请勿重复提交");
        }
        leave.setDuration(computeDuration(leave.getStartTime(), leave.getEndTime()));
        leave.setStatus("0");
        leave.setCreateTime(DateUtils.getNowDate());
        return leaveMapper.insertLeave(leave);
    }

    @Override
    public int cancel(Long leaveId, Long userId)
    {
        OaLeaveRequest db = leaveMapper.selectLeaveById(leaveId);
        if (db == null || !userId.equals(db.getUserId()))
        {
            throw new ServiceException("无权操作该请假申请");
        }
        if (!"0".equals(db.getStatus()))
        {
            throw new ServiceException("仅待审批的申请可以撤回");
        }
        OaLeaveRequest update = new OaLeaveRequest();
        update.setLeaveId(leaveId);
        update.setStatus("3");
        return leaveMapper.updateLeave(update);
    }

    @Override
    public int approve(Long leaveId, boolean approved, String comment, Long approverId)
    {
        OaLeaveRequest db = leaveMapper.selectLeaveById(leaveId);
        if (db == null)
        {
            throw new ServiceException("请假申请不存在");
        }
        if (!"0".equals(db.getStatus()))
        {
            throw new ServiceException("该申请已处理，请勿重复审批");
        }
        OaLeaveRequest update = new OaLeaveRequest();
        update.setLeaveId(leaveId);
        update.setStatus(approved ? "1" : "2");
        update.setApproverId(approverId);
        update.setApproveTime(DateUtils.getNowDate());
        update.setApproveComment(comment);
        return leaveMapper.updateLeave(update);
    }

    @Override
    public int countPending()
    {
        return leaveMapper.countPending();
    }

    @Override
    public int deleteLeaveByIds(Long[] leaveIds)
    {
        return leaveMapper.deleteLeaveByIds(leaveIds);
    }

    /**
     * 请假时长：同日按每8小时=1天折算（最小0.5天，四舍五入到0.5步进）；跨天按自然日计算
     */
    private Double computeDuration(Date start, Date end)
    {
        LocalDateTime s = start.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime e = end.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        if (!e.isAfter(s))
        {
            throw new ServiceException("结束时间必须晚于开始时间");
        }
        long days = ChronoUnit.DAYS.between(s.toLocalDate(), e.toLocalDate());
        if (days == 0)
        {
            double d = Duration.between(s, e).toMinutes() / 480.0;
            d = Math.round(d * 2) / 2.0;
            return Math.max(0.5, d);
        }
        return (double) days + 1;
    }
}
