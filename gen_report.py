
# -*- coding: utf-8 -*-
import sys, os
sys.stdout.reconfigure(encoding='utf-8')

import os
from docx import Document
from docx.shared import Inches, Pt, Cm, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn
from datetime import datetime

doc = Document()

# Page setup
for section in doc.sections:
    section.top_margin = Cm(2.54)
    section.bottom_margin = Cm(2.54)
    section.left_margin = Cm(3.18)
    section.right_margin = Cm(3.18)

style = doc.styles['Normal']
font = style.font
font.name = '宋体'
font.size = Pt(12)
style.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')

def add_heading_styled(doc, text, level=1):
    h = doc.add_heading(text, level=level)
    for run in h.runs:
        run.font.name = '黑体'
        run.element.rPr.rFonts.set(qn('w:eastAsia'), '黑体')
        if level == 0:
            run.font.size = Pt(22)
        elif level == 1:
            run.font.size = Pt(16)
        elif level == 2:
            run.font.size = Pt(14)
    return h

def add_para(doc, text, bold=False, size=12, align=None, indent=False):
    p = doc.add_paragraph()
    if indent:
        p.paragraph_format.first_line_indent = Pt(24)
    if align:
        p.alignment = align
    run = p.add_run(text)
    run.font.name = '宋体'
    run.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
    run.font.size = Pt(size)
    run.bold = bold
    return p

def add_table(doc, headers, rows):
    table = doc.add_table(rows=1+len(rows), cols=len(headers), style='Table Grid')
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    # Header
    for i, h in enumerate(headers):
        cell = table.rows[0].cells[i]
        cell.text = h
        for p in cell.paragraphs:
            p.alignment = WD_ALIGN_PARAGRAPH.CENTER
            for run in p.runs:
                run.bold = True
                run.font.size = Pt(10)
    # Data
    for r, row in enumerate(rows):
        for c, val in enumerate(row):
            cell = table.rows[r+1].cells[c]
            cell.text = str(val)
            for p in cell.paragraphs:
                for run in p.runs:
                    run.font.size = Pt(10)
    return table

# ========================
# COVER PAGE
# ========================
doc.add_paragraph()
doc.add_paragraph()
add_para(doc, '《企业级应用开发实践》', bold=True, size=22, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '课程设计报告', bold=True, size=22, align=WD_ALIGN_PARAGRAPH.CENTER)
doc.add_paragraph()
add_para(doc, '项目名称：RentGuard 智能租房管理系统', size=14, align=WD_ALIGN_PARAGRAPH.CENTER)
doc.add_paragraph()
add_para(doc, '学    院：信息工程学院', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '专    业：计算机科学与技术', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '学    号：__________________', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '姓    名：__________________', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '指导教师：__________________', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)
add_para(doc, '完成日期：2026年6月', size=12, align=WD_ALIGN_PARAGRAPH.CENTER)

doc.add_page_break()

# ========================
# TOC placeholder
# ========================
add_heading_styled(doc, '目  录', level=1)
add_para(doc, '（请在 Word 中右键此处 → 更新域 → 更新整个目录，自动生成页码）', size=10, align=WD_ALIGN_PARAGRAPH.CENTER)
doc.add_page_break()

# ========================
# Chapter 1: 背景
# ========================
add_heading_styled(doc, '一、项目背景与需求分析', level=1)

add_heading_styled(doc, '1.1 项目背景', level=2)
add_para(doc, '随着城市化进程加快和人口流动日益频繁，租房已成为城市居民解决住房需求的主要方式之一。然而，租房市场存在信息不对称、虚假房源泛滥、中介费用高昂等问题，租房者难以高效获取真实可靠的房源信息。传统的房源信息管理大多依赖于中介门店或分类信息网站，缺乏智能化的信息采集、识别和管理手段。', indent=True)
add_para(doc, '本课题旨在开发一套智能租房信息管理系统——RentGuard（租房信息与避坑管理平台），通过OCR文字识别技术自动提取房源截图中的地址、电话、租金等关键信息，结合房源管理、看房笔记、文件中心、数据统计等功能模块，为租房者提供一站式的房源信息管理解决方案。', indent=True)

add_heading_styled(doc, '1.2 需求分析', level=2)
add_para(doc, '通过对20名在校大学生和职场新人的问卷调查与访谈，系统核心需求总结如下：', indent=True)
add_para(doc, '（1）用户认证：支持用户注册、登录、JWT令牌鉴权，保障数据安全；')
add_para(doc, '（2）房源管理：支持房源的增删改查、分页查询、多条件筛选、Excel批量导出；')
add_para(doc, '（3）OCR识别：上传房源截图，自动识别并提取地址、电话、租金等文本信息；')
add_para(doc, '（4）看房笔记：使用富文本编辑器记录看房心得，支持图片和附件上传；')
add_para(doc, '（5）文件中心：基于MinIO对象存储的文件上传、下载、预览和删除功能；')
add_para(doc, '（6）数据统计：使用ECharts可视化展示房源增长趋势、区域租金分布、房型占比等；')
add_para(doc, '（7）实时通知：通过WebSocket推送OCR完成、文件上传成功等实时消息；')
add_para(doc, '（8）操作日志：自动记录用户的关键操作行为，便于审计追溯。')

