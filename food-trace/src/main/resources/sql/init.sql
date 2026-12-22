-- ==================== 食品溯源系统 - 完整建表脚本 ====================
-- 数据库: food_sys
-- 用途: 一键重建所有表结构和演示数据

CREATE DATABASE IF NOT EXISTS food_sys DEFAULT CHARSET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE food_sys;

-- ==================== 基础表 ====================

-- 1. 系统用户表
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    username      VARCHAR(50)  NOT NULL UNIQUE COMMENT '登录名',
    password      VARCHAR(100) NOT NULL COMMENT '密码',
    real_name     VARCHAR(50)  DEFAULT NULL COMMENT '真实姓名',
    role          VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '角色: super_auditor/auditor/enterprise/user',
    phone         VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    enterprise_id INT          DEFAULT NULL COMMENT '关联企业ID',
    status        INT          NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time   DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '系统用户';

-- 2. 节点企业表
DROP TABLE IF EXISTS node_enterprise;
CREATE TABLE node_enterprise (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    enterprise_type VARCHAR(20)  NOT NULL COMMENT '企业类型: breeding/slaughter/wholesale/retail',
    name            VARCHAR(100) NOT NULL COMMENT '企业名称',
    address         VARCHAR(200) DEFAULT NULL COMMENT '地址',
    license_no      VARCHAR(50)  DEFAULT NULL COMMENT '营业执照号',
    license_img     VARCHAR(100) DEFAULT NULL COMMENT '营业执照图片文件名',
    legal_person    VARCHAR(50)  DEFAULT NULL COMMENT '法人代表',
    phone           VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    status          INT          NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP
) COMMENT '节点企业';

-- 3. 溯源码表
DROP TABLE IF EXISTS trace_code;
CREATE TABLE trace_code (
    id           INT PRIMARY KEY AUTO_INCREMENT,
    code         VARCHAR(50)  NOT NULL UNIQUE COMMENT '溯源码',
    product_name VARCHAR(100) NOT NULL COMMENT '产品名称',
    origin       VARCHAR(200) DEFAULT NULL COMMENT '产地',
    create_time  DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_code (code)
) COMMENT '溯源标识码';

-- 4. 流通信息表
DROP TABLE IF EXISTS trace_record;
CREATE TABLE trace_record (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    trace_code      VARCHAR(50)  NOT NULL COMMENT '溯源码',
    enterprise_id   INT          NOT NULL COMMENT '企业ID',
    enterprise_type VARCHAR(20)  NOT NULL COMMENT '企业类型',
    product_name    VARCHAR(100) NOT NULL COMMENT '产品名称',
    product_type    VARCHAR(50)  DEFAULT NULL COMMENT '产品品类',
    quantity        INT          DEFAULT 0 COMMENT '数量',
    source          VARCHAR(200) DEFAULT NULL COMMENT '来源信息',
    operator        VARCHAR(50)  DEFAULT NULL COMMENT '操作人',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    batch_id        INT          DEFAULT NULL COMMENT '关联产品批次ID',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_trace_code (trace_code),
    INDEX idx_enterprise_id (enterprise_id)
) COMMENT '流通信息';

-- 5. 产品批次表
DROP TABLE IF EXISTS product_batch;
CREATE TABLE product_batch (
    id              INT PRIMARY KEY AUTO_INCREMENT,
    enterprise_id   INT          NOT NULL COMMENT '企业ID',
    batch_no        VARCHAR(50)  NOT NULL COMMENT '批次号',
    trace_record_id INT          DEFAULT NULL COMMENT '关联流通记录ID',
    trace_code      VARCHAR(50)  DEFAULT NULL COMMENT '溯源码',
    product_name    VARCHAR(100) DEFAULT NULL COMMENT '产品名称',
    product_type    VARCHAR(50)  DEFAULT NULL COMMENT '产品品类',
    quantity        INT          DEFAULT 0 COMMENT '数量',
    production_date DATE         DEFAULT NULL COMMENT '生产日期',
    expiry_date     DATE         DEFAULT NULL COMMENT '保质期',
    origin          VARCHAR(200) DEFAULT NULL COMMENT '产地',
    description     VARCHAR(500) DEFAULT NULL COMMENT '批次描述',
    quality_report  VARCHAR(200) DEFAULT NULL COMMENT '质检报告',
    status          INT          NOT NULL DEFAULT 0 COMMENT '0待审 1已通过 2已驳回',
    create_time     DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_enterprise_id (enterprise_id),
    INDEX idx_trace_record_id (trace_record_id)
) COMMENT '产品批次';

