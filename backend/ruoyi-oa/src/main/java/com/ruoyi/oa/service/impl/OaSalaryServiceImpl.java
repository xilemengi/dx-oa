package com.ruoyi.oa.service.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaEmployeeProfile;
import com.ruoyi.oa.domain.OaSalaryRecord;
import com.ruoyi.oa.mapper.OaEmployeeProfileMapper;
import com.ruoyi.oa.mapper.OaSalaryRecordMapper;
import com.ruoyi.oa.service.IOaSalaryService;

/**
 * 月度薪酬明细 业务实现
 *
 * @author oa
 */
@Service
public class OaSalaryServiceImpl implements IOaSalaryService
{
    @Autowired
    private OaSalaryRecordMapper salaryMapper;

    @Autowired
    private OaEmployeeProfileMapper profileMapper;

    @Override
    public List<OaSalaryRecord> selectSalaryList(OaSalaryRecord salary)
    {
        return salaryMapper.selectSalaryList(salary);
    }

    @Override
    public List<OaSalaryRecord> selectMine(Long userId)
    {
        return salaryMapper.selectSalaryListByUser(userId);
    }

    @Override
    public OaSalaryRecord selectSalaryById(Long salaryId)
    {
        return salaryMapper.selectSalaryById(salaryId);
    }

    @Override
    @Transactional
    public int insertSalary(OaSalaryRecord salary)
    {
        Long userId = resolveUserId(salary);
        if (userId == null)
        {
            throw new ServiceException("未匹配到员工，请确认工号是否正确");
        }
        salary.setUserId(userId);
        OaSalaryRecord existing = salaryMapper.selectSalaryByUserMonth(salary.getUserId(), salary.getSalaryMonth());
        if (existing != null)
        {
            throw new ServiceException("该员工[" + salary.getSalaryMonth() + "]月份薪酬已存在，请直接编辑");
        }
        salary.setNetPay(computeNet(salary));
        salary.setStatus(StringUtils.isEmpty(salary.getStatus()) ? "0" : salary.getStatus());
        return salaryMapper.insertSalary(salary);
    }

    @Override
    public int updateSalary(OaSalaryRecord salary)
    {
        OaSalaryRecord db = salaryMapper.selectSalaryById(salary.getSalaryId());
        if (db == null)
        {
            throw new ServiceException("薪酬记录不存在");
        }
        if (salary.getUserId() != null && !salary.getUserId().equals(db.getUserId()))
        {
            throw new ServiceException("不允许修改薪酬记录归属员工");
        }
        salary.setSalaryMonth(null);
        salary.setNetPay(computeNet(salary));
        return salaryMapper.updateSalary(salary);
    }

    @Override
    @Transactional
    public int deleteSalaryByIds(Long[] salaryIds)
    {
        return salaryMapper.deleteSalaryByIds(salaryIds);
    }

    @Override
    @Transactional
    public int publish(Long[] salaryIds, String operator)
    {
        int rows = 0;
        for (Long id : salaryIds)
        {
            OaSalaryRecord update = new OaSalaryRecord();
            update.setSalaryId(id);
            update.setStatus("1");
            update.setPublishTime(DateUtils.getNowDate());
            update.setPublishBy(operator);
            update.setUpdateBy(operator);
            rows += salaryMapper.updateSalary(update);
        }
        return rows;
    }

    @Override
    @Transactional
    public int publishMonth(String salaryMonth, String operator)
    {
        OaSalaryRecord query = new OaSalaryRecord();
        query.setSalaryMonth(salaryMonth);
        List<OaSalaryRecord> list = salaryMapper.selectSalaryList(query);
        if (list.isEmpty())
        {
            throw new ServiceException(salaryMonth + " 月暂无薪酬数据");
        }
        List<Long> ids = new ArrayList<>();
        for (OaSalaryRecord r : list)
        {
            ids.add(r.getSalaryId());
        }
        return publish(ids.toArray(new Long[0]), operator);
    }

    @Override
    public int unpublish(Long[] salaryIds)
    {
        int rows = 0;
        for (Long id : salaryIds)
        {
            OaSalaryRecord update = new OaSalaryRecord();
            update.setSalaryId(id);
            update.setStatus("0");
            rows += salaryMapper.updateSalary(update);
        }
        return rows;
    }

    @Override
    @Transactional
    public Map<String, Object> importSalary(List<OaSalaryRecord> list, String salaryMonth, String operator)
    {
        int success = 0;
        int fail = 0;
        StringBuilder msg = new StringBuilder();
        Date now = DateUtils.getNowDate();
        for (OaSalaryRecord row : list)
        {
            row.setSalaryMonth(salaryMonth);
            row.setCreateBy(operator);
            row.setCreateTime(now);
            Long userId = resolveUserId(row);
            if (userId == null)
            {
                fail++;
                msg.append("<br/>工号[").append(row.getJobNo()).append("] ").append(row.getNickName()).append(" 未匹配到员工");
                continue;
            }
            row.setUserId(userId);
            row.setNetPay(computeNet(row));
            row.setStatus("0");
            salaryMapper.deleteSalaryByUserMonth(userId, salaryMonth);
            salaryMapper.insertSalary(row);
            success++;
        }
        Map<String, Object> result = new HashMap<>();
        result.put("success", success);
        result.put("fail", fail);
        result.put("message", msg.toString());
        return result;
    }

    /**
     * 按工号匹配员工
     */
    private Long resolveUserId(OaSalaryRecord row)
    {
        if (row.getUserId() != null)
        {
            return row.getUserId();
        }
        if (StringUtils.isEmpty(row.getJobNo()))
        {
            return null;
        }
        OaEmployeeProfile profile = profileMapper.selectProfileByJobNo(row.getJobNo().trim());
        return profile == null ? null : profile.getUserId();
    }

    /**
     * 实发工资 = 应发合计 - 扣款合计
     */
    private Double computeNet(OaSalaryRecord s)
    {
        double gross = nvl(s.getBaseSalary()) + nvl(s.getPostSalary()) + nvl(s.getOvertimePay())
                + nvl(s.getBonus()) + nvl(s.getAllowance()) + nvl(s.getOtherAdd());
        double deduct = nvl(s.getSocialInsurance()) + nvl(s.getHousingFund()) + nvl(s.getTax()) + nvl(s.getOtherDeduction());
        return Math.round((gross - deduct) * 100) / 100.0;
    }

    private double nvl(Double v)
    {
        return v == null ? 0.0 : v;
    }
}