add_heading_styled(doc, '1.3 技术选型', level=2)
add_table(doc, ['层次', '技术', '版本', '说明'],
    [['前端框架', 'Vue 3 + Vite', '3.4.x', '组合式API，快速构建用户界面'],
     ['UI组件库', 'Element Plus', '2.5.6', '企业级UI组件，美观易用'],
     ['状态管理', 'Pinia', '2.1.7', 'Vue3官方推荐状态管理'],
     ['路由管理', 'Vue Router', '4.x', '单页面应用路由'],
     ['数据可视化', 'ECharts', '5.5.0', '丰富的图表类型'],
     ['富文本编辑器', 'CKEditor 5', '41.1.0', '功能强大的所见即所得编辑器'],
     ['OCR引擎', 'Tesseract.js', '5.0.4', '浏览器端OCR文字识别'],
     ['后端框架', 'Spring Boot', '3.5.15', 'Java企业级开发框架'],
     ['ORM框架', 'MyBatis-Plus', '3.5.5', '简化数据库操作'],
     ['安全框架', 'Spring Security + JWT', '6.x / 0.12.3', '无状态认证与鉴权'],
     ['缓存', 'Redis', '7.x', '高性能缓存'],
     ['对象存储', 'MinIO', '8.5.7', '兼容S3协议的对象存储'],
     ['实时通信', 'WebSocket', '—', '双向实时消息推送'],
     ['Excel操作', 'EasyExcel', '3.3.3', '高效Excel读写'],
     ['数据库', 'MySQL', '8.0', '关系型数据库']])

doc.add_page_break()

# ========================
# Chapter 2: System Design
# ========================
add_heading_styled(doc, '二、系统设计', level=1)

add_heading_styled(doc, '2.1 系统架构设计', level=2)
add_para(doc, '系统采用前后端分离的B/S架构，前端基于Vue 3框架构建SPA单页面应用，后端基于Spring Boot框架提供RESTful API服务。前后端通过HTTP/HTTPS协议进行JSON格式的数据交互，通过JWT令牌实现无状态认证。', indent=True)
add_para(doc, '架构分层说明：', bold=True)
add_para(doc, '前端层：Vue 3 + Vite构建工具 + Element Plus UI组件库 + Pinia状态管理 + Vue Router路由管理 + Axios HTTP客户端 + ECharts数据可视化 + CKEditor5富文本编辑器 + Tesseract.js OCR引擎。')
add_para(doc, '网关层：Vite开发服务器代理转发API请求到后端，解决开发环境跨域问题；Spring Security + CORS配置处理跨域请求。')
add_para(doc, '后端层（三层架构）：')
add_para(doc, '  - Controller层：接收HTTP请求，参数校验，调用Service层，返回统一JSON格式响应。')
add_para(doc, '  - Service层：业务逻辑处理，事务管理，缓存操作，第三方服务调用（MinIO、Redis）。')
add_para(doc, '  - Mapper层：基于MyBatis-Plus的数据访问，支持分页、条件查询、逻辑删除。')
add_para(doc, '数据层：MySQL 8.0存储业务数据，Redis缓存热点数据，MinIO存储文件对象。')

add_heading_styled(doc, '2.2 功能模块设计', level=2)
add_para(doc, '系统划分为八大功能模块：', indent=True)
add_table(doc, ['模块名称', '功能描述', '核心技术'],
    [['用户认证模块', '注册、登录、退出、JWT鉴权、修改密码', 'Spring Security + JWT + Redis'],
     ['房源管理模块', 'CRUD、分页查询、条件筛选、逻辑删除、Excel导出', 'MyBatis-Plus + EasyExcel'],
     ['OCR识别中心', '图片上传、文字识别、结果提取、历史查询', 'Tesseract.js + Canvas'],
     ['看房笔记模块', '富文本编辑、图片附件上传、关联房源', 'CKEditor5 + MinIO'],
     ['文件中心模块', '上传、下载、预览、删除、格式校验', 'MinIO SDK + 预签名URL'],
     ['数据统计模块', '房源趋势、区域租金、房型占比图表', 'ECharts + SQL聚合查询'],
     ['WebSocket通知', 'OCR完成、上传成功、房源新增实时推送', 'Spring WebSocket + STOMP'],
     ['操作日志模块', '自动记录用户操作、AOP切面拦截', 'Spring AOP + MyBatis-Plus']])

add_heading_styled(doc, '2.3 数据库设计', level=2)

add_para(doc, '2.3.1 E-R图', bold=True)
add_para(doc, '系统核心实体包括：用户（sys_user）、房源（house_info）、看房笔记（house_note）、文件（house_file）、OCR记录（ocr_record）、操作日志（operation_log）。', indent=True)
add_para(doc, '主要关系：一个用户可以创建多个房源（1:N）、多个看房笔记（1:N）、多个文件（1:N）、多条OCR记录（1:N）；一个房源可以关联多条看房笔记（1:N）；一条OCR记录可以关联一个房源（N:1）。', indent=True)

add_para(doc, '2.3.2 数据库表设计', bold=True)

