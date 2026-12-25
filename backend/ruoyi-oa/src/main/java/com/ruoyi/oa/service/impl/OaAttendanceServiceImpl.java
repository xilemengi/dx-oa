package com.ruoyi.oa.service.impl;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaAttendanceRecord;
import com.ruoyi.oa.domain.OaAttendanceRule;
import com.ruoyi.oa.mapper.OaAttendanceRecordMapper;
import com.ruoyi.oa.mapper.OaAttendanceRuleMapper;
import com.ruoyi.oa.service.IOaAttendanceService;

/**
 * 考勤打卡 业务实现
 *
 * @author oa
 */
@Service
public class OaAttendanceServiceImpl implements IOaAttendanceService
{
    /** 正常 */
    public static final String ST_NORMAL = "0";
    /** 迟到 */
    public static final String ST_LATE = "1";
    /** 早退 */
    public static final String ST_EARLY = "2";
    /** 缺卡 */
    public static final String ST_MISSING = "3";
    /** 补卡 */
    public static final String ST_MAKEUP = "4";

    @Autowired
    private OaAttendanceRecordMapper recordMapper;

    @Autowired
    private OaAttendanceRuleMapper ruleMapper;

    @Override
    public OaAttendanceRecord punch(Long userId, String location, String ip)
    {
        OaAttendanceRule rule = selectEnabledRule();
        String workDate = LocalDate.now().toString();
        Date now = DateUtils.getNowDate();
        LocalTime nowTime = LocalTime.now();

        boolean late = isAfterGrace(nowTime, rule.getWorkStart(), rule.getLateGraceMinutes());
        boolean early = nowTime.isBefore(LocalTime.parse(rule.getWorkEnd()));

        OaAttendanceRecord record = recordMapper.selectRecordByUserAndDate(userId, workDate);
        if (record == null)
        {
            record = new OaAttendanceRecord();
            record.setUserId(userId);
            record.setWorkDate(DateUtils.dateTime(DateUtils.YYYY_MM_DD, workDate));
            record.setClockIn(now);
            record.setClockInIp(ip);
            record.setClockInLocation(location);
            record.setStatus(late ? ST_LATE : ST_NORMAL);
            record.setCreateBy(String.valueOf(userId));
            record.setCreateTime(now);
            recordMapper.insertRecord(record);
        }
        else
        {
            if (record.getClockIn() == null)
            {
                record.setClockIn(now);
                record.setClockInIp(ip);
                record.setClockInLocation(location);
                record.setStatus(late ? ST_LATE : ST_NORMAL);
            }
            else
            {
                record.setClockOut(now);
                record.setClockOutIp(ip);
                record.setClockOutLocation(location);
                // 上班已迟到则保留迟到状态，否则按下班时间判断早退
                record.setStatus(ST_LATE.equals(record.getStatus()) ? ST_LATE : (early ? ST_EARLY : ST_NORMAL));
            }
            record.setUpdateBy(String.valueOf(userId));
            record.setUpdateTime(now);
            recordMapper.updateRecord(record);
        }
        return recordMapper.selectRecordByUserAndDate(userId, workDate);
    }

    @Override
    public OaAttendanceRecord selectTodayRecord(Long userId)
    {
        return recordMapper.selectRecordByUserAndDate(userId, LocalDate.now().toString());
    }

    @Override
    public List<OaAttendanceRecord> selectRecordList(OaAttendanceRecord record)
    {
        return recordMapper.selectRecordList(record);
    }

    @Override
    public Map<String, Object> selectMyMonth(Long userId, String workMonth)
    {
        List<OaAttendanceRecord> list = recordMapper.selectRecordListByUser(userId, workMonth);
        String today = LocalDate.now().toString();
        Map<String, Integer> stats = new LinkedHashMap<>();
        for (String key : new String[] { ST_NORMAL, ST_LATE, ST_EARLY, ST_MISSING, ST_MAKEUP })
        {
            stats.put(key, 0);
        }
        for (OaAttendanceRecord r : list)
        {
            // 已过当天仍未打下班卡的按缺卡展示
            String dateStr = r.getWorkDate() == null ? "" : DateUtils.parseDateToStr(DateUtils.YYYY_MM_DD, r.getWorkDate());
            if (ST_NORMAL.equals(r.getStatus()) && r.getClockOut() == null && dateStr.compareTo(today) < 0)
            {
                r.setStatus(ST_MISSING);
            }
            stats.merge(r.getStatus(), 1, Integer::sum);
        }
        Map<String, Object> result = new HashMap<>();
        result.put("records", list);
        result.put("stats", stats);
        result.put("rule", selectEnabledRule());
        return result;
    }

    @Override
    public OaAttendanceRecord selectRecordById(Long recordId)
    {
        return recordMapper.selectRecordById(recordId);
    }

    @Override
    public int updateRecord(OaAttendanceRecord record, String operator)
    {
        record.setUpdateBy(operator);
        record.setUpdateTime(DateUtils.getNowDate());
        return recordMapper.updateRecord(record);
    }

    @Override
    public int deleteRecordByIds(Long[] recordIds)
    {
        return recordMapper.deleteRecordByIds(recordIds);
    }

    @Override
    public OaAttendanceRule selectEnabledRule()
    {
        OaAttendanceRule rule = ruleMapper.selectEnabledRule();
        if (rule == null)
        {
            // 兜底默认规则
            rule = new OaAttendanceRule();
            rule.setRuleId(0L);
            rule.setRuleName("默认考勤规则");
            rule.setWorkStart("09:00:00");
            rule.setWorkEnd("18:00:00");
            rule.setLateGraceMinutes(10);
            rule.setStatus("0");
        }
        return rule;
    }

    @Override
    public OaAttendanceRule selectRuleById(Long ruleId)
    {
        return ruleMapper.selectRuleById(ruleId);
    }

    @Override
    public int updateRule(OaAttendanceRule rule)
    {
        return ruleMapper.updateRule(rule);
    }

    /**
     * 判断当前时间是否已超过 上班时间+容忍分钟
     */
    private boolean isAfterGrace(LocalTime now, String workStart, Integer graceMinutes)
    {
        int grace = graceMinutes == null || graceMinutes < 0 ? 0 : graceMinutes;
        return now.isAfter(LocalTime.parse(workStart).plusMinutes(grace));
    }
}
