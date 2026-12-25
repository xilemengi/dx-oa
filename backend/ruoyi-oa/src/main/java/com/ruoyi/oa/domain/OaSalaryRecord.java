package com.ruoyi.oa.domain;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.annotation.Excel;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 月度薪酬明细对象 oa_salary_record
 *
 * @author oa
 */
public class OaSalaryRecord extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 薪酬ID */
    private Long salaryId;

    /** 员工用户ID */
    private Long userId;

    /** 薪酬月份 yyyy-MM */
    @Excel(name = "薪酬月份")
    private String salaryMonth;

    /** 基本工资 */
    @Excel(name = "基本工资")
    private Double baseSalary;

    /** 岗位工资 */
    @Excel(name = "岗位工资")
    private Double postSalary;

    /** 加班费 */
    @Excel(name = "加班费")
    private Double overtimePay;

    /** 奖金 */
    @Excel(name = "奖金")
    private Double bonus;

    /** 补贴 */
    @Excel(name = "补贴")
    private Double allowance;

    /** 其他应发 */
    @Excel(name = "其他应发")
    private Double otherAdd;

    /** 个人社保（个人承担部分） */
    @Excel(name = "个人社保")
    private Double socialInsurance;

    /** 个人公积金（个人承担部分） */
    @Excel(name = "个人公积金")
    private Double housingFund;

    /** 个人所得税 */
    @Excel(name = "个人所得税")
    private Double tax;

    /** 其他扣款 */
    @Excel(name = "其他扣款")
    private Double otherDeduction;

    /** 扣款说明 */
    @Excel(name = "扣款说明")
    private String deductionNote;

    /** 实发工资 */
    @Excel(name = "实发工资")
    private Double netPay;

    /** 状态（0未发布 1已发布） */
    @Excel(name = "状态", readConverterExp = "0=未发布,1=已发布")
    private String status;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date publishTime;

    /** 发布人 */
    private String publishBy;

    /** 导入/显示用：工号 */
    @Excel(name = "工号")
    private String jobNo;

    /** 显示用：员工姓名 */
    @Excel(name = "员工姓名")
    private String nickName;

    /** 显示用：登录账号 */
    private String userName;

    /** 显示用：部门名称 */
    @Excel(name = "部门")
    private String deptName;

    /** 查询用：是否只查已发布（员工端） */
    private String publishedOnly;

    /** 查询用：部门ID */
    private Long deptId;

    public Long getSalaryId()
    {
        return salaryId;
    }

    public void setSalaryId(Long salaryId)
    {
        this.salaryId = salaryId;
    }

    public Long getUserId()
    {
        return userId;
    }

    public void setUserId(Long userId)
    {
        this.userId = userId;
    }

    @NotBlank(message = "薪酬月份不能为空")
    @Size(min = 7, max = 7, message = "薪酬月份格式应为 yyyy-MM")
    public String getSalaryMonth()
    {
        return salaryMonth;
    }

    public void setSalaryMonth(String salaryMonth)
    {
        this.salaryMonth = salaryMonth;
    }

    public Double getBaseSalary()
    {
        return baseSalary;
    }

    public void setBaseSalary(Double baseSalary)
    {
        this.baseSalary = baseSalary;
    }

    public Double getPostSalary()
    {
        return postSalary;
    }

    public void setPostSalary(Double postSalary)
    {
        this.postSalary = postSalary;
    }

    public Double getOvertimePay()
    {
        return overtimePay;
    }

    public void setOvertimePay(Double overtimePay)
    {
        this.overtimePay = overtimePay;
    }

    public Double getBonus()
    {
        return bonus;
    }

    public void setBonus(Double bonus)
    {
        this.bonus = bonus;
    }

    public Double getAllowance()
    {
        return allowance;
    }

    public void setAllowance(Double allowance)
    {
        this.allowance = allowance;
    }

    public Double getOtherAdd()
    {
        return otherAdd;
    }

    public void setOtherAdd(Double otherAdd)
    {
        this.otherAdd = otherAdd;
    }

    public Double getSocialInsurance()
    {
        return socialInsurance;
    }

    public void setSocialInsurance(Double socialInsurance)
    {
        this.socialInsurance = socialInsurance;
    }

    public Double getHousingFund()
    {
        return housingFund;
    }

    public void setHousingFund(Double housingFund)
    {
        this.housingFund = housingFund;
    }

    public Double getTax()
    {
        return tax;
    }

    public void setTax(Double tax)
    {
        this.tax = tax;
    }

    public Double getOtherDeduction()
    {
        return otherDeduction;
    }

    public void setOtherDeduction(Double otherDeduction)
    {
        this.otherDeduction = otherDeduction;
    }

    public String getDeductionNote()
    {
        return deductionNote;
    }

    public void setDeductionNote(String deductionNote)
    {
        this.deductionNote = deductionNote;
    }

    public Double getNetPay()
    {
        return netPay;
    }

    public void setNetPay(Double netPay)
    {
        this.netPay = netPay;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getPublishTime()
    {
        return publishTime;
    }

    public void setPublishTime(Date publishTime)
    {
        this.publishTime = publishTime;
    }

    public String getPublishBy()
    {
        return publishBy;
    }

    public void setPublishBy(String publishBy)
    {
        this.publishBy = publishBy;
    }

    public String getJobNo()
    {
        return jobNo;
    }

    public void setJobNo(String jobNo)
    {
        this.jobNo = jobNo;
    }

    public String getNickName()
    {
        return nickName;
    }

    public void setNickName(String nickName)
    {
        this.nickName = nickName;
    }

    public String getUserName()
    {
        return userName;
    }

    public void setUserName(String userName)
    {
        this.userName = userName;
    }

    public String getDeptName()
    {
        return deptName;
    }

    public void setDeptName(String deptName)
    {
        this.deptName = deptName;
    }

    public String getPublishedOnly()
    {
        return publishedOnly;
    }

    public void setPublishedOnly(String publishedOnly)
    {
        this.publishedOnly = publishedOnly;
    }

    public Long getDeptId()
    {
        return deptId;
    }

    public void setDeptId(Long deptId)
    {
        this.deptId = deptId;
    }
}
