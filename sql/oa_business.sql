/* 强制初始化连接使用 utf8mb4（docker-entrypoint 在 LANG=POSIX 下默认 latin1，否则中文全部双重编码乱码） */
SET NAMES utf8mb4;
-- =============================================================
-- OA人事业务模块 初始化脚本
-- 依赖：先执行官方 sql/ry_2026xxxx.sql 与 sql/quartz.sql
-- 内容：业务表、菜单权限、字典、系统参数、考勤规则、演示数据、去若依品牌化
-- =============================================================

-- ----------------------------
-- 1. 员工档案表（与 sys_user 一对一）
-- ----------------------------
drop table if exists oa_employee_profile;
create table oa_employee_profile (
  profile_id        bigint(20)      not null auto_increment    comment '档案ID',
  user_id           bigint(20)      not null                   comment '用户ID（sys_user）',
  job_no            varchar(30)     default ''                 comment '工号',
  hire_date         date            default null               comment '入职日期',
  employment_type   varchar(2)      default '1'                comment '用工类型（1全职外包 2实习 3兼职）',
  position_name     varchar(50)     default ''                 comment '岗位',
  primary key (profile_id),
  unique key uk_profile_user (user_id)
) engine=innodb auto_increment=100 comment = '员工档案表';

-- ----------------------------
-- 2. 考勤规则表
-- ----------------------------
drop table if exists oa_attendance_rule;
create table oa_attendance_rule (
  rule_id             bigint(20)    not null auto_increment    comment '规则ID',
  rule_name           varchar(50)   default ''                 comment '规则名称',
  work_start          time          not null default '09:00:00' comment '上班时间',
  work_end            time          not null default '18:00:00' comment '下班时间',
  late_grace_minutes  int(4)        default 10                 comment '迟到容忍分钟',
  enable_makeup       char(1)       default '1'                comment '是否允许补卡申请（预留）',
  status              char(1)       default '0'                comment '状态（0启用 1停用）',
  create_by           varchar(64)   default ''                 comment '创建者',
  create_time         datetime                                 comment '创建时间',
  update_by           varchar(64)   default ''                 comment '更新者',
  update_time         datetime                                 comment '更新时间',
  remark              varchar(500)  default null               comment '备注',
  primary key (rule_id)
) engine=innodb auto_increment=10 comment = '考勤规则表';

-- ----------------------------
-- 3. 考勤打卡记录表
-- ----------------------------
drop table if exists oa_attendance_record;
create table oa_attendance_record (
  record_id          bigint(20)     not null auto_increment    comment '记录ID',
  user_id            bigint(20)     not null                   comment '员工用户ID',
  work_date          date           not null                   comment '考勤日期',
  clock_in           datetime       default null               comment '上班打卡时间',
  clock_in_ip        varchar(50)    default ''                 comment '上班打卡IP',
  clock_in_location  varchar(200)   default ''                 comment '上班打卡位置',
  clock_out          datetime       default null               comment '下班打卡时间',
  clock_out_ip       varchar(50)    default ''                 comment '下班打卡IP',
  clock_out_location varchar(200)   default ''                 comment '下班打卡位置',
  status             char(1)        default '0'                comment '状态（0正常 1迟到 2早退 3缺卡 4补卡）',
  remark             varchar(200)   default null               comment '备注（补卡原因等）',
  create_by          varchar(64)    default ''                 comment '创建者',
  create_time        datetime                                  comment '创建时间',
  update_by          varchar(64)    default ''                 comment '更新者',
  update_time        datetime                                  comment '更新时间',
  primary key (record_id),
  unique key uk_att_user_date (user_id, work_date),
  key idx_att_date (work_date)
) engine=innodb auto_increment=100 comment = '考勤打卡记录表';

