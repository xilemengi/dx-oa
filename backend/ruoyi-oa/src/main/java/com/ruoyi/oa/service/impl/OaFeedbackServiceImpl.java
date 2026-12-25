package com.ruoyi.oa.service.impl;

import java.util.Date;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.DateUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaFeedback;
import com.ruoyi.oa.mapper.OaFeedbackMapper;
import com.ruoyi.oa.service.IOaFeedbackService;

/**
 * 员工诉求反馈 业务实现
 *
 * @author oa
 */
@Service
public class OaFeedbackServiceImpl implements IOaFeedbackService
{
    @Autowired
    private OaFeedbackMapper feedbackMapper;

    @Override
    public List<OaFeedback> selectFeedbackList(OaFeedback feedback)
    {
        return feedbackMapper.selectFeedbackList(feedback);
    }

    @Override
    public List<OaFeedback> selectMine(Long userId)
    {
        return feedbackMapper.selectFeedbackListByUser(userId);
    }

    @Override
    public OaFeedback selectFeedbackById(Long feedbackId)
    {
        return feedbackMapper.selectFeedbackById(feedbackId);
    }

    @Override
    public int insertFeedback(OaFeedback feedback)
    {
        feedback.setStatus("0");
        feedback.setCreateTime(DateUtils.getNowDate());
        return feedbackMapper.insertFeedback(feedback);
    }

    @Override
    public int reply(OaFeedback feedback, String operator)
    {
        OaFeedback db = feedbackMapper.selectFeedbackById(feedback.getFeedbackId());
        if (db == null)
        {
            throw new ServiceException("反馈不存在");
        }
        if (StringUtils.isEmpty(feedback.getReplyContent()))
        {
            throw new ServiceException("回复内容不能为空");
        }
        OaFeedback update = new OaFeedback();
        update.setFeedbackId(feedback.getFeedbackId());
        update.setReplyContent(feedback.getReplyContent());
        update.setReplyBy(operator);
        update.setReplyTime(DateUtils.getNowDate());
        update.setStatus("1");
        update.setUpdateBy(operator);
        return feedbackMapper.updateFeedback(update);
    }

    @Override
    public int close(Long feedbackId)
    {
        OaFeedback db = feedbackMapper.selectFeedbackById(feedbackId);
        if (db == null)
        {
            throw new ServiceException("反馈不存在");
        }
        OaFeedback update = new OaFeedback();
        update.setFeedbackId(feedbackId);
        update.setStatus("2");
        return feedbackMapper.updateFeedback(update);
    }

    @Override
    public int deleteFeedbackByIds(Long[] feedbackIds)
    {
        return feedbackMapper.deleteFeedbackByIds(feedbackIds);
    }

    @Override
    public int countPending()
    {
        return feedbackMapper.countPending();
    }
}
