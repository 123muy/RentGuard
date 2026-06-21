# -*- coding: utf-8 -*-
import os, sys
sys.stdout.reconfigure(encoding='utf-8')

from docx import Document
from docx.shared import Inches, Pt, Cm, RGBColor, Emu
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_LINE_SPACING
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from docx.oxml import OxmlElement

doc = Document()

# ---- Page setup ----
for section in doc.sections:
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.17)
    section.right_margin = Cm(3.17)

style = doc.styles['Normal']
style.font.name = '宋体'
style.font.size = Pt(12)  # 小四
style.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
pf = style.paragraph_format
pf.line_spacing = 1.5
pf.space_before = Pt(0)
pf.space_after = Pt(0)

# ---- Helper functions ----
def set_line_spacing(paragraph, spacing=1.5):
    pPr = paragraph._p.get_or_add_pPr()
    spacing_elem = OxmlElement('w:spacing')
    spacing_elem.set(qn('w:line'), str(int(spacing * 240)))
    spacing_elem.set(qn('w:lineRule'), 'auto')
    pPr.append(spacing_elem)

def heading1(text):
    h = doc.add_heading(text, level=1)
    for r in h.runs:
        r.font.name = '黑体'; r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        r.font.size = Pt(16); r.font.color.rgb = RGBColor(0,0,0)
    set_line_spacing(h, 1.5)
    return h

def heading2(text):
    h = doc.add_heading(text, level=2)
    for r in h.runs:
        r.font.name = '黑体'; r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        r.font.size = Pt(14); r.font.color.rgb = RGBColor(0,0,0)
    set_line_spacing(h, 1.5)
    return h

def heading3(text):
    h = doc.add_heading(text, level=3)
    for r in h.runs:
        r.font.name = '黑体'; r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        r.font.size = Pt(12); r.font.color.rgb = RGBColor(0,0,0)
    set_line_spacing(h, 1.5)
    return h

def body(text, bold=False, indent=True, size=12):
    p = doc.add_paragraph()
    if indent: p.paragraph_format.first_line_indent = Pt(24)
    set_line_spacing(p, 1.5)
    run = p.add_run(text)
    run.font.name = '宋体'; run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    run.font.size = Pt(size); run.bold = bold
    return p

def code(text):
    p = doc.add_paragraph()
    p.paragraph_format.left_indent = Cm(1)
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(6)
    run = p.add_run(text)
    run.font.name = 'Consolas'; run.font.size = Pt(9)
    run.font.color.rgb = RGBColor(0x33, 0x33, 0x33)
    return p

def add_table(headers, rows):
    t = doc.add_table(rows=1+len(rows), cols=len(headers), style='Table Grid')
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i, h in enumerate(headers):
        cell = t.rows[0].cells[i]; cell.text = h
        for p in cell.paragraphs:
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            for r in p.runs: r.bold = True; r.font.size = Pt(9); r.font.name = '宋体'
        shading = OxmlElement('w:shd')
        shading.set(qn('w:fill'), '2B579A'); shading.set(qn('w:val'), 'clear')
        cell._tc.get_or_add_tcPr().append(shading)
        for p in cell.paragraphs:
            for r in p.runs: r.font.color.rgb = RGBColor(0xFF,0xFF,0xFF)
    for ri, row in enumerate(rows):
        for ci, val in enumerate(row):
            cell = t.rows[ri+1].cells[ci]; cell.text = str(val)
            for p in cell.paragraphs:
                for r in p.runs: r.font.size = Pt(9); r.font.name = '宋体'
    doc.add_paragraph()
    return t

def page_break():
    doc.add_page_break()

# ======================== COVER ========================
for _ in range(6): doc.add_paragraph()
p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('《企业级应用开发实践》'); r.font.size=Pt(26); r.bold=True; r.font.name='黑体'
r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('课程设计报告'); r.font.size=Pt(26); r.bold=True; r.font.name='黑体'
r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

doc.add_paragraph()

p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('RentGuard 智能租房管理系统'); r.font.size=Pt(18); r.font.name='黑体'
r.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')

for _ in range(4): doc.add_paragraph()

info_lines = [
    ('学    院：', '信息工程学院'),
    ('专    业：', '计算机科学与技术'),
    ('学    号：', '__________________'),
    ('姓    名：', '__________________'),
    ('指导教师：', '__________________'),
]
for label, value in info_lines:
    p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
    r = p.add_run(label + value); r.font.size=Pt(14); r.font.name='宋体'
    r.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

doc.add_paragraph()
p = doc.add_paragraph(); p.alignment = WD_ALIGN_PARAGRAPH.CENTER
r = p.add_run('2026年6月'); r.font.size=Pt(14)

page_break()

# ======================== TOC PLACEHOLDER ========================
heading1('目  录')
body('（请在 Word 中右键下方区域 → 更新域 → 更新整个目录，自动生成页码）', indent=False, size=10)
page_break()

# ======================== PART 1 ========================
heading1('第一部分  项目分析')

heading2('1.1 引言')
heading3('1.1.1 项目背景')
body('随着我国城市化进程的持续推进和人口流动规模的不断扩大，住房租赁市场已成为城市居民解决居住需求的重要途径。然而，当前租房市场存在诸多突出问题：一是信息不对称现象严重，租房者难以获取真实、全面的房源信息；二是虚假房源和中介陷阱频发，租客权益难以保障；三是房源信息管理手段落后，缺乏智能化的信息采集、识别和整合工具。传统的房源管理方式主要依赖中介门店、分类信息网站或手动记录，效率低下且容易出现信息遗漏和错误。')
body('在此背景下，本课题设计并开发了 RentGuard（租房信息与避坑管理平台），旨在为租房者提供一站式的房源信息管理解决方案。系统集成了 OCR 图像文字识别、富文本笔记、文件管理、数据可视化分析等功能，帮助用户高效采集、整理和分析房源信息，降低租房过程中的信息风险。')

heading3('1.1.2 项目意义')
body('RentGuard 系统具有以下现实意义：（1）通过 OCR 技术自动识别房源截图中的关键信息（地址、电话、租金），大幅减少手动录入工作量，提升信息采集效率；（2）提供看房笔记功能，支持富文本编辑和图片附件上传，帮助用户系统化记录和对比不同房源；（3）通过数据统计和可视化图表，直观展示区域租金水平和房源趋势，辅助用户做出更明智的租房决策；（4）采用前后端分离架构和现代技术栈，具有良好的可扩展性和维护性，可作为企业级应用开发实践的教学案例。')