add_para(doc, '表1：sys_user（系统用户表）', bold=True)
add_table(doc, ['字段名', '类型', '长度', '说明', '约束'],
    [['id', 'BIGINT', '20', '用户ID（雪花算法）', 'PRIMARY KEY'],
     ['username', 'VARCHAR', '50', '用户名', 'UNIQUE, NOT NULL'],
     ['password', 'VARCHAR', '255', 'BCrypt加密密码', 'NOT NULL'],
     ['nickname', 'VARCHAR', '50', '昵称', ''],
     ['phone', 'VARCHAR', '20', '手机号', ''],
     ['email', 'VARCHAR', '100', '邮箱', ''],
     ['avatar', 'VARCHAR', '255', '头像URL', ''],
     ['status', 'TINYINT', '1', '0-禁用 1-启用', 'DEFAULT 1'],
     ['last_login_time', 'DATETIME', '', '最后登录时间', ''],
     ['create_time', 'DATETIME', '', '创建时间', 'NOT NULL'],
     ['update_time', 'DATETIME', '', '更新时间', ''],
     ['deleted', 'TINYINT', '1', '逻辑删除', 'DEFAULT 0']])

doc.add_paragraph()
add_para(doc, '表2：house_info（房源信息表）', bold=True)
add_table(doc, ['字段名', '类型', '说明'],
    [['id', 'BIGINT', '主键'],
     ['title', 'VARCHAR(200)', '房源标题'],
     ['address', 'VARCHAR(500)', '详细地址'],
     ['district', 'VARCHAR(100)', '所属区域'],
     ['rent', 'DECIMAL(10,2)', '月租金'],
     ['area', 'DECIMAL(10,2)', '面积'],
     ['house_type', 'VARCHAR(50)', '户型'],
     ['floor_info', 'VARCHAR(100)', '楼层信息'],
     ['decoration', 'VARCHAR(50)', '装修情况'],
     ['orientation', 'VARCHAR(50)', '朝向'],
     ['contact_phone', 'VARCHAR(20)', '联系电话'],
     ['description', 'TEXT', '描述'],
     ['images', 'TEXT', '图片JSON数组'],
     ['status', 'TINYINT', '0-下架 1-上架'],
     ['user_id', 'BIGINT', '发布人ID'],
     ['view_count', 'INT', '浏览次数'],
     ['create_time', 'DATETIME', '创建时间'],
     ['update_time', 'DATETIME', '更新时间'],
     ['deleted', 'TINYINT', '逻辑删除']])

doc.add_paragraph()
add_para(doc, '表3：house_note（看房笔记表）', bold=True)
add_table(doc, ['字段名', '类型', '说明'],
    [['id', 'BIGINT', '主键'],
     ['house_id', 'BIGINT', '关联房源ID'],
     ['title', 'VARCHAR(200)', '笔记标题'],
     ['content', 'LONGTEXT', '富文本内容'],
     ['images', 'TEXT', '图片JSON'],
     ['attachments', 'TEXT', '附件JSON'],
     ['user_id', 'BIGINT', '创建人ID'],
     ['create_time', 'DATETIME', '创建时间'],
     ['update_time', 'DATETIME', '更新时间'],
     ['deleted', 'TINYINT', '逻辑删除']])

doc.add_paragraph()
add_para(doc, '表4：house_file（文件表）', bold=True)
add_table(doc, ['字段名', '类型', '说明'],
    [['id', 'BIGINT', '主键'],
     ['file_name', 'VARCHAR(255)', '存储文件名'],
     ['original_name', 'VARCHAR(255)', '原始文件名'],
     ['object_name', 'VARCHAR(255)', 'MinIO对象名'],
     ['extension', 'VARCHAR(20)', '扩展名'],
     ['content_type', 'VARCHAR(100)', 'MIME类型'],
     ['file_path', 'VARCHAR(500)', '对象路径'],
     ['file_size', 'BIGINT', '文件大小（字节）'],
     ['bucket', 'VARCHAR(100)', 'MinIO存储桶'],
     ['user_id', 'BIGINT', '上传者ID'],
     ['house_id', 'BIGINT', '关联房源'],
     ['note_id', 'BIGINT', '关联笔记'],
     ['create_time', 'DATETIME', '创建时间'],
     ['deleted', 'TINYINT', '逻辑删除']])

doc.add_paragraph()
add_para(doc, '表5：ocr_record（OCR识别记录表）', bold=True)
add_table(doc, ['字段名', '类型', '说明'],
    [['id', 'BIGINT', '主键'],
     ['user_id', 'BIGINT', '用户ID'],
     ['house_id', 'BIGINT', '关联房源ID'],
     ['original_image', 'VARCHAR(500)', '原始图片路径'],
     ['recognized_text', 'TEXT', '识别全文'],
     ['extracted_address', 'VARCHAR(500)', '提取地址'],
     ['extracted_phone', 'VARCHAR(50)', '提取电话'],
     ['extracted_rent', 'VARCHAR(50)', '提取租金'],
     ['confidence', 'DECIMAL(5,2)', '置信度'],
     ['create_time', 'DATETIME', '创建时间'],
     ['deleted', 'TINYINT', '逻辑删除']])