-- ----------------------------
-- 4. 请假申请表
-- ----------------------------
drop table if exists oa_leave_request;
create table oa_leave_request (
  leave_id         bigint(20)     not null auto_increment    comment '请假ID',
  user_id          bigint(20)     not null                   comment '申请人用户ID',
  leave_type       varchar(2)     not null                   comment '请假类型（字典 oa_leave_type）',
  start_time       datetime       not null                   comment '开始时间',
  end_time         datetime       not null                   comment '结束时间',
  duration         decimal(5,1)   default 0                  comment '时长（天）',
  reason           varchar(500)   default ''                 comment '请假事由',
  attachment       varchar(500)   default ''                 comment '附件地址',
  status           char(1)        default '0'                comment '状态（0待审批 1已通过 2已驳回 3已撤回）',
  approver_id      bigint(20)     default null               comment '审批人用户ID',
  approve_time     datetime       default null               comment '审批时间',
  approve_comment  varchar(200)   default ''                 comment '审批意见',
  create_by        varchar(64)    default ''                 comment '创建者',
  create_time      datetime                                  comment '创建时间',
  update_by        varchar(64)    default ''                 comment '更新者',
  update_time      datetime                                  comment '更新时间',
  remark           varchar(500)   default null               comment '备注',
  primary key (leave_id),
  key idx_leave_user (user_id),
  key idx_leave_status (status)
) engine=innodb auto_increment=100 comment = '请假申请表';

-- ----------------------------
-- 5. 月度薪酬明细表
-- ----------------------------
drop table if exists oa_salary_record;
create table oa_salary_record (
  salary_id        bigint(20)     not null auto_increment    comment '薪酬ID',
  user_id          bigint(20)     not null                   comment '员工用户ID',
  salary_month     varchar(7)     not null                   comment '薪酬月份（yyyy-MM）',
  base_salary      decimal(12,2)  default 0                  comment '基本工资',
  post_salary      decimal(12,2)  default 0                  comment '岗位工资',
  overtime_pay     decimal(12,2)  default 0                  comment '加班费',
  bonus            decimal(12,2)  default 0                  comment '奖金',
  allowance        decimal(12,2)  default 0                  comment '补贴',
  other_add        decimal(12,2)  default 0                  comment '其他应发',
  social_insurance decimal(12,2)  default 0                  comment '个人社保',
  housing_fund     decimal(12,2)  default 0                  comment '个人公积金',
  tax              decimal(12,2)  default 0                  comment '个人所得税',
  other_deduction  decimal(12,2)  default 0                  comment '其他扣款',
  deduction_note   varchar(200)   default ''                 comment '扣款说明',
  net_pay          decimal(12,2)  default 0                  comment '实发工资',
  status           char(1)        default '0'                comment '状态（0未发布 1已发布）',
  publish_time     datetime       default null               comment '发布时间',
  publish_by       varchar(64)    default ''                 comment '发布人',
  create_by        varchar(64)    default ''                 comment '创建者',
  create_time      datetime                                  comment '创建时间',
  update_by        varchar(64)    default ''                 comment '更新者',
  update_time      datetime                                  comment '更新时间',
  remark           varchar(500)   default null               comment '备注',
  primary key (salary_id),
  unique key uk_salary_user_month (user_id, salary_month),
  key idx_salary_month (salary_month)
) engine=innodb auto_increment=100 comment = '月度薪酬明细表';

-- ----------------------------
-- 6. 文件通知表 + 已读记录表
-- ----------------------------
drop table if exists oa_document;
create table oa_document (
  document_id      bigint(20)     not null auto_increment    comment '文件通知ID',
  title            varchar(100)   not null                   comment '标题',
  doc_type         varchar(2)     default '1'                comment '类型（字典 oa_document_type：1通知 2制度 3文件）',
  content          text                                      comment '正文内容',
  file_url         varchar(500)   default ''                 comment '附件地址（/profile/...）',
  file_name        varchar(200)   default ''                 comment '附件原始文件名',
  file_size        bigint(20)     default 0                  comment '附件大小（字节）',
  scope            char(1)        default '0'                comment '可见范围（0全员 1指定部门）',
  dept_ids         varchar(500)   default null               comment '指定部门ID，逗号分隔（scope=1时生效）',
  status           char(1)        default '0'                comment '状态（0草稿 1已发布 2已撤回）',
  publish_time     datetime       default null               comment '发布时间',
  publish_by       varchar(64)    default ''                 comment '发布人',
  download_count   int(11)        default 0                  comment '下载次数',
  create_by        varchar(64)    default ''                 comment '创建者',
  create_time      datetime                                  comment '创建时间',
  update_by        varchar(64)    default ''                 comment '更新者',
  update_time      datetime                                  comment '更新时间',
  remark           varchar(500)   default null               comment '备注',
  primary key (document_id),
  key idx_doc_status (status)
) engine=innodb auto_increment=100 comment = '文件通知表';

