package com.ruoyi.oa.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.oa.domain.OaDocument;

/**
 * 文件通知 数据层
 *
 * @author oa
 */
public interface OaDocumentMapper
{
    public OaDocument selectDocumentById(Long documentId);

    public List<OaDocument> selectDocumentList(OaDocument document);

    public List<OaDocument> selectVisibleDocumentList(@Param("userId") Long userId, @Param("deptId") Long deptId, @Param("docType") String docType);

    public int countUnread(@Param("userId") Long userId, @Param("deptId") Long deptId);

    public int insertDocument(OaDocument document);

    public int updateDocument(OaDocument document);

    public int deleteDocumentByIds(Long[] documentIds);
}
