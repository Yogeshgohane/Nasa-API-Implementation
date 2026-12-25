INSERT IGNORE INTO `nasa_members` (`user_id`, `pw`, `active`) VALUES
('guest', 'guest', 1),
('admin', '123', 1);

INSERT IGNORE INTO `nasa_roles` (`user_id`, `role`) VALUES
('guest', 'ROLE_EMPLOYEE'),
('guest', 'ROLE_MANAGER'),
('admin', 'ROLE_EMPLOYEE'),
('admin', 'ROLE_MANAGER'),
('admin', 'ROLE_ADMIN');
