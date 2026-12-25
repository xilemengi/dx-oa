package com.ruoyi.oa.domain;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 员工档案对象 oa_employee_profile
 * 与系统用户 sys_user 一对一，记录外包员工的人事属性
 *
 * @author oa
 */
public class OaEmployeeProfile extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 档案ID */
    private Long profileId;

    /** 用户ID（sys_user） */
    @Excel(name = "用户编号")
    private Long userId;

    /** 工号 */
    @Excel(name = "工号")
    private String jobNo;

    /** 入职日期 */
    @Excel(name = "入职日期", width = 30, dateFormat = "yyyy-MM-dd")
    private Date hireDate;

    /** 用工类型（1全职外包 2实习 3兼职） */
    @Excel(name = "用工类型", readConverterExp = "1=全职外包,2=实习,3=兼职")
    private String employmentType;

    /** 岗位 */
    @Excel(name = "岗位")
    private String positionName;

    public Long getProfileId()
    {
        return profileId;
    }

    public void setProfileId(Long profileId)
    {
        this.profileId = profileId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    @NotBlank(message = "工号不能为空")
    @Size(min = 0, max = 30, message = "工号长度不能超过30个字符")
    public String getJobNo()
    {
        return jobNo;
    }

    public void setJobNo(String jobNo)
    {
        this.jobNo = jobNo;
    }

    public Date getHireDate()
    {
        return hireDate;
    }

    public void setHireDate(Date hireDate)
    {
        this.hireDate = hireDate;
    }

    public String getEmploymentType()
    {
        return employmentType;
    }

    public void setEmploymentType(String employmentType)
    {
        this.employmentType = employmentType;
    }

    public String getPositionName()
    {
        return positionName;
    }

    public void setPositionName(String positionName)
    {
        this.positionName = positionName;
    }
}
