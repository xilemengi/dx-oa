package com.ruoyi.oa.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.annotation.Log;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.enums.BusinessType;
import com.ruoyi.common.exception.ServiceException;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.ruoyi.common.constant.Constants;
import com.ruoyi.common.utils.StringUtils;
import com.ruoyi.common.utils.http.HttpUtils;
import com.ruoyi.common.utils.ip.AddressUtils;
import com.ruoyi.common.utils.ip.IpUtils;
import com.ruoyi.oa.domain.OaAttendanceRecord;
import com.ruoyi.oa.domain.OaDocument;
import com.ruoyi.oa.domain.OaEmployeeProfile;
import com.ruoyi.oa.domain.OaEmployeeVo;
import com.ruoyi.oa.domain.OaFeedback;
import com.ruoyi.oa.domain.OaLeaveRequest;
import com.ruoyi.oa.domain.OaSalaryRecord;
import com.ruoyi.oa.service.IOaAttendanceService;
import com.ruoyi.oa.service.IOaDocumentService;
import com.ruoyi.oa.service.IOaEmployeeService;
import com.ruoyi.oa.service.IOaFeedbackService;
import com.ruoyi.oa.service.IOaLeaveService;
import com.ruoyi.oa.service.IOaSalaryService;
import com.ruoyi.system.service.ISysConfigService;

/**
 * 员工手机端（H5） 接口
 * 全部按当前登录人隔离数据，无需额外权限；仅审批类接口要求 oa:leave:approve 权限
 *
 * @author oa
 */
@RestController
@RequestMapping("/mobile")
public class MobileController extends BaseController
{
    @Autowired
    private IOaAttendanceService attendanceService;

    @Autowired
    private IOaLeaveService leaveService;

    @Autowired
    private IOaSalaryService salaryService;

    @Autowired
    private IOaDocumentService documentService;

    @Autowired
    private IOaFeedbackService feedbackService;

    @Autowired
    private IOaEmployeeService employeeService;

    @Autowired
    private ISysConfigService configService;

    /**
     * 公司主体名称（免登录，员工手机端登录页显示）
     */
    @GetMapping("/company")
    public AjaxResult company()
    {
        // 注意用双参重载，避免 String 被当作 msg 而非 data
        return AjaxResult.success("操作成功", configService.selectConfigByKey("oa.company.name"));
    }

    /**
     * 首页聚合：公司名、今日打卡、待办、最新通知
     */
    @GetMapping("/home")
    public AjaxResult home()
    {
        Map<String, Object> data = new HashMap<>();
        data.put("companyName", configService.selectConfigByKey("oa.company.name"));
        OaAttendanceRecord today = attendanceService.selectTodayRecord(getUserId());
        data.put("todayRecord", today);
        data.put("rule", attendanceService.selectEnabledRule());
        boolean canApprove = hasPermi("oa:leave:approve");
        data.put("canApprove", canApprove);
        if (canApprove)
        {
            data.put("pendingLeaveCount", leaveService.countPending());
        }
        data.put("unreadDocCount", documentService.countUnread(getUserId(), getDeptId()));
        List<OaDocument> latestDocs = documentService.selectVisibleList(getUserId(), getDeptId(), null);
        if (latestDocs.size() > 3)
        {
            latestDocs = latestDocs.subList(0, 3);
        }
        data.put("latestDocs", latestDocs);
        return success(data);
    }

    /**
     * 打卡
     * 位置优先取前端定位（高德JS或浏览器定位）；为空时按 IP 归属地兜底：
     * 公网IP → 直接解析省市；内网IP → 解析服务器公网出口归属地（即公司所在省市）
     */
    @Log(title = "员工打卡", businessType = BusinessType.INSERT)
    @PostMapping("/punch")
    public AjaxResult punch(@RequestBody(required = false) Map<String, String> body)
    {
        String location = body == null ? "" : StringUtils.substring(body.getOrDefault("location", ""), 0, 200);
        String ip = IpUtils.getIpAddr();
        if (StringUtils.isEmpty(location))
        {
            try
            {
                if (IpUtils.internalIp(ip))
                {
                    location = queryServerLocation();
                    if (StringUtils.isNotEmpty(location) && !"XX XX".equals(location))
                    {
                        location = location + "（公司网络 · IP：" + ip + "）";
                    }
                    else
                    {
                        location = "内网IP（IP：" + ip + "）";
                    }
                }
                else
                {
                    location = AddressUtils.getRealAddressByIP(ip);
                    if (StringUtils.isEmpty(location) || "XX XX".equals(location))
                    {
                        location = "";
                    }
                    else
                    {
                        location = location + "（IP：" + ip + "）";
                    }
                }
            }
            catch (Exception e)
            {
                logger.warn("打卡IP归属地解析失败: {}", e.getMessage());
            }
        }
        OaAttendanceRecord record = attendanceService.punch(getUserId(), location, ip);
        return success(record);
    }

    /**
     * 查询服务器公网出口 IP 的归属地（不传 ip 参数时 pconline 默认查调用方）
     */
    private String queryServerLocation()
    {
        try
        {
            String rspStr = HttpUtils.sendGet("https://whois.pconline.com.cn/ipJson.jsp", "json=true", Constants.GBK);
            if (StringUtils.isNotEmpty(rspStr))
            {
                JSONObject obj = JSON.parseObject(rspStr);
                String region = obj.getString("pro");
                String city = obj.getString("city");
                if (StringUtils.isNotEmpty(region))
                {
                    return String.format("%s %s", region, city);
                }
            }
        }
        catch (Exception e)
        {
            logger.warn("服务器出口归属地解析失败: {}", e.getMessage());
        }
        return "";
    }

