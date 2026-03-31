-- 校园后勤服务系统数据库初始化脚本
-- 设置字符集
SET NAMES utf8mb4;
SET CHARACTER SET utf8mb4;

-- 创建数据库
CREATE DATABASE IF NOT EXISTS campus_logistics DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_logistics;

-- 角色表
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id INT PRIMARY KEY AUTO_INCREMENT,
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_code VARCHAR(50) NOT NULL UNIQUE COMMENT '角色编码',
    description VARCHAR(200) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- 用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(200) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    student_no VARCHAR(50) COMMENT '学号/工号',
    role_id INT NOT NULL COMMENT '角色ID',
    dorm_room_id BIGINT COMMENT '宿舍房间ID',
    avatar VARCHAR(500) COMMENT '头像',
    status TINYINT DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (role_id) REFERENCES sys_role(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 报修类型表
DROP TABLE IF EXISTS repair_type;
CREATE TABLE repair_type (
    id INT PRIMARY KEY AUTO_INCREMENT,
    type_name VARCHAR(50) NOT NULL COMMENT '类型名称',
    description VARCHAR(200) COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修类型表';

-- 报修工单表
DROP TABLE IF EXISTS repair_order;
CREATE TABLE repair_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '工单编号',
    user_id BIGINT NOT NULL COMMENT '报修人ID',
    repair_type_id INT NOT NULL COMMENT '报修类型ID',
    title VARCHAR(100) NOT NULL COMMENT '报修标题',
    description TEXT COMMENT '问题描述',
    location VARCHAR(200) COMMENT '报修地点',
    images VARCHAR(1000) COMMENT '图片URL，多个逗号分隔',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待处理，1-处理中，2-已完成，3-已取消',
    handler_id BIGINT COMMENT '处理人ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    assign_time DATETIME COMMENT '分配时间',
    complete_time DATETIME COMMENT '完成时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES sys_user(id),
    FOREIGN KEY (repair_type_id) REFERENCES repair_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修工单表';

-- 报修评价表
DROP TABLE IF EXISTS repair_feedback;
CREATE TABLE repair_feedback (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE COMMENT '工单ID',
    user_id BIGINT NOT NULL COMMENT '评价人ID',
    rating TINYINT NOT NULL COMMENT '评分：1-5',
    content TEXT COMMENT '评价内容',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES repair_order(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='报修评价表';

-- 宿舍楼表
DROP TABLE IF EXISTS dorm_building;
CREATE TABLE dorm_building (
    id INT PRIMARY KEY AUTO_INCREMENT,
    building_name VARCHAR(50) NOT NULL COMMENT '楼栋名称',
    building_code VARCHAR(20) NOT NULL UNIQUE COMMENT '楼栋编码',
    floor_count INT DEFAULT 1 COMMENT '楼层数',
    description VARCHAR(200) COMMENT '描述',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍楼表';

-- 宿舍房间表
DROP TABLE IF EXISTS dorm_room;
CREATE TABLE dorm_room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    building_id INT NOT NULL COMMENT '楼栋ID',
    room_no VARCHAR(20) NOT NULL COMMENT '房间号',
    floor INT NOT NULL COMMENT '楼层',
    capacity INT DEFAULT 4 COMMENT '容纳人数',
    current_count INT DEFAULT 0 COMMENT '当前人数',
    status TINYINT DEFAULT 1 COMMENT '状态：0-不可用，1-可用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (building_id) REFERENCES dorm_building(id),
    UNIQUE KEY uk_building_room (building_id, room_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍房间表';

-- 宿舍申请表
DROP TABLE IF EXISTS dorm_application;
CREATE TABLE dorm_application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_no VARCHAR(50) NOT NULL UNIQUE COMMENT '申请编号',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    type TINYINT NOT NULL COMMENT '类型：1-调宿，2-退宿',
    from_room_id BIGINT COMMENT '原房间ID',
    to_room_id BIGINT COMMENT '目标房间ID',
    reason TEXT COMMENT '申请原因',
    status TINYINT DEFAULT 0 COMMENT '状态：0-待审批，1-已通过，2-已拒绝',
    handler_id BIGINT COMMENT '处理人ID',
    handle_remark VARCHAR(500) COMMENT '处理备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    handle_time DATETIME COMMENT '处理时间',
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='宿舍申请表';

-- 资产分类表
DROP TABLE IF EXISTS asset_category;
CREATE TABLE asset_category (
    id INT PRIMARY KEY AUTO_INCREMENT,
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产分类表';

-- 资产表
DROP TABLE IF EXISTS asset;
CREATE TABLE asset (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_code VARCHAR(50) NOT NULL UNIQUE COMMENT '资产编码',
    asset_name VARCHAR(100) NOT NULL COMMENT '资产名称',
    category_id INT NOT NULL COMMENT '分类ID',
    specification VARCHAR(200) COMMENT '规格型号',
    location VARCHAR(200) COMMENT '存放位置',
    status TINYINT DEFAULT 1 COMMENT '状态：0-报废，1-闲置，2-在用，3-借出，4-维修中',
    purchase_price DECIMAL(10,2) COMMENT '购买价格',
    purchase_date DATE COMMENT '购买日期',
    deleted TINYINT DEFAULT 0 COMMENT '删除标记',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (category_id) REFERENCES asset_category(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产表';

-- 资产借用表
DROP TABLE IF EXISTS asset_borrow;
CREATE TABLE asset_borrow (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    borrow_no VARCHAR(50) NOT NULL UNIQUE COMMENT '借用编号',
    asset_id BIGINT NOT NULL COMMENT '资产ID',
    user_id BIGINT NOT NULL COMMENT '借用人ID',
    borrow_time DATETIME NOT NULL COMMENT '借用时间',
    expected_return_time DATETIME NOT NULL COMMENT '预计归还时间',
    actual_return_time DATETIME COMMENT '实际归还时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-借用中，1-已归还，2-逾期',
    remark TEXT COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (asset_id) REFERENCES asset(id),
    FOREIGN KEY (user_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产借用表';

-- 资产维护表
DROP TABLE IF EXISTS asset_maintenance;
CREATE TABLE asset_maintenance (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    asset_id BIGINT NOT NULL COMMENT '资产ID',
    handler_id BIGINT NOT NULL COMMENT '维护人ID',
    description TEXT COMMENT '维护描述',
    cost DECIMAL(10,2) COMMENT '维护费用',
    maintenance_time DATETIME NOT NULL COMMENT '维护时间',
    complete_time DATETIME COMMENT '完成时间',
    status TINYINT DEFAULT 0 COMMENT '状态：0-维护中，1-已完成',
    previous_status TINYINT COMMENT '维护前资产状态，用于维护完成后恢复',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (asset_id) REFERENCES asset(id),
    FOREIGN KEY (handler_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资产维护表';

-- 公告表
DROP TABLE IF EXISTS announcement;
CREATE TABLE announcement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(200) NOT NULL COMMENT '标题',
    content TEXT NOT NULL COMMENT '内容',
    type TINYINT DEFAULT 1 COMMENT '类型：1-通知，2-公告，3-新闻',
    publisher_id BIGINT NOT NULL COMMENT '发布人ID',
    status TINYINT DEFAULT 0 COMMENT '状态：0-草稿，1-已发布，2-已下架',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶',
    publish_time DATETIME COMMENT '发布时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (publisher_id) REFERENCES sys_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- 初始化角色数据
INSERT INTO sys_role (role_name, role_code, description) VALUES
('系统管理员', 'ADMIN', '系统最高权限管理员'),
('学生', 'STUDENT', '在校学生'),
('教职工', 'TEACHER', '学校教职工'),
('维修人员', 'REPAIR', '后勤维修人员'),
('宿舍管理员', 'DORM_ADMIN', '宿舍管理人员'),
('资产管理员', 'ASSET_ADMIN', '资产管理人员');

-- 初始化报修类型
INSERT INTO repair_type (type_name, description, sort_order) VALUES
('水电维修', '水管、电路等问题', 1),
('门窗维修', '门锁、窗户等问题', 2),
('家具维修', '桌椅、床铺等问题', 3),
('网络故障', '网络连接问题', 4),
('空调维修', '空调设备问题', 5),
('其他', '其他维修问题', 99);

-- 初始化宿舍楼
INSERT INTO dorm_building (building_name, building_code, floor_count, description) VALUES
('1号楼', 'A01', 6, '男生宿舍'),
('2号楼', 'A02', 6, '男生宿舍'),
('3号楼', 'B01', 6, '女生宿舍'),
('4号楼', 'B02', 6, '女生宿舍');

-- 初始化资产分类
INSERT INTO asset_category (category_name, description, sort_order) VALUES
('电子设备', '电脑、投影仪等', 1),
('办公家具', '桌椅、柜子等', 2),
('教学设备', '实验器材等', 3),
('体育器材', '运动设备等', 4),
('其他', '其他资产', 99);

-- 初始化管理员账号 (密码: admin123)
-- BCrypt hash for 'admin123'
INSERT INTO sys_user (username, password, real_name, phone, role_id, status) VALUES
('admin', '$2a$10$EixZaYVK1fsbw1ZfbX3OXePaWxn96p36WQoeG6Lruj3vjPGga31lW', '系统管理员', '13800000000', 1, 1);

-- 初始化测试账号 (密码: 123456)
-- BCrypt hash for '123456'
INSERT INTO sys_user (username, password, real_name, phone, student_no, role_id, status) VALUES
('student', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '张三', '13800000001', '2024001', 2, 1),
('teacher', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '李老师', '13800000002', 'T2024001', 3, 1),
('repair', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '王维修', '13800000003', 'R001', 4, 1),
('dorm', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '赵宿管', '13800000004', 'D001', 5, 1),
('asset', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZRGdjGj/n3.rsQ0fEnxRbPYAFK7jy', '钱资产', '13800000005', 'AS001', 6, 1);

-- 初始化宿舍房间
INSERT INTO dorm_room (building_id, room_no, floor, capacity, current_count, status) VALUES
(1, '101', 1, 4, 2, 1),
(1, '102', 1, 4, 4, 1),
(1, '201', 2, 4, 3, 1),
(1, '202', 2, 4, 1, 1),
(2, '101', 1, 4, 2, 1),
(2, '102', 1, 4, 0, 1),
(3, '101', 1, 4, 4, 1),
(3, '102', 1, 4, 3, 1),
(4, '101', 1, 4, 2, 1),
(4, '102', 1, 4, 1, 1);

-- 更新学生宿舍信息
UPDATE sys_user SET dorm_room_id = 1 WHERE username = 'student';

-- 初始化资产数据
INSERT INTO asset (asset_code, asset_name, category_id, specification, location, status, purchase_price, purchase_date) VALUES
('E001', '联想笔记本电脑', 1, 'ThinkPad E14', '行政楼101', 1, 5999.00, '2024-01-15'),
('E002', '投影仪', 1, 'EPSON CB-X06', '教学楼301', 2, 3500.00, '2024-02-20'),
('F001', '办公桌', 2, '1.4m*0.7m', '行政楼102', 2, 800.00, '2023-09-01'),
('T001', '示波器', 3, 'DS1102E', '实验楼201', 1, 2800.00, '2023-06-15'),
('S001', '篮球', 4, '标准7号', '体育馆', 1, 150.00, '2024-03-01');

-- 初始化公告数据
INSERT INTO announcement (title, content, type, publisher_id, status, is_top, publish_time) VALUES
('关于暑期宿舍维修的通知', '各位同学：暑期将对宿舍进行统一维修，请提前做好物品整理。', 1, 1, 1, 1, NOW()),
('后勤服务中心工作时间调整', '自即日起，后勤服务中心工作时间调整为：周一至周五 8:00-17:00。', 2, 1, 1, 0, NOW());