-- 6. 企业上下游关系表
DROP TABLE IF EXISTS enterprise_supply_chain;
CREATE TABLE enterprise_supply_chain (
    id                      INT PRIMARY KEY AUTO_INCREMENT,
    upstream_enterprise_id  INT          NOT NULL COMMENT '上游企业ID',
    downstream_enterprise_id INT         NOT NULL COMMENT '下游企业ID',
    batch_id                INT          DEFAULT NULL COMMENT '关联产品批次ID',
    contact_person          VARCHAR(50)  DEFAULT NULL COMMENT '联系人',
    phone                   VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    address                 VARCHAR(200) DEFAULT NULL COMMENT '地址',
    status                  INT          NOT NULL DEFAULT 1 COMMENT '1启用 0禁用',
    create_time             DATETIME     DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_upstream (upstream_enterprise_id),
    INDEX idx_downstream (downstream_enterprise_id),
    INDEX idx_batch (batch_id)
) COMMENT '企业上下游关系';

-- 7. 注册审批表
DROP TABLE IF EXISTS pro_company_registry;
CREATE TABLE pro_company_registry (
    id            INT PRIMARY KEY AUTO_INCREMENT,
    assignee_id   INT          DEFAULT NULL,
    company_name  VARCHAR(100) DEFAULT NULL,
    initiator     INT          DEFAULT NULL,
    task_id       INT          DEFAULT NULL,
    instance_id   INT          DEFAULT NULL,
    business_type VARCHAR(50)  DEFAULT NULL COMMENT '业务类型: 空=企业注册, batch_modify=批次修改, batch_modify_direct=直接批次修改, supply_chain_apply=上下游关系申请',
    business_id   INT          DEFAULT NULL COMMENT '业务ID',
    state         INT          DEFAULT 0 COMMENT '0初始 1待初审 2待终审 3已办结 4已驳回 5已取消',
    json_data     TEXT         DEFAULT NULL,
    create_time   DATETIME     DEFAULT NULL,
    end_time      DATETIME     DEFAULT NULL
) COMMENT '注册审批';

-- 8. 食品溯源链路表
DROP TABLE IF EXISTS tbl_food_traceability;
CREATE TABLE tbl_food_traceability (
    id                    INT PRIMARY KEY AUTO_INCREMENT,
    name                  VARCHAR(100) DEFAULT NULL COMMENT '食品名称',
    breeding_company_id   INT          DEFAULT NULL COMMENT '养殖企业ID',
    slaughterhouse_id     INT          DEFAULT NULL COMMENT '屠宰企业ID',
    wholesaler_id         INT          DEFAULT NULL COMMENT '批发企业ID',
    tradesman_id          INT          DEFAULT NULL COMMENT '零售企业ID',
    number                INT          DEFAULT 0 COMMENT '数量',
    state                 VARCHAR(20)  DEFAULT NULL COMMENT '状态',
    shelf_life            DATE         DEFAULT NULL COMMENT '保质期',
    food_explain          VARCHAR(500) DEFAULT NULL COMMENT '食品说明',
    identification_code   VARCHAR(50)  DEFAULT NULL COMMENT '溯源码',
    inputer               INT          DEFAULT NULL COMMENT '录入人ID',
    INDEX idx_breeding (breeding_company_id),
    INDEX idx_slaughter (slaughterhouse_id),
    INDEX idx_wholesale (wholesaler_id),
    INDEX idx_retail (tradesman_id),
    INDEX idx_code (identification_code)
) COMMENT '食品溯源链路';
-- ==================== 演示数据 ====================

