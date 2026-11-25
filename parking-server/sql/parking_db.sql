-- =====================================================
-- 校园安停 - 车位预约管理系统 数据库脚本
-- Database: parking_db
-- Charset: utf8mb4
-- =====================================================

DROP DATABASE IF EXISTS parking_db;
CREATE DATABASE parking_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE parking_db;

-- =====================================================
-- 1. 用户表 sys_user
-- =====================================================
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) UNIQUE NOT NULL COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码(MD5)',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) COMMENT '头像路径',
    identity_type INT DEFAULT 1 COMMENT '身份类型: 1-教职工 2-学生 3-访客',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- =====================================================
-- 2. 角色表 sys_role
-- =====================================================
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_code VARCHAR(50) UNIQUE NOT NULL COMMENT '角色编码',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    description VARCHAR(200) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- =====================================================
-- 3. 用户角色关联表 sys_user_role
-- =====================================================
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

-- =====================================================
-- 4. 菜单表 sys_menu
-- =====================================================
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    parent_id BIGINT DEFAULT 0 COMMENT '父级菜单ID',
    sort_order INT DEFAULT 0 COMMENT '排序',
    menu_type INT DEFAULT 1 COMMENT '菜单类型: 0-目录 1-菜单 2-按钮',
    permission VARCHAR(100) COMMENT '权限标识',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- =====================================================
-- 5. 角色菜单关联表 sys_role_menu
-- =====================================================
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色菜单关联表';

