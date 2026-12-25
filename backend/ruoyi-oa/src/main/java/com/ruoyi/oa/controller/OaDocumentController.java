package com.ruoyi.oa.controller;

import java.util.List;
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
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaDocument;
import com.ruoyi.oa.domain.OaDocumentRead;
import com.ruoyi.oa.service.IOaDocumentService;

/**
 * 文件通知（管理端：上传下发、撤回、已读统计） 接口
 *
 * @author oa
 */
@RestController
@RequestMapping("/oa/document")
public class OaDocumentController extends BaseController
{
    @Autowired
    private IOaDocumentService documentService;

    /**
     * 查询文件通知列表（管理端全部）
     */
    @PreAuthorize("@ss.hasPermi('oa:document:list')")
    @GetMapping("/list")
    public TableDataInfo list(OaDocument document)
    {
        startPage();
        List<OaDocument> list = documentService.selectDocumentList(document);
        return getDataTable(list);
    }

    /**
     * 获取文件通知详情
     */
    @PreAuthorize("@ss.hasPermi('oa:document:query')")
    @GetMapping(value = "/{documentId}")
    public AjaxResult getInfo(@PathVariable("documentId") Long documentId)
    {
        return success(documentService.selectDocumentById(documentId));
    }

    /**
     * 新增文件通知（status=0 存草稿，status=1 直接发布）
     */
    @PreAuthorize("@ss.hasPermi('oa:document:add')")
    @Log(title = "文件通知", businessType = BusinessType.INSERT)
    @PostMapping
    public AjaxResult add(@RequestBody OaDocument document)
    {
        document.setCreateBy(getUsername());
        if ("1".equals(document.getStatus()))
        {
            document.setPublishBy(getUsername());
        }
        return toAjax(documentService.insertDocument(document));
    }

    /**
     * 修改文件通知
     */
    @PreAuthorize("@ss.hasPermi('oa:document:edit')")
    @Log(title = "文件通知", businessType = BusinessType.UPDATE)
    @PutMapping
    public AjaxResult edit(@RequestBody OaDocument document)
    {
        document.setUpdateBy(getUsername());
        return toAjax(documentService.updateDocument(document));
    }

    /**
     * 发布文件通知
     */
    @PreAuthorize("@ss.hasPermi('oa:document:edit')")
    @Log(title = "文件通知", businessType = BusinessType.UPDATE)
    @PostMapping("/publish")
    public AjaxResult publish(@RequestBody Long[] documentIds)
    {
        return toAjax(documentService.publish(documentIds, getUsername()));
    }

    /**
     * 撤回文件通知
     */
    @PreAuthorize("@ss.hasPermi('oa:document:edit')")
    @Log(title = "文件通知", businessType = BusinessType.UPDATE)
    @PostMapping("/withdraw")
    public AjaxResult withdraw(@RequestBody Long[] documentIds)
    {
        return toAjax(documentService.withdraw(documentIds));
    }

    /**
     * 删除文件通知
     */
    @PreAuthorize("@ss.hasPermi('oa:document:remove')")
    @Log(title = "文件通知", businessType = BusinessType.DELETE)
    @DeleteMapping("/{documentIds}")
    public AjaxResult remove(@PathVariable Long[] documentIds)
    {
        return toAjax(documentService.deleteDocumentByIds(documentIds));
    }

    /**
     * 已读人员列表
     */
    @PreAuthorize("@ss.hasPermi('oa:document:list')")
    @GetMapping("/readUsers")
    public TableDataInfo readUsers(Long documentId, String nickName)
    {
        startPage();
        List<OaDocumentRead> list = documentService.selectReadUserList(documentId, nickName);
        return getDataTable(list);
    }
}
