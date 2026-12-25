package com.ruoyi.oa.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.oa.domain.OaLeaveRequest;

/**
 * 请假申请 数据层
 *
 * @author oa
 */
public interface OaLeaveRequestMapper
{
    public OaLeaveRequest selectLeaveById(Long leaveId);

    public List<OaLeaveRequest> selectLeaveList(OaLeaveRequest leave);

    public List<OaLeaveRequest> selectLeaveListByUser(@Param("userId") Long userId, @Param("leaveMonth") String leaveMonth, @Param("status") String status);

    public int countOverlapping(@Param("userId") Long userId, @Param("startTime") String startTime, @Param("endTime") String endTime, @Param("excludeId") Long excludeId);

    public int countPending();

    public int insertLeave(OaLeaveRequest leave);

    public int updateLeave(OaLeaveRequest leave);

    public int deleteLeaveByIds(Long[] leaveIds);
}