    /**
     * 本人月度考勤
     */
    @GetMapping("/attendance/month")
    public AjaxResult attendanceMonth(@RequestParam("ym") String ym)
    {
        return success(attendanceService.selectMyMonth(getUserId(), ym));
    }

    /**
     * 本人请假列表（可按月份/状态筛选）
     */
    @GetMapping("/leave/list")
    public AjaxResult leaveList(@RequestParam(required = false) String month, @RequestParam(required = false) String status)
    {
        return success(leaveService.selectMine(getUserId(), month, status));
    }

    /**
     * 提交请假申请
     */
    @Log(title = "请假申请", businessType = BusinessType.INSERT)
    @PostMapping("/leave/apply")
    public AjaxResult leaveApply(@RequestBody OaLeaveRequest leave)
    {
        leave.setUserId(getUserId());
        leave.setCreateBy(getUsername());
        return toAjax(leaveService.apply(leave));
    }

    /**
     * 撤回本人请假申请
     */
    @Log(title = "请假撤回", businessType = BusinessType.UPDATE)
    @PostMapping("/leave/cancel/{leaveId}")
    public AjaxResult leaveCancel(@PathVariable Long leaveId)
    {
        return toAjax(leaveService.cancel(leaveId, getUserId()));
    }

    /**
     * 待审批列表（仅审批权限）
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:approve')")
    @GetMapping("/leave/approvals")
    public TableDataInfo approvals()
    {
        OaLeaveRequest query = new OaLeaveRequest();
        query.setStatus("0");
        startPage();
        List<OaLeaveRequest> list = leaveService.selectLeaveList(query);
        return getDataTable(list);
    }

    /**
     * 审批（通过/驳回），仅审批权限
     */
    @PreAuthorize("@ss.hasPermi('oa:leave:approve')")
    @Log(title = "请假审批", businessType = BusinessType.UPDATE)
    @PostMapping("/leave/approve")
    public AjaxResult leaveApprove(@RequestBody OaLeaveRequest body)
    {
        if (body.getLeaveId() == null)
        {
            return error("请假ID不能为空");
        }
        boolean approved = "1".equals(body.getStatus());
        return toAjax(leaveService.approve(body.getLeaveId(), approved, body.getApproveComment(), getUserId()));
    }

    /**
     * 本人已发布的工资条列表
     */
    @GetMapping("/salary/list")
    public AjaxResult salaryList()
    {
        return success(salaryService.selectMine(getUserId()));
    }

    /**
     * 本人工资条详情（仅限本人已发布数据）
     */
    @GetMapping("/salary/{salaryId}")
    public AjaxResult salaryDetail(@PathVariable Long salaryId)
    {
        OaSalaryRecord salary = salaryService.selectSalaryById(salaryId);
        if (salary == null || !"1".equals(salary.getStatus()) || !getUserId().equals(salary.getUserId()))
        {
            throw new ServiceException("工资条不存在或未发布");
        }
        return success(salary);
    }

    /**
     * 可见的文件通知列表（分页）
     */
    @GetMapping("/doc/list")
    public TableDataInfo docList(@RequestParam(required = false) String docType)
    {
        startPage();
        List<OaDocument> list = documentService.selectVisibleList(getUserId(), getDeptId(), docType);
        return getDataTable(list);
    }

    /**
     * 文件通知详情（自动记录已读）
     */
    @GetMapping("/doc/{documentId}")
    public AjaxResult docDetail(@PathVariable Long documentId)
    {
        OaDocument doc = documentService.selectVisibleById(documentId, getUserId(), getDeptId());
        documentService.markRead(documentId, getUserId());
        return success(doc);
    }

    /**
     * 附件下载（计数并返回附件地址）
     */
    @Log(title = "文件下载", businessType = BusinessType.EXPORT)
    @PostMapping("/doc/download/{documentId}")
    public AjaxResult docDownload(@PathVariable Long documentId)
    {
        OaDocument doc = documentService.selectVisibleById(documentId, getUserId(), getDeptId());
        if (StringUtils.isEmpty(doc.getFileUrl()))
        {
            throw new ServiceException("该通知没有附件");
        }
        documentService.increaseDownload(documentId);
        AjaxResult result = success();
        result.put("fileUrl", doc.getFileUrl());
        result.put("fileName", doc.getFileName());
        return result;
    }

    /**
     * 本人反馈列表
     */
    @GetMapping("/feedback/list")
    public AjaxResult feedbackList()
    {
        return success(feedbackService.selectMine(getUserId()));
    }

    /**
     * 提交反馈
     */
    @Log(title = "诉求反馈", businessType = BusinessType.INSERT)
    @PostMapping("/feedback")
    public AjaxResult feedbackAdd(@RequestBody OaFeedback feedback)
    {
        feedback.setUserId(getUserId());
        feedback.setCreateBy(getUsername());
        return toAjax(feedbackService.insertFeedback(feedback));
    }

    /**
     * 个人中心：本人信息+档案
     */
    @GetMapping("/profile")
    public AjaxResult profile()
    {
        OaEmployeeVo vo = employeeService.selectEmployeeByUserId(getUserId());
        if (vo != null)
        {
            vo.setPassword(null);
        }
        return success(vo);
    }

    /**
     * 简易权限判断（含超管通配）
     */
    private boolean hasPermi(String permission)
    {
        try
        {
            java.util.Set<String> perms = getLoginUser().getPermissions();
            return perms != null && (perms.contains("*:*:*") || perms.contains(permission));
        }
        catch (Exception e)
        {
            return false;
        }
    }
}