heading3('1.1.3 项目目标')
body('本项目旨在构建一个功能完整、可直接运行的智能租房信息管理系统，具体目标包括：实现用户注册登录和 JWT 鉴权；提供房源的增删改查和多条件筛选；集成 Tesseract.js 实现浏览器端 OCR 文字识别；基于 CKEditor 5 实现富文本看房笔记功能；使用 MinIO 对象存储管理文件的上传、下载和预览；通过 ECharts 提供数据可视化分析；利用 WebSocket 实现实时消息通知；通过 Spring AOP 自动记录操作日志。')

heading3('1.1.4 技术难点')
body('（1）JWT 无状态认证与 Spring Security 6 的集成：需要在 SecurityFilterChain 中正确注册 JWT 过滤器，确保 Token 解析后正确设置 SecurityContext，同时处理 Token 过期刷新逻辑。')
body('（2）雪花算法 Long 型 ID 在前端 JavaScript 中的精度丢失问题：雪花算法生成的 19 位 ID 超出 JS Number 安全整数范围，需通过 Jackson 全局配置将 Long 序列化为 String。')
body('（3）MinIO 预签名 URL 的编码问题：预签名 URL 包含百分号编码字符（如 %2F），前端 URL 编码工具可能造成二次编码导致签名失效，需要精确控制编码逻辑。')
body('（4）前后端跨域问题：Spring Security + CORS + Vite 代理的三层跨域处理需要协调配置，避免 OPTIONS 预检请求被拦截。')
body('（5）OCR 识别结果自动关联房源：OCR 识别完成后需要自动提取地址和租金信息创建房源记录，涉及跨模块数据处理和事务管理。')

heading2('1.2 需求分析')
heading3('1.2.1 功能需求')
body('通过对租房用户的实际需求调研，系统功能需求归纳如下：')
add_table(['编号', '功能模块', '功能描述', '优先级'],
    [['F01', '用户认证', '用户注册、登录、退出、JWT令牌鉴权、修改密码', '高'],
     ['F02', '房源管理', '房源新增、编辑、删除（逻辑删除）、分页查询、多条件筛选、详情查看、Excel导出', '高'],
     ['F03', 'OCR识别', '上传房源截图、Tesseract.js浏览器端OCR识别、提取地址/电话/租金、识别历史查询', '高'],
     ['F04', '看房笔记', 'CKEditor5富文本编辑、笔记图片/附件上传、关联房源、笔记CRUD', '中'],
     ['F05', '文件中心', 'MinIO文件上传/下载/预览/删除、格式校验（jpg/png/pdf/doc/docx）、大小限制（5MB）、上传进度', '中'],
     ['F06', '数据统计', 'ECharts可视化：近7天趋势、区域租金分布、房型占比、OCR使用统计、首页Dashboard', '中'],
     ['F07', '实时通知', 'WebSocket推送：OCR完成通知、文件上传完成通知、房源新增通知', '低'],
     ['F08', '操作日志', 'AOP自动记录用户操作行为（新增/修改/删除/上传/OCR），支持分页查询', '低']])

heading3('1.2.2 非功能需求')
add_table(['类别', '要求'],
    [['性能', '列表查询响应时间 < 2s，文件上传支持5MB以内文件，支持并发50用户'],
     ['安全', 'JWT + BCrypt密码加密，文件上传格式白名单校验，XSS防护'],
     ['可用性', '统一响应格式，全局异常处理，友好的错误提示'],
     ['可维护性', '严格三层架构（Controller→Service→Mapper），代码注释完整，命名遵循Java规范'],
     ['兼容性', '支持Chrome/Edge/Firefox主流浏览器，后端Java17 + Spring Boot 3.5.15']])

heading3('1.2.3 用户场景分析')
body('场景一：用户小王在租房App上看到一套心仪的房源，截图后上传到RentGuard系统。系统通过OCR自动识别出地址、租金和联系电话，并自动创建房源记录。小王在房源详情中添加看房笔记，记录了实地看房的感受和照片。')
body('场景二：用户小李需要对比三个不同区域的房源。他分别上传截图后，在统计页面查看区域租金分布柱状图，对比各区域的平均租金水平，最终选择了性价比最高的区域。')
body('场景三：用户小张和室友共用RentGuard系统，小张上传的房源和笔记，室友登录后也能看到，方便两人协作筛选房源。')

heading2('1.3 系统架构设计')
heading3('1.3.1 前后端分离架构')
body('系统采用 B/S 架构，前后端完全分离部署。前端基于 Vue 3 构建 SPA 单页面应用，后端基于 Spring Boot 提供 RESTful API 服务。前后端通过 HTTP/HTTPS 协议进行 JSON 格式数据交互。')
body('架构层次说明：')
code('''┌─────────────────────────────────────────────────┐
│               前端层 (Vue 3 + Vite)                │
│  Element Plus UI | Pinia 状态管理 | Vue Router    │
│  ECharts 可视化 | CKEditor 5 | Tesseract.js OCR  │
│  Axios HTTP客户端 | SockJS WebSocket客户端        │
└────────────────────┬────────────────────────────┘
                     │ HTTP / WebSocket
┌────────────────────┴────────────────────────────┐
│          网关层 (Vite Proxy + Spring CORS)        │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────┴────────────────────────────┐
│          后端层 (Spring Boot 3.5.15)              │
│  ┌──────────┐  ┌──────────┐  ┌──────────────┐  │
│  │Controller│→│ Service  │→│   Mapper      │  │
│  │  (接口)   │  │ (业务逻辑) │  │ (MyBatis-Plus)│  │
│  └──────────┘  └──────────┘  └──────────────┘  │
│  Spring Security + JWT | AOP日志 | WebSocket    │
└────────────────────┬────────────────────────────┘
                     │
┌────────────────────┴────────────────────────────┐
│                 数据层                            │
│  MySQL 8.0 (业务数据) | Redis (缓存)              │
│  MinIO (对象存储)                                │
└─────────────────────────────────────────────────┘''')

