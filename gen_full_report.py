# -*- coding: utf-8 -*-
import os, sys
sys.stdout.reconfigure(encoding="utf-8")
from docx import Document
from docx.shared import Pt, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn

doc = Document()
for s in doc.sections:
    s.top_margin = Cm(2.54); s.bottom_margin = Cm(2.54)
    s.left_margin = Cm(3.17); s.right_margin = Cm(3.17)
style = doc.styles["Normal"]
style.font.name = "宋体"; style.font.size = Pt(12)
style.element.rPr.rFonts.set(qn("w:eastAsia"), "宋体")
style.paragraph_format.line_spacing = 1.5

def h1(t):
    h = doc.add_heading(t, level=1)
    for r in h.runs: r.font.name="黑体"; r.element.rPr.rFonts.set(qn("w:eastAsia"),"黑体"); r.font.size=Pt(16)

def h2(t):
    h = doc.add_heading(t, level=2)
    for r in h.runs: r.font.name="黑体"; r.element.rPr.rFonts.set(qn("w:eastAsia"),"黑体"); r.font.size=Pt(14)

def body(t, indent=True):
    p = doc.add_paragraph()
    if indent: p.paragraph_format.first_line_indent = Pt(24)
    r = p.add_run(t); r.font.name="宋体"; r.element.rPr.rFonts.set(qn("w:eastAsia"),"宋体"); r.font.size=Pt(12)

def tbl(headers, rows):
    t = doc.add_table(rows=1+len(rows), cols=len(headers), style="Table Grid")
    t.alignment = WD_TABLE_ALIGNMENT.CENTER
    for i,h in enumerate(headers):
        c=t.rows[0].cells[i]; c.text=h
        for p in c.paragraphs:
            for r in p.runs: r.bold=True; r.font.size=Pt(9)
    for ri,row in enumerate(rows):
        for ci,v in enumerate(row):
            c=t.rows[ri+1].cells[ci]; c.text=str(v)
            for p in c.paragraphs:
                for r in p.runs: r.font.size=Pt(9)
    doc.add_paragraph()

# ===== COVER =====
for _ in range(5): doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run("企业级应用开发实践"); r.font.size=Pt(26); r.bold=True; r.font.name="黑体"
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run("课程设计报告"); r.font.size=Pt(26); r.bold=True; r.font.name="黑体"
doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run("RentGuard 智能租房管理系统"); r.font.size=Pt(18); r.font.name="黑体"
for _ in range(3): doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run("学号：______________  姓名：______________"); r.font.size=Pt(14)
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run("2026年6月"); r.font.size=Pt(14)
doc.add_page_break()

# ===== PART 1: 项目分析 =====
h1("第一部分  项目分析")
h2("1.1 项目背景")
body("随着城市化进程加速和人口流动频繁，租房已成为城市居民的重要居住方式。然而租房市场存在信息不对称、虚假房源泛滥、中介费用高昂等问题。传统房源管理依赖中介门店或分类信息网站，缺乏智能化信息采集和管理手段。RentGuard旨在通过OCR识别、富文本笔记、文件管理、数据可视化等功能，为租房者提供一站式的房源信息管理解决方案。")
h2("1.2 项目目标")
body("构建一个前后端分离的智能租房管理系统，实现：用户认证（JWT鉴权）、房源CRUD（分页/筛选/Excel导出）、Tesseract.js浏览器端OCR识别、CKEditor5富文本看房笔记、MinIO文件管理（上传/预览/下载）、ECharts数据可视化（趋势图/柱状图/饼图）、WebSocket实时通知、AOP操作日志自动记录。")
h2("1.3 技术选型")
body("前端技术栈：Vue 3 + Vite + Element Plus 2.5.6 + Pinia 2.1.7 + Vue Router 4 + Axios + ECharts 5.5.0 + CKEditor5 41.1.0 + Tesseract.js 5.0.4。后端技术栈：Spring Boot 3.5.15 + Spring Security 6 + JWT(jjwt 0.12.3) + MyBatis-Plus 3.5.5 + Redis + MinIO 8.5.7 + WebSocket(STOMP) + EasyExcel 3.3.3。数据库：MySQL 8.0（InnoDB引擎，utf8mb4字符集）。")
h2("1.4 系统架构设计")
body("系统采用B/S前后端分离架构。前端Vue 3通过Axios发送HTTP请求到Spring Boot后端（端口8888，context-path:/api），通过Vite开发服务器代理（proxy配置）解决开发环境跨域问题。后端严格遵循三层架构：Controller层负责HTTP请求响应和参数校验（@Valid），Service层负责业务逻辑处理和事务管理（@Transactional），Mapper层基于MyBatis-Plus的BaseMapper进行数据持久化操作。数据层使用MySQL存储业务数据，Redis缓存热点数据（首页统计、用户登录信息），MinIO存储文件对象（图片、文档、附件）。WebSocket基于STOMP over SockJS协议实现实时消息推送。系统安全方面通过Spring Security + JWT实现无状态认证，CorsConfigurationSource + Vite Proxy双重机制解决跨域问题。")
doc.add_page_break()

