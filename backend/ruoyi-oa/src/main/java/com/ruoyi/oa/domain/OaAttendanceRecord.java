package com.ruoyi.oa.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 考勤打卡记录对象 oa_attendance_record
 *
 * @author oa
 */
public class OaAttendanceRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 记录ID */
    private Long recordId;

    /** 员工用户ID */
    private Long userId;

    /** 考勤日期 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "考勤日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date workDate;

    /** 上班打卡时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "上班打卡时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date clockIn;

    /** 上班打卡IP */
    private String clockInIp;

    /** 上班打卡位置 */
    private String clockInLocation;

    /** 下班打卡时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "下班打卡时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date clockOut;

    /** 下班打卡IP */
    private String clockOutIp;

    /** 下班打卡位置 */
    private String clockOutLocation;

    /** 状态（0正常 1迟到 2早退 3缺卡 4补卡） */
    @Excel(name = "状态", readConverterExp = "0=正常,1=迟到,2=早退,3=缺卡,4=补卡")
    private String status;

    /** 查询/显示用：登录账号 */
    @Excel(name = "登录账号")
    private String userName;

    /** 查询/显示用：员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 查询/显示用：部门名称 */
    @Excel(name = "部门")
    private String deptName;

    /** 查询用：部门ID */
    private Long deptId;

    /** 查询用：工作日期范围-开始 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date beginDate;

    /** 查询用：工作日期范围-结束 */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date endDate;

    /** 查询用：月份 yyyy-MM */
    private String workMonth;

    public Long getRecordId()
    {
        return recordId;
    }

    public void setRecordId(Long recordId)
    {
        this.recordId = recordId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    public Date getWorkDate()
    {
        return workDate;
    }

    public void setWorkDate(Date workDate)
    {
        this.workDate = workDate;
    }

    public Date getClockIn()
    {
        return clockIn;
    }

    public void setClockIn(Date clockIn)
    {
        this.clockIn = clockIn;
    }

    public String getClockInIp()
    {
        return clockInIp;
    }

    public void setClockInIp(String clockInIp)
    {
        this.clockInIp = clockInIp;
    }

    public String getClockInLocation()
    {
        return clockInLocation;
    }

    public void setClockInLocation(String clockInLocation)
    {
        this.clockInLocation = clockInLocation;
    }

    public Date getClockOut()
    {
        return clockOut;
    }

    public void setClockOut(Date clockOut)
    {
        this.clockOut = clockOut;
    }

    public String getClockOutIp()
    {
        return clockOutIp;
    }

    public void setClockOutIp(String clockOutIp)
    {
        this.clockOutIp = clockOutIp;
    }

    public String getClockOutLocation()
    {
        return clockOutLocation;
    }

    public void setClockOutLocation(String clockOutLocation)
    {
        this.clockOutLocation = clockOutLocation;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }

    public Date getBeginDate()
    {
        return beginDate;
    }

    public void setBeginDate(Date beginDate)
    {
        this.beginDate = beginDate;
    }

    public Date getEndDate()
    {
        return endDate;
    }

    public void setEndDate(Date endDate)
    {
        this.endDate = endDate;
    }

    public String getWorkMonth()
    {
        return workMonth;
    }

    public void setWorkMonth(String workMonth)
    {
        this.workMonth = workMonth;
    }
}