-- ---------- 系统用户 (18行) ----------
INSERT INTO sys_user (id, username, password, real_name, role, phone, enterprise_id, status) VALUES
(1,  'andy',      '123456', '安迪',     'super_auditor', '13800000001', NULL, 1),
(2,  'kongka',    '123456', '孔卡',     'super_auditor', '13800000002', NULL, 1),
(3,  'bao',       '123456', '鲍审批',   'auditor',       '13800000003', NULL, 1),
(4,  'guang',     '123456', '广审批',   'auditor',       '13800000004', NULL, 1),
(5,  'tao',       '123456', '陶审批',   'auditor',       '13800000005', NULL, 1),
(6,  'zhang',     '123456', '张大山',   'enterprise',    '13900000001', 1,    1),
(7,  'zhao',      '123456', '赵有才',   'enterprise',    '13900000002', 2,    1),
(8,  'wang',      '123456', '王富贵',   'enterprise',    '13900000003', 3,    1),
(9,  'li',        '123456', '李小花',   'enterprise',    '13900000004', 4,    1),
(10, 'qian',      '123456', '钱牧原',   'enterprise',    '13900000005', 5,    1),
(11, 'sun',       '123456', '孙屠工',   'enterprise',    '13900000006', 6,    1),
(12, 'liu',       '123456', '刘批发',   'enterprise',    '13900000007', 7,    1),
(13, 'chen',      '123456', '陈零售',   'enterprise',    '13900000008', 8,    1),
(14, 'ma',        '123456', '马牧歌',   'enterprise',    '13900000009', 9,    1),
(15, 'zhou',      '123456', '周利民',   'enterprise',    '13900000010', 10,   1),
(16, 'wu',        '123456', '吴四海',   'enterprise',    '13900000011', 11,   1),
(17, 'he',        '123456', '何鲜到',   'enterprise',    '13900000012', 12,   1),
(18, 'demo_user', '123456', '用户甲',   'user',          '13900000000', NULL, 1);

-- ---------- 节点企业 (12行, 每种类型3个) ----------
INSERT INTO node_enterprise (id, enterprise_type, name, address, license_no, legal_person, phone, status) VALUES
(1,  'breeding',   '阳光养殖场',   'H省A市养殖基地1号',  'LIC-B-20240001', '张大山', '13900000001', 1),
(2,  'slaughter',  '民生屠宰厂',   'H省A市工业园2号',    'LIC-S-20240001', '赵有才', '13900000002', 1),
(3,  'wholesale',  '兴盛批发市场', 'H省A市物流大道3号',  'LIC-W-20240001', '王富贵', '13900000003', 1),
(4,  'retail',     '便民生鲜超市', 'H省A市商业街4号',    'LIC-R-20240001', '李小花', '13900000004', 1),
(5,  'breeding',   '绿野养殖基地', 'H省B市生态农场5号',  'LIC-B-20240002', '钱牧原', '13900000005', 1),
(6,  'slaughter',  '安康屠宰厂',   'H省B市食品园6号',    'LIC-S-20240002', '孙屠工', '13900000006', 1),
(7,  'wholesale',  '惠民批发市场', 'H省B市农贸大道7号',  'LIC-W-20240002', '刘批发', '13900000007', 1),
(8,  'retail',     '天天生鲜超市', 'H省B市中心广场8号',  'LIC-R-20240002', '陈零售', '13900000008', 1),
(9,  'breeding',   '田园牧歌养殖', 'H省C市绿色基地9号',  'LIC-B-20240003', '马牧歌', '13900000009', 1),
(10, 'slaughter',  '利民屠宰厂',   'H省C市加工区10号',   'LIC-S-20240003', '周利民', '13900000010', 1),
(11, 'wholesale',  '四海批发市场', 'H省C市集散中心11号', 'LIC-W-20240003', '吴四海', '13900000011', 1),
(12, 'retail',     '鲜到家超市',   'H省C市社区12号',     'LIC-R-20240003', '何鲜到', '13900000012', 1);

-- ---------- 溯源码 (6行) ----------
INSERT INTO trace_code (id, code, product_name, origin) VALUES
(1, 'TRC-20250101-0001', '有机黑猪肉',   'H省阳光养殖场'),
(2, 'TRC-20250101-0002', '散养土鸡肉',   'H省绿野养殖基地'),
(3, 'TRC-20250101-0003', '优质雪花牛肉', 'H省田园牧歌养殖'),
(4, 'TRC-20250101-0004', '生态黑猪肉',   'H省绿野养殖基地'),
(5, 'TRC-20250101-0005', '林下土鸡肉',   'H省阳光养殖场'),
(6, 'TRC-20250101-0006', '草饲牛肉',     'H省田园牧歌养殖');