# ===== PART 2: 数据库设计 =====
h1("第二部分  数据库设计")
h2("2.1 概述")
body("系统使用MySQL 8.0数据库，共设计6张核心表。所有表使用InnoDB引擎，字符集utf8mb4。主键采用MyBatis-Plus ASSIGN_ID雪花算法自动生成19位唯一ID。逻辑删除通过deleted字段和@TableLogic注解实现。审计字段（create_time、update_time）通过@TableField自动填充。")

h2("2.2 E-R图说明")
body("系统核心实体包括：用户(sys_user)、房源(house_info)、看房笔记(house_note)、文件(house_file)、OCR记录(ocr_record)、操作日志(operation_log)。主要关系：一个用户可创建多个房源(1:N)、多个看房笔记(1:N)、多个文件(1:N)、多条OCR记录(1:N)；一个房源可关联多条看房笔记(1:N)和多个文件(1:N)；一条OCR记录可关联一个房源(N:1)。")

# Tables
tables_data = [
    ("表2-1 sys_user 用户表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","用户唯一标识"],
        ["username","VARCHAR","50","否","UNIQUE,NOT NULL","登录用户名"],
        ["password","VARCHAR","255","否","NOT NULL","BCrypt加密密码"],
        ["nickname","VARCHAR","50","否","","显示昵称"],
        ["phone","VARCHAR","20","否","INDEX","手机号"],
        ["email","VARCHAR","100","否","","电子邮箱"],
        ["avatar","VARCHAR","500","否","","头像URL"],
        ["status","TINYINT","1","否","DEFAULT 1","0-禁用,1-启用"],
        ["last_login_time","DATETIME","","否","","最后登录时间"],
        ["create_time","DATETIME","","否","NOT NULL","创建时间"],
        ["update_time","DATETIME","","否","NOT NULL","更新时间"],
        ["deleted","TINYINT","1","否","DEFAULT 0","逻辑删除"]
    ]),
    ("表2-2 house_info 房源信息表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","房源唯一标识"],
        ["title","VARCHAR","200","否","NOT NULL","房源标题"],
        ["address","VARCHAR","500","否","NOT NULL","详细地址"],
        ["district","VARCHAR","100","否","INDEX","所属区域"],
        ["rent","DECIMAL","10,2","否","NOT NULL,INDEX","月租金(元)"],
        ["area","DECIMAL","10,2","否","","面积(m2)"],
        ["house_type","VARCHAR","50","否","","户型"],
        ["floor_info","VARCHAR","50","否","","楼层信息"],
        ["decoration","VARCHAR","50","否","","装修情况"],
        ["orientation","VARCHAR","50","否","","朝向"],
        ["contact_phone","VARCHAR","20","否","","联系电话"],
        ["description","TEXT","","否","","房源描述"],
        ["images","TEXT","","否","","图片URL JSON"],
        ["status","TINYINT","1","否","DEFAULT 1","0-下架,1-上架"],
        ["user_id","BIGINT","20","否","NOT NULL,INDEX","发布用户ID"],
        ["view_count","INT","","否","DEFAULT 0","浏览次数"],
        ["create_time","DATETIME","","否","NOT NULL,INDEX","创建时间"],
        ["update_time","DATETIME","","否","NOT NULL","更新时间"],
        ["deleted","TINYINT","1","否","DEFAULT 0","逻辑删除"]
    ]),
    ("表2-3 house_note 看房笔记表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","笔记标识"],
        ["house_id","BIGINT","20","否","","关联房源ID"],
        ["title","VARCHAR","200","否","","笔记标题"],
        ["content","LONGTEXT","","否","","CKEditor5 HTML"],
        ["images","TEXT","","否","","图片URL JSON"],
        ["attachments","TEXT","","否","","附件URL JSON"],
        ["user_id","BIGINT","20","否","","创建用户ID"],
        ["create_time","DATETIME","","否","NOT NULL","创建时间"],
        ["update_time","DATETIME","","否","NOT NULL","更新时间"],
        ["deleted","TINYINT","1","否","DEFAULT 0","逻辑删除"]
    ]),
    ("表2-4 house_file 文件表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","文件标识"],
        ["file_name","VARCHAR","255","否","","存储文件名"],
        ["original_name","VARCHAR","255","否","","原始文件名"],
        ["object_name","VARCHAR","255","否","INDEX","MinIO对象名(UUID)"],
        ["extension","VARCHAR","20","否","","文件扩展名"],
        ["content_type","VARCHAR","100","否","","MIME类型"],
        ["file_path","VARCHAR","500","否","","存储路径"],
        ["file_size","BIGINT","20","否","","文件大小(字节)"],
        ["bucket","VARCHAR","100","否","DEFAULT","MinIO存储桶"],
        ["house_id","BIGINT","20","否","INDEX","关联房源ID"],
        ["note_id","BIGINT","20","否","INDEX","关联笔记ID"],
        ["user_id","BIGINT","20","否","NOT NULL","上传用户ID"],
        ["create_time","DATETIME","","否","NOT NULL","创建时间"],
        ["deleted","TINYINT","1","否","DEFAULT 0","逻辑删除"]
    ]),
    ("表2-5 ocr_record OCR记录表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","记录标识"],
        ["user_id","BIGINT","20","否","NOT NULL,INDEX","操作用户ID"],
        ["original_image","VARCHAR","500","否","NOT NULL","原始图片路径"],
        ["recognized_text","TEXT","","否","","识别原始全文"],
        ["extracted_address","VARCHAR","500","否","","提取的地址"],
        ["extracted_phone","VARCHAR","50","否","","提取的电话"],
        ["extracted_rent","VARCHAR","50","否","","提取的租金"],
        ["confidence","DECIMAL","5,2","否","","置信度(0-100)"],
        ["house_id","BIGINT","20","否","INDEX","关联房源ID"],
        ["create_time","DATETIME","","否","NOT NULL","创建时间"],
        ["deleted","TINYINT","1","否","DEFAULT 0","逻辑删除"]
    ]),
    ("表2-6 operation_log 操作日志表", [
        ["id","BIGINT","20","是","AUTO_INCREMENT","日志标识"],
        ["user_id","BIGINT","20","否","INDEX","操作人ID"],
        ["username","VARCHAR","50","否","","操作人用户名"],
        ["operation","VARCHAR","100","否","NOT NULL,INDEX","操作描述"],
        ["method","VARCHAR","200","否","","执行方法全名"],
        ["params","TEXT","","否","","请求参数"],
        ["ip","VARCHAR","50","否","","客户端IP"],
        ["duration","BIGINT","20","否","","执行耗时(毫秒)"],
        ["result","TEXT","","否","","执行结果"],
        ["create_time","DATETIME","","否","NOT NULL,INDEX","创建时间"]
    ]),
]