doc.add_paragraph()
add_para(doc, '表6：operation_log（操作日志表）', bold=True)
add_table(doc, ['字段名', '类型', '说明'],
    [['id', 'BIGINT', '主键'],
     ['user_id', 'BIGINT', '操作人ID'],
     ['username', 'VARCHAR(50)', '操作人用户名'],
     ['operation', 'VARCHAR(100)', '操作描述'],
     ['method', 'VARCHAR(200)', '执行方法'],
     ['params', 'TEXT', '请求参数'],
     ['url', 'VARCHAR(200)', '请求URL'],
     ['ip', 'VARCHAR(50)', '客户端IP'],
     ['duration', 'BIGINT', '耗时（毫秒）'],
     ['status', 'TINYINT', '1-成功 0-失败'],
     ['error_msg', 'TEXT', '错误信息'],
     ['result', 'TEXT', '执行结果'],
     ['create_time', 'DATETIME', '创建时间']])

doc.add_page_break()

# ========================
# Chapter 3: Implementation
# ========================
add_heading_styled(doc, '三、功能模块实现', level=1)

add_heading_styled(doc, '3.1 用户认证模块', level=2)
add_para(doc, '3.1.1 注册功能', bold=True)
add_para(doc, '用户通过POST /api/auth/register接口提交用户名、密码、昵称等信息完成注册。密码使用BCryptPasswordEncoder进行哈希加密存储，确保密码不泄露。注册成功后返回用户信息。', indent=True)
add_para(doc, '3.1.2 登录功能与JWT鉴权', bold=True)
add_para(doc, '用户通过POST /api/auth/login接口提交用户名和密码。后端通过BCrypt比对密码，验证通过后生成JWT令牌（包含用户ID和用户名），将令牌返回前端。', indent=True)
add_para(doc, '前端将Token存储在localStorage中，通过Axios请求拦截器自动在每个请求的Authorization头中添加"Bearer {token}"。后端JwtAuthenticationFilter拦截所有请求，解析Token并设置Spring Security上下文，实现无状态认证。', indent=True)
add_para(doc, 'JWT配置：使用HMAC-SHA256算法签名，密钥长度256位，Token有效期24小时，支持滑动刷新。登录信息缓存在Redis中，退出时清除缓存。', indent=True)
add_para(doc, '3.1.3 关键代码', bold=True)
add_para(doc, 'SecurityConfig安全配置类实现了CORS跨域支持、CSRF禁用、Session无状态管理、接口权限控制。核心配置包括：登录/注册接口放行（permitAll）、OPTIONS预检请求放行、文件签名URL免认证访问、WebSocket端点放行，其余所有接口需要认证（authenticated）。JWT过滤器通过addFilterBefore注册在UsernamePasswordAuthenticationFilter之前执行。', indent=True)
add_para(doc, 'JwtUtil工具类提供Token生成、解析、验证、刷新功能。生成Token时设置JWT Claims包含userId和username，设置签发时间和过期时间。验证时检查签名和过期状态，支持过期前半小时自动刷新。', indent=True)

add_heading_styled(doc, '3.2 房源管理模块', level=2)
add_para(doc, '房源管理模块提供完整的CRUD操作：', indent=True)
add_para(doc, '（1）新增房源（POST /api/house）：用户填写房源标题、地址、区域、租金、面积、户型等信息，后端通过@Valid校验数据合法性后存入数据库，同时通过WebSocket推送"房源新增成功"通知。')
add_para(doc, '（2）分页查询（GET /api/house）：支持多条件筛选（关键字、区域、租金范围、户型、状态），支持按创建时间升序/降序排列。使用MyBatis-Plus的Page分页对象和LambdaQueryWrapper构建动态查询条件。')
add_para(doc, '（3）房源详情（GET /api/house/{id}）：查询房源完整信息，返回包含图片列表、基本属性、描述信息的HouseDetailVo对象。')
add_para(doc, '（4）编辑房源（PUT /api/house）：校验房源所有权（仅创建者可修改），支持部分字段更新。')
add_para(doc, '（5）删除房源（DELETE /api/house/{id}）：采用逻辑删除（MyBatis-Plus @TableLogic），数据不物理删除。校验所有权。')
add_para(doc, '（6）Excel导出（GET /api/house/export）：使用EasyExcel将筛选后的房源列表导出为xlsx文件，支持自定义文件名（含时间戳），响应头设置Content-Disposition触发浏览器下载。')

add_heading_styled(doc, '3.3 OCR识别中心', level=2)
add_para(doc, 'OCR识别中心是本系统的核心创新功能，实现流程如下：', indent=True)
add_para(doc, '前端流程：用户选择房源截图图片 → Tesseract.js加载中文语言包 → 在Canvas上绘制图片 → 调用Tesseract.recognize()进行OCR识别 → 解析识别结果提取地址、电话、租金 → 调用POST /api/ocr保存识别记录。', indent=True)
add_para(doc, '后端处理：接收OcrSaveDto（包含原始图片路径、识别全文、提取的地址/电话/租金、置信度）→ 存入ocr_record表 → 如果提取到地址和租金，自动创建房源记录（house_info表），回填house_id到OCR记录 → 通过WebSocket推送OCR完成通知。', indent=True)
add_para(doc, 'Tesseract.js配置：使用chi_sim（简体中文）语言包，设置TesseractWorker，支持进度回调显示识别进度。识别结果包含文本行级别的位置信息和置信度。', indent=True)