-- ---------- 流通信息 (24行, 覆盖6条完整链路) ----------
INSERT INTO trace_record (id, trace_code, enterprise_id, enterprise_type, product_name, product_type, quantity, source, operator, remark, batch_id, create_time) VALUES
(1,  'TRC-20250101-0001', 1, 'breeding',  '有机黑猪肉', '活猪',   800, '自繁自养',     '张大山', '出栏检疫合格,均重120kg', 1, '2025-01-10 08:00:00'),
(2,  'TRC-20250101-0001', 2, 'slaughter', '有机黑猪肉', '白条猪', 800, '阳光养殖场',   '赵有才', '屠宰加工,检疫合格',      1, '2025-01-11 10:00:00'),
(3,  'TRC-20250101-0001', 3, 'wholesale', '有机黑猪肉', '分割肉', 400, '民生屠宰厂',   '王富贵', '批发分装,冷链运输',      1, '2025-01-12 14:00:00'),
(4,  'TRC-20250101-0001', 4, 'retail',    '有机黑猪肉', '分割肉', 100, '兴盛批发市场', '李小花', '上架销售',                1, '2025-01-13 09:00:00'),

(5,  'TRC-20250101-0002', 5, 'breeding',  '散养土鸡肉', '活禽',  1200, '自繁自养',     '钱牧原', '林下散养,均重2.5kg',     2, '2025-01-10 07:30:00'),
(6,  'TRC-20250101-0002', 6, 'slaughter', '散养土鸡肉', '白条鸡', 1200, '绿野养殖基地', '孙屠工', '宰杀加工,检疫合格',      2, '2025-01-11 08:00:00'),
(7,  'TRC-20250101-0002', 7, 'wholesale', '散养土鸡肉', '白条鸡',  600, '安康屠宰厂',   '刘批发', '批发分销,冷链物流',      2, '2025-01-12 11:00:00'),
(8,  'TRC-20250101-0002', 8, 'retail',    '散养土鸡肉', '白条鸡',  150, '惠民批发市场', '陈零售', '上架销售',                2, '2025-01-13 08:30:00'),

(9,  'TRC-20250101-0003', 9,  'breeding',  '优质雪花牛肉', '活牛',  300, '自繁自养',      '马牧歌', '谷饲育肥,均重600kg',  3, '2025-01-10 09:00:00'),
(10, 'TRC-20250101-0003', 10, 'slaughter', '优质雪花牛肉', '胴体',  300, '田园牧歌养殖',  '周利民', '屠宰分割,排酸处理',    3, '2025-01-11 16:00:00'),
(11, 'TRC-20250101-0003', 11, 'wholesale', '优质雪花牛肉', '部位肉', 150, '利民屠宰厂',    '吴四海', '精分割,真空包装',      3, '2025-01-12 10:00:00'),
(12, 'TRC-20250101-0003', 12, 'retail',    '优质雪花牛肉', '部位肉',  40, '四海批发市场',  '何鲜到', '上架销售',              3, '2025-01-13 09:00:00'),

(13, 'TRC-20250101-0004', 5, 'breeding',  '生态黑猪肉', '活猪',   600, '自繁自养',     '钱牧原', '有机养殖,均重100kg',    4, '2025-01-14 07:00:00'),
(14, 'TRC-20250101-0004', 2, 'slaughter', '生态黑猪肉', '白条猪', 600, '绿野养殖基地', '赵有才', '屠宰加工,检验合格',      4, '2025-01-15 10:00:00'),
(15, 'TRC-20250101-0004', 3, 'wholesale', '生态黑猪肉', '分割肉', 300, '民生屠宰厂',   '王富贵', '冷链分装,快速配送',      4, '2025-01-16 13:00:00'),
(16, 'TRC-20250101-0004', 8, 'retail',    '生态黑猪肉', '分割肉',  80, '兴盛批发市场', '陈零售', '上架销售',                4, '2025-01-17 08:00:00'),

