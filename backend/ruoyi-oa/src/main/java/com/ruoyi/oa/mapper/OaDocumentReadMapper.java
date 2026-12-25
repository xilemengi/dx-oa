package com.ruoyi.oa.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.oa.domain.OaDocumentRead;

/**
 * 文件通知已读记录 数据层
 *
 * @author oa
 */
public interface OaDocumentReadMapper
{
    public OaDocumentRead selectReadRecord(@Param("documentId") Long documentId, @Param("userId") Long userId);

    public List<OaDocumentRead> selectReadUserList(@Param("documentId") Long documentId, @Param("nickName") String nickName);

    public int insertRead(OaDocumentRead read);

    public int countReadByDocument(Long documentId);
}