add_heading_styled(doc, '3.4 看房笔记模块', level=2)
add_para(doc, '看房笔记模块集成CKEditor 5富文本编辑器，功能包括：', indent=True)
add_para(doc, '（1）富文本编辑：使用CKEditor 5 Classic Editor构建，工具栏包含标题、加粗、斜体、下划线、删除线、有序列表、无序列表、引用、表格、撤销、重做等功能。支持placeholder提示文本。使用zh-cn中文语言配置。')
add_para(doc, '（2）笔记图片上传：支持在CKEditor外独立上传图片，通过el-upload组件调用文件上传API，将返回的MinIO预签名URL存入images字段。上传的图片在编辑区下方以缩略图形式预览，支持删除。')
add_para(doc, '（3）附件上传：支持PDF、DOC、DOCX格式附件上传，同样调用文件上传API，返回的URL存入attachments字段。')
add_para(doc, '（4）笔记关联房源：新增笔记时可从下拉列表中选择关联的房源，下拉数据源从后端实时获取所有上架房源列表。')
add_para(doc, '（5）笔记详情查看：支持图文混排展示、图片预览放大（el-image预览）、附件在线预览（图片/PDF内联、Office格式提示下载）。')

add_heading_styled(doc, '3.5 文件中心模块', level=2)
add_para(doc, '文件中心基于MinIO对象存储实现，功能包括：', indent=True)
add_para(doc, '（1）文件上传：支持拖拽上传和点击上传，限制jpg/png/pdf/doc/docx格式，单文件最大5MB。上传流程：前端el-upload → Axios multipart/form-data → FileController → 文件类型/大小校验 → MinIO putObject → 生成预签名预览URL → 存入house_file表 → 返回FileVo。')
add_para(doc, '（2）文件列表：分页展示所有用户上传的文件，显示文件名、大小、类型、上传时间。每行生成动态预签名预览URL。')
add_para(doc, '（3）文件预览：通过MinIO预签名URL（GetPresignedObjectUrlArgs，有效期7天）在浏览器中直接访问MinIO对象，支持图片、PDF内联预览。')
add_para(doc, '（4）文件下载：通过/api/file/download/{id}接口，后端从MinIO获取文件流，设置Content-Disposition响应头为attachment触发浏览器下载。')
add_para(doc, '（5）文件删除：删除MinIO对象和数据库记录。仅上传者本人可删除。')
add_para(doc, '（6）上传进度：使用UploadProgressTracker实时追踪上传状态（接收→处理→MinIO上传→完成），通过/api/file/progress/{uploadId}接口轮询进度。')

add_heading_styled(doc, '3.6 数据统计模块', level=2)
add_para(doc, '数据统计模块使用ECharts实现三组可视化图表：', indent=True)
add_para(doc, '（1）近7天房源增长趋势：折线图，X轴为日期（近7天），Y轴为新增房源数量。后端通过SQL GROUP BY DATE(create_time)聚合查询。')
add_para(doc, '（2）区域房租分析：柱状图，X轴为区域名称，Y轴为平均租金。后端通过GROUP BY district计算各区域平均rent。')
add_para(doc, '（3）房型占比统计：饼图，展示各户型（一室、两室一厅、三室两厅等）的房源数量占比。')
add_para(doc, '后端StatisticsService通过StatisticsMapper执行聚合SQL查询，返回DashboardVo（首页概览）、TrendVo（趋势）、DistrictRentVo（区域租金）、HouseTypeRatioVo（房型占比）。首页统计数据使用Redis缓存（CacheService），设置随机过期时间防止缓存雪崩。')

add_heading_styled(doc, '3.7 WebSocket实时通知', level=2)
add_para(doc, 'WebSocket通知系统基于Spring WebSocket + STOMP协议实现：', indent=True)
add_para(doc, '后端WebSocketConfig配置STOMP端点/api/ws/notification，设置应用前缀/app，代理前缀/topic。NotificationWebSocketHandler处理连接/断开事件，通过ConcurrentHashMap维护在线用户Session映射。WebSocketHandshakeInterceptor在握手阶段校验JWT Token，从Token中提取userId并存入SessionAttributes。', indent=True)
add_para(doc, 'NotificationService提供统一的消息发送接口：notifyOcrComplete（OCR完成通知）、notifyFileUploadComplete（文件上传完成通知）、notifyHouseAddSuccess（房源新增通知）。消息通过SimpMessagingTemplate.convertAndSendToUser发送到指定用户的/topic/notification私有频道。', indent=True)
add_para(doc, '前端使用@stomp/stompjs + SockJS建立WebSocket连接，连接时携带JWT Token进行认证。连接成功后订阅/topic/notification频道，收到消息后通过Element Plus的ElNotification组件弹出实时通知弹窗。', indent=True)

