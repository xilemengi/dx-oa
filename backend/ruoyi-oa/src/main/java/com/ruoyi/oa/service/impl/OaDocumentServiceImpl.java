package com.ruoyi.oa.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaDocument;
import com.ruoyi.oa.domain.OaDocumentRead;
import com.ruoyi.oa.mapper.OaDocumentMapper;
import com.ruoyi.oa.mapper.OaDocumentReadMapper;
import com.ruoyi.oa.service.IOaDocumentService;

/**
 * 文件通知 业务实现
 *
 * @author oa
 */
@Service
public class OaDocumentServiceImpl implements IOaDocumentService
{
    @Autowired
    private OaDocumentMapper documentMapper;

    @Autowired
    private OaDocumentReadMapper readMapper;

    @Override
    public List<OaDocument> selectDocumentList(OaDocument document)
    {
        return documentMapper.selectDocumentList(document);
    }

    @Override
    public List<OaDocument> selectVisibleList(Long userId, Long deptId, String docType)
    {
        return documentMapper.selectVisibleDocumentList(userId, deptId, docType);
    }

    @Override
    public OaDocument selectDocumentById(Long documentId)
    {
        return documentMapper.selectDocumentById(documentId);
    }

    @Override
    public OaDocument selectVisibleById(Long documentId, Long userId, Long deptId)
    {
        OaDocument doc = documentMapper.selectDocumentById(documentId);
        if (doc == null)
        {
            throw new ServiceException("文件通知不存在");
        }
        boolean visible = "1".equals(doc.getStatus())
                && ("0".equals(doc.getScope()) || (deptId != null && StringUtils.isNotEmpty(doc.getDeptIds())
                        && List.of(doc.getDeptIds().split(",")).contains(String.valueOf(deptId))));
        if (!visible)
        {
            throw new ServiceException("该内容不在您的可见范围内");
        }
        return doc;
    }

    @Override
    public int insertDocument(OaDocument document)
    {
        if (document.getStatus() == null)
        {
            document.setStatus("0");
        }
        if ("1".equals(document.getStatus()))
        {
            document.setPublishTime(DateUtils.getNowDate());
        }
        return documentMapper.insertDocument(document);
    }

    @Override
    public int updateDocument(OaDocument document)
    {
        return documentMapper.updateDocument(document);
    }

    @Override
    @Transactional
    public int publish(Long[] documentIds, String operator)
    {
        int rows = 0;
        for (Long id : documentIds)
        {
            OaDocument update = new OaDocument();
            update.setDocumentId(id);
            update.setStatus("1");
            update.setPublishTime(DateUtils.getNowDate());
            update.setPublishBy(operator);
            update.setUpdateBy(operator);
            rows += documentMapper.updateDocument(update);
        }
        return rows;
    }

    @Override
    public int withdraw(Long[] documentIds)
    {
        int rows = 0;
        for (Long id : documentIds)
        {
            OaDocument update = new OaDocument();
            update.setDocumentId(id);
            update.setStatus("2");
            rows += documentMapper.updateDocument(update);
        }
        return rows;
    }

    @Override
    @Transactional
    public int deleteDocumentByIds(Long[] documentIds)
    {
        return documentMapper.deleteDocumentByIds(documentIds);
    }

    @Override
    public void markRead(Long documentId, Long userId)
    {
        if (readMapper.selectReadRecord(documentId, userId) != null)
        {
            return;
        }
        OaDocumentRead read = new OaDocumentRead();
        read.setDocumentId(documentId);
        read.setUserId(userId);
        read.setReadTime(DateUtils.getNowDate());
        readMapper.insertRead(read);
    }

    @Override
    public List<OaDocumentRead> selectReadUserList(Long documentId, String nickName)
    {
        return readMapper.selectReadUserList(documentId, nickName);
    }

    @Override
    public int increaseDownload(Long documentId)
    {
        OaDocument doc = documentMapper.selectDocumentById(documentId);
        if (doc == null)
        {
            return 0;
        }
        OaDocument update = new OaDocument();
        update.setDocumentId(documentId);
        update.setDownloadCount(doc.getDownloadCount() == null ? 1 : doc.getDownloadCount() + 1);
        return documentMapper.updateDocument(update);
    }

    @Override
    public int countUnread(Long userId, Long deptId)
    {
        return documentMapper.countUnread(userId, deptId);
    }
}
