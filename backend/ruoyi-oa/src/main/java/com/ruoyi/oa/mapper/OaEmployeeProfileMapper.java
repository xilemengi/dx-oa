package com.ruoyi.oa.mapper;

import java.util.List;
import com.ruoyi.oa.domain.OaEmployeeProfile;

/**
 * 员工档案 数据层
 *
 * @author oa
 */
public interface OaEmployeeProfileMapper
{
    public OaEmployeeProfile selectProfileByUserId(Long userId);

    public OaEmployeeProfile selectProfileByJobNo(String jobNo);

    public List<OaEmployeeProfile> selectProfileByUserIds(List<Long> userIds);

    public int insertProfile(OaEmployeeProfile profile);

    public int updateProfile(OaEmployeeProfile profile);

    public int deleteProfileByUserIds(Long[] userIds);
}