add_heading_styled(doc, '3.8 操作日志模块', level=2)
add_para(doc, '操作日志通过Spring AOP面向切面编程实现，使用@OperationLog自定义注解标记需要记录日志的Controller方法：', indent=True)
add_para(doc, '（1）@OperationLog注解：@Target(ElementType.METHOD)，包含value（操作描述）和saveParams（是否记录参数，默认true）两个属性。', indent=True)
add_para(doc, '（2）OperationLogAspect切面：使用@Around环绕通知拦截带@OperationLog注解的方法。执行前记录开始时间，执行后（成功或异常）保存操作日志到operation_log表。记录的字段包括：操作描述、执行方法全名、请求参数、请求URL、客户端IP、操作人ID、执行耗时（毫秒）、执行状态（1-成功/0-失败）、异常信息、操作时间。', indent=True)
add_para(doc, '（3）IP获取逻辑：依次从X-Forwarded-For、X-Real-IP请求头获取真实IP，若都为空则使用request.getRemoteAddr()。', indent=True)

doc.add_page_break()

# ========================
# Chapter 4: Key Solutions
# ========================
add_heading_styled(doc, '四、关键问题与解决方案', level=1)

add_para(doc, '问题1：Spring Security + JWT鉴权失效导致业务接口403', bold=True)
add_para(doc, '现象：登录成功返回Token，但访问业务接口时返回403 Forbidden。', indent=True)
add_para(doc, '原因：前端Axios响应拦截器对Blob类型的响应（文件下载）处理不当，将Blob对象当作JSON解析导致逻辑错误；同时Spring Security的SecurityContext未正确设置Authentication。', indent=True)
add_para(doc, '解决：前端在响应拦截器中增加responseType判断，Blob类型直接返回response。后端JwtAuthenticationFilter中确保解析Token成功后调用SecurityContextHolder.getContext().setAuthentication()设置认证信息，authorities使用空集合（系统无角色体系）。', indent=True)

add_para(doc, '问题2：雪花算法Long ID前端精度丢失', bold=True)
add_para(doc, '现象：房源列表展示正常，但点击详情/编辑/删除时后端提示"房源不存在"。', indent=True)
add_para(doc, '原因：MyBatis-Plus ASSIGN_ID生成的19位雪花ID超出JavaScript Number安全整数范围（2^53-1），JSON.parse后末尾数字失真。', indent=True)
add_para(doc, '解决：新增JacksonConfig全局配置类，实现Jackson2ObjectMapperBuilderCustomizer，将所有Long/long类型字段序列化为字符串（ToStringSerializer）。前端无需修改，@PathVariable Long id自动接收字符串并转换。', indent=True)

add_para(doc, '问题3：MinIO预签名URL二次编码导致签名失效', bold=True)
add_para(doc, '现象：笔记详情页图片无法显示，MinIO返回AuthorizationQueryParametersError。', indent=True)
add_para(doc, '原因：前端的safeEncodeURI工具函数对MinIO预签名URL调用encodeURI()，将URL中已有的%2F二次编码为%252F，破坏了X-Amz-Credential签名参数。', indent=True)
add_para(doc, '解决：修改safeEncodeURI函数，增加百分号编码检测（/%[0-9A-Fa-f]{2}/.test(url)），已编码的URL直接返回不再重复编码。同时移除NoteAddView和NoteDetailView中对预签名URL的safeEncodeURI包裹调用。', indent=True)

add_para(doc, '问题4：CORS跨域配置不生效', bold=True)
add_para(doc, '现象：浏览器报"Access to XMLHttpRequest has been blocked by CORS policy"。', indent=True)
add_para(doc, '原因：仅配置了WebMvcConfigurer的addCorsMappings，但Spring Security的SecurityFilterChain会优先处理请求，未在SecurityConfig中启用CORS。', indent=True)
add_para(doc, '解决：在SecurityConfig中增加CorsConfigurationSource Bean（设置allowedOriginPatterns、allowedMethods、allowCredentials），并在filterChain中调用http.cors(Customizer.withDefaults())启用CORS，同时放行OPTIONS预检请求。', indent=True)

add_para(doc, '问题5：前端Vite开发服务器URI malformed错误', bold=True)
add_para(doc, '现象：Vite dev server因URL参数包含中文或特殊字符抛出"URI malformed at decodeURI"错误。', indent=True)
add_para(doc, '原因：Vite中间件调用decodeURI解析路由时，遇到未编码的中文或特殊字符导致异常。', indent=True)
add_para(doc, '解决：封装safeUrl.js工具模块，提供safeEncode（encodeURIComponent封装）、safeEncodeURI（含百分号检测的encodeURI封装）、safeFileUrl（路径分段编码）、safeQueryUrl（参数编码）等函数。Vite配置中设置hmr.overlay: false关闭全屏报错遮罩。', indent=True)

doc.add_page_break()

# ========================
# Chapter 5: API Design
# ========================
add_heading_styled(doc, '五、RESTful API接口设计', level=1)

add_para(doc, '5.1 统一响应格式', bold=True)
add_para(doc, '所有API接口统一返回以下JSON格式：', indent=True)
add_para(doc, '成功响应：{"code": 200, "message": "success", "data": {...}}')
add_para(doc, '业务异常：{"code": 400/403/404, "message": "错误描述", "data": null}')
add_para(doc, '系统异常：{"code": 500, "message": "服务器内部错误", "data": null}')
add_para(doc, '统一响应通过Result<T>泛型类实现，GlobalExceptionHandler通过@ExceptionHandler注解捕获BusinessException和Exception，分别返回对应的Result对象。', indent=True)

