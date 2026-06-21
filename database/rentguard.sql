-- ============================================
-- RentGuard 鏁版嵁搴撳垵濮嬪寲鑴氭湰
-- 鏁版嵁搴? MySQL 8.0+
-- 瀛楃闆? utf8mb4
-- ============================================

-- 鍒涘缓鏁版嵁搴?CREATE DATABASE IF NOT EXISTS rentguard
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE rentguard;

-- ============================================
-- 1. 鐢ㄦ埛琛?(sys_user)
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '鐢ㄦ埛ID',
    username        VARCHAR(50)     NOT NULL                 COMMENT '鐢ㄦ埛鍚?,
    password        VARCHAR(255)    NOT NULL                 COMMENT '瀵嗙爜锛圔Crypt鍔犲瘑锛?,
    nickname        VARCHAR(50)     DEFAULT NULL             COMMENT '鏄电О',
    phone           VARCHAR(20)     DEFAULT NULL             COMMENT '鎵嬫満鍙?,
    email           VARCHAR(100)    DEFAULT NULL             COMMENT '閭',
    avatar          VARCHAR(500)    DEFAULT NULL             COMMENT '澶村儚URL',
    status          TINYINT         NOT NULL DEFAULT 1       COMMENT '鐘舵€侊細0-绂佺敤锛?-鍚敤',
    last_login_time DATETIME        DEFAULT NULL             COMMENT '鏈€鍚庣櫥褰曟椂闂?,
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
    deleted         TINYINT         NOT NULL DEFAULT 0       COMMENT '閫昏緫鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?,
    PRIMARY KEY (id),
    UNIQUE KEY idx_username (username),
    KEY idx_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鐢ㄦ埛琛?;