drop table if exists oa_document_read;
create table oa_document_read (
  read_id          bigint(20)     not null auto_increment    comment '已读记录ID',
  document_id      bigint(20)     not null                   comment '文件通知ID',
  user_id          bigint(20)     not null                   comment '用户ID',
  read_time        datetime                                  comment '阅读时间',
  primary key (read_id),
  unique key uk_doc_read (document_id, user_id)
) engine=innodb auto_increment=100 comment = '文件通知已读记录表';

-- ----------------------------
-- 7. 员工诉求反馈表
-- ----------------------------
drop table if exists oa_feedback;
create table oa_feedback (
  feedback_id      bigint(20)     not null auto_increment    comment '反馈ID',
  user_id          bigint(20)     not null                   comment '反馈人用户ID',
  category         varchar(2)     default '4'                comment '分类（字典 oa_feedback_category）',
  title            varchar(100)   not null                   comment '标题',
  content          varchar(1000)  default ''                 comment '内容',
  images           varchar(1000)  default ''                 comment '图片地址，逗号分隔（最多3张）',
  status           char(1)        default '0'                comment '状态（0待处理 1已回复 2已关闭）',
  reply_content    varchar(1000)  default ''                 comment '回复内容',
  reply_by         varchar(64)    default ''                 comment '回复人',
  reply_time       datetime       default null               comment '回复时间',
  create_by        varchar(64)    default ''                 comment '创建者',
  create_time      datetime                                  comment '创建时间',
  update_by        varchar(64)    default ''                 comment '更新者',
  update_time      datetime                                  comment '更新时间',
  primary key (feedback_id),
  key idx_feedback_user (user_id),
  key idx_feedback_status (status)
) engine=innodb auto_increment=100 comment = '员工诉求反馈表';

-- ----------------------------
-- 8. 部门/岗位/用户/角色 白标化（外包公司口径，去除若依演示数据）
-- ----------------------------
update sys_dept set dept_name = '××人力资源服务有限公司', leader = '陈经理' where dept_id = 100;
update sys_dept set dept_name = '项目交付中心', leader = '刘总监'  where dept_id = 101;
update sys_dept set dept_name = '职能支持中心', leader = '赵主管'  where dept_id = 102;
update sys_dept set dept_name = '交付一组',     leader = '王组长'  where dept_id = 103;
update sys_dept set dept_name = '交付二组',     leader = '孙组长'  where dept_id = 104;
update sys_dept set dept_name = '交付三组',     leader = '周组长'  where dept_id = 105;
update sys_dept set dept_name = '测试组',       leader = '吴组长'  where dept_id = 106;
update sys_dept set dept_name = '运维组',       leader = '郑组长'  where dept_id = 107;
update sys_dept set dept_name = '人事行政组',   leader = '何主管'  where dept_id = 108;
update sys_dept set dept_name = '财务组',       leader = '许主管'  where dept_id = 109;