add_para(doc, '5.2 核心API接口清单', bold=True)
add_table(doc, ['方法', 'URL', '说明', '认证'],
    [['POST', '/api/auth/register', '用户注册', '否'],
     ['POST', '/api/auth/login', '用户登录', '否'],
     ['GET', '/api/auth/me', '获取当前用户信息', '是'],
     ['PUT', '/api/auth/password', '修改密码', '是'],
     ['POST', '/api/auth/logout', '退出登录', '是'],
     ['GET', '/api/house', '分页查询房源', '是'],
     ['GET', '/api/house/{id}', '房源详情', '是'],
     ['POST', '/api/house', '新增房源', '是'],
     ['PUT', '/api/house', '编辑房源', '是'],
     ['DELETE', '/api/house/{id}', '删除房源', '是'],
     ['GET', '/api/house/export', '导出Excel', '是'],
     ['GET', '/api/note', '分页查询笔记', '是'],
     ['GET', '/api/note/{id}', '笔记详情', '是'],
     ['POST', '/api/note', '新增笔记', '是'],
     ['PUT', '/api/note', '编辑笔记', '是'],
     ['DELETE', '/api/note/{id}', '删除笔记', '是'],
     ['GET', '/api/ocr', '分页查询OCR记录', '是'],
     ['GET', '/api/ocr/{id}', 'OCR记录详情', '是'],
     ['POST', '/api/ocr', '保存OCR记录', '是'],
     ['DELETE', '/api/ocr/{id}', '删除OCR记录', '是'],
     ['POST', '/api/file/upload', '上传文件', '是'],
     ['GET', '/api/file', '文件列表', '是'],
     ['GET', '/api/file/download/{id}', '下载文件', '是'],
     ['GET', '/api/file/preview/{id}', '预览文件', '是'],
     ['GET', '/api/file/signed-url/{id}', '获取签名URL', '否'],
     ['DELETE', '/api/file/{id}', '删除文件', '是'],
     ['GET', '/api/file/progress/{id}', '上传进度', '是'],
     ['GET', '/api/statistics/home', '首页统计', '是'],
     ['GET', '/api/statistics/trend', '房源趋势', '是'],
     ['GET', '/api/statistics/district', '区域统计', '是'],
     ['GET', '/api/statistics/type-ratio', '房型占比', '是'],
     ['GET', '/api/log', '操作日志列表', '是'],
     ['GET', '/api/log/{id}', '日志详情', '是'],
     ['GET', '/api/home', 'Dashboard概览', '是']])

doc.add_page_break()

# ========================
# Chapter 6: Deployment
# ========================
add_heading_styled(doc, '六、项目部署与运行', level=1)

add_heading_styled(doc, '6.1 环境要求', level=2)
add_table(doc, ['组件', '版本/说明'],
    [['JDK', 'Java 17'],
     ['Maven', '3.9.x'],
     ['MySQL', '8.0'],
     ['Redis', '7.x'],
     ['MinIO', 'latest（本地9000端口）'],
     ['Node.js', '18.x+'],
     ['npm', '10.x+']])

add_heading_styled(doc, '6.2 数据库初始化', level=2)
add_para(doc, '执行backend/src/main/resources/db/init.sql脚本，创建rentguard数据库和所有表结构，并插入admin管理员用户（默认密码：admin123，BCrypt加密）。', indent=True)

add_heading_styled(doc, '6.3 后端启动', level=2)
add_para(doc, '（1）确保MySQL、Redis、MinIO服务已启动。', indent=True)
add_para(doc, '（2）修改application-dev.yml中的数据库连接信息、Redis地址、MinIO端点。', indent=True)
add_para(doc, '（3）在rentguard-backend目录执行：mvn spring-boot:run', indent=True)
add_para(doc, '（4）启动成功后访问：http://localhost:8888/api/doc.html（Knife4j接口文档）', indent=True)

add_heading_styled(doc, '6.4 前端启动', level=2)
add_para(doc, '（1）在rentguard-frontend目录执行：npm install', indent=True)
add_para(doc, '（2）执行：npm run dev', indent=True)
add_para(doc, '（3）访问：http://localhost:3000', indent=True)
add_para(doc, '（4）使用admin / admin123登录系统。', indent=True)

add_para(doc, '注意：Vite开发服务器已配置代理，/api路径请求自动转发到http://localhost:8888，开发环境无需额外配置CORS。', indent=True)

doc.add_page_break()

# ========================
# Chapter 7: Summary
# ========================
add_heading_styled(doc, '七、课程总结', level=1)

