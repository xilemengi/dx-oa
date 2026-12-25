package com.ruoyi.oa.service;

import java.util.List;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.oa.domain.OaEmployeeVo;

/**
 * 员工管理（用户+档案） 业务层
 *
 * @author oa
 */
public interface IOaEmployeeService
{
    public List<OaEmployeeVo> selectEmployeeList(SysUser user);

    public OaEmployeeVo selectEmployeeByUserId(Long userId);

    public int insertEmployee(OaEmployeeVo employee);

    public int updateEmployee(OaEmployeeVo employee);

    public int deleteEmployeeByUserIds(Long[] userIds);
}