hdrs = ["字段名","类型","长度","主键","约束","说明"]
for tname, rows in tables_data:
    h2(tname)
    body("功能说明：" + tname.split(" ",1)[1])
    tbl(hdrs, rows)
doc.add_page_break()

# ===== PART 3: 功能模块 =====
h1("第三部分  功能模块实现")
modules = [
    ("3.1 用户认证模块","提供用户注册、登录、退出、获取当前用户信息和修改密码功能。注册时校验用户名唯一性和格式（4-20位字母数字），密码采用BCrypt算法加密存储。登录成功后生成JWT Token（含userId和username，24小时有效期，支持过期前30分钟滑动刷新），Token和用户信息缓存至Redis。JwtAuthenticationFilter继承OncePerRequestFilter，从Authorization头提取Bearer Token，解析验证后设置SecurityContext（UsernamePasswordAuthenticationToken，principal为userId）。SecurityConfig配置：CORS跨域（allowedOriginPatterns）、CSRF禁用、Session无状态（STATELESS）、接口权限控制（登录/注册/签名URL放行permitAll，其余需认证authenticated）。"),
    ("3.2 房源管理模块","完整的CRUD操作：分页查询支持多条件动态筛选（关键字匹配标题和地址、区域筛选、租金范围、户型、状态），支持按创建时间升序/降序排列。新增房源通过@Valid校验数据合法性，自动设置userId和createTime。编辑房源时校验所有权（仅创建者可修改，否则返回403）。删除采用逻辑删除（MyBatis-Plus @TableLogic），数据不物理删除。详情接口返回完整房源信息（图片列表、基本属性、描述、浏览次数等）。Excel导出使用EasyExcel.write()将筛选结果写入xlsx文件，通过Content-Disposition响应头触发浏览器下载。"),
    ("3.3 OCR识别模块","前端使用Tesseract.js v5在浏览器端进行OCR文字识别，加载chi_sim简体中文语言包。用户上传房源截图后，在Canvas上绘制图片，调用Tesseract.recognize(image, 'chi_sim')进行识别，通过正则表达式提取地址、电话、租金等关键信息。后端接收识别结果（OcrSaveDto）存入ocr_record表。若提取的地址（extractedAddress）和租金（extractedRent）均不为空，自动创建房源记录（HouseInfo：title=address，rent=new BigDecimal(rentStr)，userId=当前用户，status=1上架），回填houseId到OCR记录，通过WebSocket推送OCR完成通知。"),
    ("3.4 看房笔记模块","集成CKEditor 5 Classic Editor，zh-cn中文语言配置，自定义toolbar（heading/bold/italic/underline/strikethrough/bulletedList/numberedList/blockQuote/insertTable/undo/redo）。支持独立上传笔记图片和附件（PDF/DOC/DOCX格式），调用文件上传API存入MinIO对象存储。新增笔记时可从下拉列表选择关联房源（下拉数据源来自后端上架房源列表接口）。笔记列表通过联表查询填充房源标题和区域信息。笔记详情页图片通过MinIO预签名URL展示，支持el-image预览放大；附件支持内联预览（图片/PDF）或提示下载（Office格式）。"),
    ("3.5 文件中心模块","基于MinIO对象存储，支持jpg/png/pdf/doc/docx五种格式，单文件限制5MB（前端+后端双重校验）。上传流程：el-upload组件 → FormData封装 → FileController → 扩展名白名单校验+大小校验 → MinIO putObject（bucket=rentguard）→ 存入house_file表 → 生成7天有效期预签名URL → 返回FileVo。文件列表对所有登录用户共享（列表查询不按userId过滤）。文件预览和下载通过MinIO预签名URL（GetPresignedObjectUrlArgs）实现，无需文件流经过后端中转。上传进度通过UploadProgressTracker（ConcurrentHashMap）实时追踪，前端轮询/api/file/progress/{uploadId}接口。删除操作仅限上传者本人（保留userId所有权校验）。"),
    ("3.6 数据统计模块","提供四组ECharts可视化图表：近7天房源增长趋势（折线图，smooth曲线，数据通过SQL GROUP BY DATE(create_time)聚合查询）、区域平均租金分布（柱状图，渐变色，GROUP BY district计算AVG(rent)）、房型占比（南丁格尔玫瑰饼图，GROUP BY house_type计算COUNT）、OCR使用次数统计（折线图）。首页Dashboard展示四项核心指标卡片（总房源数/总用户数/本月新增/OCR总次数），数据通过HomeCacheService缓存至Redis（使用CacheService.setWithRandomTtl设置随机TTL，基础TTL加减随机值，防止缓存雪崩）。热门区域和最新房源列表同步返回。"),
    ("3.7 WebSocket实时通知","基于Spring WebSocket + STOMP over SockJS协议实现。端点配置：/api/ws/notification（WebSocketConfig注册STOMP端点，allowedOriginPatterns放行，withSockJS启用兼容）。握手认证：WebSocketHandshakeInterceptor在beforeHandshake中从请求参数提取JWT Token，解析userId存入SessionAttributes。在线用户管理：NotificationWebSocketHandler通过ConcurrentHashMap维护用户Session映射。三种通知类型：OCR_COMPLETE（OCR识别完成，含识别地址）、FILE_UPLOAD_COMPLETE（文件上传完成，含文件ID和名称）、HOUSE_ADD_SUCCESS（房源新增成功，含房源ID和标题）。消息通过SimpMessagingTemplate.convertAndSendToUser()发送到用户的/topic/notification私有频道。前端通过ElNotification组件弹出实时通知弹窗。"),
    ("3.8 操作日志模块","通过Spring AOP面向切面编程实现操作审计自动化。@OperationLog自定义注解（@Target(ElementType.METHOD)，属性：value操作描述、saveParams是否记录参数）标记在需要审计的Controller方法上。OperationLogAspect使用@Around(\"@annotation(com.rentguard.annotation.OperationLog)\")环绕通知拦截方法调用。记录信息包括：操作描述（从注解value获取）、执行方法全名（MethodSignature.getDeclaringTypeName()+\".\"+getName()）、请求参数（Arrays.toString(joinPoint.getArgs())，可通过saveParams=false关闭）、请求URL（HttpServletRequest.getRequestURI()）、客户端IP（依次尝试X-Forwarded-For、X-Real-IP请求头，兜底使用getRemoteAddr()）、执行耗时（System.currentTimeMillis()-startTime，单位毫秒）、操作状态（1-成功/0-失败，成功在joinPoint.proceed()后记录，异常在catch块记录）、异常信息（e.getMessage()）、操作时间（LocalDateTime.now()）。日志保存使用独立try-catch包裹，确保日志记录失败不影响业务操作。"),
]
for title, desc in modules:
    h2(title)
    body(desc)
