package com.ruoyi.oa.mapper;

import java.util.List;
import com.ruoyi.oa.domain.OaAttendanceRule;

/**
 * 考勤规则 数据层
 *
 * @author oa
 */
public interface OaAttendanceRuleMapper
{
    public OaAttendanceRule selectRuleById(Long ruleId);

    public OaAttendanceRule selectEnabledRule();

    public List<OaAttendanceRule> selectRuleList(OaAttendanceRule rule);

    public int updateRule(OaAttendanceRule rule);
}
