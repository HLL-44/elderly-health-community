/*
 Navicat Premium Dump SQL

 Source Server         : 8.0
 Source Server Type    : MySQL
 Source Server Version : 80012 (8.0.12)
 Source Host           : localhost:3309
 Source Schema         : xm

 Target Server Type    : MySQL
 Target Server Version : 80012 (8.0.12)
 File Encoding         : 65001

 Date: 27/04/2025 08:35:58
*/
CREATE DATABASE xm;
USE xm; -- 切换到xm库，再执行脚本剩余内容
SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for activity_registration
-- ----------------------------
DROP TABLE IF EXISTS `activity_registration`;
CREATE TABLE `activity_registration`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `activity_id` int(11) NOT NULL COMMENT '活动ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `register_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '报名时间',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态(0-已取消,1-已报名)',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_activity_user`(`activity_id` ASC, `user_id` ASC) USING BTREE,
  INDEX `user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `activity_registration_ibfk_1` FOREIGN KEY (`activity_id`) REFERENCES `community_activity` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `activity_registration_ibfk_2` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '活动报名表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of activity_registration
-- ----------------------------
INSERT INTO `activity_registration` VALUES (1, 1, 1, '2024-03-15 10:00:00', 1);
INSERT INTO `activity_registration` VALUES (2, 1, 2, '2024-03-15 11:00:00', 1);
INSERT INTO `activity_registration` VALUES (3, 2, 1, '2024-03-16 09:00:00', 1);
INSERT INTO `activity_registration` VALUES (4, 2, 3, '2024-03-16 10:00:00', 1);
INSERT INTO `activity_registration` VALUES (5, 3, 2, '2024-03-16 14:00:00', 1);
INSERT INTO `activity_registration` VALUES (9, 3, 1, '2025-04-27 05:22:23', 1);

