package com.ruoyi.oa.domain;

import java.util.Date;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.domain.BaseEntity;

/**
 * 文件通知对象 oa_document（管理员上传下发，员工端查看/下载）
 *
 * @author oa
 */
public class OaDocument extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 文件通知ID */
    private Long documentId;

    /** 标题 */
    private String title;

    /** 类型（字典 oa_document_type：1通知 2制度 3文件） */
    private String docType;

    /** 正文内容 */
    private String content;

    /** 附件地址（/profile/...） */
    private String fileUrl;

    /** 附件原始文件名 */
    private String fileName;

    /** 附件大小（字节） */
    private Long fileSize;

    /** 可见范围（0全员 1指定部门） */
    private String scope;

    /** 指定部门ID，逗号分隔 */
    private String deptIds;

    /** 状态（0草稿 1已发布 2已撤回） */
    private String status;

    /** 发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date publishTime;

    /** 发布人 */
    private String publishBy;

    /** 下载次数 */
    private Integer downloadCount;

    /** 显示/查询用：已读人数 */
    private Integer readCount;

    /** 显示/查询用：发布人姓名 */
    private String publishNickName;

    public Long getDocumentId()
    {
        return documentId;
    }

    public void setDocumentId(Long documentId)
    {
        this.documentId = documentId;
    }

    @NotBlank(message = "标题不能为空")
    @Size(min = 0, max = 100, message = "标题长度不能超过100个字符")
    public String getTitle()
    {
        return title;
    }

    public void setTitle(String title)
    {
        this.title = title;
    }

    public String getDocType()
    {
        return docType;
    }

    public void setDocType(String docType)
    {
        this.docType = docType;
    }

    public String getContent()
    {
        return content;
    }

    public void setContent(String content)
    {
        this.content = content;
    }

    public String getFileUrl()
    {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl)
    {
        this.fileUrl = fileUrl;
    }

    public String getFileName()
    {
        return fileName;
    }

    public void setFileName(String fileName)
    {
        this.fileName = fileName;
    }

    public Long getFileSize()
    {
        return fileSize;
    }

    public void setFileSize(Long fileSize)
    {
        this.fileSize = fileSize;
    }

    public String getScope()
    {
        return scope;
    }

    public void setScope(String scope)
    {
        this.scope = scope;
    }

    public String getDeptIds()
    {
        return deptIds;
    }

    public void setDeptIds(String deptIds)
    {
        this.deptIds = deptIds;
    }

    public String getStatus()
    {
        return status;
    }

    public void setStatus(String status)
    {
        this.status = status;
    }

    public Date getPublishTime()
    {
        return publishTime;
    }

    public void setPublishTime(Date publishTime)
    {
        this.publishTime = publishTime;
    }

    public String getPublishBy()
    {
        return publishBy;
    }

    public void setPublishBy(String publishBy)
    {
        this.publishBy = publishBy;
    }

    public Integer getDownloadCount()
    {
        return downloadCount;
    }

    public void setDownloadCount(Integer downloadCount)
    {
        this.downloadCount = downloadCount;
    }

    public Integer getReadCount()
    {
        return readCount;
    }

    public void setReadCount(Integer readCount)
    {
        this.readCount = readCount;
    }

    public String getPublishNickName()
    {
        return publishNickName;
    }

    public void setPublishNickName(String publishNickName)
    {
        this.publishNickName = publishNickName;
    }
}
