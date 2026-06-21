# RentGuard 数据库ER图设计

## 实体关系图 (ER Diagram)

```
┌──────────────────────┐       ┌──────────────────────┐
│      sys_user        │       │     house_info       │
├──────────────────────┤       ├──────────────────────┤
│ id           BIGINT  │──┐    │ id           BIGINT  │
│ username     VARCHAR │  │    │ title        VARCHAR │
│ password     VARCHAR │  │    │ address      VARCHAR │
│ nickname     VARCHAR │  │    │ district     VARCHAR │
│ phone        VARCHAR │  │    │ rent       DECIMAL   │
│ email        VARCHAR │  │    │ area       DECIMAL   │
│ avatar       VARCHAR │  │    │ house_type  VARCHAR  │
│ status       TINYINT │  │    │ floor       VARCHAR  │
│ ...                  │  │    │ decoration  VARCHAR  │
└──────────────────────┘  │    │ orientation VARCHAR  │
         │                │    │ contact_phone VARCHAR │
         │ 1              │    │ description   TEXT    │
         │                │    │ images        TEXT    │
         ├────────────────┤    │ status       TINYINT │
         │ N              │    │ user_id      BIGINT  │──┘
         │                │    │ ...                  │
         │                │    └──────────────────────┘
         │                │              │
         ▼                │              │ 1
┌──────────────────────┐  │              │
│   operation_log      │  │              ├──── N
├──────────────────────┤  │              │
│ id           BIGINT  │  │    ┌──────────────────────┐
│ user_id      BIGINT  │──┘    │    house_note        │
│ username     VARCHAR │       ├──────────────────────┤
│ operation    VARCHAR │       │ id           BIGINT  │
│ method       VARCHAR │       │ house_id     BIGINT  │──┘
│ params          TEXT │       │ user_id      BIGINT  │──┐
│ ip           VARCHAR │       │ title       VARCHAR  │  │(来自sys_user)
│ duration     BIGINT  │       │ content    LONGTEXT  │
│ result          TEXT │       │ images         TEXT  │
│ create_time DATETIME │       │ attachments    TEXT  │
└──────────────────────┘       │ ...                  │
                               └──────────────────────┘
                                        │
                                        │ 1
         ┌──────────────────────────────┤
         │                              │ N
         ▼                              ▼
┌──────────────────────┐    ┌──────────────────────┐
│     house_file       │    │     ocr_record       │
├──────────────────────┤    ├──────────────────────┤
│ id           BIGINT  │    │ id           BIGINT  │
│ file_name    VARCHAR │    │ user_id      BIGINT  │──┐
│ original_name VARCHAR│    │ original_image VARCHAR│  │(来自sys_user)
│ file_path    VARCHAR │    │ recognized_text TEXT  │
│ file_size    BIGINT  │    │ extracted_address VARCHAR│
│ file_type    VARCHAR │    │ extracted_phone VARCHAR│
│ bucket       VARCHAR │    │ extracted_rent VARCHAR│
│ house_id     BIGINT  │──┐ │ confidence  DECIMAL  │
│ note_id      BIGINT  │──┤ │ house_id     BIGINT  │──┐
│ user_id      BIGINT  │──┤ │ ...                  │  │
│ ...                  │  │ └──────────────────────┘  │
└──────────────────────┘  │                            │
                          │ (来自house_info)            │
                          └────────────────────────────┘
```

## 关系说明

| 关系 | 描述 |
|------|------|
| sys_user 1:N house_info | 一个用户可发布多条房源 |
| sys_user 1:N house_note | 一个用户可写多条看房笔记 |
| sys_user 1:N house_file | 一个用户可上传多个文件 |
| sys_user 1:N ocr_record | 一个用户可有多次OCR识别记录 |
| sys_user 1:N operation_log | 一个用户可产生多条操作日志 |
| house_info 1:N house_note | 一个房源可有多条看房笔记 |
| house_info 1:N house_file | 一个房源可关联多个文件 |
| house_info 1:N ocr_record | 一个房源可有多次OCR识别 |
| house_note 1:N house_file | 一条笔记可关联多个附件 |

## 索引设计

| 表名 | 索引名 | 列 | 类型 |
|------|--------|-----|------|
| sys_user | idx_username | username | UNIQUE |
| sys_user | idx_phone | phone | NORMAL |
| house_info | idx_district | district | NORMAL |
| house_info | idx_rent | rent | NORMAL |
| house_info | idx_user_id | user_id | NORMAL |
| house_info | idx_create_time | create_time | NORMAL |
| house_note | idx_house_id | house_id | NORMAL |
| house_note | idx_user_id | user_id | NORMAL |
| house_file | idx_house_id | house_id | NORMAL |
| house_file | idx_note_id | note_id | NORMAL |
| ocr_record | idx_user_id | user_id | NORMAL |
| ocr_record | idx_house_id | house_id | NORMAL |
| operation_log | idx_user_id | user_id | NORMAL |
| operation_log | idx_create_time | create_time | NORMAL |
| operation_log | idx_operation | operation | NORMAL |
