package com.ruoyi.oa.service;

import java.util.List;
import java.util.Map;
import com.ruoyi.oa.domain.OaAttendanceRecord;
import com.ruoyi.oa.domain.OaAttendanceRule;

/**
 * 考勤打卡 业务层
 *
 * @author oa
 */
public interface IOaAttendanceService
{
    /**
     * 员工打卡（自动判断上/下班卡，重复打卡刷新下班时间）
     */
    public OaAttendanceRecord punch(Long userId, String location, String ip);

    /**
     * 查询员工当日打卡记录
     */
    public OaAttendanceRecord selectTodayRecord(Long userId);

    /**
     * 管理端查询打卡记录列表
     */
    public List<OaAttendanceRecord> selectRecordList(OaAttendanceRecord record);

    /**
     * 员工端查询本人某月打卡记录（自动补算历史缺卡状态）
     */
    public Map<String, Object> selectMyMonth(Long userId, String workMonth);

    public OaAttendanceRecord selectRecordById(Long recordId);

    public int updateRecord(OaAttendanceRecord record, String operator);

    public int deleteRecordByIds(Long[] recordIds);

    public OaAttendanceRule selectEnabledRule();

    public OaAttendanceRule selectRuleById(Long ruleId);

    public int updateRule(OaAttendanceRule rule);
}
