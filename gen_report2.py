# -*- coding: utf-8 -*-
import os, sys
sys.stdout.reconfigure(encoding='utf-8')

from docx import Document
from docx.shared import Pt, Cm
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml.ns import qn

doc = Document()
for s in doc.sections:
    s.top_margin = Cm(2.54); s.bottom_margin = Cm(2.54)
    s.left_margin = Cm(3.17); s.right_margin = Cm(3.17)

style = doc.styles['Normal']
style.font.name = '宋体'; style.font.size = Pt(12)
style.element.rPr.rFonts.set(qn('w:eastAsia'), '宋体')
style.paragraph_format.line_spacing = 1.5

def h1(t):
    h = doc.add_heading(t, level=1)
    for r in h.runs: r.font.name='黑体'; r.element.rPr.rFonts.set(qn('w:eastAsia'),'黑体'); r.font.size=Pt(16)
def h2(t):
    h = doc.add_heading(t, level=2)
    for r in h.runs: r.font.name='黑体'; r.element.rPr.rFonts.set(qn('w:eastAsia'),'黑体'); r.font.size=Pt(14)
def body(t, indent=True):
    p = doc.add_paragraph()
    if indent: p.paragraph_format.first_line_indent=Pt(24)
    r = p.add_run(t); r.font.name='宋体'; r.element.rPr.rFonts.set(qn('w:eastAsia'),'宋体'); r.font.size=Pt(12)

def table(headers, rows):
    t = doc.add_table(rows=1+len(rows), cols=len(headers), style='Table Grid')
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
    return t

# COVER
for _ in range(5): doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('企业级应用开发实践'); r.font.size=Pt(26); r.bold=True; r.font.name='黑体'
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('课程设计报告'); r.font.size=Pt(26); r.bold=True; r.font.name='黑体'
doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('RentGuard 智能租房管理系统'); r.font.size=Pt(18); r.font.name='黑体'
for _ in range(3): doc.add_paragraph()
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('学号：______________  姓名：______________'); r.font.size=Pt(14)
p=doc.add_paragraph(); p.alignment=WD_ALIGN_PARAGRAPH.CENTER
r=p.add_run('2026年6月'); r.font.size=Pt(14)
doc.add_page_break()

# PART 1
h1('第一部分  项目分析')
h2('1.1 项目背景')
body('随着城市化进程加速和人口流动频繁，租房已成为城市居民的重要居住方式。然而租房市场存在信息不对称、虚假房源泛滥、中介费用高昂等问题。传统房源管理依赖中介门店或分类信息网站，缺乏智能化信息采集和管理手段。RentGuard旨在通过OCR识别、富文本笔记、文件管理、数据可视化等功能，为租房者提供一站式的房源信息管理解决方案。')
h2('1.2 技术选型')
body('前端：Vue3 + Vite + Element Plus + Pinia + Vue Router + Axios + ECharts + CKEditor5 + Tesseract.js。后端：Spring Boot 3.5.15 + Spring Security 6 + JWT(jjwt 0.12.3) + MyBatis-Plus 3.5.5 + Redis + MinIO 8.5.7 + WebSocket + EasyExcel 3.3.3。数据库：MySQL 8.0。')
h2('1.3 系统架构')
body('系统采用B/S前后端分离架构。前端Vue3通过Axios发送HTTP请求到Spring Boot后端（端口8888），通过Vite代理解决开发环境跨域。后端严格三层架构：Controller层负责请求响应和参数校验，Service层负责业务逻辑和事务管理，Mapper层基于MyBatis-Plus进行数据访问。数据层使用MySQL存储业务数据，Redis缓存热点数据，MinIO存储文件对象。WebSocket基于STOMP协议实现实时消息推送。')
doc.add_page_break()

print('Part 1-2 done...')

# Save and finish
out = os.path.join(os.environ.get('USERPROFILE',''), 'Desktop', 'RentGuard', 'docs', 'RentGuard_course_report.docx')
os.makedirs(os.path.dirname(out), exist_ok=True)
doc.save(out)
print('SAVED:' + out)