(17, 'TRC-20250101-0005', 1, 'breeding',  '林下土鸡肉', '活禽',  1000, '自繁自养',     '张大山', '散养180天,均重2.2kg',  5, '2025-01-14 06:30:00'),
(18, 'TRC-20250101-0005', 6, 'slaughter', '林下土鸡肉', '白条鸡', 1000, '阳光养殖场',   '孙屠工', '宰杀加工,检疫合格',      5, '2025-01-15 09:00:00'),
(19, 'TRC-20250101-0005', 11,'wholesale', '林下土鸡肉', '白条鸡',  500, '安康屠宰厂',   '吴四海', '批发分销',                5, '2025-01-16 10:00:00'),
(20, 'TRC-20250101-0005', 12,'retail',    '林下土鸡肉', '白条鸡',  120, '四海批发市场', '何鲜到', '上架销售',                5, '2025-01-17 09:00:00'),

(21, 'TRC-20250101-0006', 9,  'breeding',  '草饲牛肉', '活牛',   400, '自繁自养',      '马牧歌', '草饲放牧,均重550kg',  6, '2025-01-15 08:00:00'),
(22, 'TRC-20250101-0006', 2,  'slaughter', '草饲牛肉', '胴体',   400, '田园牧歌养殖',  '赵有才', '屠宰分割,排酸72h',     6, '2025-01-16 15:00:00'),
(23, 'TRC-20250101-0006', 7,  'wholesale', '草饲牛肉', '部位肉', 200, '民生屠宰厂',    '刘批发', '精细分割,真空包装',    6, '2025-01-17 14:00:00'),
(24, 'TRC-20250101-0006', 4,  'retail',    '草饲牛肉', '部位肉',  60, '惠民批发市场',  '李小花', '上架销售',              6, '2025-01-18 08:30:00');

