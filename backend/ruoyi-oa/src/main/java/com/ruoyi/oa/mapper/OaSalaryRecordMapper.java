package com.ruoyi.oa.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.oa.domain.OaSalaryRecord;

/**
 * 月度薪酬明细 数据层
 *
 * @author oa
 */
public interface OaSalaryRecordMapper
{
    public OaSalaryRecord selectSalaryById(Long salaryId);

    public List<OaSalaryRecord> selectSalaryList(OaSalaryRecord salary);

    public List<OaSalaryRecord> selectSalaryListByUser(@Param("userId") Long userId);

    public OaSalaryRecord selectSalaryByUserMonth(@Param("userId") Long userId, @Param("salaryMonth") String salaryMonth);

    public List<OaSalaryRecord> selectSalaryByUserIdsAndMonth(@Param("userIds") List<Long> userIds, @Param("salaryMonth") String salaryMonth);

    public int insertSalary(OaSalaryRecord salary);

    public int batchInsertSalary(List<OaSalaryRecord> salaryList);

    public int updateSalary(OaSalaryRecord salary);

    public int deleteSalaryByIds(Long[] salaryIds);

    public int deleteSalaryByUserMonth(@Param("userId") Long userId, @Param("salaryMonth") String salaryMonth);
}
