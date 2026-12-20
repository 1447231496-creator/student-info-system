-- Student Information Management System - MySQL 8.0+ initialization script
-- WARNING: this script DROPS and recreates the two application tables.
-- Demo accounts:
--   admin  / Admin@123   (ADMIN, can read and write)
--   viewer / Viewer@123  (USER, read only)
-- Change these passwords before using the project outside local demos.

CREATE DATABASE IF NOT EXISTS student_info
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE student_info;

SET NAMES utf8mb4;

DROP TABLE IF EXISTS student;
DROP TABLE IF EXISTS sys_user;

CREATE TABLE sys_user (
  id BIGINT NOT NULL AUTO_INCREMENT,
  username VARCHAR(30) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  display_name VARCHAR(50) NOT NULL,
  role VARCHAR(20) NOT NULL,
  enabled BOOLEAN NOT NULL DEFAULT TRUE,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_sys_user_username (username),
  CONSTRAINT chk_sys_user_role CHECK (role IN ('ADMIN', 'USER'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='System login accounts';

CREATE TABLE student (
  id BIGINT NOT NULL AUTO_INCREMENT,
  student_no VARCHAR(20) NOT NULL,
  name VARCHAR(50) NOT NULL,
  gender VARCHAR(10) NOT NULL,
  major VARCHAR(50) NOT NULL,
  grade INT NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(100) NOT NULL,
  status VARCHAR(20) NOT NULL,
  remark VARCHAR(255) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_student_student_no (student_no),
  KEY idx_student_major_status (major, status),
  KEY idx_student_status (status),
  CONSTRAINT chk_student_gender CHECK (gender IN ('男', '女')),
  CONSTRAINT chk_student_status CHECK (status IN ('在读', '休学', '毕业'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Student business records';

INSERT INTO sys_user (username, password_hash, display_name, role, enabled) VALUES
  ('admin', '$2b$10$Et.eZWSFSrPu8iSC/7cjXudn0kPZ9qUNGJbTMRej5F3eHstl3K3R6', '系统管理员', 'ADMIN', TRUE),
  ('viewer', '$2b$10$vHJdjKaUyxgDzc1UHbQK.O0Q3GSe03.u6h0R2qdiEpg6Vc35.c9o6', '只读访客', 'USER', TRUE);

INSERT INTO student (student_no, name, gender, major, grade, phone, email, status, remark) VALUES
  ('2026001', '陈晨', '女', '计算机科学与技术', 2026, '13800000001', 'student001@example.com', '在读', '新生'),
  ('2026002', '李想', '男', '软件工程', 2026, '13800000002', 'student002@example.com', '在读', NULL),
  ('2026003', '王悦', '女', '数据科学与大数据技术', 2026, '13800000003', 'student003@example.com', '在读', NULL),
  ('2026004', '张弛', '男', '人工智能', 2026, '13800000004', 'student004@example.com', '在读', NULL),
  ('2026005', '刘洋', '男', '网络工程', 2026, '13800000005', 'student005@example.com', '在读', NULL),
  ('2026006', '赵敏', '女', '电子信息工程', 2026, '13800000006', 'student006@example.com', '在读', NULL),
  ('2025001', '周航', '男', '计算机科学与技术', 2025, '13800000007', 'student007@example.com', '在读', NULL),
  ('2025002', '吴桐', '女', '软件工程', 2025, '13800000008', 'student008@example.com', '在读', NULL),
  ('2025003', '徐宁', '女', '数据科学与大数据技术', 2025, '13800000009', 'student009@example.com', '在读', NULL),
  ('2025004', '孙悦', '女', '人工智能', 2025, '13800000010', 'student010@example.com', '休学', '休学一学期'),
  ('2025005', '马骁', '男', '网络工程', 2025, '13800000011', 'student011@example.com', '在读', NULL),
  ('2025006', '朱琳', '女', '电子信息工程', 2025, '13800000012', 'student012@example.com', '在读', NULL),
  ('2025007', '胡杨', '男', '计算机科学与技术', 2025, '13800000013', 'student013@example.com', '在读', NULL),
  ('2025008', '郭然', '男', '软件工程', 2025, '13800000014', 'student014@example.com', '在读', NULL),
  ('2025009', '何川', '男', '数据科学与大数据技术', 2025, '13800000015', 'student015@example.com', '在读', NULL),
  ('2025010', '高远', '男', '人工智能', 2025, '13800000016', 'student016@example.com', '在读', NULL),
  ('2024001', '林溪', '女', '计算机科学与技术', 2024, '13800000017', 'student017@example.com', '在读', NULL),
  ('2024002', '罗宇', '男', '软件工程', 2024, '13800000018', 'student018@example.com', '在读', NULL),
  ('2024003', '郑爽', '女', '数据科学与大数据技术', 2024, '13800000019', 'student019@example.com', '在读', NULL),
  ('2024004', '梁静', '女', '人工智能', 2024, '13800000020', 'student020@example.com', '在读', NULL),
  ('2024005', '谢楠', '女', '网络工程', 2024, '13800000021', 'student021@example.com', '在读', NULL),
  ('2024006', '宋佳', '女', '电子信息工程', 2024, '13800000022', 'student022@example.com', '在读', NULL),
  ('2024007', '唐睿', '男', '计算机科学与技术', 2024, '13800000023', 'student023@example.com', '休学', '因个人原因休学'),
  ('2024008', '韩雪', '女', '软件工程', 2024, '13800000024', 'student024@example.com', '在读', NULL),
  ('2023001', '冯轩', '男', '计算机科学与技术', 2023, '13800000025', 'student025@example.com', '在读', NULL),
  ('2023002', '于悦', '女', '软件工程', 2023, '13800000026', 'student026@example.com', '在读', NULL),
  ('2023003', '董航', '男', '数据科学与大数据技术', 2023, '13800000027', 'student027@example.com', '在读', NULL),
  ('2023004', '萧然', '男', '人工智能', 2023, '13800000028', 'student028@example.com', '在读', NULL),
  ('2023005', '程诺', '女', '网络工程', 2023, '13800000029', 'student029@example.com', '毕业', '已毕业'),
  ('2023006', '曹阳', '男', '电子信息工程', 2023, '13800000030', 'student030@example.com', '毕业', '已毕业');
