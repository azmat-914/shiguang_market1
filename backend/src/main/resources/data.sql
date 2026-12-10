INSERT IGNORE INTO app_user(id,email,password_hash,nickname,role,phone) VALUES
(1,'admin@shiguang.shop','$2y$10$Aqowa1Cn6o3dIHSbXwXo4OeoHV62RdAio38FIFOpElWa.H4ihk1Uu','店铺管理员','admin','13800000001'),
(2,'demo@shiguang.shop','$2y$10$cpX7pQ.QgHRaoJzCnL7wM.a3vKFwue4AaDj5XTlIkySGOE5tnE5yK','拾光会员','customer','13800000002');

INSERT IGNORE INTO category(id,name,sort_order) VALUES
(1,'居家美学',1),(2,'随身好物',2),(3,'风味食集',3),(4,'纸品文具',4);

INSERT IGNORE INTO product(id,name,category_id,price,stock,description,image_url,active) VALUES
(1,'山岚手冲咖啡壶',1,268.00,18,'耐热玻璃与胡桃木搭配，600ml 容量，适合两人份手冲。','/images/p1.jpg',1),
(2,'植物染亚麻托特包',2,189.00,32,'植物靛蓝染色，宽肩带与内袋设计，轻松容纳日常随身物。','/images/p2.jpg',1),
(3,'桂花乌龙冷泡茶',3,78.00,56,'清雅桂花与焙火乌龙，独立三角茶包，冷热皆宜。','/images/p3.jpg',1),
(4,'黄铜随行钢笔',4,158.00,24,'未经漆饰的黄铜笔身会随使用留下独特光泽，附黑色墨囊。','/images/p4.jpg',1),
(5,'手作陶瓷早餐盘',1,128.00,20,'手工拉坯与釉下彩，每只纹理略有差异，直径 22cm。','/images/p5.jpg',1),
(6,'折叠晴雨伞',2,139.00,41,'六骨轻量结构，黑胶防晒涂层，收纳后仅 23cm。','/images/p6.jpg',1),
(7,'海盐焦糖曲奇',3,58.00,65,'法国发酵黄油与海盐焦糖，酥脆不甜腻，12 枚装。','/images/p7.jpg',1),
(8,'线装周计划本',4,46.00,80,'100g 米白书纸，180 度平摊设计，适合钢笔书写。','/images/p8.jpg',1);

INSERT IGNORE INTO orders(id,order_no,user_id,receiver_name,phone,address,total_amount,status,paid_at,created_at) VALUES
(1,'SG202612010001',2,'陈拾光','13800000002','上海市静安区常德路88号',346.00,'COMPLETED','2026-12-01 11:10:00','2026-12-01 11:08:00'),
(2,'SG202612060002',2,'陈拾光','13800000002','上海市静安区常德路88号',267.00,'SHIPPED','2026-12-06 18:22:00','2026-12-06 18:20:00');

INSERT IGNORE INTO order_item(id,order_id,product_id,product_name,image_url,unit_price,quantity,subtotal) VALUES
(1,1,1,'山岚手冲咖啡壶','/images/p1.jpg',268.00,1,268.00),
(2,1,3,'桂花乌龙冷泡茶','/images/p3.jpg',78.00,1,78.00),
(3,2,2,'植物染亚麻托特包','/images/p2.jpg',189.00,1,189.00),
(4,2,3,'桂花乌龙冷泡茶','/images/p3.jpg',78.00,1,78.00);
