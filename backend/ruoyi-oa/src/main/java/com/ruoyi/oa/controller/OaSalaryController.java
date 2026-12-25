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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.oa.domain.OaSalaryRecord;
import com.ruoyi.oa.service.IOaSalaryService;

/**
 * 月度薪酬明细（管理端） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/salary")
public class OaSalaryController extends BaseController
{
    @Autowired
    private IOaSalaryService salaryService;

    /**
     * 查询薪酬明细列表
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:list')")
    @GetMapping("/list")
    public TableDataInfo list(OaSalaryRecord salary)
    {
        startPage();
        List<OaSalaryRecord> list = salaryService.selectSalaryList(salary);
        return getDataTable(list);
    }

    /**
     * 导出薪酬明细
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:export')")
    @Log(title = "薪酬明细", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, OaSalaryRecord salary)
    {
        List<OaSalaryRecord> list = salaryService.selectSalaryList(salary);
        ExcelUtil<OaSalaryRecord> util = new ExcelUtil<>(OaSalaryRecord.class);
        util.exportExcel(response, list, "薪酬数据");
    }

    /**
     * 获取薪酬明细详情
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:query')")
    @GetMapping(value = "/{salaryId}")
    public AjaxResult getInfo(@PathVariable("salaryId") Long salaryId)
    {
        return success(salaryService.selectSalaryById(salaryId));
    }

    /**
     * 新增薪酬明细
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:add')")
    @Log(title = "薪酬明细", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody OaSalaryRecord salary)
    {
        salary.setCreateBy(getUsername());
        return toAjax(salaryService.insertSalary(salary));
    }

    /**
     * 修改薪酬明细
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:edit')")
    @Log(title = "薪酬明细", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody OaSalaryRecord salary)
    {
        salary.setUpdateBy(getUsername());
        return toAjax(salaryService.updateSalary(salary));
    }

    /**
     * 删除薪酬明细
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:remove')")
    @Log(title = "薪酬明细", businessType = BusinessType.DELETE)
    @DeleteMapping("/{salaryIds}")
    public AjaxResult remove(@PathVariable Long[] salaryIds)
    {
        return toAjax(salaryService.deleteSalaryByIds(salaryIds));
    }

    /**
     * 发布薪酬（员工端可见）
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:publish')")
    @Log(title = "薪酬明细", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    public AjaxResult publish(@RequestParam(required = false) String salaryMonth, @RequestParam(required = false) Long[] salaryIds)
    {
        if (StringUtils.isNotEmpty(salaryMonth))
        {
            return toAjax(salaryService.publishMonth(salaryMonth, getUsername()));
        }
        if (salaryIds == null || salaryIds.length == 0)
        {
            return error("请指定要发布的薪酬记录");
        }
        return toAjax(salaryService.publish(salaryIds, getUsername()));
    }

    /**
     * 撤回发布
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:publish')")
    @Log(title = "薪酬明细", businessType = BusinessType.UPDATE)
    @PostMapping("/unpublish")
    public AjaxResult unpublish(@RequestParam Long[] salaryIds)
    {
        return toAjax(salaryService.unpublish(salaryIds));
    }

    /**
     * 下载薪酬导入模板
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:import')")
    @PostMapping("/importTemplate")
    public void importTemplate(HttpServletResponse response)
    {
        ExcelUtil<OaSalaryRecord> util = new ExcelUtil<>(OaSalaryRecord.class);
        util.importTemplateExcel(response, "薪酬数据");
    }

    /**
     * 导入薪酬数据（Excel，按工号匹配员工）
     */
    @PreAuthorize("@ss.hasPermi('oa:salary:import')")
    @Log(title = "薪酬明细", businessType = BusinessType.IMPORT)
    @PostMapping("/importData")
    public AjaxResult importData(@RequestParam("file") MultipartFile file, @RequestParam("salaryMonth") String salaryMonth) throws Exception
    {
        if (StringUtils.isEmpty(salaryMonth))
        {
            return error("请选择薪酬月份");
        }
        ExcelUtil<OaSalaryRecord> util = new ExcelUtil<>(OaSalaryRecord.class);
        List<OaSalaryRecord> list = util.importExcel(file.getInputStream());
        return success(salaryService.importSalary(list, salaryMonth, getUsername()));
    }
}
