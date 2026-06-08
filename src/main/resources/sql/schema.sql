CREATE DATABASE IF NOT EXISTS online_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE online_shop;

DROP TABLE IF EXISTS cart;
DROP TABLE IF EXISTS order_item;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS product;
DROP TABLE IF EXISTS category;
DROP TABLE IF EXISTS user;

CREATE TABLE user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(60) NOT NULL,
  nickname VARCHAR(50) NOT NULL,
  phone VARCHAR(20),
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE category (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(50) NOT NULL UNIQUE,
  sort_order INT NOT NULL DEFAULT 0
);

CREATE TABLE product (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT,
  name VARCHAR(100) NOT NULL,
  description VARCHAR(500),
  image_url VARCHAR(255),
  price DECIMAL(10,2) NOT NULL,
  stock INT NOT NULL DEFAULT 0,
  status TINYINT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id),
  CONSTRAINT chk_product_price CHECK (price >= 0),
  CONSTRAINT chk_product_stock CHECK (stock >= 0)
);

CREATE TABLE cart (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  quantity INT NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT uk_cart_user_product UNIQUE (user_id, product_id),
  CONSTRAINT fk_cart_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
  CONSTRAINT fk_cart_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT chk_cart_quantity CHECK (quantity > 0)
);

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE,
  user_id BIGINT NOT NULL,
  total_amount DECIMAL(10,2) NOT NULL DEFAULT 0,
  contact VARCHAR(50) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  address VARCHAR(200) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES user(id) ON DELETE CASCADE,
  CONSTRAINT chk_orders_total CHECK (total_amount >= 0)
);

CREATE TABLE order_item (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(100) NOT NULL,
  product_image_url VARCHAR(255),
  product_price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  subtotal DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_item_product FOREIGN KEY (product_id) REFERENCES product(id),
  CONSTRAINT chk_order_item_quantity CHECK (quantity > 0),
  CONSTRAINT chk_order_item_price CHECK (product_price >= 0),
  CONSTRAINT chk_order_item_subtotal CHECK (subtotal >= 0)
);

INSERT INTO category (name, sort_order) VALUES
('数码', 1), ('食品', 2), ('家居', 3);

INSERT INTO product (category_id, name, description, image_url, price, stock) VALUES
(1, '无线蓝牙耳机', '低延迟、长续航，适合学习和通勤。', '/products/earphone.png', 199.00, 80),
(1, '机械键盘', '青轴手感，RGB 背光。', '/products/keyboard.png', 299.00, 45),
(2, '每日坚果礼盒', '混合坚果，独立小包装。', '/products/nuts.png', 89.90, 120),
(2, '手冲咖啡豆', '中度烘焙，果香明显。', '/products/coffee.png', 68.00, 60),
(3, '护眼台灯', '三档亮度，USB 供电。', '/products/lamp.png', 129.00, 36),
(3, '收纳置物架', '免打孔安装，适合宿舍。', '/products/shelf.png', 59.90, 95),
(1, '便携充电宝', '轻薄机身，支持快充，出门随手带。', '/products/power-bank.png', 159.00, 72),
(1, '桌面无线充', '低温快充，适合床头和办公桌。', '/products/wireless-charger.png', 139.00, 58),
(1, '降噪入耳耳机', '通勤降噪，佩戴稳定，音色清爽。', '/products/noise-earbuds.png', 259.00, 42),
(1, '蓝牙小音箱', '小体积大音量，适合露营和房间播放。', '/products/bluetooth-speaker.png', 188.00, 66),
(2, '燕麦脆片', '低糖配方，酸奶和牛奶都很搭。', '/products/granola.png', 39.90, 140),
(2, '黑巧礼盒', '醇厚可可风味，独立小块包装。', '/products/dark-chocolate.png', 76.00, 88),
(2, '花果茶包', '冷泡热泡都适合，果香轻盈。', '/products/fruit-tea.png', 49.90, 110),
(2, '蜂蜜曲奇', '酥松口感，下午茶常备小点心。', '/products/honey-cookies.png', 52.00, 96),
(3, '香薰夜灯', '柔和暖光，适合睡前放松。', '/products/aroma-night-lamp.png', 169.00, 38),
(3, '棉麻抱枕', '亲肤面料，给沙发和床头增加层次。', '/products/linen-cushion.png', 45.00, 100),
(3, '桌面收纳盒', '分区清晰，整理文具和小物更顺手。', '/products/desk-storage-box.png', 69.90, 84),
(3, '陶瓷马克杯', '厚实杯壁，适合咖啡、茶和热牛奶。', '/products/ceramic-mug.png', 58.00, 76);
