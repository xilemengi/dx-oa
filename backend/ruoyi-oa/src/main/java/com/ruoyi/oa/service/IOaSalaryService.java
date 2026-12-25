package com.ruoyi.oa.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.oa.domain.OaSalaryRecord;

/**
 * 月度薪酬明细 业务层
 *
 * @author oa
 */
public interface IOaSalaryService
{
    public List<OaSalaryRecord> selectSalaryList(OaSalaryRecord salary);

    public List<OaSalaryRecord> selectMine(Long userId);

    public OaSalaryRecord selectSalaryById(Long salaryId);

    public int insertSalary(OaSalaryRecord salary);

    public int updateSalary(OaSalaryRecord salary);

    public int deleteSalaryByIds(Long[] salaryIds);

    public int publish(Long[] salaryIds, String operator);

    public int publishMonth(String salaryMonth, String operator);

    public int unpublish(Long[] salaryIds);

    public Map<String, Object> importSalary(List<OaSalaryRecord> list, String salaryMonth, String operator);
}