delete from sys_post;
insert into sys_post values(1, '人事专员', 'hr',        1, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(2, '项目组长', 'teamlead',  2, '0', 'admin', sysdate(), '', null, '');
insert into sys_post values(3, '交付工程师', 'engineer', 3, '0', 'admin', sysdate(), '', null, '');

-- 演示员工（初始密码均为 admin123，首次登录后请修改）
update sys_user set nick_name = '管理员' where user_id = 1;
update sys_user set dept_id = 103, user_name = 'employee1', nick_name = '王小明', email = 'employee1@hr.local',
       phonenumber = '13800000001', sex = '0', remark = '演示外包员工' where user_id = 2;
insert into sys_user (user_id, dept_id, user_name, nick_name, user_type, email, phonenumber, sex, avatar, password,
       status, del_flag, login_ip, login_date, pwd_update_date, create_by, create_time, update_by, update_time, remark)
values (3, 104, 'employee2', '李小红', '00', 'employee2@hr.local', '13800000002', '1', '',
       '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2', '0', '0', '', null, null, 'admin', sysdate(), '', null, '演示外包员工');

insert into sys_user_role values(3, '2');

update sys_role set role_name = '外包员工', remark = '员工手机端使用' where role_id = 2;
insert into sys_role values('3', '审批员', 'approver', 3, '1', 1, 1, '0', '0', 'admin', sysdate(), '', null, '可审批请假申请');

-- 去除若依官网外链与演示公告
delete from sys_menu where menu_id = 4;
delete from sys_notice;
update sys_config set config_value = 'false' where config_key = 'sys.account.captchaEnabled';

-- ----------------------------
-- 9. OA人事菜单（管理端）
-- ----------------------------
insert into sys_menu values(2000, 'OA人事', '0', '5', 'oa', null, '', '', 1, 0, 'M', '0', '0', '', 'peoples', 'admin', sysdate(), '', null, 'OA人事管理目录');

insert into sys_menu values(2001, '员工管理', 2000, '1', 'employee', 'oa/employee/index',    '', '', 1, 0, 'C', '0', '0', 'oa:employee:list',    'user',          'admin', sysdate(), '', null, '员工（外包人员）管理菜单');
insert into sys_menu values(20011, '员工查询', 2001, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:employee:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20012, '员工新增', 2001, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:employee:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20013, '员工修改', 2001, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:employee:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20014, '员工删除', 2001, '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:employee:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20015, '员工导出', 2001, '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:employee:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2002, '考勤打卡', 2000, '2', 'attendance', 'oa/attendance/index',  '', '', 1, 0, 'C', '0', '0', 'oa:attendance:list',  'date',          'admin', sysdate(), '', null, '考勤打卡记录菜单');
insert into sys_menu values(20021, '考勤查询', 2002, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:attendance:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20022, '考勤补卡', 2002, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:attendance:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20023, '考勤删除', 2002, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:attendance:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20024, '考勤导出', 2002, '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:attendance:export', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2003, '考勤规则', 2000, '3', 'rule', 'oa/rule/index',          '', '', 1, 0, 'C', '0', '0', 'oa:rule:list',        'time',          'admin', sysdate(), '', null, '考勤规则设置菜单');
insert into sys_menu values(20031, '规则查询', 2003, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:rule:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20032, '规则修改', 2003, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:rule:edit',   '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2004, '请假审批', 2000, '4', 'leave', 'oa/leave/index',          '', '', 1, 0, 'C', '0', '0', 'oa:leave:list',       'form',          'admin', sysdate(), '', null, '请假审批菜单');
insert into sys_menu values(20041, '请假查询', 2004, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:leave:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20042, '请假审批', 2004, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:leave:approve', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20043, '请假删除', 2004, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:leave:remove', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2005, '薪酬管理', 2000, '5', 'salary', 'oa/salary/index',          '', '', 1, 0, 'C', '0', '0', 'oa:salary:list',      'money',         'admin', sysdate(), '', null, '月度薪酬明细菜单');
insert into sys_menu values(20051, '薪酬查询', 2005, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20052, '薪酬新增', 2005, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20053, '薪酬修改', 2005, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20054, '薪酬删除', 2005, '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:remove', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20055, '薪酬发布', 2005, '5',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:publish', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20056, '薪酬导出', 2005, '6',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:export', '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20057, '薪酬导入', 2005, '7',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:salary:import', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2006, '文件通知', 2000, '6', 'document', 'oa/document/index',        '', '', 1, 0, 'C', '0', '0', 'oa:document:list',    'documentation', 'admin', sysdate(), '', null, '文件通知上传下达菜单');
insert into sys_menu values(20061, '通知查询', 2006, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:document:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20062, '通知新增', 2006, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:document:add',    '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20063, '通知修改', 2006, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:document:edit',   '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20064, '通知删除', 2006, '4',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:document:remove', '#', 'admin', sysdate(), '', null, '');

insert into sys_menu values(2007, '诉求反馈', 2000, '7', 'feedback', 'oa/feedback/index',        '', '', 1, 0, 'C', '0', '0', 'oa:feedback:list',    'message',       'admin', sysdate(), '', null, '员工诉求反馈菜单');
insert into sys_menu values(20071, '反馈查询', 2007, '1',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:feedback:query',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20072, '反馈回复', 2007, '2',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:feedback:reply',  '#', 'admin', sysdate(), '', null, '');
insert into sys_menu values(20073, '反馈删除', 2007, '3',  '', '', '', '', 1, 0, 'F', '0', '0', 'oa:feedback:remove', '#', 'admin', sysdate(), '', null, '');

-- 审批员角色授权（请假菜单 + 查询/审批按钮）
insert into sys_role_menu values(2004, 3);
insert into sys_role_menu values(20041, 3);
insert into sys_role_menu values(20042, 3);

-- ----------------------------
-- 10. 业务字典
-- ----------------------------
insert into sys_dict_type values(100, '请假类型',   'oa_leave_type',        '0', 'admin', sysdate(), '', null, '请假申请类型');
insert into sys_dict_type values(101, '反馈分类',   'oa_feedback_category', '0', 'admin', sysdate(), '', null, '员工诉求反馈分类');
insert into sys_dict_type values(102, '文件类型',   'oa_document_type',     '0', 'admin', sysdate(), '', null, '文件通知类型');
insert into sys_dict_type values(103, '考勤状态',   'oa_attendance_status', '0', 'admin', sysdate(), '', null, '打卡记录状态');
insert into sys_dict_type values(104, '用工类型',   'oa_employment_type',   '0', 'admin', sysdate(), '', null, '员工用工类型');
insert into sys_dict_type values(105, '薪酬状态',   'oa_salary_status',     '0', 'admin', sysdate(), '', null, '薪酬发布状态');
insert into sys_dict_type values(106, '请假状态',   'oa_leave_status',      '0', 'admin', sysdate(), '', null, '请假审批状态');
insert into sys_dict_type values(107, '反馈状态',   'oa_feedback_status',   '0', 'admin', sysdate(), '', null, '反馈处理状态');
insert into sys_dict_type values(108, '通知状态',   'oa_document_status',   '0', 'admin', sysdate(), '', null, '文件通知状态');

insert into sys_dict_data values(100, 1, '事假',   '1', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(101, 2, '病假',   '2', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(102, 3, '年假',   '3', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(103, 4, '调休',   '4', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(104, 5, '婚假',   '5', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(105, 6, '产假',   '6', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(106, 7, '丧假',   '7', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(107, 8, '其他',   '8', 'oa_leave_type',        '', '', 'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(110, 1, '考勤申诉', '1', 'oa_feedback_category', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(111, 2, '薪酬疑问', '2', 'oa_feedback_category', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(112, 3, '工作条件', '3', 'oa_feedback_category', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(113, 4, '其他',     '4', 'oa_feedback_category', '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(120, 1, '通知', '1', 'oa_document_type', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(121, 2, '制度', '2', 'oa_document_type', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(122, 3, '文件', '3', 'oa_document_type', '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(130, 1, '正常', '0', 'oa_attendance_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(131, 2, '迟到', '1', 'oa_attendance_status', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(132, 3, '早退', '2', 'oa_attendance_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(133, 4, '缺卡', '3', 'oa_attendance_status', '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(134, 5, '补卡', '4', 'oa_attendance_status', '', 'primary', 'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(140, 1, '全职外包', '1', 'oa_employment_type', '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(141, 2, '实习',     '2', 'oa_employment_type', '', '', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(142, 3, '兼职',     '3', 'oa_employment_type', '', '', 'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(150, 1, '未发布', '0', 'oa_salary_status',   '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(151, 2, '已发布', '1', 'oa_salary_status',   '', 'success', 'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(160, 1, '待审批', '0', 'oa_leave_status',    '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(161, 2, '已通过', '1', 'oa_leave_status',    '', 'success', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(162, 3, '已驳回', '2', 'oa_leave_status',    '', 'danger',  'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(163, 4, '已撤回', '3', 'oa_leave_status',    '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(170, 1, '待处理', '0', 'oa_feedback_status', '', 'warning', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(171, 2, '已回复', '1', 'oa_feedback_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(172, 3, '已关闭', '2', 'oa_feedback_status', '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');

insert into sys_dict_data values(180, 1, '草稿',   '0', 'oa_document_status', '', 'info',    'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(181, 2, '已发布', '1', 'oa_document_status', '', 'success', 'N', '0', 'admin', sysdate(), '', null, '');
insert into sys_dict_data values(182, 3, '已撤回', '2', 'oa_document_status', '', 'danger',  'N', '0', 'admin', sysdate(), '', null, '');

-- ----------------------------
-- 11. 系统参数与考勤规则
-- ----------------------------
insert into sys_config values(100, '公司名称（白标配置）', 'oa.company.name', '××人力资源服务有限公司', 'Y', 'admin', sysdate(), '', null, '员工端与登录页显示的主体公司名称，请改为贵司外包公司名称');
insert into oa_attendance_rule values(1, '标准班次', '09:00:00', '18:00:00', 10, '1', '0', 'admin', sysdate(), '', null, '默认考勤规则，可在管理端调整');

-- ----------------------------
-- 12. 演示数据（便于本地联调，生产可清理）
-- ----------------------------
insert into oa_employee_profile (user_id, job_no, hire_date, employment_type, position_name) values
(2, 'HW1001', '2024-03-01', '1', '交付工程师'),
(3, 'HW1002', '2025-06-15', '1', '交付工程师');

insert into oa_salary_record (user_id, salary_month, base_salary, post_salary, overtime_pay, bonus, allowance, other_add,
       social_insurance, housing_fund, tax, other_deduction, deduction_note, net_pay, status, publish_time, publish_by, create_by, create_time)
values
(2, '2026-11', 6000, 1500, 0,    200, 200, 0, 810, 720, 50, 0, '', 6320, '1', sysdate(), 'admin', 'admin', sysdate()),
(2, '2026-12', 6000, 1500, 400,  300, 200, 0, 810, 720, 45, 0, '', 6825, '1', sysdate(), 'admin', 'admin', sysdate()),
(3, '2026-12', 5500, 1200, 0,    0,   200, 0, 743, 660, 0,  0, '', 5497, '1', sysdate(), 'admin', 'admin', sysdate());

insert into oa_document (title, doc_type, content, scope, status, publish_time, publish_by, download_count, create_by, create_time) values
('十二月薪酬发放通知', '1', '各位同事：\n十二月薪酬已发布，可在手机端“工资条”中查看明细，如对数据有疑问请在“意见反馈”中提交，我们会尽快核实回复。\n——人事行政组', '0', '1', sysdate(), 'admin', 0, 'admin', sysdate()),
('员工考勤管理制度（试行）', '2', '第一章 总则\n为规范考勤管理，特制定本制度。\n第一条 员工应按时上下班，通过手机端完成每日打卡。\n第二条 迟到超过容忍时长将标记为迟到；下班未打卡按缺卡处理。\n第三条 补卡与异常申诉请联系人事或在“意见反馈”提交。\n——人事行政组', '0', '1', sysdate(), 'admin', 0, 'admin', sysdate());

insert into oa_feedback (user_id, category, title, content, status, create_by, create_time) values
(2, '2', '十二月工资明细咨询', '想确认加班费的统计口径，是否包含周末调休时段？麻烦核实，谢谢。', '0', 'employee1', sysdate());
