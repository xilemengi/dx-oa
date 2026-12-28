package com.ruoyi.oa.service.impl;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.github.pagehelper.Page;
import com.ruoyi.common.core.domain.entity.SysRole;
import com.ruoyi.common.core.domain.entity.SysUser;
import com.ruoyi.common.exception.ServiceException;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.oa.domain.OaEmployeeProfile;
import com.ruoyi.oa.domain.OaEmployeeVo;
import com.ruoyi.oa.mapper.OaEmployeeProfileMapper;
import com.ruoyi.oa.service.IOaEmployeeService;
import com.ruoyi.system.service.ISysUserService;

/**
 * 员工管理（用户+档案） 业务实现
 *
 * @author oa
 */
@Service
public class OaEmployeeServiceImpl implements IOaEmployeeService
{
    /** 新员工默认角色：外包员工 */
    public static final Long DEFAULT_ROLE_ID = 2L;

    /** 新员工默认初始密码 */
    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    private ISysUserService userService;

    @Autowired
    private OaEmployeeProfileMapper profileMapper;

    @Override
    public List<OaEmployeeVo> selectEmployeeList(SysUser user)
    {
        List<SysUser> users = userService.selectUserList(user);
        List<OaEmployeeVo> vos = new ArrayList<>();
        if (users.isEmpty())
        {
            return vos;
        }
        Map<Long, OaEmployeeProfile> profileMap = new HashMap<>();
        List<Long> userIds = new ArrayList<>();
        for (SysUser u : users)
        {
            userIds.add(u.getUserId());
        }
        for (OaEmployeeProfile p : profileMapper.selectProfileByUserIds(userIds))
        {
            profileMap.put(p.getUserId(), p);
        }
        for (SysUser u : users)
        {
            OaEmployeeVo vo = new OaEmployeeVo();
            BeanUtils.copyProperties(u, vo);
            OaEmployeeProfile p = profileMap.get(u.getUserId());
            if (p != null)
            {
                vo.setJobNo(p.getJobNo());
                vo.setHireDate(p.getHireDate());
                vo.setEmploymentType(p.getEmploymentType());
                vo.setPositionName(p.getPositionName());
            }
            vos.add(vo);
        }
        // startPage() 只分页了上面的 selectUserList 查询；本方法返回的是手工组装的列表，
        // 若不把第一条查询的真实总数转移过来，分页器会把 total 当成"当页行数"
        // （表现为首页 pageSize=1 时统计"在职员工"恒等于 1）
        if (users instanceof Page<?> page)
        {
            Page<OaEmployeeVo> pageVos = new Page<>(page.getPageNum(), page.getPageSize());
            pageVos.setTotal(page.getTotal());
            pageVos.addAll(vos);
            return pageVos;
        }
        return vos;
    }

    @Override
    public OaEmployeeVo selectEmployeeByUserId(Long userId)
    {
        SysUser user = userService.selectUserById(userId);
        if (user == null)
        {
            return null;
        }
        OaEmployeeVo vo = new OaEmployeeVo();
        BeanUtils.copyProperties(user, vo);
        OaEmployeeProfile p = profileMapper.selectProfileByUserId(userId);
        if (p != null)
        {
            vo.setJobNo(p.getJobNo());
            vo.setHireDate(p.getHireDate());
            vo.setEmploymentType(p.getEmploymentType());
            vo.setPositionName(p.getPositionName());
        }
        return vo;
    }

