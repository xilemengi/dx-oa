package com.ruoyi.oa.controller;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.oa.domain.OaLeaveRequest;
import com.ruoyi.oa.service.IOaLeaveService;

/**
 * 请假审批（管理端） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/leave")
public class OaLeaveController extends BaseController
{
    @Autowired
    private IOaLeaveService leaveService;

    /**
     * 查询请假申请列表
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:list')")
    @GetMapping("/list")
    public TableDataInfo list(OaLeaveRequest leave)
    {
        startPage();
        List<OaLeaveRequest> list = leaveService.selectLeaveList(leave);
        return getDataTable(list);
    }

    /**
     * 获取请假申请详情
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:query')")
    @GetMapping(value = "/{leaveId}")
    public AjaxResult getInfo(@PathVariable("leaveId") Long leaveId)
    {
        return success(leaveService.selectLeaveById(leaveId));
    }

    /**
     * 审批请假申请（通过/驳回）
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:approve')")
    @Log(title = "请假审批", businessType = BusinessType.UPDATE)
    @PutMapping("/approve")
    public AjaxResult approve(@RequestBody OaLeaveRequest body)
    {
        if (body.getLeaveId() == null)
        {
            return error("请假ID不能为空");
        }
        boolean approved = "1".equals(body.getStatus());
        return toAjax(leaveService.approve(body.getLeaveId(), approved, body.getApproveComment(), getUserId()));
    }

    /**
     * 删除请假申请
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:remove')")
    @Log(title = "请假审批", businessType = BusinessType.DELETE)
    @DeleteMapping("/{leaveIds}")
    public AjaxResult remove(@PathVariable Long[] leaveIds)
    {
        return toAjax(leaveService.deleteLeaveByIds(leaveIds));
    }
}
