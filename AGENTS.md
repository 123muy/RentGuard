# RentGuard AGENTS.md

## Mission

开发一个可直接运行、可用于课程设计答辩的前后端分离项目：

RentGuard（租房信息与避坑管理平台）

必须满足课程设计全部技术要求。

------

# Frontend Stack

Vue3

Vite

JavaScript

Element Plus

Pinia

Vue Router

Axios

ECharts

CKEditor5

Tesseract.js

------

# Backend Stack

Java17

Spring Boot 3.5.15

Spring Security 6

JWT

MyBatis Plus

MySQL 8

Redis

WebSocket

MinIO

EasyExcel

------

# Mandatory Features

## 用户认证

注册

登录

退出

JWT鉴权

Token续期

Redis缓存登录信息

------

## 房源管理

新增房源

编辑房源

删除房源

分页查询

条件查询

查看详情

------

## OCR识别中心

上传房源截图

使用 Tesseract.js 识别

提取：

- 地址
- 电话
- 租金

自动填充表单

保存OCR记录

------

## 看房笔记

CKEditor

支持富文本

支持图片

支持附件

------

## 文件中心

MinIO

上传

下载

删除

预览

进度显示

------

## 数据统计

ECharts

近7天房源增长趋势

区域房租分析

房型占比

OCR使用次数统计

------

## WebSocket

实时通知

OCR完成

文件上传完成

房源新增成功

------

## Redis

缓存：

- 首页统计
- 热门区域
- 登录用户

------

## Excel导出

EasyExcel

导出房源列表

------

## 操作日志

新增

修改

删除

OCR

上传

全部记录

------

# Database

sys_user

house_info

house_note

house_file

ocr_record

operation_log

------

# API Rules

RESTful

GET

POST

PUT

DELETE

统一响应：

{
"code": 200,
"message": "success",
"data": {}
}

------

# Architecture Rules

严格三层架构：

Controller

Service

Mapper

禁止：

Controller 调 Mapper

Controller 调 Repository

Mapper 调 Service

跨层调用

------

# Code Rules

所有代码必须包含中文注释

禁止：

TODO

FIXME

伪代码

省略实现

占位代码

空方法

输出完整可运行代码

输出修改文件路径

------

# Version Lock

Spring Boot：3.5.15

Java：17

MyBatis Plus：3.5.5

JWT：0.12.3

MinIO：8.5.7

EasyExcel：3.3.3

禁止私自升级或降级版本。

修改 pom.xml 后必须验证依赖兼容性。

------

# Encoding Rules（最高优先级）

所有文件必须：

UTF-8

WITHOUT BOM

禁止：

UTF-8 BOM

GBK

ANSI

Windows-1252

禁止出现乱码：

???

���

鏂板

寮傚父

鎴愬姛

鍏佽

璺

鍐

鏃

绫

发现乱码：

必须整文件重写

禁止局部替换乱码

------

# File Write Rules

禁止使用：

PowerShell Set-Content

PowerShell Out-File

PowerShell Add-Content

原因：

容易产生：

BOM

中文乱码

编码变化

修改文件必须使用：

Java：

Files.writeString(
path,
content,
StandardCharsets.UTF_8
);

或者：

Files.write(
path,
content.getBytes(StandardCharsets.UTF_8)
);

或者 IDE API。

禁止批量替换后直接保存。

------

# BOM Verification

修改完成后必须执行：

PowerShell：

Get-ChildItem -Recurse |
Where-Object {
$*.Extension -match '.(java|xml|yml|yaml|js|vue|css|html|md)$'} |ForEach-Object {$bytes=[System.IO.File]::ReadAllBytes($*.FullName)
if($bytes.Length -ge 3){
if(
$bytes[0]-eq 239 -and
$bytes[1]-eq 187 -and
$bytes[2]-eq 191
){
Write-Output $_.FullName
}
}
}

结果必须：

0个文件

否则禁止提交。

------

# Compile Rules

每次修改后必须执行：

mvn clean compile

出现：

BUILD SUCCESS

才能声明：

编译成功

禁止使用：

静态分析通过

理论上可运行

应该没问题

------

# Test Rules

编译通过后必须执行：

mvn test

所有测试通过后：

才能声明：

测试成功

否则：

禁止结束任务

------

# Startup Rules

编译成功后必须执行：

mvn spring-boot:run

必须在日志中看到：

Started RentGuardApplication

否则：

禁止声明启动成功

验证：

Spring容器

Bean注入

Mapper扫描

Redis连接

MySQL连接

MinIO连接

WebSocket启动

------

# Frontend Rules

每次修改前端后必须执行：

npm install

npm run build

必须成功：

Build completed successfully

禁止：

Vue语法错误

Router错误

Pinia错误

Axios错误

Element Plus导入错误

ECharts导入错误

CKEditor错误

Tesseract错误

------

# Java Audit Rules

检查：

import

括号匹配

引号匹配

注释闭合

泛型完整

Lombok

@RequiredArgsConstructor

@Autowired

@Transactional

Bean注入

禁止：

Cannot resolve symbol

Class not found

Unused import

------

# Spring Security Rules

检查：

JWT过滤器

SecurityFilterChain

CORS

OPTIONS预检请求

登录接口放行

注册接口放行

Knife4j放行

WebSocket放行

禁止：

403

401

跨域失败

------

# MyBatis Plus Audit

检查：

Entity

Mapper

Service

XML

验证：

表名

字段名

主键

逻辑删除

分页查询

禁止：

SQL映射错误

Unknown column

Table not found

------

# API Verification

必须验证：

注册

登录

房源新增

房源修改

房源删除

OCR识别

文件上传

Excel导出

操作日志

统一返回：

{
"code": 200,
"message": "success",
"data": {}
}

------

# Git Safety Rules

批量修改前执行：

git status

确认工作区状态

大规模修改前：

git commit

修改完成后：

git diff

检查：

乱码

BOM

误删代码

误改配置

发现异常：

立即回滚

------

# Execution Honesty Rules

禁止宣称执行过以下命令：

mvn clean compile

mvn test

mvn spring-boot:run

npm install

npm run build

npm run dev

除非：

实际执行并提供日志

禁止输出：

BUILD SUCCESS

Tests Passed

Application Started

Build Success

除非日志真实存在。

------

# Error Reporting Rules

出现：

编译失败

测试失败

启动失败

构建失败

必须输出：

1. 完整错误日志
2. 文件路径
3. 行号
4. 原因分析
5. 修复方案

禁止：

已修复

应该可以

理论上正常

------

# Anti-Fake Rules

如果环境缺少：

Maven

Node.js

MySQL

Redis

MinIO

禁止宣称：

编译通过

启动成功

测试通过

项目可运行

必须明确说明：

当前环境未验证

------

# Output Requirements

每次完成任务必须输出：

1. 修改文件列表
2. 修改原因
3. 编译结果
4. 测试结果
5. 启动结果
6. 未解决问题

禁止只输出：

已完成

已修复

应该可以运行

------

# Final Acceptance

只有同时满足：

1. BUILD SUCCESS
2. mvn test 全通过
3. Started RentGuardApplication
4. npm run build 成功
5. 登录成功
6. JWT生效
7. Redis生效
8. MinIO上传成功
9. OCR识别成功
10. WebSocket通知成功
11. Excel导出成功

才允许标记项目完成。

禁止根据静态分析判断成功。

必须基于真实执行结果。