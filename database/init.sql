DROP DATABASE IF EXISTS integrated;

CREATE DATABASE integrated
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE integrated;

-- ตั้งค่า TimeZone
SET GLOBAL time_zone = '+07:00';
SET time_zone = '+07:00';

-- Create users table if it doesn't exist
CREATE TABLE IF NOT EXISTS users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickName VARCHAR(255) NOT NULL,
    fullName VARCHAR(255) NOT NULL,
    isActive ENUM('INACTIVE', 'ACTIVE') NOT NULL DEFAULT 'INACTIVE',
    phoneNumber VARCHAR(255),
    bankAccount VARCHAR(255),
	bankName VARCHAR(255),
	idCardNumber VARCHAR(255),
    national_id_photo_front LONGBLOB,
    national_id_photo_back LONGBLOB,
    userType ENUM('BUYER', 'SELLER') NOT NULL,
    latest_verification_token TEXT,
    createdOn TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedOn TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Create index on email for faster lookups
CREATE INDEX idx_users_email ON users(email);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    token VARCHAR(255) NOT NULL UNIQUE,
    user_id BIGINT NOT NULL,
    created_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    consumed_at TIMESTAMP NULL,
    CONSTRAINT fk_password_reset_tokens_user
        FOREIGN KEY (user_id) REFERENCES users(id)
        ON DELETE CASCADE,
    INDEX idx_password_reset_tokens_user (user_id),
    INDEX idx_password_reset_tokens_created_on (created_on),
    INDEX idx_password_reset_tokens_consumed (consumed_at)
);

-- ตารางแบรนด์
CREATE TABLE brands (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(30) CHARACTER SET utf8mb4 NOT NULL,
    websiteUrl VARCHAR(100) CHARACTER SET utf8mb4 DEFAULT NULL,
    isActive BOOLEAN DEFAULT TRUE,
    countryOfOrigin VARCHAR(80) CHARACTER SET utf8mb4 DEFAULT NULL,
    createdOn TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    
    CONSTRAINT uq_brand_name UNIQUE (name),
    
    INDEX idx_brand_name (name)
);

