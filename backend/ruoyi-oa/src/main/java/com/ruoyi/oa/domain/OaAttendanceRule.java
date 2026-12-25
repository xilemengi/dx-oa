package com.ruoyi.oa.domain;

import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 考勤规则对象 oa_attendance_rule
 *
 * @author oa
 */
public class OaAttendanceRule extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 规则ID */
    private Long ruleId;

    /** 规则名称 */
    private String ruleName;

    /** 上班时间 HH:mm:ss */
    private String workStart;

    /** 下班时间 HH:mm:ss */
    private String workEnd;

    /** 迟到容忍分钟 */
    private Integer lateGraceMinutes;

    /** 状态（0启用 1停用） */
    private String status;

    public Long getRuleId()
    {
        return ruleId;
    }

    public void setRuleId(Long ruleId)
    {
        this.ruleId = ruleId;
    }

    public String getRuleName()
    {
        return ruleName;
    }

    public void setRuleName(String ruleName)
    {
        this.ruleName = ruleName;
    }

    public String getWorkStart()
    {
        return workStart;
    }

    public void setWorkStart(String workStart)
    {
        this.workStart = workStart;
    }

    public String getWorkEnd()
    {
        return workEnd;
    }

    public void setWorkEnd(String workEnd)
    {
        this.workEnd = workEnd;
    }

    public Integer getLateGraceMinutes()
    {
        return lateGraceMinutes;
    }

    public void setLateGraceMinutes(Integer lateGraceMinutes)
    {
        this.lateGraceMinutes = lateGraceMinutes;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }
}
