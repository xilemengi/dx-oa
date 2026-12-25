package com.ruoyi.oa.service;

import java.util.List;
import com.ruoyi.oa.domain.OaFeedback;

/**
 * 员工诉求反馈 业务层
 *
 * @author oa
 */
public interface IOaFeedbackService
{
    public List<OaFeedback> selectFeedbackList(OaFeedback feedback);

    public List<OaFeedback> selectMine(Long userId);

    public OaFeedback selectFeedbackById(Long feedbackId);

    public int insertFeedback(OaFeedback feedback);

    public int reply(OaFeedback feedback, String operator);

    public int close(Long feedbackId);

    public int deleteFeedbackByIds(Long[] feedbackIds);

    public int countPending();
}