-- ตารางรายการขาย
CREATE TABLE sale_items (
    id INT AUTO_INCREMENT PRIMARY KEY,
    brand_id INT NOT NULL,
    model VARCHAR(60) CHARACTER SET utf8mb4 NOT NULL,
    description TEXT CHARACTER SET utf8mb4 NOT NULL,
    price INT NOT NULL,
    ramGb INT DEFAULT NULL,
    screenSizeInch DECIMAL(4,2) DEFAULT NULL,
    storageGb INT DEFAULT NULL,
    color VARCHAR(40) CHARACTER SET utf8mb4 DEFAULT NULL,
    quantity INT NOT NULL DEFAULT 1,
    seller_id BIGINT,
    createdOn TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updatedOn TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

    FOREIGN KEY (brand_id) REFERENCES brands(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,
        
	CONSTRAINT fk_sale_items_brand
        FOREIGN KEY (brand_id) REFERENCES brands(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    CONSTRAINT fk_sale_items_seller
        FOREIGN KEY (seller_id) REFERENCES users(id)
        ON UPDATE CASCADE
        ON DELETE RESTRICT,

    -- Indexes
    INDEX idx_brand_id (brand_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_model (model),
    INDEX idx_price (price),
    INDEX idx_color (color),
    INDEX idx_screen_ram_storage (screenSizeInch, ramGb, storageGb)

);

-- Create sale_item_images table
CREATE TABLE IF NOT EXISTS sale_item_images (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sale_item_id INT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    image_view_order INT NOT NULL,
    file_path VARCHAR(500),
    file_size BIGINT,
    content_type VARCHAR(100),
    original_file_name VARCHAR(255),
    CONSTRAINT fk_images_sale_item
        FOREIGN KEY (sale_item_id) REFERENCES sale_items(id)
        ON DELETE CASCADE,
    UNIQUE KEY unique_sale_item_order (sale_item_id, image_view_order)
);

-- TABLE: carts
CREATE TABLE IF NOT EXISTS carts (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  created_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_carts_buyer
    FOREIGN KEY (buyer_id) REFERENCES users(id)
      ON DELETE CASCADE,
  CONSTRAINT fk_carts_seller
    FOREIGN KEY (seller_id) REFERENCES users(id)
      ON DELETE CASCADE,
  CONSTRAINT uq_carts_buyer_seller UNIQUE (buyer_id, seller_id)
);

CREATE INDEX idx_carts_buyer ON carts(buyer_id);
CREATE INDEX idx_carts_seller ON carts(seller_id);

-- TABLE: cart_items
CREATE TABLE IF NOT EXISTS cart_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  cart_id BIGINT NOT NULL,
  sale_item_id INT NOT NULL,
  quantity INT NOT NULL,
  created_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_on TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_cart_items_cart
    FOREIGN KEY (cart_id) REFERENCES carts(id)
      ON DELETE CASCADE,
  CONSTRAINT fk_cart_items_sale_item
    FOREIGN KEY (sale_item_id) REFERENCES sale_items(id),
  CONSTRAINT uq_cart_items_cart_sale_item UNIQUE (cart_id, sale_item_id)
);

CREATE INDEX idx_cart_items_cart ON cart_items(cart_id);
CREATE INDEX idx_cart_items_sale_item ON cart_items(sale_item_id);

-- TABLE: orders
CREATE TABLE IF NOT EXISTS orders (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  buyer_id BIGINT NOT NULL,
  seller_id BIGINT NOT NULL,
  payment_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  order_date TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  shipping_address VARCHAR(255) NOT NULL,
  order_note VARCHAR(500),
  order_status VARCHAR(20) NOT NULL DEFAULT 'COMPLETED',
  order_view BOOLEAN DEFAULT FALSE,

  CONSTRAINT fk_orders_buyer
    FOREIGN KEY (buyer_id) REFERENCES users(id),
  CONSTRAINT fk_orders_seller
    FOREIGN KEY (seller_id) REFERENCES users(id)
);

CREATE INDEX idx_orders_buyer ON orders(buyer_id);
CREATE INDEX idx_orders_seller ON orders(seller_id);
CREATE INDEX idx_orders_date ON orders(order_date);

-- TABLE: order_items
CREATE TABLE IF NOT EXISTS order_items (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  order_id BIGINT NOT NULL,
  sale_item_id INT NOT NULL,
  no INT,
  price DOUBLE,
  quantity INT NOT NULL,
  description VARCHAR(255),

  CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id) REFERENCES orders(id)
      ON DELETE CASCADE,
  CONSTRAINT fk_order_items_sale_item
    FOREIGN KEY (sale_item_id) REFERENCES sale_items(id)
);

CREATE INDEX idx_order_items_order ON order_items(order_id);
CREATE INDEX idx_order_items_sale_item ON order_items(sale_item_id);

-- Trigger สำหรับตาราง brands
DELIMITER $$
CREATE TRIGGER before_insert_brands BEFORE INSERT ON brands FOR EACH ROW 
BEGIN
    IF TRIM(NEW.name) = '' OR TRIM(NEW.websiteUrl) = '' OR TRIM(NEW.countryOfOrigin) = '' THEN 
        SIGNAL SQLSTATE '45000'
        SET MESSAGE_TEXT = 'Fields cannot be empty';
    END IF;

    SET NEW.name = TRIM(NEW.name);
    SET NEW.websiteUrl = NULLIF(TRIM(NEW.websiteUrl), '');
    SET NEW.countryOfOrigin = NULLIF(TRIM(NEW.countryOfOrigin), '');
END;
$$

-- Trigger สำหรับตาราง sale_items
CREATE TRIGGER before_insert_sale_items
BEFORE INSERT ON sale_items
FOR EACH ROW
BEGIN
    IF TRIM(NEW.model) = '' OR TRIM(NEW.description) = '' THEN 
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Fields cannot be empty';
    END IF;

    SET NEW.model = TRIM(NEW.model);
    SET NEW.description = TRIM(NEW.description);
    SET NEW.color = NULLIF(TRIM(REPLACE(NEW.color, '\r', '')), '');

    IF (SELECT userType FROM users WHERE id = NEW.seller_id) <> 'SELLER' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'seller_id must reference a user with userType=SELLER';
    END IF;
END;
$$
DELIMITER ;

-- ข้อมูลแบรนด์
INSERT INTO brands (id, name, countryOfOrigin, websiteUrl, isActive) VALUES
(1, 'Samsung', 'South Korea', 'https://www.samsung.com', 1),
(2, 'Apple', 'United States', 'https://www.apple.com', 1),
(3, 'Xiaomi', 'China', 'https://www.mi.com', 1),
(4, 'Huawei', 'China', 'https://www.huawei.com', 1),
(5, 'OnePlus', 'China', 'https://www.oneplus.com', 1),
(6, 'Sony', 'Japan', 'https://www.sony.com', 1),
(7, 'LG', 'South Korea', 'https://www.lg.com', 1),
(8, 'Nokia', 'Finland', 'https://www.nokia.com', 0),
(9, 'Motorola', 'United States', 'https://www.motorola.com', 0),
(10, 'OPPO', 'China', 'https://www.oppo.com', 1),
(11, 'Vivo', 'China', 'https://www.vivo.com', 1),
(12, 'ASUS', 'Taiwan', 'https://www.asus.com', 1),
(13, 'Google', 'United States', 'https://store.google.com', 1),
(14, 'Realme', 'China', 'https://www.realme.com', 1),
(15, 'BlackBerry', 'Canada', 'https://www.blackberry.com', 1),
(16, 'HTC', 'Taiwan', 'https://www.htc.com', 1),
(17, 'ZTE', 'China', 'https://www.zte.com', 1),
(18, 'Lenovo', 'China', 'https://www.lenovo.com', 1),
(19, 'Honor', 'China', 'https://www.hihonor.com', 1),
(20, 'Nothing', 'United Kingdom', 'https://nothing.tech', 1);

INSERT INTO users (
    id, userType, nickName, email, password, fullName,
    phoneNumber, bankAccount, bankName, idCardNumber,
    national_id_photo_front, national_id_photo_back, isActive
) VALUES
(1, 'BUYER', 'Somchai', 'itbkk.somchai@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=4096,t=4,p=1$fRexAkJlLTN/6i1OWycG+g$p+qq6I9zbQxGsceaIcy9SZv+W81CvoqqtH7rsqxbN0g', 'Somchai Jaidee',
 NULL, NULL, NULL, NULL,
 NULL, NULL, 'INACTIVE'),

(2, 'BUYER', 'Somkiat', 'itbkk.somkiat@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=4096,t=4,p=1$fRexAkJlLTN/6i1OWycG+g$p+qq6I9zbQxGsceaIcy9SZv+W81CvoqqtH7rsqxbN0g', 'Somkiat Luckchart',
 NULL, NULL, NULL, NULL,
 NULL, NULL, 'INACTIVE'),

(3, 'SELLER', 'Somsuan', 'itbkk.somsuan@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=4096,t=4,p=1$fRexAkJlLTN/6i1OWycG+g$p+qq6I9zbQxGsceaIcy9SZv+W81CvoqqtH7rsqxbN0g', 'Somsuan Hundee',
 '083-456-7890', '0371234567', 'Bankok Bank', '1000111100222',
 '1000111100222_front.png', '1000111100222_back.png', 'ACTIVE'),

(4, 'SELLER', 'Somsuk', 'itbkk.somsuk@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=4096,t=4,p=1$fRexAkJlLTN/6i1OWycG+g$p+qq6I9zbQxGsceaIcy9SZv+W81CvoqqtH7rsqxbN0g', 'Somsuk Fundee',
 '084-567-8901', '02371234567', 'Saim Commercial Bank', '1000111100333',
 '1000111100333_front.png', '1000111100333_back.png', 'ACTIVE'),

(5, 'SELLER', 'Somsak', 'itbkk.somsak@ad.sit.kmutt.ac.th', '$argon2id$v=19$m=4096,t=4,p=1$fRexAkJlLTN/6i1OWycG+g$p+qq6I9zbQxGsceaIcy9SZv+W81CvoqqtH7rsqxbN0g', 'Soksak Saksit',
 '085-678-9012', '373456789', 'Bangkok Bank', '1000111100444',
 '1000111100444_front.png', '1000111100444_back.png', 'ACTIVE');

-- ข้อมูลสินค้า
INSERT INTO sale_items (id, seller_id, brand_id, model, description, quantity, price, screenSizeInch, ramGb, storageGb, color) VALUES
(1, 3, 2, 'iPhone 14 Pro Max', 'ไอโฟนเรือธงรุ่นล่าสุด มาพร้อม Dynamic Island จอใหญ่สุดในตระกูล กล้องระดับโปร', 5, 42900, 6.7, 6, 512, 'Space Black'),
(2, 4, 2, 'iPhone 14', 'ไอโฟนรุ่นใหม่ล่าสุด รองรับ 5G เร็วแรง ถ่ายภาพสวยทุกสภาพแสง', 8, 29700, 6.1, 6, 256, 'Midnight'),
(3, 3, 2, 'iPhone 13 Pro', 'ไอโฟนรุ่นโปร จอ ProMotion 120Hz กล้องระดับมืออาชีพ', 3, 33000, 6.1, 6, 256, 'Sierra Blue'),
(4, 4, 2, 'iPhone 13', 'Previous gen base model', 10, 23100, 6.1, 4, 128, 'Pink'),
(5, 3, 2, 'iPhone 12 Pro Max', '2020 flagship model', 4, 29700, 6.7, 6, 256, 'Pacific Blue'),
(6, 4, 2, 'iPhone 12', '2020 base model', 6, 19800, 6.1, 4, 128, 'Purple'),
(7, 3, 2, 'iPhone SE 2022', 'Budget-friendly model', 15, 14190, 4.7, 4, 64, 'Starlight'),
(8, 4, 2, 'iPhone 14 Plus', 'iPhone 14 Plus 128GB สี Starlight\nเครื่องศูนย์ไทย โมเดล TH\nแบต 100% มีกล่องครบ ประกันศูนย์ถึง พ.ย. 68\nส่งฟรี', 7, 29700, 6.7, 6, 256, 'Blue'),
(9, 3, 2, 'iPhone 13 mini', 'Compact previous gen', 5, 19800, 5.4, 4, 128, 'Green'),
(10, 4, 2, 'iPhone 12 mini', 'Compact 2020 model', 4, 16500, 5.4, 4, 64, 'Red'),
(16, 3, 1, 'Galaxy S23 Ultra', 'Samsung Galaxy S23 Ultra 512GB สีดำปีศาจ\nสภาพนางฟ้า 99% ไร้รอย แถมเคสแท้ \nแบตอึดสุดๆ รองรับปากกา S-Pen\nอุปกรณ์ครบกล่อง ประกันศูนย์เหลือ 6 เดือน\nส่งฟรี', 6, 39600, 6.8, NULL, 512, NULL),
(17, 4, 1, 'Galaxy S23+', 'Premium flagship model', 8, 33000, 6.6, 8, 256, 'Cream'),
(18, 3, 1, 'Galaxy Z Fold4', 'สมาร์ทโฟนพับได้สุดล้ำ จอใหญ่เท่าแท็บเล็ต ทำงานได้หลากหลาย', 3, 59400, 7.6, 12, 256, 'Phantom Green'),
(19, 4, 1, 'Galaxy Z Flip4', 'Compact foldable', 5, 33000, 6.7, 8, 128, 'Bora Purple'),
(20, 3, 1, 'Galaxy A53 5G', 'มือถือ 5G สเปคดี กล้องเทพ แบตอึด คุ้มค่าน่าใช้', 12, 14850, 6.5, 6, 128, 'Awesome Blue'),
(21, 4, 1, 'Galaxy A33 5G', 'Budget 5G phone', 15, 11550, 6.4, 6, 128, 'Awesome White'),
(22, 3, 1, 'Galaxy S22', 'เรือธงตัวท็อปจาก Samsung พร้อม S Pen ในตัว กล้อง 200MP ซูมไกลสุด 100x', 7, 26400, 6.1, 8, 128, 'Pink Gold'),
(23, 4, 1, 'Galaxy M53', 'Mid-range performance', 9, 14850, 6.7, 6, 128, 'Green'),
(24, 3, 1, 'Galaxy A73 5G', 'Premium mid-range', 6, 16500, 6.7, 8, 256, 'Gray'),
(25, 4, 1, 'Galaxy S21 FE', 'Fan Edition model', 8, 19800, 6.4, 6, 128, 'Olive'),
(31, 3, 3, '13 Pro', 'เรือธงสเปคแรงจาก Xiaomi กล้องไลก้า ชาร์จไว 120W', 8, 33000, 6.73, 12, 256, 'Black'),
(32, 4, 3, '13T Pro', 'Xiaomi 13T Pro 12/512GB สี Meadow Green\nชิป Dimensity 9200+ เร็วแรง\nกล้อง Leica ถ่ายรูปสวยขั้นเทพ\nมีที่ชาร์จ 120W ครบกล่อง\nจัดส่งฟรีทั่วประเทศ', 6, 23100, NULL, 12, NULL, 'Alpine Blue'),
(33, 3, 3, 'POCO F5', 'มือถือสเปคเทพ เน้นเล่นเกม จอ 120Hz ราคาคุ้มค่า', 10, 13200, 6.67, 8, 256, 'Carbon Black'),
(34, 4, 3, 'Redmi Note 12 Pro', 'กล้องคมชัด 108MP แบตอึด ชาร์จเร็ว ราคาโดนใจ', 15, 9900, 6.67, 8, 128, 'Sky Blue'),
(35, 3, 3, '12T Pro', 'Previous flagship', 5, 21450, 6.67, 8, 256, 'Cosmic Black'),
(36, 4, 3, 'POCO X5 Pro', 'Mid-range performer', 12, 9900, 6.67, 8, 128, 'Yellow'),
(37, 3, 3, 'Redmi 12C', 'Budget friendly', 20, 5940, 6.71, 4, 64, 'Ocean Blue'),
(38, 4, 3, '12 Lite', 'Slim mid-range', 8, 13200, 6.55, 8, 128, 'Lite Pink'),
(39, 3, 3, 'POCO M5', 'Budget gaming', 14, 7590, 6.58, 6, 128, 'Power Black'),
(40, 4, 3, 'Redmi Note 11', 'Previous gen mid-range', 10, 8250, 6.43, 6, 128, 'Star Blue'),
(46, 3, 4, 'P60 Pro', 'กล้องเรือธงระดับเทพ เซ็นเซอร์ใหญ่พิเศษ ถ่ายภาพกลางคืนสวยเยี่ยม', 5, 36300, 6.67, 12, 256, 'Rococo Pearl'),
(47, 4, 4, 'Mate 50 Pro', 'เรือธงตระกูล Mate จอ OLED คมชัด ดีไซน์พรีเมียม', 4, 42900, 6.74, 8, 256, 'Silver Black'),
(48, 3, 4, 'nova 11 Pro', 'สมาร์ทโฟนดีไซน์สวย กล้องหน้าคู่ เน้นเซลฟี่ ชาร์จไว', 8, 19800, 6.78, 8, 256, 'Green'),
(49, 4, 4, 'P50 Pro', 'Previous flagship', 6, 29700, 6.6, 8, 256, 'Cocoa Gold'),
(50, 3, 4, 'nova 10', 'Stylish mid-range', 10, 16500, 6.67, 8, 128, 'Starry Silver'),
(51, 4, 4, 'Mate X3', 'Premium foldable', 3, 66000, 7.85, 12, 512, 'Feather Gold'),
(52, 3, 4, 'nova 9', 'Previous mid-range', 12, 13200, 6.57, 8, 128, 'Starry Blue'),
(53, 4, 4, 'P50 Pocket', 'Foldable fashion', 4, 46200, 6.9, 8, 256, 'Premium Gold'),
(54, 3, 4, 'nova Y70', 'Budget friendly', 15, 9900, 6.75, 4, 128, 'Crystal Blue'),
(55, 4, 4, 'Mate 40 Pro', 'Classic flagship', 5, 26400, 6.76, 8, 256, 'Mystic Silver'),
(61, 3, 12, 'ROG Phone 7', 'สมาร์ทโฟนเกมมิ่งสเปคโหด จอ 165Hz เสียงสเตอริโอคู่ แบตอึด', 4, 33000, 6.78, 16, 512, 'Phantom Black'),
(62, 4, 12, 'ROG Phone 6D', 'เกมมิ่งโฟนพลังแรง CPU Dimensity ระบายความร้อนเยี่ยม', 5, 29700, 6.78, 16, 256, 'Space Gray'),
(63, 3, 12, 'Zenfone 9', 'มือถือกะทัดรัด สเปคแรง กล้องกันสั่น ใช้ง่ายมือเดียว', 8, 23100, 5.9, 8, 128, 'Midnight Black'),
(64, 4, 12, 'ROG Phone 6', 'Previous gaming flagship', 6, 29700, 6.78, 12, 256, 'Storm White'),
(65, 3, 12, 'Zenfone 8', 'Previous compact flagship', 7, 19800, 5.9, 8, 128, 'Obsidian Black'),
(66, 4, 12, 'ROG Phone 5s', 'Gaming performance', 5, 26400, 6.78, 12, 256, 'Phantom Black'),
(67, 3, 12, 'Zenfone 8 Flip', 'Flip camera flagship', 4, 26400, 6.67, 8, 256, 'Galactic Black'),
(68, 4, 12, 'ROG Phone 5', 'Classic gaming phone', 6, 23100, 6.78, 12, 256, 'Storm White'),
(69, 3, 12, 'Zenfone 7', 'Flip camera classic', 5, 19800, 6.67, 8, 128, 'Aurora Black'),
(70, 4, 12, 'ROG Phone 3', 'Legacy gaming phone', 3, 16500, 6.59, 12, 256, 'Black Glare'),
(76, 3, 10, 'Find X6 Pro', 'กล้องเทพระดับมืออาชีพ ชิป Snapdragon 8 Gen 2 ชาร์จไว 100W', 5, 33000, 6.82, 12, 256, 'Cosmos Black'),
(77, 4, 10, 'Reno9 Pro+', 'OPPO Reno9 Pro+ 5G 256GB สี Glossy Purple\nสวยสะดุดตา ใช้งานลื่นสุดๆ\nแบต 4700 mAh รองรับชาร์จไว\nครบกล่อง + ใบเสร็จศูนย์\nส่งฟรี Flash Express', 8, 23100, 6.7, 12, 256, 'Eternal Gold'),
(78, 3, 10, 'Find N2 Flip', 'สมาร์ทโฟนพับได้สุดหรู จอนอกใหญ่พิเศษ กล้องคู่คมชัด', 4, 33000, 6.8, 8, 256, 'Astral Black'),
(79, 4, 10, 'Reno8 Pro', 'ดีไซน์บางเบา กล้องคมชัด ชาร์จเร็วสุด ระบบเสียงดี', 10, 19800, 6.7, 8, 256, 'Glazed Green'),
(80, 3, 10, 'Find X5 Pro', 'Previous flagship', 6, 29700, 6.7, 12, 256, 'Ceramic White'),
(81, 4, 10, 'A78', 'Mid-range performer', 15, 9900, 6.56, 8, 128, 'Glowing Black'),
(82, 3, 10, 'Reno7', 'Style focused mid-range', 12, 13200, 6.43, 8, 128, 'Startrails Blue'),
(83, 4, 10, 'Find X5 Lite', 'Previous gen lite', 8, 14850, 6.43, 8, 128, 'Starry Black'),
(84, 3, 10, 'A77', 'Budget friendly', 20, 8250, 6.56, 6, 128, 'Ocean Blue'),
(85, 4, 10, 'Reno6 Pro', 'Classic premium', 7, 16500, 6.55, 12, 256, 'Arctic Blue');


-- วิเคราะห์ตารางเพื่อเพิ่มประสิทธิภาพการ Query
ANALYZE TABLE brands;
ANALYZE TABLE sale_items;