-- ---------- 产品批次 (15行) ----------
INSERT INTO product_batch (id, enterprise_id, batch_no, trace_record_id, trace_code, product_name, product_type, quantity, production_date, expiry_date, origin, description, quality_report, status, create_time) VALUES
(1,  1, 'YG-20250110-001', 1,  'TRC-20250101-0001', '有机黑猪肉', '活猪',   800, '2025-01-10', '2025-07-10', 'H省阳光养殖场',   '第一批出栏有机黑猪',      'QR-20250110-001.pdf', 1, '2025-01-10 08:00:00'),
(2,  1, 'YG-20250114-001', 17, 'TRC-20250101-0005', '林下土鸡肉', '活禽',  1000, '2025-01-14', '2025-07-14', 'H省阳光养殖场',   '林下散养180天土鸡',       'QR-20250114-001.pdf', 1, '2025-01-14 06:30:00'),
(3,  2, 'MS-20250111-001', 2,  'TRC-20250101-0001', '有机黑猪肉', '白条猪', 800, '2025-01-11', '2025-06-11', '阳光养殖场',       '屠宰加工有机黑猪',        'QR-20250111-001.pdf', 1, '2025-01-11 10:00:00'),
(4,  2, 'MS-20250115-001', 14, 'TRC-20250101-0004', '生态黑猪肉', '白条猪', 600, '2025-01-15', '2025-06-15', '绿野养殖基地',     '屠宰加工生态黑猪',        'QR-20250115-001.pdf', 1, '2025-01-15 10:00:00'),
(5,  3, 'XS-20250112-001', 3,  'TRC-20250101-0001', '有机黑猪肉', '分割肉', 400, '2025-01-12', '2025-05-12', '民生屠宰厂',       '有机黑猪分割分装',        'QR-20250112-001.pdf', 1, '2025-01-12 14:00:00'),
(6,  3, 'XS-20250116-001', 15, 'TRC-20250101-0004', '生态黑猪肉', '分割肉', 300, '2025-01-16', '2025-05-16', '民生屠宰厂',       '生态黑猪冷链分装',        'QR-20250116-001.pdf', 1, '2025-01-16 13:00:00'),
(7,  5, 'LY-20250110-001', 5,  'TRC-20250101-0002', '散养土鸡肉', '活禽',  1200, '2025-01-10', '2025-07-10', 'H省绿野养殖基地', '林下散养土鸡出栏',        'QR-20250110-002.pdf', 1, '2025-01-10 07:30:00'),
(8,  5, 'LY-20250114-001', 13, 'TRC-20250101-0004', '生态黑猪肉', '活猪',   600, '2025-01-14', '2025-07-14', 'H省绿野养殖基地', '有机生态黑猪出栏',        'QR-20250114-002.pdf', 1, '2025-01-14 07:00:00'),
(9,  6, 'AK-20250111-001', 6,  'TRC-20250101-0002', '散养土鸡肉', '白条鸡', 1200, '2025-01-11', '2025-06-11', '绿野养殖基地',     '土鸡宰杀加工',            'QR-20250111-002.pdf', 1, '2025-01-11 08:00:00'),
(10, 6, 'AK-20250115-001', 18, 'TRC-20250101-0005', '林下土鸡肉', '白条鸡', 1000, '2025-01-15', '2025-06-15', '阳光养殖场',       '土鸡宰杀加工',            'QR-20250115-002.pdf', 1, '2025-01-15 09:00:00'),
(11, 7, 'HM-20250112-001', 7,  'TRC-20250101-0002', '散养土鸡肉', '白条鸡',  600, '2025-01-12', '2025-05-12', '安康屠宰厂',       '散养土鸡批发分销',        'QR-20250112-002.pdf', 1, '2025-01-12 11:00:00'),
(12, 7, 'HM-20250117-001', 23, 'TRC-20250101-0006', '草饲牛肉',  '部位肉', 200, '2025-01-17', '2025-05-17', '民生屠宰厂',       '草饲牛肉精分割',          'QR-20250117-001.pdf', 1, '2025-01-17 14:00:00'),
(13, 9, 'TY-20250110-001', 9,  'TRC-20250101-0003', '优质雪花牛肉', '活牛', 300, '2025-01-10', '2025-07-10', 'H省田园牧歌养殖', '谷饲雪花牛出栏',          'QR-20250110-003.pdf', 1, '2025-01-10 09:00:00'),
(14, 9, 'TY-20250115-001', 21, 'TRC-20250101-0006', '草饲牛肉',   '活牛', 400, '2025-01-15', '2025-07-15', 'H省田园牧歌养殖', '草饲放牧牛出栏',          'QR-20250115-003.pdf', 1, '2025-01-15 08:00:00'),
(15, 10,'LM-20250111-001', 10, 'TRC-20250101-0003', '优质雪花牛肉', '胴体', 300, '2025-01-11', '2025-06-11', '田园牧歌养殖',     '雪花牛肉排酸分割',        'QR-20250111-003.pdf', 1, '2025-01-11 16:00:00');

-- ---------- 上下游关系 (20行) ----------
INSERT INTO enterprise_supply_chain (id, upstream_enterprise_id, downstream_enterprise_id, batch_id, contact_person, phone, status, create_time) VALUES
(1,  1, 2,  1, '赵有才', '13900000002', 1, '2025-01-10 09:00:00'),
(2,  1, 6,  2, '孙屠工', '13900000006', 1, '2025-01-14 07:00:00'),
(3,  5, 2,  8, '赵有才', '13900000002', 1, '2025-01-14 08:00:00'),
(4,  5, 6,  7, '孙屠工', '13900000006', 1, '2025-01-10 08:00:00'),
(5,  5, 10, NULL, '周利民', '13900000010', 1, '2025-01-20 10:00:00'),
(6,  9, 10, 13, '周利民', '13900000010', 1, '2025-01-10 10:00:00'),
(7,  9, 2,  14, '赵有才', '13900000002', 1, '2025-01-15 09:00:00'),
(8,  2, 3,  3, '王富贵', '13900000003', 1, '2025-01-11 11:00:00'),
(9,  2, 3,  4, '王富贵', '13900000003', 1, '2025-01-15 11:00:00'),
(10, 2, 11, NULL, '吴四海', '13900000011', 1, '2025-01-20 11:00:00'),
(11, 6, 7,  9, '刘批发', '13900000007', 1, '2025-01-11 09:00:00'),
(12, 6, 11, 10, '吴四海', '13900000011', 1, '2025-01-15 10:00:00'),
(13, 10,11, 15, '吴四海', '13900000011', 1, '2025-01-11 17:00:00'),
(14, 2, 7,  12, '刘批发', '13900000007', 1, '2025-01-16 15:00:00'),
(15, 3, 4,  5, '李小花', '13900000004', 1, '2025-01-12 15:00:00'),
(16, 3, 8,  6, '陈零售', '13900000008', 1, '2025-01-16 14:00:00'),
(17, 7, 8,  11, '陈零售', '13900000008', 1, '2025-01-12 12:00:00'),
(18, 11,12, NULL, '何鲜到', '13900000012', 1, '2025-01-16 11:00:00'),
(19, 11,12, NULL, '何鲜到', '13900000012', 1, '2025-01-11 18:00:00'),
(20, 7, 4,  12, '李小花', '13900000004', 1, '2025-01-17 15:00:00');

