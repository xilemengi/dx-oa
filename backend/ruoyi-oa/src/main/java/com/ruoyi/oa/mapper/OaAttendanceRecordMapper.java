package com.ruoyi.oa.mapper;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.oa.domain.OaAttendanceRecord;

/**
 * 考勤打卡记录 数据层
 *
 * @author oa
 */
public interface OaAttendanceRecordMapper
{
    public OaAttendanceRecord selectRecordById(Long recordId);

    public OaAttendanceRecord selectRecordByUserAndDate(@Param("userId") Long userId, @Param("workDate") String workDate);

    public List<OaAttendanceRecord> selectRecordList(OaAttendanceRecord record);

    public List<OaAttendanceRecord> selectRecordListByUser(@Param("userId") Long userId, @Param("workMonth") String workMonth);

    public List<Map<String, Object>> selectMonthStats(@Param("userId") Long userId, @Param("workMonth") String workMonth);

    public int insertRecord(OaAttendanceRecord record);

    public int updateRecord(OaAttendanceRecord record);

    public int deleteRecordByIds(Long[] recordIds);
}