-- =====================================================
-- 6. 停车场表 parking_lot
-- =====================================================
CREATE TABLE parking_lot (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    name VARCHAR(100) NOT NULL COMMENT '停车场名称',
    location VARCHAR(200) COMMENT '位置',
    total_spaces INT DEFAULT 0 COMMENT '总车位数',
    image VARCHAR(255) COMMENT '停车场图片',
    description TEXT COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车场表';

-- =====================================================
-- 7. 车位表 parking_space
-- =====================================================
CREATE TABLE parking_space (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    lot_id BIGINT NOT NULL COMMENT '所属停车场ID',
    space_code VARCHAR(50) NOT NULL COMMENT '车位编号',
    space_type VARCHAR(20) DEFAULT 'normal' COMMENT '车位类型: normal-普通 charging-充电桩 disabled-无障碍',
    status INT DEFAULT 0 COMMENT '状态: 0-空闲 1-已预约 2-使用中 3-维护中',
    floor VARCHAR(20) COMMENT '楼层',
    area VARCHAR(50) COMMENT '区域',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='车位表';

-- =====================================================
-- 8. 预约表 reservation
-- =====================================================
CREATE TABLE reservation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    reservation_code VARCHAR(50) UNIQUE COMMENT '预约码',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    space_id BIGINT NOT NULL COMMENT '车位ID',
    lot_id BIGINT NOT NULL COMMENT '停车场ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    start_time DATETIME COMMENT '预约开始时间',
    end_time DATETIME COMMENT '预约结束时间',
    check_in_time DATETIME COMMENT '实际入场时间',
    check_out_time DATETIME COMMENT '实际离场时间',
    status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-已通过 2-已拒绝 3-已取消 4-已入场 5-已完成',
    fee DECIMAL(10,2) COMMENT '费用',
    remark VARCHAR(200) COMMENT '备注',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

-- =====================================================
-- 9. 收费规则表 charge_rule
-- =====================================================
CREATE TABLE charge_rule (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    rule_name VARCHAR(100) NOT NULL COMMENT '规则名称',
    lot_id BIGINT COMMENT '所属停车场ID（NULL表示通用规则）',
    space_type VARCHAR(20) COMMENT '车位类型: normal-普通 charging-充电桩 disabled-无障碍',
    price_per_hour DECIMAL(10,2) COMMENT '每小时费用',
    max_price_per_day DECIMAL(10,2) COMMENT '每日封顶费用',
    free_minutes INT DEFAULT 0 COMMENT '免费时长(分钟)',
    description VARCHAR(200) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间',
    FOREIGN KEY (lot_id) REFERENCES parking_lot(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收费规则表';

-- =====================================================
-- 10. 停车订单表 parking_order
-- =====================================================
CREATE TABLE parking_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_code VARCHAR(50) UNIQUE NOT NULL COMMENT '订单编号',
    reservation_id BIGINT COMMENT '关联预约ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    lot_id BIGINT NOT NULL COMMENT '停车场ID',
    space_id BIGINT NOT NULL COMMENT '车位ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    check_in_time DATETIME COMMENT '入场时间',
    check_out_time DATETIME COMMENT '离场时间',
    duration INT COMMENT '停车时长(分钟)',
    amount DECIMAL(10,2) COMMENT '订单金额',
    pay_method VARCHAR(20) COMMENT '支付方式: cash-现金 wechat-微信 alipay-支付宝',
    status INT DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付',
    pay_time DATETIME COMMENT '支付时间',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='停车订单表';

-- =====================================================
-- 11. 违规记录表 violation_record
-- =====================================================
CREATE TABLE violation_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    plate_number VARCHAR(20) COMMENT '车牌号',
    violation_type VARCHAR(20) COMMENT '违规类型: overtime-超时停车 illegal-违规停车 damage-损坏设施 other-其他',
    description VARCHAR(500) COMMENT '违规描述',
    location VARCHAR(200) COMMENT '违规地点',
    image VARCHAR(255) COMMENT '违规图片',
    fine_amount DECIMAL(10,2) COMMENT '罚款金额',
    status INT DEFAULT 0 COMMENT '状态: 0-未处理 1-已处理',
    handle_result VARCHAR(200) COMMENT '处理结果',
    handle_time DATETIME COMMENT '处理时间',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='违规记录表';

-- =====================================================
-- 12. 公告表 notice
-- =====================================================
CREATE TABLE notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    notice_type VARCHAR(20) DEFAULT 'system' COMMENT '公告类型: system-系统公告 activity-活动通知 maintenance-维护通知',
    publisher_id BIGINT COMMENT '发布者ID',
    status INT DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME COMMENT '创建时间',
    update_time DATETIME COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';


-- =====================================================
-- =================== 插入测试数据 ====================
-- =====================================================

-- 1. 插入用户数据 (密码都是123456的MD5: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO sys_user (username, password, real_name, phone, email, avatar, identity_type, status, create_time, update_time) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800000001', 'admin@campus.edu.cn', NULL, 1, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13800000002', 'zhangsan@campus.edu.cn', NULL, 1, 1, '2025-10-05 10:30:00', '2025-10-05 10:30:00'),
('lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13800000003', 'lisi@campus.edu.cn', NULL, 1, 1, '2025-10-10 14:20:00', '2025-10-10 14:20:00'),
('wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', '13800000004', 'wangwu@campus.edu.cn', NULL, 2, 1, '2025-10-15 08:45:00', '2025-10-15 08:45:00'),
('zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', '13800000005', 'zhaoliu@campus.edu.cn', NULL, 2, 1, '2025-10-20 11:15:00', '2025-10-20 11:15:00'),
('sunqi', 'e10adc3949ba59abbe56e057f20f883e', '孙七', '13800000006', 'sunqi@campus.edu.cn', NULL, 2, 1, '2025-11-01 09:30:00', '2025-11-01 09:30:00'),
('zhouba', 'e10adc3949ba59abbe56e057f20f883e', '周八', '13800000007', 'zhouba@campus.edu.cn', NULL, 2, 1, '2025-11-10 13:00:00', '2025-11-10 13:00:00'),
('wujiu', 'e10adc3949ba59abbe56e057f20f883e', '吴九', '13800000008', 'wujiu@campus.edu.cn', NULL, 3, 1, '2025-11-20 15:30:00', '2025-11-20 15:30:00'),
('zhengshi', 'e10adc3949ba59abbe56e057f20f883e', '郑十', '13800000009', 'zhengshi@campus.edu.cn', NULL, 3, 1, '2025-12-01 10:00:00', '2025-12-01 10:00:00'),
('chenming', 'e10adc3949ba59abbe56e057f20f883e', '陈明', '13800000010', 'chenming@campus.edu.cn', NULL, 1, 1, '2025-12-15 16:00:00', '2025-12-15 16:00:00'),
('liuyan', 'e10adc3949ba59abbe56e057f20f883e', '刘燕', '13800000011', 'liuyan@campus.edu.cn', NULL, 2, 0, '2026-01-05 08:00:00', '2026-01-05 08:00:00'),
('huanghe', 'e10adc3949ba59abbe56e057f20f883e', '黄河', '13800000012', 'huanghe@campus.edu.cn', NULL, 1, 1, '2026-01-20 11:30:00', '2026-01-20 11:30:00');

-- 2. 插入角色数据
INSERT INTO sys_role (role_code, role_name, description, status, create_time, update_time) VALUES
('admin', '管理员', '系统管理员，拥有所有权限', 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
('user', '普通用户', '普通停车用户，可进行预约、查看订单等操作', 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00');

-- 3. 插入用户角色关联数据
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1),  -- admin -> 管理员
(2, 2),  -- zhangsan -> 普通用户
(3, 2),  -- lisi -> 普通用户
(4, 2),  -- wangwu -> 普通用户
(5, 2),  -- zhaoliu -> 普通用户
(6, 2),  -- sunqi -> 普通用户
(7, 2),  -- zhouba -> 普通用户
(8, 2),  -- wujiu -> 普通用户
(9, 2),  -- zhengshi -> 普通用户
(10, 2), -- chenming -> 普通用户
(11, 2), -- liuyan -> 普通用户
(12, 2); -- huanghe -> 普通用户

-- 4. 插入菜单数据
-- 一级菜单
INSERT INTO sys_menu (id, menu_name, path, component, icon, parent_id, sort_order, menu_type, permission, status, create_time, update_time) VALUES
(1, '首页', '/home', 'Home', 'House', 0, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(2, '系统管理', '/system', NULL, 'Setting', 0, 2, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(3, '停车场管理', '/parking', NULL, 'OfficeBuilding', 0, 3, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(4, '预约管理', '/reservation', NULL, 'Calendar', 0, 4, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(5, '收费管理', '/charge', NULL, 'Money', 0, 5, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(6, '违规管理', '/violation', NULL, 'Warning', 0, 6, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(7, '公告管理', '/notice', NULL, 'Bell', 0, 7, 0, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00');

-- 二级菜单
INSERT INTO sys_menu (id, menu_name, path, component, icon, parent_id, sort_order, menu_type, permission, status, create_time, update_time) VALUES
(21, '用户管理', '/system/user', 'system/UserManage', 'User', 2, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(22, '角色管理', '/system/role', 'system/RoleManage', 'UserFilled', 2, 2, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(23, '菜单管理', '/system/menu', 'system/MenuManage', 'Menu', 2, 3, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(31, '停车场管理', '/parking/lot', 'parking/LotManage', 'OfficeBuilding', 3, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(32, '车位管理', '/parking/space', 'parking/SpaceManage', 'Grid', 3, 2, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(41, '预约记录', '/reservation/list', 'reservation/ReservationManage', 'List', 4, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(42, '我的预约', '/reservation/my', 'reservation/MyReservation', 'Tickets', 4, 2, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(51, '收费规则', '/charge/rule', 'charge/ChargeRule', 'PriceTag', 5, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(52, '订单管理', '/charge/order', 'charge/OrderManage', 'Document', 5, 2, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(53, '我的订单', '/charge/myOrder', 'charge/MyOrder', 'Wallet', 5, 3, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(61, '违规记录', '/violation/list', 'violation/ViolationManage', 'Warning', 6, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00'),
(71, '公告列表', '/notice/list', 'notice/NoticeManage', 'Notebook', 7, 1, 1, NULL, 1, '2025-10-01 09:00:00', '2025-10-01 09:00:00');

-- 5. 插入角色菜单关联数据
-- 管理员拥有所有菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 7),
(1, 21), (1, 22), (1, 23),
(1, 31), (1, 32),
(1, 41), (1, 42),
(1, 51), (1, 52), (1, 53),
(1, 61),
(1, 71);

-- 普通用户拥有部分菜单
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2, 1),
(2, 4), (2, 42),
(2, 5), (2, 53),
(2, 7), (2, 71);

-- 6. 插入停车场数据
INSERT INTO parking_lot (name, location, total_spaces, image, description, status, create_time, update_time) VALUES
('图书馆停车场', '图书馆南侧', 80, NULL, '位于图书馆南侧，方便师生借阅图书时停放车辆', 1, '2025-10-08 10:00:00', '2025-10-08 10:00:00'),
('行政楼停车场', '行政楼西侧', 50, NULL, '位于行政楼西侧，主要供行政办公人员使用', 1, '2025-10-12 14:00:00', '2025-10-12 14:00:00'),
('体育馆停车场', '体育馆北侧', 120, NULL, '体育馆配套停车场，可容纳120辆车', 1, '2025-10-18 09:30:00', '2025-10-18 09:30:00'),
('科技楼停车场', '科技楼东侧', 60, NULL, '科技楼旁停车场，方便实验室师生使用', 1, '2025-11-02 11:00:00', '2025-11-02 11:00:00'),
('学生宿舍区停车场', '学生公寓1号楼旁', 100, NULL, '学生宿舍区配套停车场，主要供学生使用', 1, '2025-11-15 08:00:00', '2025-11-15 08:00:00'),
('教学楼停车场', '第一教学楼前', 70, NULL, '教学区主要停车场', 1, '2025-11-25 10:30:00', '2025-11-25 10:30:00'),
('食堂停车场', '第一食堂旁', 40, NULL, '食堂旁临时停车场，高峰时段较拥挤', 1, '2025-12-05 09:00:00', '2025-12-05 09:00:00'),
('医院停车场', '校医院正门', 30, NULL, '校医院专用停车场', 1, '2025-12-20 14:30:00', '2025-12-20 14:30:00'),
('南门停车场', '校园南大门内侧', 90, NULL, '南门入口处停车场，方便访客停放', 1, '2026-01-08 11:00:00', '2026-01-08 11:00:00'),
('实训中心停车场', '实训中心B栋旁', 55, NULL, '实训中心配套停车场（暂停使用）', 0, '2026-01-25 15:00:00', '2026-02-10 09:00:00');

-- 7. 插入车位数据
-- 图书馆停车场
INSERT INTO parking_space (lot_id, space_code, space_type, status, floor, area, create_time, update_time) VALUES
(1, 'LIB-A001', 'normal', 0, 'B1', 'A区', '2025-10-08 10:30:00', '2025-10-08 10:30:00'),
(1, 'LIB-A002', 'normal', 0, 'B1', 'A区', '2025-10-08 10:30:00', '2025-10-08 10:30:00'),
(1, 'LIB-A003', 'normal', 1, 'B1', 'A区', '2025-10-08 10:30:00', '2026-03-15 08:00:00'),
(1, 'LIB-B001', 'charging', 0, 'B1', 'B区', '2025-10-08 10:30:00', '2025-10-08 10:30:00'),
(1, 'LIB-B002', 'charging', 2, 'B1', 'B区', '2025-10-08 10:30:00', '2026-03-16 09:30:00'),
(1, 'LIB-C001', 'disabled', 0, 'B1', 'C区', '2025-10-08 10:30:00', '2025-10-08 10:30:00'),
-- 行政楼停车场
(2, 'ADM-A001', 'normal', 0, '地面', 'A区', '2025-10-12 14:30:00', '2025-10-12 14:30:00'),
(2, 'ADM-A002', 'normal', 0, '地面', 'A区', '2025-10-12 14:30:00', '2025-10-12 14:30:00'),
(2, 'ADM-A003', 'normal', 2, '地面', 'A区', '2025-10-12 14:30:00', '2026-03-17 10:00:00'),
(2, 'ADM-B001', 'charging', 0, '地面', 'B区', '2025-10-12 14:30:00', '2025-10-12 14:30:00'),
(2, 'ADM-C001', 'disabled', 0, '地面', 'C区', '2025-10-12 14:30:00', '2025-10-12 14:30:00'),
-- 体育馆停车场
(3, 'GYM-A001', 'normal', 0, '地面', 'A区', '2025-10-18 10:00:00', '2025-10-18 10:00:00'),
(3, 'GYM-A002', 'normal', 0, '地面', 'A区', '2025-10-18 10:00:00', '2025-10-18 10:00:00'),
(3, 'GYM-A003', 'normal', 1, '地面', 'A区', '2025-10-18 10:00:00', '2026-03-14 14:00:00'),
(3, 'GYM-B001', 'charging', 0, '地面', 'B区', '2025-10-18 10:00:00', '2025-10-18 10:00:00'),
(3, 'GYM-C001', 'disabled', 0, '地面', 'C区', '2025-10-18 10:00:00', '2025-10-18 10:00:00'),
-- 科技楼停车场
(4, 'SCI-A001', 'normal', 0, 'B1', 'A区', '2025-11-02 11:30:00', '2025-11-02 11:30:00'),
(4, 'SCI-A002', 'normal', 3, 'B1', 'A区', '2025-11-02 11:30:00', '2026-02-28 09:00:00'),
(4, 'SCI-B001', 'charging', 0, 'B1', 'B区', '2025-11-02 11:30:00', '2025-11-02 11:30:00'),
(4, 'SCI-C001', 'disabled', 0, 'B1', 'C区', '2025-11-02 11:30:00', '2025-11-02 11:30:00'),
-- 学生宿舍区停车场
(5, 'STU-A001', 'normal', 0, '地面', 'A区', '2025-11-15 08:30:00', '2025-11-15 08:30:00'),
(5, 'STU-A002', 'normal', 0, '地面', 'A区', '2025-11-15 08:30:00', '2025-11-15 08:30:00'),
(5, 'STU-A003', 'normal', 0, '地面', 'A区', '2025-11-15 08:30:00', '2025-11-15 08:30:00'),
(5, 'STU-B001', 'charging', 0, '地面', 'B区', '2025-11-15 08:30:00', '2025-11-15 08:30:00'),
-- 教学楼停车场
(6, 'TCH-A001', 'normal', 0, '地面', 'A区', '2025-11-25 11:00:00', '2025-11-25 11:00:00'),
(6, 'TCH-A002', 'normal', 0, '地面', 'A区', '2025-11-25 11:00:00', '2025-11-25 11:00:00'),
(6, 'TCH-B001', 'charging', 0, '地面', 'B区', '2025-11-25 11:00:00', '2025-11-25 11:00:00'),
-- 食堂停车场
(7, 'CAN-A001', 'normal', 0, '地面', 'A区', '2025-12-05 09:30:00', '2025-12-05 09:30:00'),
(7, 'CAN-A002', 'normal', 0, '地面', 'A区', '2025-12-05 09:30:00', '2025-12-05 09:30:00'),
-- 医院停车场
(8, 'HOS-A001', 'normal', 0, '地面', 'A区', '2025-12-20 15:00:00', '2025-12-20 15:00:00'),
(8, 'HOS-C001', 'disabled', 0, '地面', 'C区', '2025-12-20 15:00:00', '2025-12-20 15:00:00'),
-- 南门停车场
(9, 'STH-A001', 'normal', 0, '地面', 'A区', '2026-01-08 11:30:00', '2026-01-08 11:30:00'),
(9, 'STH-A002', 'normal', 0, '地面', 'A区', '2026-01-08 11:30:00', '2026-01-08 11:30:00'),
(9, 'STH-B001', 'charging', 0, '地面', 'B区', '2026-01-08 11:30:00', '2026-01-08 11:30:00'),
(9, 'STH-C001', 'disabled', 0, '地面', 'C区', '2026-01-08 11:30:00', '2026-01-08 11:30:00');

-- 8. 插入预约数据
INSERT INTO reservation (reservation_code, user_id, space_id, lot_id, plate_number, start_time, end_time, check_in_time, check_out_time, status, fee, remark, create_time, update_time) VALUES
('RES20251120001', 2, 1, 1, '琼A12345', '2025-11-20 08:00:00', '2025-11-20 12:00:00', '2025-11-20 08:05:00', '2025-11-20 11:50:00', 5, 12.00, '去图书馆查资料', '2025-11-19 20:00:00', '2025-11-20 11:50:00'),
('RES20251205002', 3, 7, 2, '琼A23456', '2025-12-05 09:00:00', '2025-12-05 17:00:00', '2025-12-05 09:10:00', '2025-12-05 16:45:00', 5, 24.00, '行政楼办事', '2025-12-04 18:30:00', '2025-12-05 16:45:00'),
('RES20251218003', 4, 12, 3, '琼B34567', '2025-12-18 14:00:00', '2025-12-18 16:00:00', '2025-12-18 14:05:00', '2025-12-18 15:55:00', 5, 6.00, '体育馆打球', '2025-12-17 21:00:00', '2025-12-18 15:55:00'),
('RES20260105004', 5, 17, 4, '琼A45678', '2026-01-05 10:00:00', '2026-01-05 12:00:00', '2026-01-05 10:02:00', '2026-01-05 11:58:00', 5, 6.00, '科技楼实验', '2026-01-04 22:00:00', '2026-01-05 11:58:00'),
('RES20260115005', 2, 21, 5, '琼A12345', '2026-01-15 08:00:00', '2026-01-15 18:00:00', NULL, NULL, 3, NULL, '取消了', '2026-01-14 19:00:00', '2026-01-14 23:00:00'),
('RES20260125006', 6, 25, 6, '琼B56789', '2026-01-25 07:30:00', '2026-01-25 11:30:00', '2026-01-25 07:35:00', '2026-01-25 11:20:00', 5, 12.00, '上课', '2026-01-24 22:30:00', '2026-01-25 11:20:00'),
('RES20260210007', 7, 28, 7, '琼C67890', '2026-02-10 11:00:00', '2026-02-10 13:00:00', '2026-02-10 11:08:00', '2026-02-10 12:50:00', 5, 6.00, '吃饭', '2026-02-10 10:00:00', '2026-02-10 12:50:00'),
('RES20260225008', 8, 30, 8, '琼D78901', '2026-02-25 09:00:00', '2026-02-25 10:00:00', NULL, NULL, 2, NULL, '被拒绝了', '2026-02-24 20:00:00', '2026-02-25 08:00:00'),
('RES20260305009', 3, 2, 1, '琼A23456', '2026-03-05 08:00:00', '2026-03-05 12:00:00', '2026-03-05 08:10:00', '2026-03-05 11:40:00', 5, 12.00, '图书馆学习', '2026-03-04 21:00:00', '2026-03-05 11:40:00'),
('RES20260310010', 4, 3, 1, '琼B34567', '2026-03-10 09:00:00', '2026-03-10 17:00:00', NULL, NULL, 1, NULL, '明天的预约', '2026-03-09 22:00:00', '2026-03-10 07:00:00'),
('RES20260312011', 5, 9, 2, '琼A45678', '2026-03-12 08:00:00', '2026-03-12 12:00:00', NULL, NULL, 0, NULL, '等待审核', '2026-03-11 20:00:00', '2026-03-11 20:00:00'),
('RES20260314012', 2, 14, 3, '琼A12345', '2026-03-14 13:00:00', '2026-03-14 17:00:00', NULL, NULL, 1, NULL, '下午体育馆', '2026-03-13 21:30:00', '2026-03-14 08:00:00'),
('RES20260315013', 6, 5, 1, '琼B56789', '2026-03-15 08:00:00', '2026-03-15 12:00:00', '2026-03-15 08:02:00', NULL, 4, NULL, '图书馆充电', '2026-03-14 22:00:00', '2026-03-15 08:02:00'),
('RES20260317014', 9, 1, 1, '琼E89012', '2026-03-17 10:00:00', '2026-03-17 14:00:00', NULL, NULL, 0, NULL, '访客预约', '2026-03-16 15:00:00', '2026-03-16 15:00:00'),
('RES20260318015', 10, 7, 2, '琼F90123', '2026-03-18 08:00:00', '2026-03-18 18:00:00', NULL, NULL, 0, NULL, '行政楼全天', '2026-03-17 20:00:00', '2026-03-17 20:00:00');

-- 9. 插入收费规则数据
INSERT INTO charge_rule (rule_name, lot_id, space_type, price_per_hour, max_price_per_day, free_minutes, description, status, create_time, update_time) VALUES
-- 图书馆停车场(1)
('图书馆-普通车位', 1, 'normal', 3.00, 30.00, 15, '每小时3元，每日封顶30元，前15分钟免费', 1, '2025-10-08 10:00:00', '2025-10-08 10:00:00'),
('图书馆-充电桩车位', 1, 'charging', 5.00, 50.00, 15, '每小时5元，每日封顶50元，前15分钟免费', 1, '2025-10-08 10:00:00', '2025-10-08 10:00:00'),
-- 行政楼停车场(2)
('行政楼-普通车位', 2, 'normal', 2.00, 20.00, 30, '教职工区域优惠价，每小时2元，前30分钟免费', 1, '2025-10-12 14:00:00', '2025-10-12 14:00:00'),
('行政楼-充电桩车位', 2, 'charging', 4.00, 40.00, 20, '每小时4元，每日封顶40元', 1, '2025-10-12 14:00:00', '2025-10-12 14:00:00'),
-- 体育馆停车场(3)
('体育馆-普通车位', 3, 'normal', 3.00, 30.00, 15, '每小时3元，每日封顶30元，前15分钟免费', 1, '2025-10-18 09:30:00', '2025-10-18 09:30:00'),
('体育馆-无障碍车位', 3, 'disabled', 2.00, 20.00, 30, '每小时2元，前30分钟免费', 1, '2025-10-18 09:30:00', '2025-10-18 09:30:00'),
-- 科技楼停车场(4)
('科技楼-普通车位', 4, 'normal', 2.50, 25.00, 20, '每小时2.5元，每日封顶25元，前20分钟免费', 1, '2025-11-02 11:00:00', '2025-11-02 11:00:00'),
-- 学生宿舍区停车场(5)
('学生宿舍-普通车位', 5, 'normal', 1.50, 15.00, 30, '学生优惠价，每小时1.5元，前30分钟免费', 1, '2025-11-15 08:00:00', '2025-11-15 08:00:00'),
-- 教学楼停车场(6)
('教学楼-普通车位', 6, 'normal', 2.00, 20.00, 20, '每小时2元，每日封顶20元，前20分钟免费', 1, '2025-11-25 10:30:00', '2025-11-25 10:30:00'),
-- 食堂停车场(7)
('食堂-普通车位', 7, 'normal', 2.00, 15.00, 30, '就餐优惠价，每小时2元，前30分钟免费', 1, '2025-12-05 09:00:00', '2025-12-05 09:00:00'),
-- 医院停车场(8)
('医院-普通车位', 8, 'normal', 2.00, 20.00, 60, '就医优惠，每小时2元，前60分钟免费', 1, '2025-12-20 14:30:00', '2025-12-20 14:30:00'),
('医院-无障碍车位', 8, 'disabled', 1.00, 10.00, 60, '无障碍优惠，每小时1元，前60分钟免费', 1, '2025-12-20 14:30:00', '2025-12-20 14:30:00'),
-- 南门停车场(9) - 访客区域收费较高
('南门-普通车位', 9, 'normal', 4.00, 40.00, 15, '访客区域，每小时4元，前15分钟免费', 1, '2026-01-08 11:00:00', '2026-01-08 11:00:00'),
('南门-充电桩车位', 9, 'charging', 6.00, 60.00, 15, '每小时6元，每日封顶60元', 1, '2026-01-08 11:00:00', '2026-01-08 11:00:00');

-- 10. 插入订单数据
INSERT INTO parking_order (order_code, reservation_id, user_id, lot_id, space_id, plate_number, check_in_time, check_out_time, duration, amount, pay_method, status, pay_time, create_time, update_time) VALUES
('ORD20251120001', 1, 2, 1, 1, '琼A12345', '2025-11-20 08:05:00', '2025-11-20 11:50:00', 225, 12.00, 'wechat', 1, '2025-11-20 12:00:00', '2025-11-20 11:50:00', '2025-11-20 12:00:00'),
('ORD20251205002', 2, 3, 2, 7, '琼A23456', '2025-12-05 09:10:00', '2025-12-05 16:45:00', 455, 24.00, 'alipay', 1, '2025-12-05 17:00:00', '2025-12-05 16:45:00', '2025-12-05 17:00:00'),
('ORD20251218003', 3, 4, 3, 12, '琼B34567', '2025-12-18 14:05:00', '2025-12-18 15:55:00', 110, 6.00, 'wechat', 1, '2025-12-18 16:00:00', '2025-12-18 15:55:00', '2025-12-18 16:00:00'),
('ORD20260105004', 4, 5, 4, 17, '琼A45678', '2026-01-05 10:02:00', '2026-01-05 11:58:00', 116, 6.00, 'cash', 1, '2026-01-05 12:05:00', '2026-01-05 11:58:00', '2026-01-05 12:05:00'),
('ORD20260125005', 6, 6, 6, 25, '琼B56789', '2026-01-25 07:35:00', '2026-01-25 11:20:00', 225, 12.00, 'wechat', 1, '2026-01-25 11:30:00', '2026-01-25 11:20:00', '2026-01-25 11:30:00'),
('ORD20260210006', 7, 7, 7, 28, '琼C67890', '2026-02-10 11:08:00', '2026-02-10 12:50:00', 102, 6.00, 'alipay', 1, '2026-02-10 13:00:00', '2026-02-10 12:50:00', '2026-02-10 13:00:00'),
('ORD20260305007', 9, 3, 1, 2, '琼A23456', '2026-03-05 08:10:00', '2026-03-05 11:40:00', 210, 12.00, 'wechat', 1, '2026-03-05 12:00:00', '2026-03-05 11:40:00', '2026-03-05 12:00:00'),
('ORD20260312008', NULL, 4, 3, 13, '琼B34567', '2026-03-12 10:00:00', '2026-03-12 14:30:00', 270, 12.00, NULL, 0, NULL, '2026-03-12 14:30:00', '2026-03-12 14:30:00'),
('ORD20260315009', NULL, 2, 1, 4, '琼A12345', '2026-03-15 09:00:00', '2026-03-15 16:00:00', 420, 25.00, NULL, 0, NULL, '2026-03-15 16:00:00', '2026-03-15 16:00:00'),
('ORD20260316010', NULL, 7, 2, 8, '琼C67890', '2026-03-16 08:30:00', '2026-03-16 12:00:00', 210, 9.00, 'alipay', 1, '2026-03-16 12:10:00', '2026-03-16 12:00:00', '2026-03-16 12:10:00'),
('ORD20260317011', NULL, 5, 4, 17, '琼A45678', '2026-03-17 09:00:00', '2026-03-17 11:30:00', 150, 9.00, NULL, 0, NULL, '2026-03-17 11:30:00', '2026-03-17 11:30:00'),
('ORD20260318012', NULL, 6, 5, 21, '琼B56789', '2026-03-18 07:00:00', '2026-03-18 18:00:00', 660, 30.00, 'wechat', 1, '2026-03-18 18:10:00', '2026-03-18 18:00:00', '2026-03-18 18:10:00');

-- 11. 插入违规记录数据
INSERT INTO violation_record (user_id, plate_number, violation_type, description, location, image, fine_amount, status, handle_result, handle_time, create_time, update_time) VALUES
(4, '琼B34567', 'overtime', '超时停车30分钟，未按时离场', '图书馆停车场A区', NULL, 20.00, 1, '已通知用户并罚款', '2025-12-20 10:00:00', '2025-12-20 08:00:00', '2025-12-20 10:00:00'),
(5, '琼A45678', 'illegal', '未在指定车位停车', '行政楼停车场B区', NULL, 50.00, 1, '已处罚并警告', '2026-01-10 14:00:00', '2026-01-10 10:00:00', '2026-01-10 14:00:00'),
(7, '琼C67890', 'overtime', '预约后超时未签到', '体育馆停车场A区', NULL, 10.00, 1, '扣除信用分5分', '2026-01-20 16:00:00', '2026-01-20 14:00:00', '2026-01-20 16:00:00'),
(2, '琼A12345', 'damage', '刮蹭停车场道闸', '科技楼停车场入口', NULL, 200.00, 1, '已赔偿修理费用', '2026-02-05 11:00:00', '2026-02-05 09:00:00', '2026-02-05 11:00:00'),
(8, '琼D78901', 'illegal', '占用无障碍车位', '图书馆停车场C区', NULL, 100.00, 0, NULL, NULL, '2026-02-15 16:00:00', '2026-02-15 16:00:00'),
(6, '琼B56789', 'overtime', '超时停车1小时', '学生宿舍区停车场', NULL, 15.00, 0, NULL, NULL, '2026-02-28 18:00:00', '2026-02-28 18:00:00'),
(3, '琼A23456', 'other', '在停车场内鸣笛扰民', '行政楼停车场', NULL, 30.00, 1, '已警告处理', '2026-03-05 15:00:00', '2026-03-05 12:00:00', '2026-03-05 15:00:00'),
(9, '琼E89012', 'illegal', '访客车辆未登记进入', '南门停车场', NULL, 50.00, 0, NULL, NULL, '2026-03-10 09:00:00', '2026-03-10 09:00:00'),
(4, '琼B34567', 'overtime', '超出预约时间2小时', '教学楼停车场A区', NULL, 20.00, 0, NULL, NULL, '2026-03-14 17:00:00', '2026-03-14 17:00:00'),
(10, '琼F90123', 'damage', '倒车撞坏停车场护栏', '食堂停车场入口', NULL, 300.00, 0, NULL, NULL, '2026-03-17 11:00:00', '2026-03-17 11:00:00');

-- 12. 插入公告数据
INSERT INTO notice (title, content, notice_type, publisher_id, status, publish_time, create_time, update_time) VALUES
('校园安停系统正式上线通知', '尊敬的师生们，校园安停车位预约管理系统已正式上线，欢迎大家使用。系统支持在线查询车位、预约停车、在线支付等功能。', 'system', 1, 1, '2025-10-10 09:00:00', '2025-10-10 08:00:00', '2025-10-10 09:00:00'),
('图书馆停车场临时管制通知', '因图书馆南侧道路施工，图书馆停车场将于11月1日至11月5日临时管制，请大家提前做好停车安排。', 'maintenance', 1, 1, '2025-10-28 10:00:00', '2025-10-28 09:00:00', '2025-10-28 10:00:00'),
('停车收费标准调整公告', '根据学校管理要求，自2025年12月1日起，停车收费标准进行调整，详情请查看收费规则页面。', 'system', 1, 1, '2025-11-25 14:00:00', '2025-11-25 13:00:00', '2025-11-25 14:00:00'),
('元旦假期停车场开放时间调整', '元旦假期（12月30日-1月1日）期间，各停车场开放时间调整为8:00-22:00，请大家注意。', 'system', 1, 1, '2025-12-28 09:00:00', '2025-12-28 08:30:00', '2025-12-28 09:00:00'),
('新增科技楼停车场充电桩车位', '科技楼停车场已新增5个充电桩车位，支持国标充电接口，欢迎有需要的师生预约使用。', 'activity', 1, 1, '2026-01-05 10:00:00', '2026-01-05 09:30:00', '2026-01-05 10:00:00'),
('春节假期停车场安排', '春节假期期间（1月25日-2月2日），仅保留南门停车场和图书馆停车场开放，其余停车场暂停服务。', 'system', 1, 1, '2026-01-20 11:00:00', '2026-01-20 10:30:00', '2026-01-20 11:00:00'),
('违规停车专项整治通知', '为维护校园停车秩序，即日起开展违规停车专项整治行动，请大家自觉遵守停车规则，文明停车。', 'system', 1, 1, '2026-02-15 09:00:00', '2026-02-15 08:30:00', '2026-02-15 09:00:00'),
('体育馆停车场扩建完成', '体育馆停车场扩建工程已完成，新增车位40个，总车位数达到120个，欢迎大家使用。', 'activity', 1, 1, '2026-02-28 10:00:00', '2026-02-28 09:30:00', '2026-02-28 10:00:00'),
('系统维护通知', '系统将于3月15日凌晨2:00-6:00进行维护升级，届时系统将暂停服务，给您带来不便敬请谅解。', 'maintenance', 1, 1, '2026-03-12 15:00:00', '2026-03-12 14:30:00', '2026-03-12 15:00:00'),
('实训中心停车场恢复使用通知', '实训中心停车场维修工作已完成，将于3月20日起恢复正常使用，欢迎大家预约。', 'maintenance', 1, 1, '2026-03-18 09:00:00', '2026-03-18 08:30:00', '2026-03-18 09:00:00'),
('停车场智能导航功能即将上线', '校园安停系统即将推出智能导航功能，可引导您快速找到预约车位，敬请期待。', 'activity', 1, 0, NULL, '2026-03-19 10:00:00', '2026-03-19 10:00:00');