    @Override
    @Transactional
    public int insertEmployee(OaEmployeeVo employee)
    {
        SysUser user = new SysUser();
        BeanUtils.copyProperties(employee, user);
        if (StringUtils.isEmpty(user.getUserName()))
        {
            throw new ServiceException("登录账号不能为空");
        }
        if (StringUtils.isEmpty(user.getNickName()))
        {
            throw new ServiceException("员工姓名不能为空");
        }
        if (StringUtils.isNotEmpty(employee.getJobNo()) && profileMapper.selectProfileByJobNo(employee.getJobNo()) != null)
        {
            throw new ServiceException("工号[" + employee.getJobNo() + "]已存在");
        }
        user.setUserId(null);
        if (!userService.checkUserNameUnique(user))
        {
            throw new ServiceException("登录账号[" + user.getUserName() + "]已存在");
        }
        String password = StringUtils.isEmpty(user.getPassword()) ? DEFAULT_PASSWORD : user.getPassword();
        user.setPassword(SecurityUtils.encryptPassword(password));
        if (StringUtils.isEmpty(user.getStatus()))
        {
            user.setStatus("0");
        }
        user.setDelFlag("0");
        if (user.getRoleIds() == null || user.getRoleIds().length == 0)
        {
            user.setRoleIds(new Long[] { DEFAULT_ROLE_ID });
        }
        int rows = userService.insertUser(user);
        OaEmployeeProfile profile = buildProfile(employee);
        profile.setUserId(user.getUserId());
        profileMapper.insertProfile(profile);
        return rows;
    }

    @Override
    @Transactional
    public int updateEmployee(OaEmployeeVo employee)
    {
        SysUser exist = userService.selectUserById(employee.getUserId());
        if (exist == null)
        {
            throw new ServiceException("员工不存在");
        }
        userService.checkUserAllowed(exist);
        SysUser user = new SysUser();
        BeanUtils.copyProperties(exist, user);
        if (StringUtils.isNotEmpty(employee.getUserName()) && !employee.getUserName().equals(exist.getUserName()))
        {
            user.setUserName(employee.getUserName());
            if (!userService.checkUserNameUnique(user))
            {
                throw new ServiceException("登录账号[" + employee.getUserName() + "]已存在");
            }
        }
        user.setDeptId(employee.getDeptId());
        user.setNickName(employee.getNickName());
        user.setPhonenumber(employee.getPhonenumber());
        user.setEmail(employee.getEmail());
        user.setSex(employee.getSex());
        user.setStatus(employee.getStatus());
        user.setRemark(employee.getRemark());
        user.setPostIds(employee.getPostIds());
        Long[] roleIds = employee.getRoleIds();
        if (roleIds == null || roleIds.length == 0)
        {
            List<Long> ids = new ArrayList<>();
            for (SysRole r : exist.getRoles())
            {
                ids.add(r.getRoleId());
            }
            roleIds = ids.toArray(new Long[0]);
        }
        user.setRoleIds(roleIds);
        int rows = userService.updateUser(user);
        OaEmployeeProfile profile = buildProfile(employee);
        profile.setUserId(employee.getUserId());
        if (profileMapper.selectProfileByUserId(employee.getUserId()) == null)
        {
            profileMapper.insertProfile(profile);
        }
        else
        {
            profileMapper.updateProfile(profile);
        }
        return rows;
    }

    @Override
    @Transactional
    public int deleteEmployeeByUserIds(Long[] userIds)
    {
        for (Long userId : userIds)
        {
            SysUser user = userService.selectUserById(userId);
            if (user == null)
            {
                continue;
            }
            userService.checkUserAllowed(user);
            if (userId.equals(SecurityUtils.getUserId()))
            {
                throw new ServiceException("不能删除当前登录员工");
            }
        }
        int rows = userService.deleteUserByIds(userIds);
        profileMapper.deleteProfileByUserIds(userIds);
        return rows;
    }

    private OaEmployeeProfile buildProfile(OaEmployeeVo employee)
    {
        OaEmployeeProfile profile = new OaEmployeeProfile();
        profile.setJobNo(employee.getJobNo());
        profile.setHireDate(employee.getHireDate());
        profile.setEmploymentType(StringUtils.isEmpty(employee.getEmploymentType()) ? "1" : employee.getEmploymentType());
        profile.setPositionName(employee.getPositionName());
        return profile;
    }
}