-- ============================================
-- 2. 鎴挎簮淇℃伅琛?(house_info)
-- ============================================
DROP TABLE IF EXISTS house_info;
CREATE TABLE house_info (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '鎴挎簮ID',
    title           VARCHAR(200)    NOT NULL                 COMMENT '鎴挎簮鏍囬',
    address         VARCHAR(500)    NOT NULL                 COMMENT '璇︾粏鍦板潃',
    district        VARCHAR(100)    DEFAULT NULL             COMMENT '鎵€灞炲尯鍩?,
    rent            DECIMAL(10,2)   NOT NULL                 COMMENT '鏈堢閲戯紙鍏冿級',
    area            DECIMAL(10,2)   DEFAULT NULL             COMMENT '闈㈢Н锛堝钩鏂圭背锛?,
    house_type      VARCHAR(50)     DEFAULT NULL             COMMENT '鎴峰瀷锛堝锛?瀹?鍘?鍗級',
    floor_info      VARCHAR(50)     DEFAULT NULL             COMMENT '妤煎眰淇℃伅锛堝锛氫腑灞?鍏?8灞傦級',
    decoration      VARCHAR(50)     DEFAULT NULL             COMMENT '瑁呬慨鎯呭喌锛堝锛氱簿瑁?绠€瑁?姣涘澂锛?,
    orientation     VARCHAR(50)     DEFAULT NULL             COMMENT '鏈濆悜锛堝锛氭湞鍗?鍗楀寳閫氶€忥級',
    contact_phone   VARCHAR(20)     DEFAULT NULL             COMMENT '鑱旂郴鐢佃瘽',
    description     TEXT            DEFAULT NULL             COMMENT '鎴挎簮鎻忚堪',
    images          TEXT            DEFAULT NULL             COMMENT '鎴挎簮鍥剧墖URL鍒楄〃锛圝SON鏁扮粍锛?,
    status          TINYINT         NOT NULL DEFAULT 1       COMMENT '鐘舵€侊細0-涓嬫灦锛?-涓婃灦',
    user_id         BIGINT          NOT NULL                 COMMENT '鍙戝竷鐢ㄦ埛ID',
    view_count      INT             NOT NULL DEFAULT 0       COMMENT '娴忚娆℃暟',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
    deleted         TINYINT         NOT NULL DEFAULT 0       COMMENT '閫昏緫鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?,
    PRIMARY KEY (id),
    KEY idx_district (district),
    KEY idx_rent (rent),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鎴挎簮淇℃伅琛?;

-- ============================================
-- 3. 鐪嬫埧绗旇琛?(house_note)
-- ============================================
DROP TABLE IF EXISTS house_note;
CREATE TABLE house_note (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '绗旇ID',
    house_id        BIGINT          NOT NULL                 COMMENT '鍏宠仈鎴挎簮ID',
    user_id         BIGINT          NOT NULL                 COMMENT '浣滆€呯敤鎴稩D',
    title           VARCHAR(200)    NOT NULL                 COMMENT '绗旇鏍囬',
    content         LONGTEXT        DEFAULT NULL             COMMENT '瀵屾枃鏈唴瀹癸紙CKEditor HTML锛?,
    images          TEXT            DEFAULT NULL             COMMENT '绗旇鍐呭浘鐗嘦RL鍒楄〃锛圝SON鏁扮粍锛?,
    attachments     TEXT            DEFAULT NULL             COMMENT '闄勪欢URL鍒楄〃锛圝SON鏁扮粍锛?,
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    update_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '鏇存柊鏃堕棿',
    deleted         TINYINT         NOT NULL DEFAULT 0       COMMENT '閫昏緫鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?,
    PRIMARY KEY (id),
    KEY idx_house_id (house_id),
    KEY idx_user_id (user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鐪嬫埧绗旇琛?;

-- ============================================
-- 4. 鏂囦欢涓績琛?(house_file)
-- ============================================
DROP TABLE IF EXISTS house_file;
CREATE TABLE house_file (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '文件ID',
    file_name       VARCHAR(255)    NOT NULL                 COMMENT '文件存储名称（UUID）',
    original_name   VARCHAR(255)    NOT NULL                 COMMENT '文件原始名称',
    object_name     VARCHAR(255)    DEFAULT NULL             COMMENT 'MinIO文件唯一对象名',
    extension       VARCHAR(20)     DEFAULT NULL             COMMENT '文件扩展名',
    content_type    VARCHAR(100)    DEFAULT NULL             COMMENT '文件MIME类型',
    original_name   VARCHAR(255)    NOT NULL                 COMMENT '鏂囦欢鍘熷鍚嶇О',
    file_path       VARCHAR(500)    NOT NULL                 COMMENT 'MinIO瀛樺偍璺緞',
    file_size       BIGINT          NOT NULL                 COMMENT '鏂囦欢澶у皬锛堝瓧鑺傦級',
    file_type       VARCHAR(100)    DEFAULT NULL             COMMENT '鏂囦欢MIME绫诲瀷',
    bucket          VARCHAR(100)    NOT NULL DEFAULT 'rentguard' COMMENT 'MinIO Bucket鍚嶇О',
    house_id        BIGINT          DEFAULT NULL             COMMENT '鍏宠仈鎴挎簮ID',
    note_id         BIGINT          DEFAULT NULL             COMMENT '鍏宠仈绗旇ID',
    user_id         BIGINT          NOT NULL                 COMMENT '涓婁紶鐢ㄦ埛ID',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    deleted         TINYINT         NOT NULL DEFAULT 0       COMMENT '閫昏緫鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?,
    PRIMARY KEY (id),
    KEY idx_house_id (house_id),
    KEY idx_note_id (note_id),
    KEY idx_object_name (object_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='文件中心表';

-- ============================================
-- 5. OCR璇嗗埆璁板綍琛?(ocr_record)
-- ============================================
DROP TABLE IF EXISTS ocr_record;
CREATE TABLE ocr_record (
    id                  BIGINT          NOT NULL AUTO_INCREMENT  COMMENT 'OCR璁板綍ID',
    user_id             BIGINT          NOT NULL                 COMMENT '鐢ㄦ埛ID',
    original_image      VARCHAR(500)    NOT NULL                 COMMENT '鍘熷浘MinIO璺緞',
    recognized_text     TEXT            DEFAULT NULL             COMMENT '璇嗗埆鍑虹殑鍘熷鏂囨湰',
    extracted_address   VARCHAR(500)    DEFAULT NULL             COMMENT '鎻愬彇鐨勫湴鍧€',
    extracted_phone     VARCHAR(50)     DEFAULT NULL             COMMENT '鎻愬彇鐨勭數璇濆彿鐮?,
    extracted_rent      VARCHAR(50)     DEFAULT NULL             COMMENT '鎻愬彇鐨勭閲?,
    confidence          DECIMAL(5,2)    DEFAULT NULL             COMMENT '璇嗗埆缃俊搴︼紙鐧惧垎姣旓級',
    house_id            BIGINT          DEFAULT NULL             COMMENT '鑷姩鍏宠仈鐨勬埧婧怚D',
    create_time         DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    deleted             TINYINT         NOT NULL DEFAULT 0       COMMENT '閫昏緫鍒犻櫎锛?-鏈垹闄わ紝1-宸插垹闄?,
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_house_id (house_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='OCR璇嗗埆璁板綍琛?;

-- ============================================
-- 6. 鎿嶄綔鏃ュ織琛?(operation_log)
-- ============================================
DROP TABLE IF EXISTS operation_log;
CREATE TABLE operation_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT  COMMENT '鏃ュ織ID',
    user_id         BIGINT          DEFAULT NULL             COMMENT '鎿嶄綔鐢ㄦ埛ID',
    username        VARCHAR(50)     DEFAULT NULL             COMMENT '鎿嶄綔鐢ㄦ埛鍚?,
    operation       VARCHAR(100)    NOT NULL                 COMMENT '鎿嶄綔绫诲瀷锛堝锛氭柊澧炴埧婧?OCR璇嗗埆/鏂囦欢涓婁紶锛?,
    method          VARCHAR(200)    DEFAULT NULL             COMMENT '璇锋眰鏂规硶锛堝锛歅OST /api/house锛?,
    params          TEXT            DEFAULT NULL             COMMENT '璇锋眰鍙傛暟锛圝SON锛?,
    ip              VARCHAR(50)     DEFAULT NULL             COMMENT '璇锋眰IP鍦板潃',
    duration        BIGINT          DEFAULT NULL             COMMENT '璇锋眰鑰楁椂锛堟绉掞級',
    result          TEXT            DEFAULT NULL             COMMENT '鎿嶄綔缁撴灉',
    create_time     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '鍒涘缓鏃堕棿',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id),
    KEY idx_create_time (create_time),
    KEY idx_operation (operation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='鎿嶄綔鏃ュ織琛?;

-- ============================================
-- 鍒濆鍖栨暟鎹細绠＄悊鍛樿处鍙?-- 鐢ㄦ埛鍚嶏細admin  瀵嗙爜锛歛dmin123
-- BCrypt 鍝堝笇鐢?BCryptPasswordEncoder.encode("admin123") 鐢熸垚
-- ============================================
INSERT INTO sys_user (username, password, nickname, phone, email, status, create_time, update_time)
VALUES ('admin', '$2b$10$.w44Lc8KypZSBJtx.jwlFu4knBGGaqifn4DhE1GlyO/S8UA8lgxTG', '绠＄悊鍛?, '13800000000', 'admin@rentguard.com', 1, NOW(), NOW());
