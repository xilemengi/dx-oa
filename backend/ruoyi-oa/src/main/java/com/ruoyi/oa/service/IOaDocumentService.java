package com.ruoyi.oa.service;

import java.util.List;
import com.ruoyi.oa.domain.OaDocument;
import com.ruoyi.oa.domain.OaDocumentRead;

/**
 * 文件通知 业务层
 *
 * @author oa
 */
public interface IOaDocumentService
{
    public List<OaDocument> selectDocumentList(OaDocument document);

    public List<OaDocument> selectVisibleList(Long userId, Long deptId, String docType);

    public OaDocument selectDocumentById(Long documentId);

    public OaDocument selectVisibleById(Long documentId, Long userId, Long deptId);

    public int insertDocument(OaDocument document);

    public int updateDocument(OaDocument document);

    public int publish(Long[] documentIds, String operator);

    public int withdraw(Long[] documentIds);

    public int deleteDocumentByIds(Long[] documentIds);

    public void markRead(Long documentId, Long userId);

    public List<OaDocumentRead> selectReadUserList(Long documentId, String nickName);

    public int increaseDownload(Long documentId);

    public int countUnread(Long userId, Long deptId);
}
