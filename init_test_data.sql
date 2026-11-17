-- =============================================
-- 校友智联平台 - 测试数据初始化脚本
-- =============================================
-- 使用方法：
-- 1. 先创建数据库：CREATE DATABASE alumni_platform CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
-- 2. 启动后端，让 JPA 自动创建表结构（DataInitializer 会自动创建管理员账号）
-- 3. 执行本脚本插入额外的测试数据
--
-- 默认账号密码：
--   管理员: admin / admin123
--   超级管理员: superadmin / admin123
--   普通用户（需手动注册或通过本脚本创建）: 密码为 password123
-- =============================================

-- 注意：以下数据在已有数据基础上添加，不会覆盖自动初始化的数据

-- =============================================
-- 1. 分类数据
-- =============================================
INSERT IGNORE INTO categories (id, name, icon, description, sort_order, created_at) VALUES
(1, '就业招聘', 'briefcase', '工作机会、招聘信息', 1, NOW()),
(2, '商业合作', 'handshake', '商业项目合作', 2, NOW()),
(3, '技能服务', 'tools', '专业技能服务', 3, NOW()),
(4, '资源共享', 'share', '资源、信息共享', 4, NOW()),
(5, '学习交流', 'book', '学习经验交流', 5, NOW());

-- =============================================
-- 2. 额外测试用户（密码都是 password123）
-- BCrypt 加密值
-- =============================================
INSERT IGNORE INTO users (id, username, password, nickname, avatar, email, phone, student_id, graduation_year, college, major, university_id, location, company, role, position, bio, skills, status, created_at, updated_at) VALUES
(10, 'zhangsan', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '张三', '/default-avatar.png', 'zhangsan@example.com', '13800000010', '2020010001', 2024, '计算机学院', '软件工程', 1, '北京', '字节跳动', 'user', '高级工程师', '5年互联网开发经验，擅长后端架构', 'Java,Spring,MySQL,Redis', 'active', NOW(), NOW()),

(11, 'lisi', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '李四', '/default-avatar.png', 'lisi@example.com', '13800000011', '2020010002', 2023, '商学院', '工商管理', 2, '上海', '阿里巴巴', 'user', '产品经理', '3年产品经验，专注于电商领域', '产品设计,用户研究,数据分析', 'active', NOW(), NOW()),

(12, 'wangwu', '$2a$10$dXJ3SW6G7P50lGmMkkmwe.20cQQubK3.HZWzG3YB1tlRy.fqvM/BG', '王五', '/default-avatar.png', 'wangwu@example.com', '13800000012', '2020010003', 2022, '设计学院', '视觉传达', 5, '杭州', '网易', 'user', 'UI设计师', '资深设计师，擅长品牌设计', 'UI设计,品牌设计,Figma', 'active', NOW(), NOW());

-- =============================================
-- 3. 供给数据
-- =============================================
INSERT IGNORE INTO supply (id, title, content, category, tags, ai_keywords, location, user_id, price, status, view_count, deleted, created_at, updated_at) VALUES
(1, '提供Java技术咨询服务', '本人有5年Java开发经验，可提供技术架构咨询、代码review、面试辅导等服务。曾主导多个大型项目架构设计。', '技能服务', 'Java,技术,咨询', 'Java,技术,咨询,架构', '北京', 10, 200.00, 'published', 156, 0, NOW(), NOW()),

(2, '公司内推机会 - 高级前端工程师', '字节跳动前端岗位内推，要求3年以上经验，熟悉Vue/React。Base北京/上海/杭州可选。', '就业招聘', '前端,内推,字节跳动', '前端,内推,招聘,字节跳动', '北京', 10, NULL, 'published', 324, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),

(3, 'UI设计服务承接', '承接App界面设计、企业VI设计、海报设计等。作品集可私信获取，价格面议。', '技能服务', 'UI设计,平面设计', '设计,UI,平面', '杭州', 12, 500.00, 'published', 89, 0, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());

-- =============================================
-- 4. 需求数据
-- =============================================
INSERT IGNORE INTO need (id, title, content, category, tags, ai_keywords, location, user_id, budget, status, view_count, deleted, created_at, updated_at) VALUES
(1, '寻找产品经理职位机会', '3年电商产品经验，熟悉用户增长和变现，寻求北上广深产品经理岗位，期望薪资30-40K。', '就业招聘', '产品经理,求职', '产品经理,求职,招聘', '上海', 11, NULL, 'published', 203, 0, NOW(), NOW()),

(2, '需要一个品牌Logo设计', '创业项目需要Logo设计，预算3000元左右，要求简洁大气，有科技感。有意者请带作品联系。', '技能服务', 'Logo设计,品牌', '设计,Logo,品牌', '上海', 11, 3000.00, 'published', 67, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),

(3, '寻找技术合伙人', '有成熟的SaaS产品idea，寻找有后端开发经验的合伙人，股权激励，base北京优先。', '商业合作', '合伙人,创业,SaaS', '创业,合伙人,技术', '北京', 10, NULL, 'published', 145, 0, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW());

-- =============================================
-- 5. 社区帖子数据
-- =============================================
INSERT IGNORE INTO community_posts (id, user_id, content, like_count, deleted, created_at, updated_at) VALUES
(1, 10, '分享一下我在字节跳动的工作体验：技术氛围很好，同事都很优秀，成长很快。推荐对技术有追求的同学加入！', 23, 0, DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),

(2, 11, '产品经理的核心能力是什么？我认为是：1. 用户洞察 2. 数据分析 3. 项目推进 4. 沟通协调。欢迎讨论！', 45, 0, DATE_SUB(NOW(), INTERVAL 2 DAY), NOW()),

(3, 12, '最近做了一个完整的品牌设计项目，从0到1搭建品牌体系，收获很多。有需要的校友可以交流~', 18, 0, DATE_SUB(NOW(), INTERVAL 3 DAY), NOW()),

(4, 1, '欢迎使用校友智联平台！本平台旨在帮助校友之间建立供需匹配，促进资源共享与合作。如有问题请联系管理员。', 56, 0, DATE_SUB(NOW(), INTERVAL 5 DAY), NOW());

-- =============================================
-- 完成
-- =============================================
SELECT '测试数据初始化完成！' AS message;
SELECT '--- 默认账号 ---' AS info;
SELECT '管理员: admin / admin123' AS account;
SELECT '超级管理员: superadmin / admin123' AS account;
SELECT '测试用户: zhangsan, lisi, wangwu / password123' AS account;
