-- =============================================
-- 寒衣补助申请系统 - 数据库自动初始化脚本
-- Spring Boot启动时由 DataInitConfig 自动执行
-- 也可以手动执行（需先 CREATE DATABASE + USE cold_clothes_subsidy）
-- 注意：会先删除旧表再重建，确保表结构与Java实体完全一致
-- =============================================

-- 先删除所有表（按外键依赖顺序：子表先删）
DROP TABLE IF EXISTS student_clothes_choice;
DROP TABLE IF EXISTS application;
DROP TABLE IF EXISTS clothes_size;
DROP TABLE IF EXISTS clothes_style;
DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS whitelist;
DROP TABLE IF EXISTS batch;
DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS college;

-- =============================================
-- 重新建表（与Java实体类字段完全对齐）
-- =============================================

-- 1. 学院表
CREATE TABLE IF NOT EXISTS college (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL COMMENT '学院名称',
    code VARCHAR(20) UNIQUE COMMENT '学院代码',
    description TEXT COMMENT '学院描述',
    status TINYINT DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学院表';

-- 2. 用户表
CREATE TABLE IF NOT EXISTS sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    user_type INT NOT NULL COMMENT '用户类型: 1-管理员, 2-辅导员, 3-学院用户, 4-学校用户, 5-学生',
    college_id BIGINT COMMENT '所属学院ID',
    phone VARCHAR(20) COMMENT '联系电话',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用, 1-启用',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- 3. 学生表
CREATE TABLE IF NOT EXISTS student (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    student_no VARCHAR(20) NOT NULL UNIQUE COMMENT '学号',
    id_card_last_six VARCHAR(6) COMMENT '身份证后六位',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender TINYINT COMMENT '性别: 1-男, 2-女',
    college_id BIGINT NOT NULL COMMENT '学院ID',
    college_name VARCHAR(100) COMMENT '学院名称',
    grade VARCHAR(20) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    phone VARCHAR(20) COMMENT '联系电话',
    difficulty_level VARCHAR(50) COMMENT '困难等级',
    wx_openid VARCHAR(100) COMMENT '微信OpenID',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (college_id) REFERENCES college(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生表';

-- 4. 白名单表
CREATE TABLE IF NOT EXISTS whitelist (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL COMMENT '用户ID',
    create_by VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='白名单表';

-- 5. 批次表
CREATE TABLE IF NOT EXISTS batch (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    batch_name VARCHAR(100) NOT NULL COMMENT '批次名称',
    academic_year VARCHAR(20) COMMENT '学年',
    difficulty_level VARCHAR(50) COMMENT '困难等级',
    apply_start_time DATETIME COMMENT '申请开始时间',
    apply_end_time DATETIME COMMENT '申请截止时间',
    register_end_time DATETIME COMMENT '登记截止时间',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-未开始, 1-进行中, 2-已结束',
    create_by BIGINT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='批次表';

-- 6. 申请表
CREATE TABLE IF NOT EXISTS application (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    batch_id BIGINT NOT NULL COMMENT '批次ID',
    student_id BIGINT NOT NULL COMMENT '学生ID',
    student_no VARCHAR(20) COMMENT '学号',
    student_name VARCHAR(50) COMMENT '学生姓名',
    college_id BIGINT COMMENT '学院ID',
    college_name VARCHAR(100) COMMENT '学院名称',
    grade VARCHAR(20) COMMENT '年级',
    class_name VARCHAR(50) COMMENT '班级',
    gender TINYINT COMMENT '性别',
    difficulty_level VARCHAR(50) COMMENT '困难等级',
    reason TEXT COMMENT '申请理由',
    counselor_status TINYINT DEFAULT 0 COMMENT '辅导员审核状态',
    counselor_id BIGINT COMMENT '辅导员ID',
    counselor_remark VARCHAR(500) COMMENT '辅导员备注',
    counselor_time DATETIME COMMENT '辅导员审核时间',
    college_status TINYINT DEFAULT 0 COMMENT '学院审核状态',
    college_id_audit BIGINT COMMENT '学院审核人ID',
    college_remark VARCHAR(500) COMMENT '学院备注',
    college_time DATETIME COMMENT '学院审核时间',
    school_status TINYINT DEFAULT 0 COMMENT '学校审核状态',
    school_id BIGINT COMMENT '学校审核人ID',
    school_remark VARCHAR(500) COMMENT '学校备注',
    school_time DATETIME COMMENT '学校审核时间',
    final_status TINYINT DEFAULT 0 COMMENT '最终状态: 0-审核中, 1-通过, 2-不通过',
    is_notified TINYINT DEFAULT 0 COMMENT '是否已通知',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    UNIQUE KEY uk_student_batch (student_id, batch_id),
    FOREIGN KEY (batch_id) REFERENCES batch(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='申请表';

-- 7. 衣服款式表
CREATE TABLE IF NOT EXISTS clothes_style (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    style_name VARCHAR(100) NOT NULL COMMENT '款式名称',
    style_code VARCHAR(20) UNIQUE COMMENT '款式编码',
    gender TINYINT COMMENT '适用性别: 1-男, 2-女, 3-通用',
    image_url VARCHAR(500) COMMENT '图片URL',
    size_chart_url VARCHAR(500) COMMENT '尺码推荐表URL',
    description TEXT COMMENT '款式描述',
    status TINYINT DEFAULT 1 COMMENT '状态',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='衣服款式表';

-- 8. 尺码表
CREATE TABLE IF NOT EXISTS clothes_size (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    style_id BIGINT COMMENT '款式ID',
    size_name VARCHAR(20) NOT NULL COMMENT '尺码名称',
    size_code VARCHAR(10) UNIQUE COMMENT '尺码编码',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='尺码表';

-- 9. 学生衣服选择记录表
CREATE TABLE IF NOT EXISTS student_clothes_choice (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    application_id BIGINT NOT NULL COMMENT '申请ID',
    batch_id BIGINT COMMENT '批次ID',
    student_id BIGINT COMMENT '学生ID',
    student_no VARCHAR(20) COMMENT '学号',
    student_name VARCHAR(50) COMMENT '学生姓名',
    gender TINYINT COMMENT '性别',
    college_id BIGINT COMMENT '学院ID',
    college_name VARCHAR(100) COMMENT '学院名称',
    style_id BIGINT NOT NULL COMMENT '款式ID',
    style_name VARCHAR(100) COMMENT '款式名称',
    style_code VARCHAR(20) COMMENT '款式编码',
    size_id BIGINT NOT NULL COMMENT '尺码ID',
    size_name VARCHAR(20) COMMENT '尺码名称',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    deleted TINYINT DEFAULT 0,
    FOREIGN KEY (application_id) REFERENCES application(id),
    FOREIGN KEY (style_id) REFERENCES clothes_style(id),
    FOREIGN KEY (size_id) REFERENCES clothes_size(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学生衣服选择记录表';

-- =============================================
-- 初始化测试数据（使用 INSERT IGNORE 避免重复）
-- =============================================

-- 学院数据
INSERT IGNORE INTO college (id, name, code, description) VALUES
(1, '计算机科学与技术学院', 'CS', '培养计算机科学与技术专业人才'),
(2, '数学与统计学院', 'MATH', '培养数学与统计学人才'),
(3, '物理与电子工程学院', 'PHY', '培养物理学与电子工程人才'),
(4, '化学与化工学院', 'CHEM', '培养化学与化工领域人才'),
(5, '文学与传媒学院', 'LIT', '培养文学与传媒专业人才');

-- 管理员用户（密码为123456的BCrypt密文）
INSERT IGNORE INTO sys_user (id, username, password, real_name, user_type, status) VALUES
(1, 'admin', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '系统管理员', 1, 1),
(2, 'school01', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '学校管理员', 4, 1),
(3, 'college01', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '学院管理员', 3, 1),
(4, 'counselor01', '.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5EH', '辅导员', 2, 1);

-- 白名单（所有管理员默认授权）
INSERT IGNORE INTO whitelist (id, user_id, create_by) VALUES
(1, 1, 'system'),
(2, 2, 'system'),
(3, 3, 'system'),
(4, 4, 'system');

-- 学生数据（密码为身份证后六位）
INSERT IGNORE INTO student (id, student_no, id_card_last_six, name, gender, college_id, college_name, grade, class_name, phone, difficulty_level) VALUES
(1, '2024001', '123456', '张三', 1, 1, '计算机科学与技术学院', '2024', '计科2401', '13800138001', '特别困难'),
(2, '2024002', '123456', '李四', 2, 2, '数学与统计学院', '2024', '数学2401', '13800138002', '比较困难'),
(3, '2024003', '123456', '王五', 1, 3, '物理与电子工程学院', '2024', '物理2401', '13800138003', '一般困难'),
(4, '2024004', '123456', '赵六', 2, 4, '化学与化工学院', '2024', '化学2401', '13800138004', '特别困难');

-- 批次数据
INSERT IGNORE INTO batch (id, batch_name, academic_year, difficulty_level, apply_start_time, apply_end_time, register_end_time, status, create_by) VALUES
(1, '2025年冬季寒衣补助批次', '2024-2025', '特别困难', '2025-11-01 00:00:00', '2025-12-31 23:59:59', '2026-01-15 23:59:59', 1, 1);

-- 衣服款式
INSERT IGNORE INTO clothes_style (id, style_name, style_code, gender, description, status) VALUES
(1, '羽绒服', 'YRF-001', 3, '轻薄保暖羽绒服，适合冬季日常穿着', 1),
(2, '棉服', 'MF-002', 3, '加厚棉服，御寒保暖', 1),
(3, '毛衣', 'MY-003', 3, '保暖毛衣，多种颜色可选', 1),
(4, '保暖内衣', 'BWNY-004', 3, '加绒保暖内衣套装', 1);

-- 尺码数据
INSERT IGNORE INTO clothes_size (id, style_id, size_name, size_code, sort_order) VALUES
(1, 1, 'S', 'S', 1), (2, 1, 'M', 'M', 2), (3, 1, 'L', 'L', 3),
(4, 1, 'XL', 'XL', 4), (5, 1, 'XXL', 'XXL', 5), (6, 1, 'XXXL', 'XXXL', 6),
(7, 2, 'S', 'S', 1), (8, 2, 'M', 'M', 2), (9, 2, 'L', 'L', 3),
(10, 2, 'XL', 'XL', 4), (11, 2, 'XXL', 'XXL', 5), (12, 2, 'XXXL', 'XXXL', 6);

-- 索引
CREATE INDEX IF NOT EXISTS idx_student_college ON student(college_id);
CREATE INDEX IF NOT EXISTS idx_application_student ON application(student_id);
CREATE INDEX IF NOT EXISTS idx_application_batch ON application(batch_id);
CREATE INDEX IF NOT EXISTS idx_application_status ON application(final_status);
CREATE INDEX IF NOT EXISTS idx_choice_application ON student_clothes_choice(application_id);
CREATE INDEX IF NOT EXISTS idx_whitelist_user ON whitelist(user_id);

SELECT '数据库初始化完成!' AS message;
