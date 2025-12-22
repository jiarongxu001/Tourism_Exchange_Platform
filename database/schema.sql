-- ====================================
-- 山海旅游交流平台数据库设计
-- Database: shanhai_tourism
-- ====================================

CREATE DATABASE IF NOT EXISTS shanhai_tourism DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shanhai_tourism;

-- ====================================
-- 1. 用户表
-- ====================================
CREATE TABLE `tb_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(200) NOT NULL COMMENT '密码（加密）',
  `nickname` VARCHAR(50) DEFAULT NULL COMMENT '昵称',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像URL',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知，1-男，2-女',
  `birthday` DATE DEFAULT NULL COMMENT '生日',
  `signature` VARCHAR(200) DEFAULT NULL COMMENT '个性签名',
  `role_id` BIGINT NOT NULL DEFAULT 3 COMMENT '角色ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `last_login_time` DATETIME DEFAULT NULL COMMENT '最后登录时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role_id` (`role_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户表';

-- ====================================
-- 2. 角色表
-- ====================================
CREATE TABLE `tb_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '角色ID',
  `role_name` VARCHAR(50) NOT NULL COMMENT '角色名称',
  `role_code` VARCHAR(50) NOT NULL COMMENT '角色编码',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '角色描述',
  `sort` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_role_code` (`role_code`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='角色表';

-- ====================================
-- 3. 景点表
-- ====================================
CREATE TABLE `tb_attraction` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '景点ID',
  `name` VARCHAR(100) NOT NULL COMMENT '景点名称',
  `description` TEXT COMMENT '景点描述',
  `province` VARCHAR(50) NOT NULL COMMENT '省份',
  `city` VARCHAR(50) NOT NULL COMMENT '城市',
  `district` VARCHAR(50) DEFAULT NULL COMMENT '区县',
  `address` VARCHAR(200) DEFAULT NULL COMMENT '详细地址',
  `longitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '经度',
  `latitude` DECIMAL(10, 7) DEFAULT NULL COMMENT '纬度',
  `category` VARCHAR(50) DEFAULT NULL COMMENT '景点分类',
  `level` VARCHAR(20) DEFAULT NULL COMMENT '景点等级（如5A、4A）',
  `ticket_price` DECIMAL(10, 2) DEFAULT 0.00 COMMENT '门票价格',
  `opening_hours` VARCHAR(100) DEFAULT NULL COMMENT '开放时间',
  `contact_phone` VARCHAR(20) DEFAULT NULL COMMENT '联系电话',
  `images` TEXT COMMENT '景点图片（JSON数组）',
  `tags` VARCHAR(200) DEFAULT NULL COMMENT '标签（逗号分隔）',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `like_count` INT DEFAULT 0 COMMENT '点赞次数',
  `collection_count` INT DEFAULT 0 COMMENT '收藏次数',
  `comment_count` INT DEFAULT 0 COMMENT '评论次数',
  `rating` DECIMAL(3, 2) DEFAULT 0.00 COMMENT '评分（0-5）',
  `manager_id` BIGINT DEFAULT NULL COMMENT '景区负责人ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-下架，1-上架',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_city` (`province`, `city`),
  KEY `idx_category` (`category`),
  KEY `idx_manager_id` (`manager_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='景点表';

-- ====================================
-- 4. 社区帖子表
-- ====================================
CREATE TABLE `tb_post` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` BIGINT NOT NULL COMMENT '发帖用户ID',
  `attraction_id` BIGINT DEFAULT NULL COMMENT '关联景点ID',
  `title` VARCHAR(200) NOT NULL COMMENT '帖子标题',
  `content` TEXT NOT NULL COMMENT '帖子内容',
  `images` TEXT COMMENT '图片列表（JSON数组）',
  `type` TINYINT DEFAULT 1 COMMENT '帖子类型：1-游记，2-攻略，3-问答，4-其他',
  `tags` VARCHAR(200) DEFAULT NULL COMMENT '标签（逗号分隔）',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `like_count` INT DEFAULT 0 COMMENT '点赞次数',
  `comment_count` INT DEFAULT 0 COMMENT '评论次数',
  `collection_count` INT DEFAULT 0 COMMENT '收藏次数',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶：0-否，1-是',
  `is_essence` TINYINT DEFAULT 0 COMMENT '是否精华：0-否，1-是',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常，2-审核中',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_attraction_id` (`attraction_id`),
  KEY `idx_type` (`type`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='社区帖子表';

-- ====================================
-- 5. 评论表
-- ====================================
CREATE TABLE `tb_comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '评论用户ID',
  `target_type` TINYINT NOT NULL COMMENT '评论目标类型：1-帖子，2-景点',
  `target_id` BIGINT NOT NULL COMMENT '评论目标ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID（0表示一级评论）',
  `reply_to_user_id` BIGINT DEFAULT NULL COMMENT '回复给谁（用户ID）',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `images` TEXT COMMENT '图片列表（JSON数组）',
  `like_count` INT DEFAULT 0 COMMENT '点赞次数',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-删除，1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_target` (`target_type`, `target_id`),
  KEY `idx_parent_id` (`parent_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='评论表';

-- ====================================
-- 6. 点赞表
-- ====================================
CREATE TABLE `tb_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '点赞ID',
  `user_id` BIGINT NOT NULL COMMENT '点赞用户ID',
  `target_type` TINYINT NOT NULL COMMENT '点赞目标类型：1-帖子，2-景点，3-评论',
  `target_id` BIGINT NOT NULL COMMENT '点赞目标ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='点赞表';

-- ====================================
-- 7. 收藏表
-- ====================================
CREATE TABLE `tb_collection` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '收藏用户ID',
  `target_type` TINYINT NOT NULL COMMENT '收藏目标类型：1-帖子，2-景点',
  `target_id` BIGINT NOT NULL COMMENT '收藏目标ID',
  `folder_name` VARCHAR(50) DEFAULT '默认收藏夹' COMMENT '收藏夹名称',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_target` (`user_id`, `target_type`, `target_id`),
  KEY `idx_user_folder` (`user_id`, `folder_name`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='收藏表';

-- ====================================
-- 8. 浏览历史表
-- ====================================
CREATE TABLE `tb_browse_history` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '历史记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `target_type` TINYINT NOT NULL COMMENT '浏览目标类型：1-帖子，2-景点',
  `target_id` BIGINT NOT NULL COMMENT '浏览目标ID',
  `browse_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '浏览时间',
  `duration` INT DEFAULT 0 COMMENT '浏览时长（秒）',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`, `browse_time`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='浏览历史表';

-- ====================================
-- 9. 用户偏好表（推荐系统使用）
-- ====================================
CREATE TABLE `tb_user_preference` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `category` VARCHAR(50) NOT NULL COMMENT '偏好类别',
  `score` DECIMAL(5, 2) DEFAULT 0.00 COMMENT '偏好分数',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_category` (`user_id`, `category`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='用户偏好表';

-- ====================================
-- 10. 推荐记录表
-- ====================================
CREATE TABLE `tb_recommendation` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '推荐ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `target_type` TINYINT NOT NULL COMMENT '推荐目标类型：1-帖子，2-景点',
  `target_id` BIGINT NOT NULL COMMENT '推荐目标ID',
  `score` DECIMAL(5, 2) DEFAULT 0.00 COMMENT '推荐分数',
  `reason` VARCHAR(200) DEFAULT NULL COMMENT '推荐理由',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`, `create_time`),
  KEY `idx_target` (`target_type`, `target_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='推荐记录表';

-- ====================================
-- 11. 景点分类表
-- ====================================
CREATE TABLE `tb_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `icon` VARCHAR(50) DEFAULT NULL COMMENT '分类图标',
  `description` VARCHAR(200) DEFAULT NULL COMMENT '分类描述',
  `sort_order` INT DEFAULT 0 COMMENT '排序号',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  KEY `idx_sort_order` (`sort_order`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='景点分类表';

-- ====================================
-- 初始化角色数据
-- ====================================
INSERT INTO `tb_role` (`id`, `role_name`, `role_code`, `description`, `sort`) VALUES
(1, '平台管理员', 'ADMIN', '拥有所有权限，负责平台管理', 1),
(2, '景区负责人', 'MANAGER', '负责景区信息管理', 2),
(3, '普通用户', 'USER', '普通用户，可浏览、发帖、评论', 3);

-- ====================================
-- 初始化管理员账号
-- 密码: admin123 (BCrypt加密后的值)
-- ====================================
INSERT INTO `tb_user` (`username`, `password`, `nickname`, `role_id`) VALUES
('admin', '$2a$10$N.ZOn9G6/YLFixAOPMg/h.z7pCu6v2XyFDtC4q7AKfeCQS3Yq9xxy', '系统管理员', 1);

-- ====================================
-- 初始化景点分类数据
-- ====================================
INSERT INTO `tb_category` (`name`, `icon`, `description`, `sort_order`, `status`) VALUES
('自然风光', 'Mountain', '山川湖海、自然景观', 1, 1),
('历史文化', 'Office', '古迹遗址、文化景点', 2, 1),
('主题乐园', 'TakeawayBox', '游乐园、主题公园', 3, 1),
('城市观光', 'Location', '城市地标、都市景观', 4, 1),
('休闲度假', 'Sunny', '度假村、温泉疗养', 5, 1),
('红色旅游', 'Flag', '革命遗址、纪念场馆', 6, 1),
('宗教文化', 'Reading', '寺庙道观、宗教圣地', 7, 1),
('特色小镇', 'House', '古镇水乡、特色村落', 8, 1);

-- ====================================
-- 创建全文索引（用于搜索）
-- ====================================
-- ALTER TABLE `tb_attraction` ADD FULLTEXT INDEX `ft_name_desc` (`name`, `description`);
-- ALTER TABLE `tb_post` ADD FULLTEXT INDEX `ft_title_content` (`title`, `content`);