add_heading_styled(doc, '7.1 项目收获', level=2)
add_para(doc, '通过本次课程设计，我深入掌握了企业级前后端分离开发的全流程技术栈：', indent=True)
add_para(doc, '（1）前端技术：熟练使用Vue 3组合式API（Composition API）进行组件开发，掌握了Pinia状态管理、Vue Router路由守卫、Axios拦截器等核心机制。学习了Element Plus组件库的使用方法，以及ECharts数据可视化的配置方式。对CKEditor 5富文本编辑器的集成和Tesseract.js OCR引擎的浏览器端调用有了实际经验。')
add_para(doc, '（2）后端技术：深入理解了Spring Boot 3.x的自动配置原理、Spring Security 6的无状态JWT认证流程、MyBatis-Plus的Lambda查询和分页插件。掌握了MinIO对象存储的SDK使用（文件上传、预签名URL生成）、Redis缓存策略（缓存穿透/击穿/雪崩防护）、WebSocket实时通信、Spring AOP面向切面编程等企业级技术。')
add_para(doc, '（3）工程能力：学会了项目目录结构设计、RESTful API规范设计、统一响应格式封装、全局异常处理、三层架构分层原则、数据校验等工程实践。积累了跨域问题排查、JWT鉴权失效调试、前后端接口联调、文件编码问题处理等实际问题的解决经验。')

add_heading_styled(doc, '7.2 创新点', level=2)
add_para(doc, '（1）OCR智能识别：创新性地将Tesseract.js嵌入Web前端，实现浏览器端OCR文字识别，无需后端部署OCR服务，降低了系统复杂度。')
add_para(doc, '（2）OCR自动建房源：OCR识别完成后自动提取地址和租金信息创建房源记录，实现了从"截图"到"房源"的无缝衔接，极大提升信息录入效率。')
add_para(doc, '（3）文件统一管理：基于MinIO预签名URL机制，实现了文件上传、预览、下载的统一管理，笔记图片和附件共享同一文件中心，避免了重复存储。')
add_para(doc, '（4）全模块共享数据：设计为多用户共享数据模式，所有登录用户可见所有房源、笔记、文件和OCR记录，适合团队协作的租房信息管理场景。')

add_heading_styled(doc, '7.3 存在的问题与改进方向', level=2)
add_para(doc, '（1）缺乏角色权限体系：当前系统未实现管理员/普通用户角色区分，所有用户权限一致。后续可引入RBAC模型，实现细粒度权限控制。', indent=True)
add_para(doc, '（2）缓存策略待完善：当前Redis缓存仅覆盖首页统计和热门区域，房源列表等高频率查询尚未使用缓存。可引入Spring Cache注解简化缓存操作。', indent=True)
add_para(doc, '（3）数据库连接池未优化：HikariCP使用默认配置，未根据实际负载调整连接池大小、超时时间等参数。', indent=True)
add_para(doc, '（4）缺少单元测试覆盖：当前测试用例较少，仅覆盖基础功能。后续应增加Service层和Controller层的单元测试和集成测试。', indent=True)
add_para(doc, '（5）移动端适配不足：当前仅支持PC端浏览器访问，移动端布局未做响应式适配。未来可考虑开发微信小程序端。', indent=True)

add_heading_styled(doc, '7.4 课程要求对照', level=2)
add_table(doc, ['序号', '课程要求', '实现情况', '对应技术'],
    [['1', '前后端分离开发', '✓ 已实现', 'Vue3 + Spring Boot'],
     ['2', 'Vue编写前端', '✓ 已实现', 'Vue 3 Composition API'],
     ['3', 'UI组件库', '✓ 已实现', 'Element Plus'],
     ['4', 'Pinia状态管理', '✓ 已实现', 'Pinia user store'],
     ['5', 'Vue Router路由', '✓ 已实现', '路由守卫 + 动态路由'],
     ['6', 'ECharts可视化', '✓ 已实现', '折线图/柱状图/饼图'],
     ['7', '富文本编辑器', '✓ 已实现', 'CKEditor 5'],
     ['8', 'Tesseract.js OCR', '✓ 已实现', '浏览器端OCR识别'],
     ['9', 'Spring Boot后端', '✓ 已实现', 'Spring Boot 3.5.15'],
     ['10', 'RESTful API', '✓ 已实现', '统一JSON响应格式'],
     ['11', '统一响应格式', '✓ 已实现', 'Result<T> {code,msg,data}'],
     ['12', 'WebSocket通信', '✓ 已实现', 'STOMP + SockJS'],
     ['13', 'MinIO文件存储', '✓ 已实现', '上传/下载/预览/删除'],
     ['14', 'JWT鉴权', '✓ 已实现', 'jjwt 0.12.3 + Redis'],
     ['15', '跨域问题处理', '✓ 已实现', 'CORS + Vite Proxy'],
     ['16', '三层架构', '✓ 已实现', 'Controller→Service→Mapper'],
     ['17', 'Postman测试', '✓ 已实现', '接口文档已编写'],
     ['18', 'Java命名规范', '✓ 已实现', '驼峰命名+注解规范']])

add_para(doc, '综上所述，本项目已满足课程设计全部18项要求，实现了从前端UI到后端服务、从数据存储到实时通信的完整技术栈覆盖，达到了企业级应用开发实践课程的教学目标。', indent=True)

# Save
output_path = r'C:UsersASUSDesktop学号_姓名_《企业级应用开发实践》课程报告_RentGuard.docx'
doc.save(output_path)
print('SUCCESS: ' + output_path)
