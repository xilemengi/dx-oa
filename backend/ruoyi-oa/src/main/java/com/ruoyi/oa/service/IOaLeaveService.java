package com.ruoyi.oa.service;

import java.util.List;
import com.ruoyi.oa.domain.OaLeaveRequest;

/**
 * 请假审批 业务层
 *
 * @author oa
 */
public interface IOaLeaveService
{
    public OaLeaveRequest selectLeaveById(Long leaveId);

    public List<OaLeaveRequest> selectLeaveList(OaLeaveRequest leave);

    public List<OaLeaveRequest> selectMine(Long userId, String leaveMonth, String status);

    public int apply(OaLeaveRequest leave);

    public int cancel(Long leaveId, Long userId);

    public int approve(Long leaveId, boolean approved, String comment, Long approverId);

    public int countPending();

    public int deleteLeaveByIds(Long[] leaveIds);
}