-- ----------------------------
-- Table structure for admin
-- ----------------------------
DROP TABLE IF EXISTS `admin`;
CREATE TABLE `admin`  (
  `id` int(10) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '姓名',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电话',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '性别',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 12 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '管理员表' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of admin
-- ----------------------------
INSERT INTO `admin` VALUES (1, 'admin1', '123456', '管理员小王', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', 'admin', '13900139001', 'admin1@example.com', '男');
INSERT INTO `admin` VALUES (2, 'admin2', '123456', '管理员小李', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', 'admin', '13900139002', 'admin2@example.com', '女');

-- ----------------------------
-- Table structure for appointment
-- ----------------------------
DROP TABLE IF EXISTS `appointment`;
CREATE TABLE `appointment`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `org_id` int(11) NOT NULL DEFAULT 1 COMMENT '医疗机构ID',
  `service_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '预约类型(门诊/体检)',
  `appointment_time` datetime NOT NULL COMMENT '预约时间',
  `status` tinyint(1) NULL DEFAULT 0 COMMENT '状态(0-待确认,1-已确认,2-已完成,3-已取消)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `description` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '预约描述',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `appointment_ibfk_2`(`org_id` ASC) USING BTREE,
  CONSTRAINT `appointment_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `appointment_ibfk_2` FOREIGN KEY (`org_id`) REFERENCES `service_org` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 10 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '预约记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of appointment
-- ----------------------------
INSERT INTO `appointment` VALUES (1, 1, 1, '门诊', '2024-03-20 09:30:00', 2, '2024-03-15 10:00:00', '常规体检');
INSERT INTO `appointment` VALUES (2, 2, 1, '体检', '2024-03-21 14:00:00', 3, '2024-03-15 11:00:00', '年度体检');
INSERT INTO `appointment` VALUES (3, 3, 1, '门诊', '2024-03-22 10:30:00', 0, '2024-03-16 09:00:00', '血压复查');
INSERT INTO `appointment` VALUES (6, 1, 1, '门诊', '2025-04-27 05:44:15', 0, '2025-04-27 05:44:16', '11');
INSERT INTO `appointment` VALUES (7, 1, 1, '门诊', '2025-04-29 00:00:00', 0, '2025-04-27 05:46:48', '22');
INSERT INTO `appointment` VALUES (8, 1, 1, '门诊', '2025-04-27 08:31:03', 0, '2025-04-27 08:31:05', '22');
INSERT INTO `appointment` VALUES (9, 1, 1, '体检', '2025-04-27 08:32:17', 0, '2025-04-27 08:32:18', '1');

-- ----------------------------
-- Table structure for community_activity
-- ----------------------------
DROP TABLE IF EXISTS `community_activity`;
CREATE TABLE `community_activity`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `admin_id` int(11) NOT NULL COMMENT '发布管理员ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '活动标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '活动内容',
  `cover` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '活动封面',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `location` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '活动地点',
  `status` tinyint(1) NULL DEFAULT 1 COMMENT '状态(0-已取消,1-报名中,2-已结束)',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  CONSTRAINT `community_activity_ibfk_1` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '社区活动表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of community_activity
-- ----------------------------
INSERT INTO `community_activity` VALUES (1, 1, '太极拳教学', '由专业老师教授太极拳，适合老年人锻炼身体', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '2024-03-20 08:00:00', '2024-03-20 09:30:00', '社区活动中心广场', 2);
INSERT INTO `community_activity` VALUES (2, 1, '健康讲座', '邀请专家讲解老年人养生保健知识', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '2024-03-21 14:00:00', '2024-03-21 16:00:00', '社区活动中心会议室', 1);
INSERT INTO `community_activity` VALUES (3, 2, '棋牌比赛', '象棋、麻将等棋牌活动比赛', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '2024-03-22 13:30:00', '2024-03-22 17:00:00', '社区棋牌室', 2);

-- ----------------------------
-- Table structure for health_record
-- ----------------------------
DROP TABLE IF EXISTS `health_record`;
CREATE TABLE `health_record`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `blood_pressure_high` int(11) NULL DEFAULT NULL COMMENT '收缩压',
  `blood_pressure_low` int(11) NULL DEFAULT NULL COMMENT '舒张压',
  `blood_sugar` decimal(5, 2) NULL DEFAULT NULL COMMENT '血糖值',
  `heart_rate` int(11) NULL DEFAULT NULL COMMENT '心率',
  `record_time` datetime NOT NULL COMMENT '记录时间',
  `note` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `health_record_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '健康记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_record
-- ----------------------------
INSERT INTO `health_record` VALUES (1, 1, 135, 85, 5.60, 75, '2024-03-15 09:00:00', '今天感觉不错');
INSERT INTO `health_record` VALUES (2, 1, 138, 88, 5.80, 78, '2024-03-16 09:00:00', '有点头晕');
INSERT INTO `health_record` VALUES (3, 2, 142, 92, 6.20, 82, '2024-03-15 10:00:00', '血压有点高');
INSERT INTO `health_record` VALUES (4, 3, 128, 82, 5.40, 72, '2024-03-16 08:00:00', '一切正常');
INSERT INTO `health_record` VALUES (7, 1, 22, 22, 22.00, 22, '2025-04-27 08:30:45', '22');
INSERT INTO `health_record` VALUES (8, 1, 66, 66, 30.00, 66, '2025-04-27 08:32:00', '11');

-- ----------------------------
-- Table structure for health_report
-- ----------------------------
DROP TABLE IF EXISTS `health_report`;
CREATE TABLE `health_report`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `report_content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '报告内容',
  `record_time` datetime NOT NULL COMMENT '记录时间',
  `note` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  CONSTRAINT `health_report_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '健康报告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of health_report
-- ----------------------------
INSERT INTO `health_report` VALUES (1, 1, '健康分析报告\n\n一、数据异常情况\n1. 2025年4月27日记录存在明显异常：\n- 血压33/33 mmHg（极低，远低于正常值90/60 mmHg）\n- 血糖30.0 mmol/L（极高，超过正常餐后值3倍以上）\n- 心率33次/分（严重心动过缓）\n- 备注\"33\"可能为测试错误或设备故障\n\n2. 2024年3月16日记录：\n- 血压138/88 mmHg（接近高血压临界值）\n- 血糖5.8 mmol/L（正常偏高）\n- 有头晕症状\n\n二、健康评估\n1. 2024年数据反映：\n- 存在血压偏高倾向（正常值<120/80 mmHg）\n- 血糖控制尚可但需注意\n- 头晕可能与血压波动有关\n\n2. 2025年异常数据：\n- 要么是严重健康危机（需立即抢救）\n- 要么是测量/记录错误（建议重新测量）\n\n三、健康建议\n1. 针对2024年数据：\n- 血压管理：\n  • 每日定时测量并记录\n  • 减少钠盐摄入（每日<5g）\n  • 每周3-5次有氧运动（如快走30分钟）\n\n- 血糖控制：\n  • 空腹血糖宜控制在4.4-6.1 mmol/L\n  • 增加膳食纤维摄入\n  • 避免高GI食物（如精制米面）\n\n2. 针对2025年数据：\n- 立即重新测量确认\n- 若数据属实需急诊就医（可能出现休克、糖尿病酮症酸中毒等危险情况）\n\n3. 日常建议：\n- 保持规律作息（建议23点前入睡）\n- 每周监测2-3次血压血糖\n- 头晕时立即坐下休息并测量血压\n- 建议3个月内做糖化血红蛋白检测（反映3个月平均血糖）\n\n注：本报告仅供参考，具体诊疗请遵医嘱。建议携带完整检测记录就医咨询。', '2025-04-27 06:48:52', NULL);
INSERT INTO `health_report` VALUES (2, 1, '健康分析报告\n\n一、数据异常警示\n2025年4月27日的数据存在明显异常：\n1. 血压33/33 mmHg：远低于正常值(90-120/60-80)，可能测量错误或设备故障\n2. 血糖30.0 mmol/L：严重超出正常范围(空腹3.9-6.1)，可能危及生命\n3. 心率33次/分：显著低于正常值(60-100)，可能提示严重问题\n建议：请立即重新测量确认数据准确性，若确认无误需紧急就医\n\n二、2024年3月数据评估\n1. 血压情况：\n   - 138/88 mmHg：接近高血压临界值(≥140/90)\n   - 135/85 mmHg：正常偏高\n2. 血糖情况：\n   - 5.8 mmol/L：正常范围上限\n   - 5.6 mmol/L：良好\n3. 心率情况：\n   - 均在正常范围内\n\n三、健康建议\n1. 血压管理：\n   - 减少钠盐摄入(每日<5g)\n   - 每周3-5次有氧运动(如快走30分钟)\n   - 监测晨起和睡前血压\n\n2. 血糖控制：\n   - 控制精制碳水摄入(白米、白面等)\n   - 增加膳食纤维(每日25-30g)\n   - 建议每3个月检测糖化血红蛋白\n\n3. 头晕应对：\n   - 改变体位时动作放缓\n   - 保证充足水分摄入\n   - 如频繁发生需就医排查\n\n4. 日常建议：\n   - 保持规律作息(7-8小时睡眠)\n   - 管理压力(可尝试冥想/深呼吸)\n   - 建议每半年全面体检一次\n\n四、特别提醒\n请优先确认2025年异常数据的准确性，这些数值若属实提示存在严重健康危机，需立即医疗干预。建议使用经过认证的医疗设备重新测量，并保留完整测量记录。\n\n注：本建议基于提供数据，不能替代专业医疗诊断。如有持续不适请及时就医。', '2025-04-27 06:51:05', NULL);
INSERT INTO `health_report` VALUES (3, 1, '健康分析报告\n\n一、异常数据警示\n1. 2025年4月27日记录存在严重异常：\n- 血压33/33 mmHg（极度危险，正常应120/80左右）\n- 血糖30.0 mmol/L（严重高血糖，空腹正常值3.9-6.1）\n- 心率33次/分（严重心动过缓，正常60-100）\n- 该组数据可能是测量错误或设备故障，建议立即重新测量\n\n二、近期健康趋势分析（2024年3月数据）\n1. 血压情况：\n- 138/88 mmHg（接近高血压临界值）\n- 135/85 mmHg（正常高值）\n- 建议：连续监测，若持续≥140/90需就医\n\n2. 血糖情况：\n- 5.8 mmol/L（正常范围上限）\n- 5.6 mmol/L（正常）\n- 提示：需注意饮食控制\n\n3. 心率情况：\n- 75-78次/分（正常范围）\n\n三、健康建议\n1. 血压管理：\n- 每日固定时间测量（建议早晨起床后）\n- 减少钠盐摄入（每日＜6g）\n- 保持规律有氧运动（如快走30分钟/天）\n\n2. 血糖控制：\n- 空腹血糖持续＞5.6建议做糖耐量测试\n- 减少精制碳水摄入（白米、白面等）\n- 增加膳食纤维（每日25-30g）\n\n3. 头晕应对：\n- 改变体位时动作放缓\n- 保证充足饮水（每日1.5-2L）\n- 如伴头痛/视物模糊需立即就医\n\n四、就医建议\n1. 立即核实2025年的异常数据\n2. 若近期出现：\n- 晨起血压＞140/90\n- 空腹血糖＞6.1\n- 持续头晕症状\n建议3日内就诊心内科/内分泌科\n\n五、监测计划\n1. 连续7天测量并记录：\n   - 晨起血压（静坐5分钟后）\n   - 空腹血糖\n   - 静息心率\n2. 记录每日：\n   - 运动情况\n   - 特殊症状\n   - 睡眠时间\n\n注：本分析基于提供数据，具体诊疗需结合临床检查。2025年数据明显异常，请优先确认数据准确性。', '2025-04-27 06:51:16', NULL);
INSERT INTO `health_report` VALUES (4, 1, '健康分析报告\n\n一、异常数据警示\n1. 2025年4月27日记录显示极度异常：\n- 血压33/33 mmHg（严重低血压，正常应≥90/60）\n- 血糖30.0 mmol/L（严重高血糖，空腹正常3.9-6.1）\n- 心率33次/分（严重心动过缓，正常60-100）\n⚠️ 这些数值可能是测量错误或危急状况，建议立即就医复查\n\n二、2024年3月数据评估\n1. 血压情况：\n- 138/88 mmHg（接近高血压临界值140/90）\n- 135/85 mmHg（正常高值）\n2. 血糖情况：\n- 5.8 mmol/L（正常偏高）\n- 5.6 mmol/L（正常范围）\n3. 心率情况：\n- 75-78次/分（正常范围）\n\n三、健康建议\n1. 血压管理：\n√ 每日定时测量（建议早晨起床后）\n√ 减少钠盐摄入（每日＜6g）\n√ 每周3-5次有氧运动（如快走30分钟）\n\n2. 血糖控制：\n√ 空腹血糖持续＞5.6需关注\n√ 减少精制碳水摄入（如白米饭、甜食）\n√ 建议做糖化血红蛋白检测（反映3个月平均血糖）\n\n3. 头晕应对：\n- 改变体位时动作放缓\n- 保证充足饮水（每日1.5-2L）\n- 如频繁头晕建议神经内科就诊\n\n四、特别提醒\n1. 请核实2025年的异常数据：\n- 检查测量设备是否正常\n- 如数值属实需急诊处理\n2. 建立规律监测习惯：\n- 血压/血糖建议每周记录2-3次\n- 记录伴随症状（如头晕时间、诱因）\n\n建议近期携带完整记录到内科门诊进行系统评估，重点关注血压波动情况。保持健康饮食和规律作息有助于指标改善。\n\n（注：本报告仅供参考，具体诊疗请遵医嘱）', '2025-04-27 06:52:36', NULL);
INSERT INTO `health_report` VALUES (5, 1, '健康分析报告\n\n一、异常数据警示（2025年4月27日记录）\n1. 血压33/33 mmHg：严重异常\n   - 远低于正常范围（正常：90-120/60-80 mmHg）\n   - 可能是测量错误或严重休克状态\n\n2. 血糖30.0 mmol/L：危险值\n   - 超过正常值3倍以上（空腹正常：3.9-6.1 mmol/L）\n   - 可能发生糖尿病酮症酸中毒\n\n3. 心率33次/分：严重心动过缓\n   - 仅为正常值一半（正常：60-100次/分）\n   - 需立即就医检查\n\n建议：\n1. 请立即前往急诊科就诊\n2. 建议复查所有指标（可能是测量设备故障）\n3. 如数据准确，需紧急医疗干预\n\n二、近期健康趋势分析（2024年3月记录）\n1. 血压：\n   - 138/88 mmHg（偏高）\n   - 135/85 mmHg（正常高值）\n   - 提示可能存在高血压前期风险\n\n2. 血糖：\n   - 5.8 mmol/L（正常偏高）\n   - 5.6 mmol/L（正常）\n   - 需关注血糖波动\n\n3. 心率：\n   - 正常范围内波动（75-78次/分）\n\n建议：\n1. 血压管理：\n   - 每日定时测量血压（建议早晨起床后）\n   - 减少钠盐摄入（每日<5g）\n   - 每周3-5次有氧运动（如快走30分钟）\n\n2. 血糖控制：\n   - 空腹血糖持续>5.6建议做糖耐量测试\n   - 减少精制碳水摄入（如白米饭、甜食）\n\n3. 头晕症状：\n   - 可能与血压波动有关\n   - 建议记录头晕发生时间和伴随症状\n\n三、综合建议\n1. 立即处理2025年的异常数据（建议1小时内就医）\n2. 对2024年数据：\n   - 建议进行24小时动态血压监测\n   - 做糖化血红蛋白检测（反映3个月血糖水平）\n3. 生活方式调整：\n   - 保持规律作息（尤其避免熬夜）\n   - 控制体重（BMI建议<24）\n   - 学习放松技巧缓解压力\n\n注：2025年数据如非测量错误，提示存在严重生命危险，请务必重视并及时就医。建议携带此报告咨询心内科和内分泌科医生。', '2025-04-27 06:54:23', NULL);
INSERT INTO `health_report` VALUES (6, 1, '健康分析报告\n\n一、数据异常警示\n1. 2025年4月27日的数据显示极端异常值：\n- 血压33/33 mmHg（严重低血压，正常应为90-120/60-80）\n- 血糖30.0 mmol/L（严重高血糖，空腹正常应<6.1）\n- 心率33次/分（严重心动过缓，正常60-100）\n- 备注\"33\"可能表示测量错误或设备故障\n\n建议：立即重新测量确认数据准确性。如确认无误，需急诊就医。\n\n二、2024年3月数据评估\n1. 血压：\n- 138/88 mmHg（接近高血压临界值）\n- 135/85 mmHg（正常高值）\n2. 血糖：\n- 5.8 mmol/L（正常范围上限）\n- 5.6 mmol/L（正常）\n3. 心率：\n- 75-78次/分（正常）\n\n三、健康建议\n1. 血压管理：\n- 监测晨起和睡前血压\n- 减少钠盐摄入（每日<5g）\n- 每周3-5次有氧运动（如快走30分钟）\n\n2. 血糖控制：\n- 空腹血糖接近上限，建议：\n  • 减少精制碳水摄入\n  • 增加膳食纤维\n  • 餐后散步15分钟\n\n3. 头晕应对：\n- 改变体位时动作放缓\n- 保证充足水分摄入\n- 如频繁头晕需就医排查\n\n四、注意事项\n1. 测量规范：\n- 静坐5分钟后测量\n- 避免测量前30分钟摄入咖啡因/吸烟\n- 使用经过认证的医疗设备\n\n2. 随访建议：\n- 每月监测血压血糖\n- 如血压持续>135/85应就医\n- 记录头晕发作频率和诱因\n\n五、健康促进方案\n1. 饮食建议：\n- DASH饮食模式（多蔬果、全谷物、低脂乳品）\n- 控制单次进食量\n\n2. 运动处方：\n- 每周150分钟中等强度运动\n- 加入抗阻训练（每周2次）\n\n3. 压力管理：\n- 保证7-8小时睡眠\n- 尝试正念冥想\n- 保持社交活动\n\n注：2025年异常数据需优先确认准确性，可能为记录错误。如持续出现异常请立即就医。当前应以2024年3月数据为基础进行健康管理。', '2025-04-27 08:18:12', NULL);
INSERT INTO `health_report` VALUES (7, 1, '健康分析报告：\n\n一、异常数据警示：\n1. 2025年4月27日的数据明显异常：\n- 血压66/66和22/22 mmHg远低于正常值（正常：90-120/60-80）\n- 血糖30.0和22.0 mmol/L严重超标（正常空腹：3.9-6.1）\n- 心率22和66次/分异常（正常：60-100）\n- 这些数值可能是测量错误或设备故障导致，建议立即重新测量\n\n2. 2024年3月16日数据：\n- 血压138/88 mmHg属于正常高值（接近高血压前期）\n- 空腹血糖5.8 mmol/L处于正常范围上限\n\n二、正常数据：\n2024年3月15日所有指标均在正常范围内\n\n三、健康建议：\n1. 血压管理：\n- 监测到一次血压偏高（138/88），建议：\n  • 每日同一时间测量并记录\n  • 减少钠盐摄入（每日＜5g）\n  • 每周150分钟中等强度运动\n\n2. 血糖注意：\n- 虽然5.8 mmol/L在正常范围，但建议：\n  • 3个月后复查空腹血糖\n  • 控制精制碳水摄入\n  • 关注是否有多饮多尿症状\n\n3. 头晕应对：\n- 出现头晕时：\n  • 立即坐下休息\n  • 测量当时血压血糖\n  • 保持水分充足\n\n4. 紧急建议：\n- 立即重新检测2025年的异常数值\n- 如测得同样异常结果，需急诊就医\n- 检查血糖仪和血压计是否正常工作\n\n四、随访建议：\n1. 连续监测血压一周（早晚各一次）\n2. 如血压持续＞135/85，建议心内科就诊\n3. 每年做一次糖化血红蛋白检测\n\n注：健康数据需要持续记录观察趋势，单次异常需结合临床症状判断。建议使用经过认证的医疗设备测量，并在就诊时向医生出示完整记录。\n\n（请特别注意：2025年的极端异常数值极可能是记录错误，必须重新测量确认）', '2025-04-27 08:33:11', NULL);

-- ----------------------------
-- Table structure for notice
-- ----------------------------
DROP TABLE IF EXISTS `notice`;
CREATE TABLE `notice`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `admin_id` int(11) NOT NULL COMMENT '发布管理员ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '公告标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '公告内容',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `admin_id`(`admin_id` ASC) USING BTREE,
  CONSTRAINT `notice_ibfk_1` FOREIGN KEY (`admin_id`) REFERENCES `admin` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '公告表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of notice
-- ----------------------------
INSERT INTO `notice` VALUES (1, 1, '社区疫情防控通知', '请各位老年朋友注意防护，建议佩戴口罩，保持社交距离...', '2025-04-27 03:55:52');
INSERT INTO `notice` VALUES (2, 1, '春季养生小贴士', '春季养生要注意保暖，适当运动，合理饮食...', '2024-03-16 09:00:00');
INSERT INTO `notice` VALUES (3, 2, '社区设施维护通知', '社区健身器材将于本周六进行维护，请各位避免使用...', '2024-03-16 14:00:00');

-- ----------------------------
-- Table structure for post
-- ----------------------------
DROP TABLE IF EXISTS `post`;
CREATE TABLE `post`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帖子ID',
  `user_id` int(11) NOT NULL COMMENT '发帖用户ID',
  `title` varchar(100) CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '帖子标题',
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '帖子内容',
  `create_time` datetime NOT NULL COMMENT '发帖时间',
  `update_time` datetime NOT NULL COMMENT '最后更新时间',
  `reply_count` int(11) NULL DEFAULT 0 COMMENT '回复数量',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态：0-已删除，1-正常',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_create_time`(`create_time` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '帖子表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of post
-- ----------------------------
INSERT INTO `post` VALUES (1, 1, '神域', '111', '2025-04-27 07:07:52', '2025-04-27 07:07:52', 4, 0);
INSERT INTO `post` VALUES (2, 1, '1', '1', '2025-04-27 07:09:24', '2025-04-27 07:09:24', 0, 0);
INSERT INTO `post` VALUES (3, 1, '分享一个适合老年人的健康食谱', '最近给家里老人研究了一套营养食谱，每天三餐这样安排：\r\n\r\n早餐：\r\n1. 全麦面包 + 牛奶 + 水煮蛋\r\n2. 燕麦粥 + 坚果 + 时令水果\r\n\r\n午餐：\r\n1. 清炒时令蔬菜\r\n2. 蒸鱼/瘦肉\r\n3. 糙米饭\r\n\r\n晚餐：\r\n1. 蔬菜汤\r\n2. 豆制品\r\n3. 少量主食\r\n\r\n注意事项：\r\n1. 少油少盐，清淡为主\r\n2. 多补充蛋白质\r\n3. 多喝水，每天2000ml左右\r\n\r\n坚持一个月，家里老人气色好多了，精神也更好了，分享给大家参考！', '2025-04-27 07:15:19', '2025-04-27 07:15:19', 5, 1);
INSERT INTO `post` VALUES (4, 2, '推荐几个适合老年人的趣味运动', '给大家分享几个特别适合老年人的运动项目：\r\n\r\n1. 太极拳\r\n- 动作柔和，不伤关节\r\n- 可以锻炼平衡感\r\n- 有助于静心养神\r\n\r\n2. 广场舞\r\n- 热闹有趣，能交到朋友\r\n- 音乐节奏适中\r\n- 全身都能得到锻炼\r\n\r\n3. 散步\r\n- 最简单易行\r\n- 可以结伴聊天\r\n- 适合任何时间\r\n\r\n4. 游泳\r\n- 不会对关节造成压力\r\n- 全身运动\r\n- 夏天特别舒服\r\n\r\n建议根据自身情况选择合适的运动，循序渐进，注意安全！', '2025-04-27 07:15:19', '2025-04-27 07:15:19', 3, 1);
INSERT INTO `post` VALUES (5, 3, '社区举办\"欢乐重阳节\"活动邀请大家参加', '各位邻居好！\r\n\r\n我们社区将在本周日（重阳节）举办一系列精彩活动，诚挚邀请大家参加！\r\n\r\n活动内容：\r\n1. 手工艺品制作\r\n2. 健康讲座\r\n3. 趣味运动会\r\n4. 茶话会\r\n\r\n时间：本周日 9:00-16:00\r\n地点：社区活动中心\r\n报名方式：社区服务中心前台\r\n\r\n特别准备了精美礼品，期待大家的参与！', '2025-04-27 07:15:19', '2025-04-27 07:15:19', 4, 1);

-- ----------------------------
-- Table structure for reply
-- ----------------------------
DROP TABLE IF EXISTS `reply`;
CREATE TABLE `reply`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '回复ID',
  `post_id` int(11) NOT NULL COMMENT '帖子ID',
  `user_id` int(11) NOT NULL COMMENT '回复用户ID',
  `content` text CHARACTER SET utf8 COLLATE utf8_general_ci NOT NULL COMMENT '回复内容',
  `create_time` datetime NOT NULL COMMENT '回复时间',
  `parent_id` int(11) NULL DEFAULT NULL COMMENT '父回复ID，用于楼中楼回复',
  `status` tinyint(4) NULL DEFAULT 1 COMMENT '状态：0-已删除，1-正常',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_post_id`(`post_id` ASC) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_parent_id`(`parent_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 21 CHARACTER SET = utf8 COLLATE = utf8_general_ci COMMENT = '回复表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of reply
-- ----------------------------
INSERT INTO `reply` VALUES (9, 1, 4, '感谢分享！这个食谱很实用，我妈妈最近也在注意饮食健康，我把这个推荐给她试试。', '2025-04-27 07:15:19', NULL, 1);
INSERT INTO `reply` VALUES (10, 1, 5, '请问早餐的全麦面包在哪里买比较好？市面上很多都是假全麦。', '2025-04-27 07:15:19', NULL, 1);
INSERT INTO `reply` VALUES (11, 1, 1, '我一般在XX面包店买，他们家是纯手工制作的全麦面包，口感很好，价格也实惠。', '2025-04-27 07:15:19', 2, 1);
INSERT INTO `reply` VALUES (16, 3, 3, '当然可以！我们特别欢迎孩子们来参加，到时候会有专门的亲子互动环节。', '2025-04-27 07:15:19', 7, 1);
INSERT INTO `reply` VALUES (17, 3, 1, '太好了！终于有活动了，我要报名参加，顺便叫上我们老年舞蹈队的姐妹们一起来！\n', '2025-04-27 07:15:44', NULL, 1);
INSERT INTO `reply` VALUES (18, 3, 1, '请问可以带孩子一起参加吗？想带孙子一起来热闹热闹。\n', '2025-04-27 07:15:49', NULL, 0);
INSERT INTO `reply` VALUES (19, 4, 1, '请问可以带孩子一起参加吗？想带孙子一起来热闹热闹。\n', '2025-04-27 07:16:42', NULL, 0);
INSERT INTO `reply` VALUES (20, 4, 1, '22', '2025-04-27 07:17:55', 19, 1);

-- ----------------------------
-- Table structure for service_order
-- ----------------------------
DROP TABLE IF EXISTS `service_order`;
CREATE TABLE `service_order`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` int(11) NOT NULL COMMENT '用户ID',
  `org_id` int(11) NOT NULL DEFAULT 1 COMMENT '服务机构ID',
  `service_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '服务类型(家政/送餐/护理)',
  `order_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
  `service_time` datetime NOT NULL COMMENT '服务时间',
  `status` tinyint(1) NULL DEFAULT 0 COMMENT '状态(0-待确认,1-已确认,2-已完成,3-已取消)',
  `amount` decimal(10, 2) NOT NULL COMMENT '订单金额',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '服务地址',
  `note` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `service_order_ibfk_2`(`org_id` ASC) USING BTREE,
  CONSTRAINT `service_order_ibfk_1` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `service_order_ibfk_2` FOREIGN KEY (`org_id`) REFERENCES `service_org` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务订单表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_order
-- ----------------------------
INSERT INTO `service_order` VALUES (1, 1, 3, '家政', '2024-03-15 08:00:00', '2024-03-18 09:00:00', 2, 200.00, '北京市朝阳区幸福小区1号楼', '需要打扫卫生');
INSERT INTO `service_order` VALUES (2, 2, 2, '送餐', '2024-03-15 09:00:00', '2024-03-17 11:30:00', 2, 50.00, '北京市海淀区康乐小区2号楼', '需要送午餐');
INSERT INTO `service_order` VALUES (3, 3, 2, '护理', '2024-03-16 10:00:00', '2024-03-19 14:00:00', 0, 300.00, '北京市西城区和平小区3号楼', '需要康复按摩');
INSERT INTO `service_order` VALUES (4, 1, 2, '送餐', NULL, '2025-04-27 05:52:51', 0, 22.00, '22', '22');
INSERT INTO `service_order` VALUES (5, 1, 2, '送餐', NULL, '2025-04-27 05:54:19', 0, 33.00, '3', '33');
INSERT INTO `service_order` VALUES (6, 1, 2, '护理', '2025-04-27 05:55:59', '2025-04-29 00:00:00', 0, 33.00, '33', '33');
INSERT INTO `service_order` VALUES (7, 1, 2, '送餐', '2025-04-27 08:31:13', '2025-04-27 08:31:11', 0, 3.00, '22', '22');
INSERT INTO `service_order` VALUES (8, 1, 2, '康复', '2025-04-27 08:32:35', '2025-04-27 08:32:28', 0, 660.00, '山西运城', '11');

-- ----------------------------
-- Table structure for service_org
-- ----------------------------
DROP TABLE IF EXISTS `service_org`;
CREATE TABLE `service_org`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机构名称',
  `logo` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '机构logo',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '联系电话',
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机构地址',
  `type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL COMMENT '机构类型(医院/养老院/家政公司)',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL COMMENT '机构介绍',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '服务机构表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of service_org
-- ----------------------------
INSERT INTO `service_org` VALUES (1, '康复医院', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '010-88888888', '北京市朝阳区健康路88号', '医院', '专注老年人医疗康复服务，拥有专业的医疗团队');
INSERT INTO `service_org` VALUES (2, '阳光养老院', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '010-66666666', '北京市海淀区阳光路66号', '养老院', '提供专业的养老护理服务，环境优美，设施完善');
INSERT INTO `service_org` VALUES (3, '洁净家政服务公司', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', '010-77777777', '北京市西城区清洁路77号', '家政公司', '提供专业的家政保洁服务，员工经验丰富');

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `username` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '账号',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '密码',
  `name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '名称',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '头像',
  `role` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '角色',
  `phone` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '电话',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL COMMENT '邮箱',
  `sex` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  `address` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1025 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci COMMENT = '用户信息' ROW_FORMAT = DYNAMIC;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'user1', '123123', '张大爷01', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1745705791176-276b4b39012b4ff99544362a44e966e6.jpg', 'user', '13800138009', 'zhang123@example.com', '男', '北京市朝阳区幸福小区1号楼0');
INSERT INTO `user` VALUES (2, 'user2', '123456', '王奶奶', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', 'user', '13800138002', 'wang@example.com', '女', '北京市海淀区康乐小区2号楼');
INSERT INTO `user` VALUES (3, 'user3', '123456', '李大爷', 'http://shenyuceshi.oss-cn-beijing.aliyuncs.com/1743879708435-164e6287e99a4f5b8f37a25100f2748d.jpg', 'user', '13800138003', 'li@example.com', '男', '北京市西城区和平小区3号楼');
INSERT INTO `user` VALUES (1024, '5684288', '5684288', '5684288', NULL, 'user', '15735353374', NULL, '男', NULL);

SET FOREIGN_KEY_CHECKS = 1;
