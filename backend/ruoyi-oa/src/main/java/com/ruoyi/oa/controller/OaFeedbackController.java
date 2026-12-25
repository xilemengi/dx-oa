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
import com.ruoyi.oa.domain.OaFeedback;
import com.ruoyi.oa.service.IOaFeedbackService;

/**
 * 员工诉求反馈（管理端处理） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/feedback")
public class OaFeedbackController extends BaseController
{
    @Autowired
    private IOaFeedbackService feedbackService;

    /**
     * 查询反馈列表
     */
    @PreAuthorize("@ss.hasPermi('oa:feedback:list')")
    @GetMapping("/list")
    public TableDataInfo list(OaFeedback feedback)
    {
        startPage();
        List<OaFeedback> list = feedbackService.selectFeedbackList(feedback);
        return getDataTable(list);
    }

    /**
     * 获取反馈详情
     */
    @PreAuthorize("@ss.hasPermi('oa:feedback:query')")
    @GetMapping(value = "/{feedbackId}")
    public AjaxResult getInfo(@PathVariable("feedbackId") Long feedbackId)
    {
        return success(feedbackService.selectFeedbackById(feedbackId));
    }

    /**
     * 回复反馈
     */
    @PreAuthorize("@ss.hasPermi('oa:feedback:reply')")
    @Log(title = "诉求反馈", businessType = BusinessType.UPDATE)
    @PutMapping("/reply")
    public AjaxResult reply(@RequestBody OaFeedback feedback)
    {
        return toAjax(feedbackService.reply(feedback, getUsername()));
    }

    /**
     * 关闭反馈
     */
    @PreAuthorize("@ss.hasPermi('oa:feedback:reply')")
    @Log(title = "诉求反馈", businessType = BusinessType.UPDATE)
    @PutMapping("/close/{feedbackId}")
    public AjaxResult close(@PathVariable("feedbackId") Long feedbackId)
    {
        return toAjax(feedbackService.close(feedbackId));
    }

    /**
     * 删除反馈
     */
    @PreAuthorize("@ss.hasPermi('oa:feedback:remove')")
    @Log(title = "诉求反馈", businessType = BusinessType.DELETE)
    @DeleteMapping("/{feedbackIds}")
    public AjaxResult remove(@PathVariable Long[] feedbackIds)
    {
        return toAjax(feedbackService.deleteFeedbackByIds(feedbackIds));
    }
}
