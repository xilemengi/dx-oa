package com.ruoyi.oa.mapper;

import java.util.List;
import com.ruoyi.oa.domain.OaFeedback;

/**
 * 员工诉求反馈 数据层
 *
 * @author oa
 */
public interface OaFeedbackMapper
{
    public OaFeedback selectFeedbackById(Long feedbackId);

    public List<OaFeedback> selectFeedbackList(OaFeedback feedback);

    public List<OaFeedback> selectFeedbackListByUser(Long userId);

    public int countPending();

    public int insertFeedback(OaFeedback feedback);

    public int updateFeedback(OaFeedback feedback);

    public int deleteFeedbackByIds(Long[] feedbackIds);
}