heading3('1.3.2 技术选型说明')
add_table(['层次', '技术', '版本', '选型理由'],
    [['前端框架', 'Vue 3', '3.4.x', '组合式API，TypeScript支持，生态丰富'],
     ['构建工具', 'Vite', '5.x', '极速冷启动，HMR热更新'],
     ['UI组件库', 'Element Plus', '2.5.6', '企业级组件，Vue3原生支持'],
     ['状态管理', 'Pinia', '2.1.7', 'Vue3官方推荐，类型安全'],
     ['路由', 'Vue Router', '4.x', 'SPA路由管理'],
     ['图表', 'ECharts', '5.5.0', '功能全面，中文文档完善'],
     ['富文本', 'CKEditor 5', '41.1.0', '所见即所得，插件丰富'],
     ['OCR', 'Tesseract.js', '5.0.4', '浏览器端运行，无需后端OCR服务'],
     ['后端框架', 'Spring Boot', '3.5.15', 'Java企业级标准，自动配置'],
     ['ORM', 'MyBatis-Plus', '3.5.5', '简化CRUD，Lambda查询，分页插件'],
     ['安全', 'Spring Security + JWT', '6.x / 0.12.3', '无状态认证，适合前后端分离'],
     ['缓存', 'Redis', '7.x', '高性能缓存，支持多种数据结构'],
     ['对象存储', 'MinIO', '8.5.7', 'S3兼容，本地部署，适合开发测试'],
     ['Excel', 'EasyExcel', '3.3.3', '高性能Excel读写，内存占用低'],
     ['数据库', 'MySQL', '8.0', '成熟稳定，社区版免费']])

heading3('1.3.3 三层架构说明')
body('后端严格遵循三层架构设计：')
body('Controller 层（控制层）：负责接收 HTTP 请求，进行参数校验（@Valid），调用 Service 层处理业务逻辑，返回统一的 Result<T> JSON 响应。不包含任何业务逻辑，不直接调用 Mapper。')
body('Service 层（业务逻辑层）：负责核心业务逻辑处理，包括数据校验、业务规则判断、事务管理（@Transactional）、缓存操作（Redis）、第三方服务调用（MinIO SDK）。Service 层调用 Mapper 层进行数据持久化操作。')
body('Mapper 层（数据访问层）：基于 MyBatis-Plus 的 BaseMapper 接口，提供基础的 CRUD 操作。复杂查询通过 LambdaQueryWrapper 构建动态条件，分页查询通过 Page 对象实现。')

page_break()

# ======================== PART 2: DATABASE ========================
heading1('第二部分  数据库设计')

heading2('2.1 E-R 图')
body('系统核心实体及关系如下：')
code('''┌──────────┐       ┌──────────────┐       ┌──────────┐
│ sys_user │1────N│ house_info   │1────N│house_note│
│  用户表   │      │   房源表      │      │ 看房笔记表 │
└────┬─────┘      └──────┬───────┘      └────┬─────┘
     │1                  │1                  │1
     │                   │                   │
     N                   N                   N
┌────┴─────┐      ┌──────┴───────┐      ┌───┴──────┐
│ocr_record│      │ house_file   │      │house_file│
│ OCR记录表 │      │   文件表      │      │  文件表   │
└──────────┘      └──────────────┘      └──────────┘

关系说明：
• 一个用户可创建多个房源（1:N）
• 一个用户可创建多个看房笔记（1:N）
• 一个用户可创建多个OCR记录（1:N）
• 一个用户可上传多个文件（1:N）
• 一个房源可关联多个看房笔记（1:N）
• 一个房源可关联多个文件（1:N）
• 一条OCR记录可关联一个房源（N:1）''')

heading2('2.2 数据库表设计')

heading3('表2-1 用户表（sys_user）')
body('功能：存储系统用户的基本信息、登录凭证和个人资料。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '用户唯一标识'],
     ['username', 'VARCHAR', '50', '否', 'UNIQUE, NOT NULL', '登录用户名'],
     ['password', 'VARCHAR', '255', '否', 'NOT NULL', 'BCrypt加密密码'],
     ['nickname', 'VARCHAR', '50', '否', '', '用户昵称/显示名'],
     ['phone', 'VARCHAR', '20', '否', 'INDEX', '手机号'],
     ['email', 'VARCHAR', '100', '否', '', '电子邮箱'],
     ['avatar', 'VARCHAR', '500', '否', '', '头像URL'],
     ['status', 'TINYINT', '1', '否', 'DEFAULT 1', '状态：0-禁用，1-启用'],
     ['last_login_time', 'DATETIME', '', '否', '', '最后登录时间'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL', '创建时间'],
     ['update_time', 'DATETIME', '', '否', 'NOT NULL', '更新时间'],
     ['deleted', 'TINYINT', '1', '否', 'DEFAULT 0', '逻辑删除标记']])

heading3('表2-2 房源信息表（house_info）')
body('功能：存储房源的核心信息，包括位置、租金、户型、状态等。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '房源唯一标识'],
     ['title', 'VARCHAR', '200', '否', 'NOT NULL', '房源标题'],
     ['address', 'VARCHAR', '500', '否', 'NOT NULL', '详细地址'],
     ['district', 'VARCHAR', '100', '否', 'INDEX', '所属区域'],
     ['rent', 'DECIMAL', '(10,2)', '否', 'NOT NULL, INDEX', '月租金'],
     ['area', 'DECIMAL', '(10,2)', '否', '', '面积（平方米）'],
     ['house_type', 'VARCHAR', '50', '否', '', '户型（如两室一厅）'],
     ['floor_info', 'VARCHAR', '50', '否', '', '楼层信息'],
     ['decoration', 'VARCHAR', '50', '否', '', '装修情况'],
     ['orientation', 'VARCHAR', '50', '否', '', '朝向'],
     ['contact_phone', 'VARCHAR', '20', '否', '', '联系电话'],
     ['description', 'TEXT', '', '否', '', '房源描述'],
     ['images', 'TEXT', '', '否', '', '图片URL JSON数组'],
     ['status', 'TINYINT', '1', '否', 'DEFAULT 1', '状态：0-下架，1-上架'],
     ['user_id', 'BIGINT', '20', '否', 'NOT NULL, INDEX', '发布用户ID'],
     ['view_count', 'INT', '', '否', 'DEFAULT 0', '浏览次数'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL, INDEX', '创建时间'],
     ['update_time', 'DATETIME', '', '否', 'NOT NULL', '更新时间'],
     ['deleted', 'TINYINT', '1', '否', 'DEFAULT 0', '逻辑删除标记']])

