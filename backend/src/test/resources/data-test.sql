INSERT INTO sys_user (username, password_hash, display_name, role, enabled) VALUES
  ('admin', '$2b$10$Et.eZWSFSrPu8iSC/7cjXudn0kPZ9qUNGJbTMRej5F3eHstl3K3R6', '系统管理员', 'ADMIN', TRUE),
  ('viewer', '$2b$10$vHJdjKaUyxgDzc1UHbQK.O0Q3GSe03.u6h0R2qdiEpg6Vc35.c9o6', '只读访客', 'USER', TRUE);

INSERT INTO student (student_no, name, gender, major, grade, phone, email, status, remark) VALUES
  ('2026001', '陈晨', '女', '计算机科学与技术', 2026, '13800000001', 'student001@example.com', '在读', '测试数据'),
  ('2026002', '李想', '男', '软件工程', 2026, '13800000002', 'student002@example.com', '在读', NULL),
  ('2026003', '王悦', '女', '数据科学与大数据技术', 2026, '13800000003', 'student003@example.com', '休学', '测试数据');