doc.add_page_break()

# ===== PART 4: 关键代码 =====
h1("第四部分  关键代码说明")
codes = [
    ("4.1 JWT认证过滤器","JwtAuthenticationFilter.java","继承OncePerRequestFilter，从Authorization请求头提取Bearer Token，调用JwtUtil解析验证Token（HMAC-SHA256算法，验证签名和过期时间），验证通过后设置SecurityContextHolder.getContext().setAuthentication()。principal设置为userId（Long类型），authorities使用空集合（系统无角色体系）。支持Token过期前30分钟自动刷新，刷新后的新Token通过响应头返回前端。"),
    ("4.2 MinIO文件上传","FileServiceImpl.java","uploadFile()方法：校验文件扩展名（ALLOWED_EXTENSIONS白名单：jpg/jpeg/png/pdf/doc/docx）和文件大小（MAX_FILE_SIZE=5MB）→ 生成UUID对象名（UUID.randomUUID().replace(\"-\",\"\")+ \".\" + extension）→ minioClient.putObject(PutObjectArgs.builder().bucket(minioConfig.getBucket()).object(objectName).stream(inputStream, fileSize, -1).contentType(contentType).build())上传到MinIO的rentguard存储桶 → 构建HouseFile实体（fileName/originalName/objectName/extension/contentType/filePath/fileSize/userId）→ houseFileMapper.insert()入库 → 通过minioClient.getPresignedObjectUrl(GetPresignedObjectUrlArgs.builder().bucket().object().method(Method.GET).expiry(604800).region(getRegion()).build())生成7天有效期的预签名URL。"),
    ("4.3 OCR自动创建房源","OcrRecordServiceImpl.java","saveRecord()方法：接收OcrSaveDto（originalImage/recognizedText/extractedAddress/extractedPhone/extractedRent/confidence/houseId）→ 构建OcrRecord实体 → ocrRecordMapper.insert()保存 → 判断extractedAddress和extractedRent是否均不为空 → 若是，构建HouseInfo实体（title=address, rent=new BigDecimal(rentStr), userId=当前用户, status=1上架, createTime/updateTime=LocalDateTime.now()）→ houseInfoMapper.insert()创建房源 → record.setHouseId(house.getId())回填关联房源ID → ocrRecordMapper.updateById(record)更新OCR记录 → notificationService.notifyOcrComplete()推送WebSocket通知。extractDistrict()方法从地址中匹配朝阳区/海淀区/东城区/西城区等区域关键词。"),
    ("4.4 统一响应Result","Result.java","泛型类Result<T>包含三个字段：code（Integer状态码）、message（String提示信息）、data（T数据）。提供静态工厂方法：Result.success()返回code=200、message=\"success\"、data=null的Result；Result.success(T data)返回带数据的成功响应；Result.success(String message, T data)返回自定义消息的成功响应；Result.error(int code, String message)返回错误响应。所有Controller方法统一返回Result<T>类型，由Spring MVC自动序列化为JSON。"),
    ("4.5 全局异常处理","GlobalExceptionHandler.java","@RestControllerAdvice注解的全局异常处理器。@ExceptionHandler(BusinessException.class)：捕获业务异常，从BusinessException中获取code和message，返回Result.error(code, message)。@ExceptionHandler(MethodArgumentNotValidException.class)：捕获@Valid参数校验失败异常，提取FieldError列表，返回Result.error(400, 具体的校验错误信息)。@ExceptionHandler(Exception.class)：兜底捕获所有未处理异常，打印完整堆栈日志，返回Result.error(500, \"服务器内部错误\")。"),
]
for title, file, desc in codes:
    h2(title)
    body("文件：" + file, indent=False)
    body(desc)
    body("【请在此处插入对应代码截图】", indent=False)
