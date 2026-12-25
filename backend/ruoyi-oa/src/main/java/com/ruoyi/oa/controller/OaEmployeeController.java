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
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.utils.poi.ExcelUtil;
import com.ruoyi.oa.domain.OaEmployeeVo;
import com.ruoyi.oa.service.IOaEmployeeService;

/**
 * 员工管理（含员工档案） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/employee")
public class OaEmployeeController extends BaseController
{
    @Autowired
    private IOaEmployeeService employeeService;

    /**
     * 查询员工列表（系统用户+档案）
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysUser user)
    {
        startPage();
        List<OaEmployeeVo> list = employeeService.selectEmployeeList(user);
        return getDataTable(list);
    }

    /**
     * 导出员工列表
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:export')")
    @Log(title = "员工管理", businessType = BusinessType.EXPORT)
    @PostMapping("/export")
    public void export(HttpServletResponse response, SysUser user)
    {
        List<OaEmployeeVo> list = employeeService.selectEmployeeList(user);
        ExcelUtil<OaEmployeeVo> util = new ExcelUtil<>(OaEmployeeVo.class);
        util.exportExcel(response, list, "员工数据");
    }

    /**
     * 获取员工详细信息
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:query')")
    @GetMapping(value = "/{userId}")
    public AjaxResult getInfo(@PathVariable("userId") Long userId)
    {
        return success(employeeService.selectEmployeeByUserId(userId));
    }

    /**
     * 新增员工（自动创建系统账号，初始密码 123456）
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:add')")
    @Log(title = "员工管理", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody OaEmployeeVo employee)
    {
        employee.setCreateBy(getUsername());
        return toAjax(employeeService.insertEmployee(employee));
    }

    /**
     * 修改员工
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:edit')")
    @Log(title = "员工管理", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody OaEmployeeVo employee)
    {
        employee.setUpdateBy(getUsername());
        return toAjax(employeeService.updateEmployee(employee));
    }

    /**
     * 删除员工（同时删除账号与档案）
     */
    @PreAuthorize("@ss.hasPermi('oa:employee:remove')")
    @Log(title = "员工管理", businessType = BusinessType.DELETE)
    @DeleteMapping("/{userIds}")
    public AjaxResult remove(@PathVariable Long[] userIds)
    {
        return toAjax(employeeService.deleteEmployeeByUserIds(userIds));
    }
}