heading3('表2-3 看房笔记表（house_note）')
body('功能：存储用户的看房笔记，支持CKEditor5富文本内容、图片和附件。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '笔记唯一标识'],
     ['house_id', 'BIGINT', '20', '否', '', '关联房源ID'],
     ['title', 'VARCHAR', '200', '否', '', '笔记标题'],
     ['content', 'LONGTEXT', '', '否', '', 'CKEditor5 HTML富文本'],
     ['images', 'TEXT', '', '否', '', '图片URL JSON数组'],
     ['attachments', 'TEXT', '', '否', '', '附件URL JSON数组'],
     ['user_id', 'BIGINT', '20', '否', '', '创建用户ID'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL', '创建时间'],
     ['update_time', 'DATETIME', '', '否', 'NOT NULL', '更新时间'],
     ['deleted', 'TINYINT', '1', '否', 'DEFAULT 0', '逻辑删除标记']])

heading3('表2-4 文件表（house_file）')
body('功能：存储上传到MinIO的文件元信息，包括文件名、大小、类型、存储路径等。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '文件唯一标识'],
     ['file_name', 'VARCHAR', '255', '否', '', '存储文件名'],
     ['original_name', 'VARCHAR', '255', '否', '', '原始文件名'],
     ['object_name', 'VARCHAR', '255', '否', 'INDEX', 'MinIO对象名（UUID）'],
     ['extension', 'VARCHAR', '20', '否', '', '文件扩展名'],
     ['content_type', 'VARCHAR', '100', '否', '', 'MIME类型'],
     ['file_path', 'VARCHAR', '500', '否', '', '对象存储路径'],
     ['file_size', 'BIGINT', '20', '否', '', '文件大小（字节）'],
     ['file_type', 'VARCHAR', '100', '否', '', '文件类型标签'],
     ['bucket', 'VARCHAR', '100', '否', "DEFAULT 'rentguard'", 'MinIO存储桶'],
     ['house_id', 'BIGINT', '20', '否', 'INDEX', '关联房源ID'],
     ['note_id', 'BIGINT', '20', '否', 'INDEX', '关联笔记ID'],
     ['user_id', 'BIGINT', '20', '否', 'NOT NULL', '上传用户ID'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL', '创建时间'],
     ['deleted', 'TINYINT', '1', '否', 'DEFAULT 0', '逻辑删除标记']])

heading3('表2-5 OCR识别记录表（ocr_record）')
body('功能：存储前端Tesseract.js OCR识别的结果，包括识别文本和提取的关键信息。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '记录唯一标识'],
     ['user_id', 'BIGINT', '20', '否', 'NOT NULL, INDEX', '操作用户ID'],
     ['original_image', 'VARCHAR', '500', '否', 'NOT NULL', '原始图片MinIO路径'],
     ['recognized_text', 'TEXT', '', '否', '', 'OCR识别原始全文'],
     ['extracted_address', 'VARCHAR', '500', '否', '', 'AI提取的地址'],
     ['extracted_phone', 'VARCHAR', '50', '否', '', 'AI提取的电话'],
     ['extracted_rent', 'VARCHAR', '50', '否', '', 'AI提取的租金'],
     ['confidence', 'DECIMAL', '(5,2)', '否', '', '识别置信度（0-100）'],
     ['house_id', 'BIGINT', '20', '否', 'INDEX', '关联房源ID（自动创建）'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL', '创建时间'],
     ['deleted', 'TINYINT', '1', '否', 'DEFAULT 0', '逻辑删除标记']])

heading3('表2-6 操作日志表（operation_log）')
body('功能：通过Spring AOP自动记录用户的关键操作行为，用于审计追溯。')
add_table(['字段名', '类型', '长度', '主键', '约束', '说明'],
    [['id', 'BIGINT', '20', '是', 'AUTO_INCREMENT', '日志唯一标识'],
     ['user_id', 'BIGINT', '20', '否', 'INDEX', '操作人ID'],
     ['username', 'VARCHAR', '50', '否', '', '操作人用户名'],
     ['operation', 'VARCHAR', '100', '否', 'NOT NULL, INDEX', '操作描述'],
     ['method', 'VARCHAR', '200', '否', '', '执行方法全名'],
     ['params', 'TEXT', '', '否', '', '请求参数'],
     ['ip', 'VARCHAR', '50', '否', '', '客户端IP地址'],
     ['duration', 'BIGINT', '20', '否', '', '执行耗时（毫秒）'],
     ['result', 'TEXT', '', '否', '', '执行结果'],
     ['create_time', 'DATETIME', '', '否', 'NOT NULL, INDEX', '创建时间']])

page_break()

# ======================== PART 3: MODULES ========================
heading1('第三部分  功能模块实现')