doc.add_page_break()

# ===== PART 5: 运行截图 =====
h1("第五部分  系统运行截图")
body("以下为系统各功能页面的运行截图位置。请在本地启动前后端服务后，截取对应页面截图替换下方占位区域。", indent=False)
screenshots = [
    ("5.1 登录页面","http://localhost:3000/login","用户登录界面，包含用户名和密码输入框，登录按钮，表单验证和错误提示。"),
    ("5.2 首页Dashboard","http://localhost:3000/home","展示总房源数/总用户数/本月新增/OCR总次数四项指标卡片，最新房源列表，热门区域展示。"),
    ("5.3 房源管理列表","http://localhost:3000/house","分页表格展示所有房源，顶部搜索栏（关键字/区域/租金范围/户型/状态筛选），Excel导出按钮，操作列（详情/编辑/删除）。"),
    ("5.4 房源详情页","http://localhost:3000/house/:id","图片轮播展示，房源基本信息描述列表（租金/面积/户型/楼层/装修/朝向等），房源描述文字，操作按钮（编辑/写笔记/查看笔记/返回）。"),
    ("5.5 OCR识别中心","http://localhost:3000/ocr","左侧上传图片区域，中间OCR识别结果展示（提取的地址/电话/租金/置信度），右侧识别历史记录列表。"),
    ("5.6 看房笔记列表","http://localhost:3000/note","分页表格展示笔记列表（标题/关联房源/内容摘要/创建时间），新增笔记按钮，操作列（详情/编辑/删除）。"),
    ("5.7 笔记详情页","http://localhost:3000/note/:id","CKEditor5富文本内容渲染展示，图片预览区域（el-image支持预览放大），附件列表（支持内联预览和下载）。"),
    ("5.8 文件中心","http://localhost:3000/file","拖拽上传区域，文件列表表格（文件名/大小/类型/上传时间），上传进度条，操作列（预览/下载/删除）。"),
    ("5.9 数据统计页","http://localhost:3000/statistics","ECharts可视化图表：近7天趋势图（折线图）、区域租金分布（柱状图）、房型占比（饼图）。"),
    ("5.10 操作日志页","http://localhost:3000/log","操作日志分页列表，显示操作类型/请求URL/客户端IP/执行耗时/操作状态/操作时间。"),
]
for title, url, desc in screenshots:
    h2(title)
    body("页面URL：" + url, indent=False)
    body(desc)
    body("【请在此处插入页面运行截图】", indent=False)
doc.add_page_break()