-- ---------- 溯源链路 (8行) ----------
INSERT INTO tbl_food_traceability (id, name, breeding_company_id, slaughterhouse_id, wholesaler_id, tradesman_id, number, state, shelf_life, food_explain, identification_code, inputer) VALUES
(1, '有机黑猪肉',   1, 2,  3,  4,  100, '在售', '2025-07-10', '阳光养殖场有机黑猪,经民生屠宰加工,兴盛批发分销,便民生鲜上架',    'TRC-20250101-0001', 6),
(2, '散养土鸡肉',   5, 6,  7,  8,  150, '在售', '2025-07-10', '绿野养殖基地散养土鸡,安康屠宰加工,惠民批发分销,天天生鲜上架',     'TRC-20250101-0002', 10),
(3, '优质雪花牛肉', 9, 10, 11, 12, 40,  '在售', '2025-07-10', '田园牧歌谷饲雪花牛,利民屠宰排酸处理,四海批发精分割,鲜到家上架',  'TRC-20250101-0003', 14),
(4, '生态黑猪肉',   5, 2,  3,  8,  80,  '在售', '2025-07-14', '绿野养殖基地有机生态黑猪,民生屠宰加工,兴盛批发分销,天天生鲜上架', 'TRC-20250101-0004', 10),
(5, '林下土鸡肉',   1, 6,  11, 12, 120, '在售', '2025-07-14', '阳光养殖场散养土鸡,安康屠宰加工,四海批发分销,鲜到家上架',          'TRC-20250101-0005', 6),
(6, '草饲牛肉',     9, 2,  7,  4,  60,  '在售', '2025-07-15', '田园牧歌草饲放牧牛,民生屠宰排酸72h,惠民批发精分割,便民生鲜上架',   'TRC-20250101-0006', 14),
(7, '有机黑猪五花肉', 1, 2, 3,  8,  200, '在售', '2025-07-10', '阳光养殖场有机黑猪五花,兴盛批发→天天生鲜', 'TRC-20250101-0001', 6),
(8, '雪花牛排',     9, 10, 11, 4,  50,  '在售', '2025-07-10', '田园牧歌雪花牛排,利民屠宰→四海批发→便民生鲜', 'TRC-20250101-0003', 14);

-- ---------- 注册审批 (8行历史数据) ----------
INSERT INTO pro_company_registry (id, company_name, initiator, business_type, state, create_time) VALUES
(1, '绿野养殖基地',       10, NULL, 3, '2025-01-08 09:00:00'),
(2, '安康屠宰厂',         11, NULL, 3, '2025-01-08 10:00:00'),
(3, '惠民批发市场',       12, NULL, 3, '2025-01-08 11:00:00'),
(4, '天天生鲜超市',       13, NULL, 3, '2025-01-08 12:00:00'),
(5, '田园牧歌养殖',       14, NULL, 3, '2025-01-09 08:00:00'),
(6, '利民屠宰厂',         15, NULL, 3, '2025-01-09 10:00:00'),
(7, '四海批发市场',       16, NULL, 3, '2025-01-09 12:00:00'),
(8, '鲜到家超市',         17, NULL, 3, '2025-01-09 14:00:00');

SELECT '=== 数据库初始化完成 (12家企业, 18用户, 6溯源码, 24条流通记录, 15批次, 20条上下游关系, 8条溯源链路) ===' AS msg;