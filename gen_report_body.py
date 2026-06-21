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
    if indent: p.paragraph_format.first_line_indent = Pt(24)
    r = p.add_run(t); r.font.name='宋体'; r.element.rPr.rFonts.set(qn('w:eastAsia'),'宋体'); r.font.size=Pt(12)

def tbl(headers, rows):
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
print('Cover done')

h1('第一部分  项目分析')