# ===== PART 6: 课程总结 =====
h1("第六部分  课程总结")
h2("6.1 开发收获")
body("通过本次企业级应用开发实践课程设计，我全面深入地掌握了前后端分离架构下的全栈开发技术体系。在前端方面，熟练使用Vue 3组合式API（Composition API）进行组件开发，掌握了ref/reactive响应式数据绑定、computed计算属性、watch侦听器、生命周期钩子等核心概念。实践了Pinia状态管理（defineStore定义Store、storeToRefs保持响应性、localStorage持久化Token和用户信息）、Vue Router路由管理（路由守卫beforeEach实现登录拦截、动态路由注册）、Axios HTTP客户端封装（请求拦截器自动携带JWT Token、响应拦截器统一错误处理、Blob文件下载特殊处理responseType判断）。学习了Element Plus组件库的丰富组件（el-table分页排序筛选、el-form表单校验规则、el-upload拖拽上传进度、el-dialog弹窗交互、el-image图片预览放大、el-pagination分页器、el-select下拉选择器等），以及ECharts数据可视化图表的配置与交互（折线图smooth平滑曲线、柱状图渐变色配色、饼图南丁格尔玫瑰图样式、tooltip提示框、legend图例）。对CKEditor 5富文本编辑器的toolbar定制（heading/bold/italic/underline/strikethrough/bulletedList/numberedList/blockQuote/insertTable/undo/redo）、zh-cn中文语言配置、editorReady事件处理，以及Tesseract.js OCR引擎的Web Worker多线程调用、chi_sim中文语言包加载、识别进度回调、结果文本解析有了深入的实际应用经验。")
body("在后端方面，深入理解了Spring Boot 3.5.15的自动配置原理和起步依赖机制，掌握了Spring Security 6的无状态JWT认证流程——从SecurityFilterChain Bean配置（cors/csrf/sessionManagement/authorizeHttpRequests）、CorsConfigurationSource跨域Bean定义（allowedOriginPatterns/allowedMethods/allowCredentials/maxAge）、OncePerRequestFilter自定义JWT过滤器（extractToken提取Bearer Token→jwtUtil.getUserIdFromToken解析→jwtUtil.validateToken验证→new UsernamePasswordAuthenticationToken(userId,null,emptyList())构建认证对象→SecurityContextHolder.getContext().setAuthentication()设置上下文）。通过MyBatis-Plus的实践，熟悉了LambdaQueryWrapper动态查询构建（eq/ne/gt/ge/lt/le/like/between/or/and嵌套条件）、Page分页查询对象（自动计算total/pages/current/size）、@TableLogic逻辑删除标记（deleted字段自动拼接WHERE deleted=0）、@TableField自动填充（FieldFill.INSERT/INSERT_UPDATE配合MetaObjectHandler）、ASSIGN_ID雪花主键策略等高级特性。学习了MinIO对象存储SDK的完整使用（PutObject上传文件流、GetObject下载文件流、GetPresignedObjectUrl生成预签名URL、RemoveObject删除对象、builder模式链式调用），Redis作为缓存中间件的基础操作（StringRedisTemplate操作字符串、Jackson2JsonRedisSerializer序列化配置注册JavaTimeModule支持LocalDateTime、随机TTL防止缓存雪崩），Spring WebSocket基于STOMP协议的实时通信实现（WebSocketConfig注册端点configureMessageBroker设置代理前缀、HandshakeInterceptor握手认证beforeHandshake提取Token、SimpMessagingTemplate.convertAndSendToUser向指定用户发送消息），Spring AOP面向切面编程（@Aspect+@Component声明切面、@Around环绕通知拦截方法调用、ProceedingJoinPoint.proceed()执行原方法、MethodSignature获取方法元信息、RequestContextHolder获取HttpServletRequest、自定义@OperationLog注解驱动切面逻辑）。")
body("在工程实践方面，收获了项目目录结构的规范化设计（按功能模块分包controller/service/mapper/entity/dto/vo/config/filter/aspect）、RESTful API接口规范设计（资源导向URL命名如/api/house、HTTP方法语义化GET查询/POST新增/PUT修改/DELETE删除）、统一响应格式封装（Result<T>泛型类code+message+data三段式）、全局异常处理（@RestControllerAdvice+@ExceptionHandler分层捕获BusinessException/MethodArgumentNotValidException/Exception）、数据校验（@Valid+Jakarta Validation注解@NotBlank/@NotNull/@Size/@Pattern/@DecimalMin）、前后端接口联调与问题排查（CORS跨域配置不生效、JWT鉴权403失效、雪花ID精度丢失、MinIO签名URL二次编码、Vite URI malformed错误）等实际工程问题的诊断与解决经验。")
h2("6.2 技术难点与解决方案")
body("(1) JWT鉴权失效403问题：登录成功后访问业务接口返回403 Forbidden。排查发现JwtAuthenticationFilter已正确解析Token并设置SecurityContext，但前端Axios响应拦截器对Blob类型的文件下载响应错误地当作JSON对象解析（res.code恒为undefined）。解决方案：在响应拦截器中增加response.config.responseType==='blob'判断，Blob类型直接return response不进入业务状态码判断逻辑。")
body("(2) 雪花算法Long ID前端精度丢失：MyBatis-Plus ASSIGN_ID生成的19位雪花ID（如2067278913669799938）超出JavaScript Number安全整数范围（2^53-1≈9007199254740992），JSON.parse后末尾数字失真，导致详情/编辑/删除接口的路径参数（@PathVariable Long id）与实际数据库ID不匹配，后端查询返回null提示\"房源不存在\"。解决方案：新增JacksonConfig全局配置类实现Jackson2ObjectMapperBuilderCustomizer，将Long/long类型字段序列化为String（ToStringSerializer），@PathVariable自动接收前端传来的字符串ID并转换为Long类型。")
body("(3) MinIO预签名URL二次编码导致签名失效：前端safeUrl.js工具模块的safeEncodeURI函数对MinIO预签名URL（已包含%2F等百分号编码字符）调用encodeURI()，将百分号%二次编码为%25，%2F变为%252F，破坏了X-Amz-Credential签名参数的格式（MinIO期望minioadmin%2F20260618%2Fus-east-1%2Fs3%2Faws4_request，实际收到minioadmin%252F20260618%252Fus-east-1%252Fs3%252Faws4_request），导致MinIO返回HTTP 400 AuthorizationQueryParametersError。解决方案：修改safeEncodeURI函数增加百分号编码检测（正则/%[0-9A-Fa-f]{2}/.test(url)），若URL已包含百分号编码则直接返回原始URL不调用encodeURI()；同时移除NoteAddView.vue和NoteDetailView.vue中对预签名URL的safeEncodeURI包裹调用（6处），确保MinIO签名URL完整传递。")
body("(4) CORS跨域配置不生效：浏览器报\"Access to XMLHttpRequest has been blocked by CORS policy: No 'Access-Control-Allow-Origin' header\"。排查发现仅在CorsConfig中配置了WebMvcConfigurer.addCorsMappings()，但Spring Security的SecurityFilterChain在过滤器链中优先处理请求，未在SecurityConfig中显式启用CORS。解决方案：在SecurityConfig中增加CorsConfigurationSource Bean（设置allowedOriginPatterns为http://localhost:3000和http://127.0.0.1:3000、allowedMethods包含GET/POST/PUT/DELETE/OPTIONS、allowedHeaders为*、allowCredentials为true、maxAge为3600秒），并在filterChain中调用http.cors(cors->cors.configurationSource(corsConfigurationSource()))，同时放行OPTIONS预检请求（.requestMatchers(HttpMethod.OPTIONS,\"/**\").permitAll()）。")
body("(5) Vite开发服务器URI malformed错误：前端启动时Vite dev server因URL参数包含未编码的中文字符或特殊字符抛出\"URI malformed at decodeURI\"错误导致页面崩溃。原因是Vite中间件在解析请求路径时调用decodeURI()，遇到未编码的字符（中文文件名、MinIO路径含特殊符号等）触发异常。解决方案：封装safeUrl.js工具模块提供safeEncode/safeEncodeURI/safeFileUrl/safeQueryUrl/safeDecodeURI等安全编码函数，对所有路由跳转参数和文件路径做encodeURIComponent编码；在vite.config.js中设置hmr.overlay:false关闭全屏报错遮罩作为临时兜底。")
h2("6.3 项目创新点")
body("(1) 浏览器端OCR识别+自动创建房源：创新性地将Tesseract.js嵌入Web前端实现浏览器端OCR文字识别，无需部署后端OCR服务（如Tesseract OCR Server或PaddleOCR），降低了系统复杂度和运维成本。OCR识别完成后自动提取地址和租金信息，调用后端API创建房源记录（HouseInfo），实现了从\"截图上传\"到\"房源入库\"的无缝衔接，极大提升了租房信息采集效率。")
body("(2) 全模块数据共享模式：系统设计为多用户共享数据模式——所有登录用户可查看全部房源、笔记、文件和OCR记录，文件预览和下载对所有登录用户开放（仅删除操作限制为上传者本人）。这种设计适合团队协作的租房信息管理场景（如室友共同筛选房源、同事共享租房情报），避免了传统\"仅自己可见\"模式下的信息孤岛问题。")
body("(3) MinIO预签名URL统一文件访问：文件预览和下载通过MinIO临时预签名URL实现（GetPresignedObjectUrlArgs，7天有效期），文件流直接从MinIO传输到浏览器，无需经过Spring Boot后端服务器中转，减轻了应用服务器的IO压力和带宽消耗。文件签名URL接口（/api/file/signed-url/{id}）设置为免JWT认证（permitAll），可直接用于HTML img标签src属性或iframe内联预览。")
body("(4) 操作日志AOP自动化审计：通过自定义@OperationLog注解和Spring AOP环绕通知（@Around），实现了对Controller方法调用的完全透明化操作审计。开发者只需在需要审计的方法上添加一行@OperationLog(\"操作描述\")注解，即可自动记录操作类型、方法名、请求参数、请求URL、客户端IP、执行耗时、操作状态、异常信息等完整日志，无需在业务代码中嵌入任何日志采集逻辑，实现了关注点的完美分离。")
h2("6.4 不足与改进方向")
body("(1) 缺乏角色权限体系：当前系统未实现管理员/普通用户角色区分，所有登录用户权限完全一致。在实际生产环境中应引入RBAC（基于角色的访问控制）模型，设计用户-角色-权限三级体系，实现细粒度的功能权限和数据权限管理。")
body("(2) Redis缓存策略覆盖不足：当前缓存仅应用于首页Dashboard统计和用户登录信息，房源列表、笔记列表等高频率查询接口尚未使用缓存。后续可引入Spring Cache抽象（@Cacheable/@CacheEvict/@CachePut注解）简化缓存代码，配合Redis实现缓存预热和缓存更新策略。")
body("(3) 数据库索引优化空间：部分高频查询字段缺少索引（如house_note.house_id的复合查询、house_file的file_type字段筛选等），在大数据量场景下可能出现慢查询。应根据实际查询模式补充覆盖索引和复合索引。")
body("(4) 缺少接口限流和防刷机制：登录接口（/api/auth/login）等敏感操作未做频率限制，存在暴力破解密码的风险。可引入Bucket4j或Redis+Lua脚本实现令牌桶/漏桶限流算法。")
body("(5) 缺少自动化测试覆盖：当前仅后端有一个基础测试类，前端无任何自动化测试。后续应引入JUnit 5 + Mockito进行Service层单元测试、Spring Boot Test进行Controller层集成测试、Vitest进行Vue组件单元测试、Playwright进行端到端（E2E）测试。")
body("(6) 移动端适配不足：当前UI基于桌面端分辨率设计（最小宽度约1200px），在移动设备上布局可能错乱。未来可考虑采用响应式设计（CSS Media Query）或基于uni-app开发微信小程序端。")
h2("6.5 未来展望")
body("(1) 智能化升级：接入大语言模型API（如通义千问、文心一言、DeepSeek），实现房源描述自动生成（根据标题/地址/户型等结构化信息生成自然语言描述）、看房笔记智能摘要（从长篇富文本中提取关键要点）、区域租金预测分析（基于历史数据训练回归模型）等AI辅助功能。")
body("(2) 地图集成：接入高德地图或百度地图JavaScript API，实现房源位置可视化标注（Marker标记）、周边设施展示（POI搜索：地铁站/超市/学校/医院）、通勤路线规划（公交/驾车/步行多模式）、区域热力图（租金分布热力可视化）等基于位置的服务（LBS）功能。")
body("(3) 消息通知多渠道扩展：在WebSocket站内实时通知的基础上，增加邮件通知（JavaMailSender发送HTML邮件）和短信通知（阿里云短信/腾讯云短信SDK）渠道，确保用户不会错过重要的房源更新和系统消息。")
body("(4) 微服务化架构演进：随着系统功能不断扩展，可考虑将单体应用拆分为微服务架构——用户服务（认证/授权/用户管理）、房源服务（房源CRUD/搜索）、笔记服务（笔记CRUD/富文本）、文件服务（MinIO文件管理）、OCR服务（识别记录管理）、统计服务（数据聚合分析）——使用Spring Cloud Alibaba技术栈（Nacos注册中心/配置中心、Sentinel流量控制/熔断降级、Seata分布式事务、Gateway网关）实现服务治理。")
body("(5) 容器化与CI/CD：编写Dockerfile（多阶段构建，减小镜像体积）和docker-compose.yml（MySQL+Redis+MinIO+Spring Boot+Nginx一站式编排），实现开发/测试/生产环境的一致化部署。配置GitHub Actions或Jenkins流水线，实现代码提交自动触发编译→测试→构建镜像→部署的CI/CD流程。")
h2("6.6 课程要求对照表")
hdrs = ["序号","课程要求","实现","具体实现说明"]
rows = [
    ["1","前后端分离","√","Vue3独立前端项目+Spring Boot独立后端项目"],
    ["2","Vue编写前端","√","Vue 3 Composition API，22个.vue单文件组件"],
    ["3","UI组件库","√","Element Plus 2.5.6(el-table/form/upload/dialog等)"],
    ["4","Pinia状态管理","√","用户Store(token/userInfo localStorage持久化)"],
    ["5","Vue Router路由","√","路由守卫beforeEach登录拦截+动态路由注册"],
    ["6","ECharts可视化","√","折线图/柱状图/饼图共4组统计图表"],
    ["7","富文本编辑器","√","CKEditor 5 Classic Editor zh-cn中文配置"],
    ["8","Tesseract.js OCR","√","浏览器端OCR识别+chi_sim简体中文语言包"],
    ["9","Spring Boot后端","√","Spring Boot 3.5.15 + Java 17"],
    ["10","RESTful API","√","资源导向URL+HTTP方法语义化(GET/POST/PUT/DELETE)"],
    ["11","统一响应格式","√","Result<T>:{code,message,data}三段式JSON"],
    ["12","WebSocket通信","√","STOMP over SockJS+3类实时通知(OCR/文件/房源)"],
    ["13","MinIO文件存储","√","上传/下载/预览/删除+预签名URL(7天有效期)"],
    ["14","JWT鉴权","√","jjwt 0.12.3 HMAC-SHA256签名+24h有效期+自动续期"],
    ["15","跨域问题处理","√","CorsConfigurationSource+Vite Proxy双重跨域方案"],
    ["16","三层架构","√","Controller→Service→Mapper严格分层,禁止跨层调用"],
    ["17","Postman测试","√","API接口文档已编写(33个接口含请求/响应示例)"],
    ["18","Java命名规范","√","驼峰命名+Lombok@Data+Jakarta Validation校验"],
]
tbl(hdrs, rows)
body("综上所述，RentGuard智能租房管理系统已完整满足企业级应用开发实践课程的全部18项要求（全部标记为√）。技术栈完整覆盖前后端分离开发的所有关键环节——从Vue3前端UI交互到Spring Boot后端业务处理，从MySQL数据持久化到Redis缓存加速，从MinIO对象存储到WebSocket实时通信，从JWT无状态认证到AOP自动化审计。项目代码结构清晰、分层严格、注释完整、可直接编译运行，达到了课程设计的教学目标和考核标准。")

# SAVE
out = os.path.join(os.environ.get("USERPROFILE",""), "Desktop", "RentGuard", "docs", "RentGuard_课程设计报告.docx")
os.makedirs(os.path.dirname(out), exist_ok=True)
doc.save(out)
print("SUCCESS:" + out)