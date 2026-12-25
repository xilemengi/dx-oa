package com.ruoyi.oa.controller;

import java.util.List;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.oa.domain.OaAttendanceRecord;
import com.ruoyi.oa.domain.OaAttendanceRule;
import com.ruoyi.oa.service.IOaAttendanceService;

/**
 * 考勤打卡记录与考勤规则（管理端） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/attendance")
public class OaAttendanceController extends BaseController
{
    @Autowired
    private IOaAttendanceService attendanceService;

    /**
     * 查询打卡记录列表
     */
    @PreAuthorize("@ss.hasPermi('oa:attendance:list')")
    @GetMapping("/list")
    public TableDataInfo list(OaAttendanceRecord record)
    {
        startPage();
        List<OaAttendanceRecord> list = attendanceService.selectRecordList(record);
        return getDataTable(list);
    }

    /**
     * 导出打卡记录
     */
    @PreAuthorize("@ss.hasPermi('oa:attendance:export')")
    @Log(title = "考勤打卡", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OaAttendanceRecord record)
    {
        List<OaAttendanceRecord> list = attendanceService.selectRecordList(record);
        ExcelUtil<OaAttendanceRecord> util = new ExcelUtil<>(OaAttendanceRecord.class);
        util.exportExcel(response, list, "考勤数据");
    }

    /**
     * 获取打卡记录详情
     */
    @PreAuthorize("@ss.hasPermi('oa:attendance:query')")
    @GetMapping(value = "/{recordId}")
    public AjaxResult getInfo(@PathVariable("recordId") Long recordId)
    {
        return success(attendanceService.selectRecordById(recordId));
    }

    /**
     * 修改打卡记录（补卡、改卡）
     */
    @PreAuthorize("@ss.hasPermi('oa:attendance:edit')")
    @Log(title = "考勤打卡", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody OaAttendanceRecord record)
    {
        return toAjax(attendanceService.updateRecord(record, getUsername()));
    }

    /**
     * 删除打卡记录
     */
    @PreAuthorize("@ss.hasPermi('oa:attendance:remove')")
    @Log(title = "考勤打卡", businessType = BusinessType.DELETE)
    @DeleteMapping("/{recordIds}")
    public AjaxResult remove(@PathVariable Long[] recordIds)
    {
        return toAjax(attendanceService.deleteRecordByIds(recordIds));
    }

    /**
     * 获取启用中的考勤规则
     */
    @PreAuthorize("@ss.hasPermi('oa:rule:query')")
    @GetMapping("/rule")
    public AjaxResult getRule()
    {
        return success(attendanceService.selectEnabledRule());
    }

    /**
     * 修改考勤规则
     */
    @PreAuthorize("@ss.hasPermi('oa:rule:edit')")
    @Log(title = "考勤规则", businessType = BusinessType.UPDATE)
    @PutMapping("/rule")
    public AjaxResult editRule(@RequestBody OaAttendanceRule rule)
    {
        if (rule.getRuleId() == null)
        {
            return error("规则ID不能为空");
        }
        return toAjax(attendanceService.updateRule(rule));
    }
}
