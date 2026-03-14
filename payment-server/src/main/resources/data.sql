-- Sample data for development
INSERT INTO pay_order (order_no, title, amount, status, user_id, created_at) VALUES
('ORD20260314001', 'Vue3实战教程', 99.00, 'CREATED', 1001, CURRENT_TIMESTAMP),
('ORD20260314002', 'SpringBoot高级课程', 199.00, 'PAID', 1001, CURRENT_TIMESTAMP),
('ORD20260314003', 'MySQL性能优化指南', 59.00, 'CREATED', 1002, CURRENT_TIMESTAMP),
('ORD20260314004', 'Docker容器化部署', 129.00, 'PAYING', 1002, CURRENT_TIMESTAMP),
('ORD20260314005', 'Redis缓存实战', 79.00, 'CANCELLED', 1003, CURRENT_TIMESTAMP);

INSERT INTO pay_transaction (order_no, pay_type, transaction_id, status, amount, created_at) VALUES
('ORD20260314002', 'WECHAT_NATIVE', '4200001234202603140001', 'SUCCESS', 199.00, CURRENT_TIMESTAMP),
('ORD20260314004', 'WECHAT_NATIVE', NULL, 'PENDING', 129.00, CURRENT_TIMESTAMP);

INSERT INTO pay_log (type, order_no, request, response, created_at) VALUES
('CREATE_ORDER', 'ORD20260314001', '{"title":"Vue3实战教程","amount":99.00}', '{"code":200,"msg":"success"}', CURRENT_TIMESTAMP),
('CREATE_ORDER', 'ORD20260314002', '{"title":"SpringBoot高级课程","amount":199.00}', '{"code":200,"msg":"success"}', CURRENT_TIMESTAMP),
('WECHAT_CALLBACK', 'ORD20260314002', '{"transaction_id":"4200001234202603140001"}', '{"code":200,"msg":"success"}', CURRENT_TIMESTAMP);