modules = [
    ('3.1 用户认证模块', [
        ('功能介绍', '用户认证模块提供注册、登录、退出、获取当前用户信息和修改密码功能。密码采用BCrypt算法加密存储，登录成功后返回JWT令牌，后续请求通过Authorization头携带Token进行身份验证。登录信息缓存至Redis，支持Token续期。'),
        ('业务流程', '注册：用户填写用户名（4-20位字母数字）、密码（6-20位）、确认密码、昵称等信息 → 后端校验用户名唯一性 → BCrypt加密密码 → 存入sys_user表 → 返回用户信息。
登录：用户提交用户名和密码 → 查询sys_user表 → BCrypt密码比对 → 生成JWT（含userId、username，有效期24h）→ 缓存登录信息至Redis → 返回Token和用户信息。'),
        ('关键实现', 'SecurityConfig：配置CORS跨域（allowedOriginPatterns）、CSRF禁用、Session无状态、接口权限控制（登录/注册/签名URL permitAll，其余authenticated）。
JwtAuthenticationFilter：继承OncePerRequestFilter，从Authorization头提取Bearer Token，解析验证后设置SecurityContext（UsernamePasswordAuthenticationToken，principal为userId）。
JwtUtil：基于jjwt 0.12.3，使用HMAC-SHA256算法，支持Token生成、解析、验证、刷新。'),
    ]),
    ('3.2 房源管理模块', [
        ('功能介绍', '房源管理模块提供完整的CRUD操作：分页查询支持关键字搜索和多条件筛选（区域、租金范围、户型、状态）；新增和编辑操作通过@Valid校验数据合法性；删除采用逻辑删除（@TableLogic）；支持EasyExcel批量导出房源列表为xlsx文件。'),
        ('业务流程', '分页查询：GET /api/house?keyword=xxx&district=朝阳区&minRent=3000&maxRent=8000 → LambdaQueryWrapper动态构建查询条件 → Page分页查询 → 返回IPage<HouseVo>。
新增房源：POST /api/house → @Valid校验 → 设置userId和createTime → 插入house_info表 → WebSocket推送通知。
编辑房源：PUT /api/house → 校验userId所有权（非本人返回403）→ 部分字段更新 → 更新updateTime。'),
        ('关键实现', 'MyBatis-Plus LambdaQueryWrapper动态构建查询条件，避免硬编码字段名。Page分页对象自动计算total、pages等分页信息。EasyExcel.write()将筛选结果写入xlsx文件，通过Content-Disposition响应头触发浏览器下载。'),
    ]),
    ('3.3 OCR识别模块', [
        ('功能介绍', 'OCR识别模块是本系统的创新功能。前端使用Tesseract.js在浏览器端进行OCR文字识别，无需部署后端OCR服务。用户上传房源截图后，Tesseract.js加载chi_sim中文语言包进行识别，提取地址、电话、租金等关键信息。后端接收识别结果存入ocr_record表，并自动创建对应的房源记录。'),
        ('业务流程', '前端：选择图片 → Canvas绘制 → Tesseract.recognize(image, "chi_sim") → 解析识别结果 → 正则提取地址/电话/租金 → POST /api/ocr 提交结果。
后端：接收OcrSaveDto → 存入ocr_record表 → 如果extractedAddress和extractedRent均不为空 → 自动创建HouseInfo记录（title=address, rent=extractedRent, status=1）→ 回填houseId到ocr_record → WebSocket推送OCR完成通知。'),
        ('关键实现', 'Tesseract.js v5支持Web Worker多线程识别，避免阻塞UI。OCR结果自动创建房源功能降低了数据录入门槛，实现了"截图即房源"的智能体验。extractDistrict方法从地址中匹配朝阳区/海淀区等区域关键词。'),
    ]),
    ('3.4 看房笔记模块', [
        ('功能介绍', '看房笔记模块集成CKEditor 5 Classic Editor，支持富文本编辑（标题、加粗、斜体、列表、引用、表格等）。笔记可关联房源，支持独立上传图片和附件（PDF/DOC/DOCX），图片和附件存储至MinIO。笔记详情页支持图片预览放大和附件在线/下载查看。'),
        ('业务流程', '新增笔记：选择关联房源（下拉框，数据源来自上架房源列表）→ 输入标题 → CKEditor编辑富文本内容 → 上传图片/附件（调用文件上传API）→ 保存时封装images和attachments为JSON数组 → 存入house_note表。
笔记详情：GET /api/note/{id} → 查询笔记和关联房源信息 → 图片通过MinIO预签名URL展示 → 附件支持内联预览（图片/PDF）或提示下载（Office格式）。'),
        ('关键实现', 'CKEditor 5 Classic Editor配置：toolbar自定义（heading/bold/italic/underline/strikethrough/bulletedList/numberedList/blockQuote/insertTable/undo/redo），language设为zh-cn。笔记列表通过联表查询填充房源标题和区域信息。图片URL在展示前通过/api/file/signed-url接口获取最新的MinIO预签名URL。'),
    ]),
    ('3.5 文件中心模块', [
        ('功能介绍', '文件中心基于MinIO对象存储，提供文件上传、列表查看、预览、下载和删除功能。支持jpg/png/pdf/doc/docx五种格式，单文件限制5MB。上传时通过UploadProgressTracker实时追踪进度。预览和下载对所有登录用户开放，删除仅限上传者本人。'),
        ('业务流程', '上传：el-upload组件 → FormData封装 → POST /api/file/upload → 后端校验扩展名和大小 → MinIO putObject → 存入house_file表 → 生成预签名预览URL（7天有效期）→ 返回FileVo。
预览：前端调用GET /api/file/signed-url/{id}获取MinIO预签名URL（无需JWT认证）→ 图片用el-image展示，PDF用iframe内联，Office格式提示下载。
下载：GET /api/file/download/{id} → MinIO getObject流 → 设置Content-Disposition: attachment触发浏览器下载。'),
        ('关键实现', 'MinioClient配置：builder().endpoint()、.credentials()、.region("us-east-1")。预签名URL通过GetPresignedObjectUrlArgs.builder().bucket().object().method(GET).expiry(604800).region()生成。UploadProgressTracker使用ConcurrentHashMap管理上传任务状态（CREATED→UPLOADING→COMPLETED/FAILED）。'),
    ]),
    ('3.6 数据统计模块', [
        ('功能介绍', '数据统计模块提供四组ECharts可视化图表：近7天房源增长趋势（折线图）、区域平均租金分布（柱状图）、房型占比（饼图）、OCR使用次数统计（折线图）。首页Dashboard展示总房源数、总用户数、本月新增、OCR总次数四项核心指标。'),
        ('业务流程', '后端StatisticsService通过StatisticsMapper执行SQL聚合查询（GROUP BY + COUNT/AVG），返回DashboardVo/TrendVo/DistrictRentVo/HouseTypeRatioVo。首页数据通过HomeCacheService缓存至Redis（随机TTL防雪崩），热门区域和最新房源列表一并返回。'),
        ('关键实现', 'ECharts配置：折线图使用smooth曲线，柱状图使用渐变色，饼图使用南丁格尔玫瑰图样式。图表数据通过onMounted生命周期钩子异步加载。Redis缓存使用CacheService.setWithRandomTtl方法，设置基础TTL加减随机值，防止缓存同时过期。'),
    ]),
    ('3.7 WebSocket实时通知', [
        ('功能介绍', '基于Spring WebSocket + STOMP协议实现实时消息推送。当OCR识别完成、文件上传成功、房源新增成功时，后端通过WebSocket向对应用户推送通知消息。前端收到消息后通过Element Plus的ElNotification组件弹出实时通知弹窗。'),
        ('业务流程', '连接建立：前端new SockJS("/api/ws/notification") → STOMP over WebSocket → 连接时携带JWT Token进行握手认证 → 订阅/topic/notification频道。
消息推送：NotificationService调用SimpMessagingTemplate.convertAndSendToUser()发送消息 → 消息格式为JSON（type/title/message/data）→ 前端StompClient收到消息后触发ElNotification。'),
        ('关键实现', 'WebSocketConfig：注册STOMP端点/api/ws/notification（allowedOriginPatterns、withSockJS），配置消息代理前缀/topic和应用前缀/app。WebSocketHandshakeInterceptor：在beforeHandshake中从请求参数获取JWT Token，解析userId存入SessionAttributes。NotificationWebSocketHandler：管理在线用户Session映射（ConcurrentHashMap<Long, Set<String>>）。'),
    ]),
    ('3.8 操作日志模块', [
        ('功能介绍', '通过Spring AOP面向切面编程自动记录用户的关键操作行为。使用@OperationLog自定义注解标记需要审计的Controller方法，OperationLogAspect环绕通知拦截方法执行，自动记录操作人、操作类型、请求参数、执行耗时、执行结果等信息。'),
        ('业务流程', '注解标记：在Controller方法上添加@OperationLog("新增房源")注解 → OperationLogAspect.around()拦截 → 记录开始时间 → joinPoint.proceed()执行目标方法 → 成功则记录status=1 → 异常则记录status=0和errorMsg → 保存OperationLogEntity到operation_log表。'),
        ('关键实现', '@Around("@annotation(com.rentguard.annotation.OperationLog)")切点表达式精确匹配带注解的方法。getClientIp()依次从X-Forwarded-For、X-Real-IP请求头和request.getRemoteAddr()获取客户端IP。日志保存使用try-catch包裹，确保日志记录失败不影响业务操作。'),
    ]),
]

for title, items in modules:
    heading2(title)
    for item_title, item_content in items:
        heading3(item_title)
        body(item_content)

page_break()

# ======================== PART 4: KEY CODE ========================
heading1('第四部分  关键代码说明')

code_sections = [
    ('4.1 JWT认证', 'JwtAuthenticationFilter.java',
     '继承OncePerRequestFilter，从Authorization请求头提取Bearer Token，调用JwtUtil解析并验证Token，验证通过后设置SecurityContextHolder.getContext().setAuthentication()。principal设置为userId（Long类型），authorities使用空集合（系统无角色体系）。支持Token过期前30分钟自动刷新，刷新后的新Token通过响应头返回。'),
    ('4.2 MinIO文件上传', 'FileServiceImpl.java',
     'uploadFile()方法：校验文件扩展名（ALLOWED_EXTENSIONS白名单）和大小（MAX_FILE_SIZE 5MB）→ 生成UUID对象名 → minioClient.putObject()上传到rentguard存储桶 → 构建HouseFile实体（fileName/originalName/objectName/extension/contentType/filePath/fileSize/userId）→ houseFileMapper.insert()入库。上传成功后通过minioClient.getPresignedObjectUrl()生成7天有效期的预签名URL。'),
    ('4.3 OCR识别与自动创建房源', 'OcrRecordServiceImpl.java',
     'saveRecord()方法：接收前端Tesseract.js识别结果（原始图片路径、识别全文、提取的地址/电话/租金、置信度）→ 存入ocr_record表 → 判断extractedAddress和extractedRent是否均不为空 → 若是，创建HouseInfo实体（title=address, rent=new BigDecimal(rentStr), userId, status=1）→ houseInfoMapper.insert() → 回填record.setHouseId(house.getId()) → WebSocket推送通知。'),
    ('4.4 WebSocket推送', 'NotificationService.java',
     '使用SimpMessagingTemplate.convertAndSendToUser()向指定用户发送消息。三个推送方法：notifyOcrComplete()推送OCR完成通知（含识别地址），notifyFileUploadComplete()推送文件上传完成通知（含文件ID和名称），notifyHouseAddSuccess()推送房源新增通知（含房源ID和标题）。消息格式为JSON：{type, title, message, data}。'),
    ('4.5 全局异常处理', 'GlobalExceptionHandler.java',
     '@RestControllerAdvice全局异常处理器。@ExceptionHandler(BusinessException.class)捕获业务异常，返回Result.error(code, message)。@ExceptionHandler(Exception.class)捕获未知异常，返回Result.error(500, "服务器内部错误")，同时打印完整堆栈日志。@ExceptionHandler(MethodArgumentNotValidException.class)捕获参数校验失败，返回具体的校验错误信息。'),
    ('4.6 统一响应Result', 'Result.java',
     '泛型类Result<T>封装统一响应格式：code（状态码）、message（提示信息）、data（数据）。提供静态工厂方法：Result.success(data)返回code=200、message="success"；Result.success(message, data)自定义成功消息；Result.error(code, message)返回错误响应。所有Controller方法统一返回Result<T>类型。'),
]

for title, file, desc in code_sections:
    heading2(title)
    body(f'【文件：{file}】', bold=True, indent=False)
    body(desc)
    body('（请在此处插入对应代码截图）', indent=False, size=10)

page_break()

# ======================== PART 5: SCREENSHOTS ========================
heading1('第五部分  系统运行截图')
body('以下为系统主要功能页面的运行截图位置。请在本地启动前后端服务后，截取对应页面并替换。')

screenshots = [
    ('5.1 登录页面', 'http://localhost:3000/login', '用户输入用户名和密码登录系统，支持表单验证和错误提示。'),
    ('5.2 首页Dashboard', 'http://localhost:3000/home', '展示房源总数、用户总数、本月新增、OCR记录数四项核心指标，以及最新房源列表和热门区域。'),
    ('5.3 房源管理列表', 'http://localhost:3000/house', '分页展示所有房源，支持关键字搜索、区域筛选、租金范围筛选、Excel导出。每条记录显示标题、区域、租金、户型、状态等信息。'),
    ('5.4 房源详情页', 'http://localhost:3000/house/:id', '展示房源完整信息（图片轮播、基本属性、描述），支持编辑房源、写看房笔记、查看看房笔记功能。'),
    ('5.5 OCR识别中心', 'http://localhost:3000/ocr', '上传房源截图图片，Tesseract.js进行OCR识别，展示识别结果（地址、电话、租金）和历史识别记录。'),
    ('5.6 看房笔记列表', 'http://localhost:3000/note', '展示所有看房笔记，显示标题、关联房源、内容摘要、创建时间。支持新增、编辑、删除操作。'),
    ('5.7 笔记详情页', 'http://localhost:3000/note/:id', '展示CKEditor5富文本内容，图片可预览放大，附件支持在线预览和下载。'),
    ('5.8 文件中心', 'http://localhost:3000/file', '展示所有上传文件列表（文件名、大小、类型、上传时间），支持上传/预览/下载/删除操作，上传进度实时显示。'),
    ('5.9 数据统计页', 'http://localhost:3000/statistics', 'ECharts可视化图表：近7天房源增长趋势（折线图）、区域租金分布（柱状图）、房型占比（饼图）。'),
    ('5.10 操作日志页', 'http://localhost:3000/log', '展示所有用户操作记录（操作类型、请求URL、IP、耗时、状态），支持分页查询。'),
]

for title, url, desc in screenshots:
    heading2(title)
    body(f'页面URL：{url}', indent=False, size=10)
    body(desc)
    body('【请在此处插入页面运行截图】', indent=False, size=10)
    doc.add_paragraph()

page_break()

# ======================== PART 6: SUMMARY ========================
heading1('第六部分  课程总结')

heading2('6.1 开发收获')
body('通过本次企业级应用开发实践课程设计，我全面深入地学习和实践了前后端分离架构下的全栈开发技术，收获颇丰。')
body('在前端技术方面，我熟练掌握了Vue 3组合式API（Composition API）的组件开发模式，包括ref/reactive响应式数据、computed计算属性、watch侦听器、生命周期钩子等核心概念。通过实际项目练习了Pinia状态管理（定义store、使用storeToRefs保持响应性）、Vue Router路由管理（动态路由、路由守卫beforeEach、路由参数传递）、Axios HTTP客户端封装（请求/响应拦截器、Token自动携带、Blob下载处理）等技术。学习了Element Plus组件库的丰富组件（el-table、el-form、el-upload、el-dialog、el-image等）的使用和定制方法，以及ECharts数据可视化图表的配置和交互。对CKEditor 5富文本编辑器的集成和Tesseract.js OCR引擎的浏览器端调用有了深入的实际经验。')
body('在后端技术方面，我深入理解了Spring Boot 3.x的自动配置原理和起步依赖机制，掌握了Spring Security 6的无状态JWT认证流程（SecurityFilterChain配置、OncePerRequestFilter自定义过滤器、SecurityContext设置）。通过MyBatis-Plus的实践，熟悉了LambdaQueryWrapper动态查询构建、Page分页查询、@TableLogic逻辑删除、@TableField自动填充等高级特性。学习了MinIO对象存储的SDK使用（PutObject上传、GetObject下载、GetPresignedObjectUrl预签名URL生成）、Redis缓存策略（缓存穿透的布隆过滤器思想、缓存雪崩的随机TTL防护）、Spring WebSocket的STOMP协议实现、Spring AOP面向切面编程（@Aspect + @Around实现操作日志自动记录）等企业级技术。')
body('在工程能力方面，我实践了项目目录结构的规范化设计（controller/service/mapper/entity/dto/vo分层）、RESTful API接口规范设计（资源导向URL、统一JSON响应格式Result<T>）、全局异常处理（@RestControllerAdvice）、数据校验（@Valid + Jakarta Validation注解）、前后端接口联调与问题排查（CORS跨域、JWT鉴权403、雪花ID精度丢失、MinIO签名URL编码）等实际工程问题的解决。')

heading2('6.2 技术难点与解决方案')
body('（1）JWT鉴权失效问题：登录成功后访问业务接口返回403。排查发现JwtAuthenticationFilter正确设置了SecurityContext，但问题出在前端响应拦截器对Blob类型的响应（文件下载）错误地当作JSON解析。解决：在Axios响应拦截器中增加responseType判断，Blob类型直接返回response。')
body('（2）雪花算法Long ID前端精度丢失：MyBatis-Plus ASSIGN_ID生成的19位雪花ID超出JavaScript Number安全整数范围（2^53-1 ≈ 9007199254740992），JSON.parse后末尾数字失真导致接口路径参数不匹配。解决：新增JacksonConfig全局配置类，将Long/long类型序列化为字符串ToStringSerializer，@PathVariable自动将字符串转为Long。')
body('（3）MinIO预签名URL二次编码：前端的safeEncodeURI函数对MinIO预签名URL（已含%2F等百分号编码）调用encodeURI()，将%二次编码为%25，破坏了X-Amz-Credential签名参数，导致AuthorizationQueryParametersError。解决：修改safeEncodeURI函数增加百分号编码检测（/%[0-9A-Fa-f]{2}/正则），已编码URL直接返回；同时移除笔记上传和展示流程中对预签名URL的safeEncodeURI包裹调用。')
body('（4）CORS跨域配置不生效：仅配置了WebMvcConfigurer的addCorsMappings，但Spring Security的SecurityFilterChain优先处理请求，未在SecurityConfig中启用CORS。解决：在SecurityConfig中增加CorsConfigurationSource Bean，在filterChain中调用http.cors()，同时放行OPTIONS预检请求。')
body('（5）Vite URI malformed错误：Vite开发服务器调用decodeURI解析包含中文或特殊字符的请求路径时抛出异常。解决：封装safeUrl.js工具模块，对所有URL路径参数进行encodeURIComponent编码；在vite.config.js中设置hmr.overlay: false关闭全屏报错遮罩。')

heading2('6.3 项目创新点')
body('（1）OCR智能识别与自动创建房源：创新性地将Tesseract.js嵌入Web前端实现浏览器端OCR，无需后端部署OCR服务。OCR识别完成后自动提取地址和租金信息创建房源记录，实现了"截图即房源"的无缝体验，极大提升信息录入效率。')
body('（2）全模块数据共享模式：系统设计为多用户共享数据模式，所有登录用户可见全部房源、笔记、文件和OCR记录，适合团队协作的租房信息管理场景。文件预览和下载对所有人开放，仅删除操作限于上传者本人。')
body('（3）MinIO预签名URL统一管理：基于MinIO预签名URL机制，文件预览和下载通过临时签名URL实现，避免文件流经过后端服务器中转，减轻服务器压力。文件签名URL接口（/api/file/signed-url/{id}）设置为免JWT认证，可直接用于浏览器img标签或iframe内联预览。')
body('（4）操作日志AOP自动化：通过自定义@OperationLog注解和Spring AOP环绕通知，实现对Controller方法的透明化操作审计。开发者只需在方法上添加一行注解即可自动记录操作日志，无需在业务代码中嵌入日志逻辑。')

heading2('6.4 不足与改进')
body('（1）缺乏角色权限体系：当前系统未实现管理员/普通用户角色区分，所有登录用户权限完全一致。在实际生产环境中，应引入RBAC（基于角色的访问控制）模型，实现细粒度权限管理（如管理员可管理所有数据，普通用户仅管理自己创建的数据）。')
body('（2）缓存策略覆盖不足：当前Redis缓存仅用于首页统计和用户登录信息，房源列表等高频率查询接口未使用缓存。后续可引入Spring Cache抽象（@Cacheable/@CacheEvict注解）简化缓存操作，并完善缓存预热、缓存更新策略。')
body('（3）数据库索引优化空间：当前house_info和house_note表的部分查询字段（如house_note的house_id）缺少索引，在大数据量场景下可能出现慢查询。应根据实际查询模式补充复合索引。')
body('（4）缺少接口限流和防刷机制：登录接口等敏感操作未做频率限制，存在暴力破解风险。可引入RateLimiter或Redis + Lua脚本实现接口限流。')
body('（5）前端缺少单元测试和E2E测试：当前仅后端有一个基础测试类，前端无任何自动化测试覆盖。后续应引入Vitest进行组件单元测试，引入Playwright进行端到端测试。')
body('（6）移动端适配不足：当前UI基于桌面端设计，在移动设备上布局可能错乱。未来可考虑采用响应式设计或开发微信小程序端。')

heading2('6.5 未来展望')
body('（1）智能化升级：接入大语言模型（如通义千问、文心一言API），实现房源描述自动生成、看房笔记智能摘要、租金预测分析等AI辅助功能，进一步提升系统的智能化水平。')
body('（2）地图集成：接入高德地图或百度地图API，实现房源位置可视化标注、周边设施展示、通勤路线规划等基于位置的服务（LBS）功能。')
body('（3）消息通知增强：在WebSocket实时通知的基础上，增加邮件通知和短信通知渠道，确保用户不会错过重要的房源更新信息。')
body('（4）微服务化演进：随着系统功能不断扩展，可考虑将单体应用拆分为微服务架构（用户服务、房源服务、文件服务、OCR服务等），使用Spring Cloud Alibaba（Nacos注册中心、Sentinel限流降级、Seata分布式事务）实现服务治理。')
body('（5）容器化部署：编写Dockerfile和docker-compose.yml，实现MySQL + Redis + MinIO + Spring Boot + Vue的一键部署，降低运维复杂度。')

heading2('6.6 课程要求对照表')
add_table(['序号', '课程要求', '实现情况', '项目对应'],
    [['1', '前后端分离开发', '✓', 'Vue3前端 + Spring Boot后端，独立部署'],
     ['2', 'Vue编写前端', '✓', 'Vue 3 Composition API，22个.vue组件'],
     ['3', 'UI组件库', '✓', 'Element Plus 2.5.6，el-table/form/upload/dialog等'],
     ['4', '状态管理Pinia', '✓', '用户Store（token/userInfo持久化）'],
     ['5', 'Vue Router路由', '✓', '路由守卫beforeEach + 动态路由注册'],
     ['6', 'ECharts可视化', '✓', '折线图/柱状图/饼图，4组统计图表'],
     ['7', '富文本编辑器', '✓', 'CKEditor 5 Classic Editor，zh-cn中文'],
     ['8', 'Tesseract.js OCR', '✓', '浏览器端OCR，chi_sim中文语言包'],
     ['9', 'Spring Boot后端', '✓', 'Spring Boot 3.5.15 + Java 17'],
     ['10', 'RESTful API', '✓', '资源导向URL设计，GET/POST/PUT/DELETE'],
     ['11', '统一响应格式', '✓', 'Result<T>：{code, message, data}'],
     ['12', 'WebSocket通信', '✓', 'STOMP over SockJS，3类实时通知'],
     ['13', 'MinIO文件存储', '✓', '上传/下载/预览/删除，预签名URL'],
     ['14', 'JWT鉴权', '✓', 'jjwt 0.12.3，HMAC-SHA256，24h有效期'],
     ['15', '跨域问题处理', '✓', 'CorsConfigurationSource + Vite Proxy'],
     ['16', '三层架构', '✓', 'Controller→Service→Mapper，严格分层'],
     ['17', 'Postman测试', '✓', 'API接口文档已编写（11类接口）'],
     ['18', 'Java命名规范', '✓', '驼峰命名，Lombok，Jakarta Validation']])

body('综上所述，RentGuard智能租房管理系统已完整满足课程设计的全部18项要求，实现了从前端UI交互到后端业务处理、从数据持久化到实时通信的完整技术栈覆盖。项目采用当前业界主流技术，代码结构清晰，注释完整，具备良好的可读性和可扩展性，达到了企业级应用开发实践课程的教学目标。')

# ---- Save ----
desktop = os.environ.get('USERPROFILE', '')
if not desktop:
    desktop = os.path.expanduser('~')
output = os.path.join(desktop, 'Desktop', 'RentGuard', 'docs', 'RentGuard_课程设计报告.docx')
os.makedirs(os.path.dirname(output), exist_ok=True)
doc.save(output)
print('SUCCESS:' + output)
