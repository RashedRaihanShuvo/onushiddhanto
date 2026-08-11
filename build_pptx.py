# -*- coding: utf-8 -*-
"""
Build the Onushiddhanto academic defense presentation (.pptx).
Content sourced from Project_Book_Data.html. Design matches the product frontend
(Bangladesh-green #006A4E + amber #f59e0b). Latin: Segoe UI; Bangla: Nirmala UI.
"""
from pptx import Presentation
from pptx.util import Inches, Pt, Emu
from pptx.dml.color import RGBColor
from pptx.enum.text import PP_ALIGN, MSO_ANCHOR
from pptx.enum.shapes import MSO_SHAPE
from pptx.oxml.ns import qn

# ---------- palette ----------
GREEN      = RGBColor(0x00, 0x6A, 0x4E)
GREEN_DARK = RGBColor(0x06, 0x4E, 0x3B)
GREEN_TINT = RGBColor(0xF0, 0xFD, 0xF6)
AMBER      = RGBColor(0xF5, 0x9E, 0x0B)
AMBER_TINT = RGBColor(0xFF, 0xFB, 0xEB)
TEXT       = RGBColor(0x1A, 0x1A, 0x1A)
MUTED      = RGBColor(0x55, 0x60, 0x70)
WHITE      = RGBColor(0xFF, 0xFF, 0xFF)
BG2        = RGBColor(0xF8, 0xFA, 0xFC)
BORDER     = RGBColor(0xE2, 0xE8, 0xF0)
RED        = RGBColor(0xDC, 0x26, 0x26)
# rating tiers
T_NEW, T_NOV, T_RIS, T_SKI, T_EXP, T_MAS = (
    RGBColor(0x6B,0x72,0x80), RGBColor(0x16,0xA3,0x4A), RGBColor(0x08,0x91,0xB2),
    RGBColor(0x25,0x63,0xEB), RGBColor(0x93,0x33,0xEA), RGBColor(0xDC,0x26,0x26))

SEGOE, SEGOE_SB, SEGOE_L, BANGLA = "Segoe UI", "Segoe UI Semibold", "Segoe UI Light", "Nirmala UI"
BODY = "Georgia"   # serif body for prose; Segoe UI kept for headlines / diagrams / UI chips

prs = Presentation()
prs.slide_width  = Inches(13.333)
prs.slide_height = Inches(7.5)
SW, SH = prs.slide_width, prs.slide_height
BLANK = prs.slide_layouts[6]
_counter = {"n": 0}

# ---------- low-level helpers ----------
def _set_font(run, name):
    run.font.name = name
    rPr = run._r.get_or_add_rPr()
    for tag in ("a:ea", "a:cs"):
        el = rPr.find(qn(tag))
        if el is None:
            el = rPr.makeelement(qn(tag), {})
            rPr.append(el)
        el.set("typeface", name)

def R(t, sz=16, color=TEXT, b=False, font=BODY):
    return {"t": t, "sz": sz, "color": color, "b": b, "font": font}

def P(runs, align=PP_ALIGN.LEFT, sa=6, sb=0, line=1.05):
    return {"runs": runs, "align": align, "sa": sa, "sb": sb, "line": line}

def textbox(slide, x, y, w, h, paras, anchor=MSO_ANCHOR.TOP, wrap=True):
    tb = slide.shapes.add_textbox(x, y, w, h)
    tf = tb.text_frame
    tf.word_wrap = wrap
    tf.vertical_anchor = anchor
    tf.margin_left = tf.margin_right = tf.margin_top = tf.margin_bottom = 0
    for i, p in enumerate(paras):
        para = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        para.alignment = p["align"]
        para.space_after = Pt(p["sa"])
        para.space_before = Pt(p["sb"])
        para.line_spacing = p["line"]
        for r in p["runs"]:
            run = para.add_run()
            run.text = r["t"]
            run.font.size = Pt(r["sz"])
            run.font.bold = r["b"]
            run.font.color.rgb = r["color"]
            _set_font(run, r["font"])
    return tb

def rect(slide, x, y, w, h, fill=None, line=None, line_w=1.0,
         shape=MSO_SHAPE.RECTANGLE, radius=None):
    sp = slide.shapes.add_shape(shape, x, y, w, h)
    sp.shadow.inherit = False
    if fill is None:
        sp.fill.background()
    else:
        sp.fill.solid(); sp.fill.fore_color.rgb = fill
    if line is None:
        sp.line.fill.background()
    else:
        sp.line.color.rgb = line; sp.line.width = Pt(line_w)
    if radius is not None and shape == MSO_SHAPE.ROUNDED_RECTANGLE:
        try: sp.adjustments[0] = radius
        except Exception: pass
    return sp

def shape_text(sp, paras, anchor=MSO_ANCHOR.MIDDLE):
    tf = sp.text_frame
    tf.word_wrap = True
    tf.vertical_anchor = anchor
    tf.margin_left = Inches(0.08); tf.margin_right = Inches(0.08)
    tf.margin_top = Inches(0.04); tf.margin_bottom = Inches(0.04)
    for i, p in enumerate(paras):
        para = tf.paragraphs[0] if i == 0 else tf.add_paragraph()
        para.alignment = p["align"]; para.space_after = Pt(p["sa"])
        para.space_before = Pt(p["sb"]); para.line_spacing = p["line"]
        for r in p["runs"]:
            run = para.add_run(); run.text = r["t"]
            run.font.size = Pt(r["sz"]); run.font.bold = r["b"]
            run.font.color.rgb = r["color"]; _set_font(run, r["font"])

def node(slide, x, y, w, h, title, sub=None, fill=GREEN, tcolor=WHITE,
         tsize=13, ssize=10, scolor=None, radius=0.08, line=None):
    sp = rect(slide, x, y, w, h, fill=fill, line=line, line_w=1.0,
              shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=radius)
    paras = [P([R(title, tsize, tcolor, True, SEGOE)], align=PP_ALIGN.CENTER, sa=0, line=1.0)]
    if sub:
        paras.append(P([R(sub, ssize, scolor or tcolor, False, SEGOE)], align=PP_ALIGN.CENTER, sa=0, sb=2, line=1.0))
    shape_text(sp, paras)
    return sp

def arrow(slide, x, y, w, h, direction="right", fill=MUTED):
    shp = {"right": MSO_SHAPE.RIGHT_ARROW, "down": MSO_SHAPE.DOWN_ARROW}[direction]
    return rect(slide, x, y, w, h, fill=fill, shape=shp)

def new_slide():
    s = prs.slides.add_slide(BLANK)
    s.background.fill.solid(); s.background.fill.fore_color.rgb = WHITE
    return s

def footer(slide):
    _counter["n"] += 1
    textbox(slide, Inches(0.6), Inches(7.08), Inches(8), Inches(0.3),
            [P([R("Onushiddhanto  ·  Research Project (CSE5000)", 9, MUTED, False, SEGOE)], sa=0)])
    textbox(slide, Inches(11.7), Inches(7.08), Inches(1.0), Inches(0.3),
            [P([R(str(_counter["n"]), 9, MUTED, False, SEGOE)], align=PP_ALIGN.RIGHT, sa=0)])

def chrome(slide, kicker, title):
    rect(slide, Inches(0), Inches(0), Inches(0.16), SH, fill=GREEN)
    textbox(slide, Inches(0.6), Inches(0.40), Inches(12.1), Inches(0.3),
            [P([R(kicker.upper(), 12, AMBER, True, SEGOE)], sa=0)])
    textbox(slide, Inches(0.6), Inches(0.70), Inches(12.1), Inches(0.7),
            [P([R(title, 29, GREEN_DARK, True, SEGOE_SB)], sa=0)])
    rect(slide, Inches(0.62), Inches(1.42), Inches(1.05), Inches(0.05), fill=AMBER)
    footer(slide)

def bullet_paras(items, sz=16, gap=7):
    """items: list of (text, marker, mcolor, indent, bold, color)."""
    paras = []
    for it in items:
        text = it[0]
        marker = it[1] if len(it) > 1 else "•"
        mcolor = it[2] if len(it) > 2 else GREEN
        indent = it[3] if len(it) > 3 else 0
        bold   = it[4] if len(it) > 4 else False
        color  = it[5] if len(it) > 5 else TEXT
        pad = "      " * indent
        runs = []
        if pad:
            runs.append(R(pad, sz, color))
        if marker:
            runs.append(R(marker + "  ", sz, mcolor, True, SEGOE))
        runs.append(R(text, sz, color, bold))
        paras.append(P(runs, sa=gap, line=1.05))
    return paras

def add_table(slide, x, y, w, h, headers, rows, col_widths=None,
              highlight_last=False, fsize=12, hsize=12):
    g = slide.shapes.add_table(len(rows) + 1, len(headers), x, y, w, h)
    tbl = g.table
    tbl.first_row = False; tbl.horz_banding = False
    if col_widths:
        for i, cw in enumerate(col_widths):
            tbl.columns[i].width = cw
    def cell(c, text, sz, color, fill, bold=False, align=PP_ALIGN.LEFT, font=SEGOE):
        c.fill.solid(); c.fill.fore_color.rgb = fill
        c.vertical_anchor = MSO_ANCHOR.MIDDLE
        c.margin_left = Inches(0.09); c.margin_right = Inches(0.07)
        c.margin_top = Inches(0.03); c.margin_bottom = Inches(0.03)
        tf = c.text_frame; tf.word_wrap = True
        p = tf.paragraphs[0]; p.alignment = align
        run = p.add_run(); run.text = text
        run.font.size = Pt(sz); run.font.bold = bold; run.font.color.rgb = color
        _set_font(run, font)
    for j, htext in enumerate(headers):
        cell(tbl.cell(0, j), htext, hsize, WHITE, GREEN, bold=True,
             align=PP_ALIGN.CENTER if j else PP_ALIGN.LEFT)
    last = len(rows) - 1
    for i, row in enumerate(rows):
        hl = highlight_last and i == last
        fill = GREEN_TINT if hl else (BG2 if i % 2 else WHITE)
        for j, val in enumerate(row):
            color = GREEN_DARK if hl else (TEXT if j == 0 else MUTED)
            cell(tbl.cell(i + 1, j), val, fsize, color, fill,
                 bold=hl or j == 0, align=PP_ALIGN.LEFT if j == 0 else PP_ALIGN.CENTER, font=BODY)
    return g

def placeholder(slide, x, y, w, h, label, big=False):
    sp = rect(slide, x, y, w, h, fill=BG2, line=MUTED, line_w=1.5,
              shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
    ln = sp.line._get_or_add_ln()
    d = ln.makeelement(qn("a:prstDash"), {}); d.set("val", "dash"); ln.append(d)
    paras = [P([R(("▶  " if big else "") + label, 16 if big else 13, MUTED, True)],
               align=PP_ALIGN.CENTER, sa=0, line=1.0)]
    if big:
        paras.append(P([R("Embed or link the demo recording here", 11, MUTED)],
                       align=PP_ALIGN.CENTER, sa=0, sb=6))
    shape_text(sp, paras)
    return sp

# =====================================================================
# SLIDE 1 — TITLE (split panel)
# =====================================================================
s = new_slide()
PW = Inches(4.9)
rect(s, Inches(0), Inches(0), PW, SH, fill=GREEN)
rect(s, PW, Inches(0), Inches(0.06), SH, fill=AMBER)
textbox(s, Inches(0.5), Inches(1.5), Inches(3.9), Inches(3.2), [
    P([R("অনুসিদ্ধান্ত", 40, WHITE, True, BANGLA)], sa=2, line=1.0),
    P([R("Onushiddhanto", 26, RGBColor(0xCF,0xF5,0xE6), True, SEGOE)], sa=10, line=1.0),
    P([R("A Bangla-Language Logical Problem-Solving Platform for Bangladeshi Students",
         14, RGBColor(0xE8,0xFB,0xF2))], sa=0, line=1.15),
])
textbox(s, Inches(0.5), Inches(6.4), Inches(3.9), Inches(0.6),
        [P([R("Research Project  ·  CSE5000", 12, RGBColor(0xCF,0xF5,0xE6), True)], sa=0)])
# right side details
rx = Inches(5.5)
textbox(s, rx, Inches(0.95), Inches(7.2), Inches(1.2), [
    P([R("Mawlana Bhashani Science and Technology University", 19, GREEN_DARK, True, SEGOE_SB)], sa=2, line=1.05),
    P([R("Santosh, Tangail-1902, Bangladesh", 13, MUTED)], sa=2),
    P([R("Department of Computer Science and Engineering", 13, TEXT)], sa=0),
])
textbox(s, rx, Inches(2.75), Inches(7.2), Inches(1.7), [
    P([R("PRESENTED BY", 12, AMBER, True)], sa=4),
    P([R("Md. Abdul Ahad Sheikh", 15, TEXT, True), R("   (CE21016)", 13, MUTED)], sa=2),
    P([R("Md. Rashed Raihan", 15, TEXT, True), R("   (CE21035)", 13, MUTED)], sa=2),
    P([R("4th Year, 2nd Semester", 12, MUTED)], sa=0),
])
textbox(s, rx, Inches(4.85), Inches(7.2), Inches(1.4), [
    P([R("SUPERVISED BY", 12, AMBER, True)], sa=4),
    P([R("Dr. Mostofa Kamal Nasir", 15, TEXT, True)], sa=2),
    P([R("Professor, Department of CSE, MBSTU", 13, MUTED)], sa=0),
])
textbox(s, rx, Inches(6.5), Inches(7.2), Inches(0.4),
        [P([R("June 2026", 12, MUTED, True)], sa=0)])

# =====================================================================
# SLIDE 2 — TABLE OF CONTENTS
# =====================================================================
s = new_slide(); chrome(s, "Outline", "Table of Contents")
toc = ["Introduction", "Motivation", "Related Work", "Gap Analysis",
       "Problem Statement", "Objectives", "Methodology", "Tools & Technologies",
       "Key Features", "System Diagrams", "Screenshots & Demo Video",
       "Project Overview", "Limitations & Future Work", "Conclusion"]
half = 7
for col in range(2):
    cx = Inches(0.9 + col * 6.2)
    items = toc[col*half:(col+1)*half]
    for i, t in enumerate(items):
        idx = col*half + i + 1
        y = Inches(1.95 + i * 0.66)
        node(s, cx, y, Inches(0.5), Inches(0.5), str(idx), fill=GREEN_TINT,
             tcolor=GREEN_DARK, tsize=15, radius=0.25)
        textbox(s, cx + Inches(0.72), y + Inches(0.02), Inches(5.0), Inches(0.5),
                [P([R(t, 17, TEXT, True)], sa=0)], anchor=MSO_ANCHOR.MIDDLE)

# =====================================================================
# SLIDE 3 — INTRODUCTION
# =====================================================================
s = new_slide(); chrome(s, "Introduction", "What is Onushiddhanto?")
textbox(s, Inches(0.6), Inches(1.75), Inches(7.7), Inches(5.0),
        bullet_paras([
            ("A full-stack, web-based educational platform for logical problem-solving — entirely in Bangla.",),
            ("Target users: Bangladeshi secondary & higher-secondary students (Class 6–12).",),
            ("No programming required — problems are MCQ (4 Bangla options) or Short Answer.",),
            ("Five reasoning domains spanning mathematics, geometry, logic, data and mental ability.",),
            ("Two modes: Practice (per-category sub-rating) and Contest (overall rating).",),
            ("Codeforces-style numeric difficulty ratings (800–1900) for every problem.",),
        ], sz=17, gap=11))
# right highlight card
cx, cy = Inches(8.6), Inches(1.8)
rect(s, cx, cy, Inches(4.1), Inches(4.7), fill=GREEN_TINT, line=BORDER, line_w=1.0,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
textbox(s, cx + Inches(0.3), cy + Inches(0.3), Inches(3.5), Inches(4.2), [
    P([R("অনুসিদ্ধান্ত", 30, GREEN_DARK, True, BANGLA)], align=PP_ALIGN.CENTER, sa=2, line=1.0),
    P([R("“Conclusion / Deduction”", 14, MUTED)], align=PP_ALIGN.CENTER, sa=14),
    P([R("5", 30, GREEN, True), R("  reasoning categories", 14, TEXT)], sa=8),
    P([R("2", 30, GREEN, True), R("  participation modes", 14, TEXT)], sa=8),
    P([R("2", 30, GREEN, True), R("  problem types", 14, TEXT)], sa=8),
    P([R("100%", 26, AMBER, True), R("  Bangla", 14, TEXT)], sa=0),
])

# =====================================================================
# SLIDE 4 — MOTIVATION
# =====================================================================
s = new_slide(); chrome(s, "Motivation", "Why Onushiddhanto?")
textbox(s, Inches(0.6), Inches(1.7), Inches(12), Inches(0.4),
        [P([R("No interactive Bangla platform exists for students to learn logical reasoning.", 16, TEXT, True)], sa=0)])
# two cards
c1x, c2x, cyy, cw, chh = Inches(0.6), Inches(6.7), Inches(2.25), Inches(6.0), Inches(2.45)
rect(s, c1x, cyy, cw, chh, fill=BG2, line=BORDER, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, c1x+Inches(0.3), cyy+Inches(0.22), cw-Inches(0.6), chh-Inches(0.4), [
    P([R("Offline textbooks & Olympiad books", 15, GREEN_DARK, True)], sa=8),
] + bullet_paras([
    ("No feedback", "✗", RED), ("No adaptive difficulty", "✗", RED),
    ("No progress tracking", "✗", RED)], sz=14, gap=6))
rect(s, c2x, cyy, cw, chh, fill=BG2, line=BORDER, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, c2x+Inches(0.3), cyy+Inches(0.22), cw-Inches(0.6), chh-Inches(0.4), [
    P([R("Global platforms (Codeforces, LeetCode…)", 15, GREEN_DARK, True)], sa=8),
] + bullet_paras([
    ("Not aligned with our curriculum", "✗", RED),
    ("Language barrier (English-only)", "✗", RED),
    ("Coding skill required", "✗", RED)], sz=14, gap=6))
# motivation strip
my = Inches(5.05)
rect(s, Inches(0.6), my, Inches(12.1), Inches(1.55), fill=AMBER_TINT, line=AMBER, line_w=1.25,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
textbox(s, Inches(0.95), my+Inches(0.22), Inches(11.4), Inches(1.2), [
    P([R("OUR MOTIVATION", 12, AMBER, True)], sa=5),
    P([R("Build an accessible, interactive platform that helps Bangladeshi school and college students develop "
         "logical reasoning, decision-making, and problem-solving skills — built specifically for them.",
         16, TEXT, True)], sa=0, line=1.15),
])

# =====================================================================
# SLIDE 5 — RELATED WORK
# =====================================================================
s = new_slide(); chrome(s, "Related Work", "Comparison with Existing Platforms")
add_table(s, Inches(0.6), Inches(1.85), Inches(12.1), Inches(4.6),
    ["Platform", "Language", "Problem Type", "Rating System", "Live Contests", "Bangla UI", "Class 6–12"],
    [["Codeforces", "English", "Code only", "Elo (overall)", "Yes", "No", "No"],
     ["LeetCode", "English", "Code only", "Score + Overall", "Yes", "No", "No"],
     ["HackerRank", "English", "Code only", "Score only", "No", "No", "No"],
     ["Khan Academy", "English + regional", "Multiple types", "Mastery points", "No", "No", "Partial"],
     ["Shiksha.com", "Hindi / English", "MCQ", "Score only", "No", "No", "Partial"],
     ["Onushiddhanto", "Bangla", "MCQ + Short Answer", "Elo (overall + per-category)", "Yes", "Yes", "Yes"]],
    col_widths=[Inches(1.9), Inches(1.95), Inches(2.25), Inches(2.6), Inches(1.1), Inches(1.0), Inches(1.3)],
    highlight_last=True, fsize=11.5, hsize=11.5)
textbox(s, Inches(0.6), Inches(6.6), Inches(12), Inches(0.4),
        [P([R("No existing platform combines Bangla support, a per-category rating engine, and live contests for school students.",
             13, MUTED, True)], sa=0)])

# =====================================================================
# SLIDE 6 — GAP ANALYSIS
# =====================================================================
s = new_slide(); chrome(s, "Gap Analysis", "The Gap in Existing Solutions")
textbox(s, Inches(0.6), Inches(1.75), Inches(12), Inches(0.4),
        [P([R("No existing platform provides all of the following:", 16, TEXT, True)], sa=0)])
textbox(s, Inches(0.7), Inches(2.35), Inches(11.8), Inches(3.6),
        bullet_paras([
            ("A Bangla-language interface for logical problem-solving", "✗", RED),
            ("Problem types suited for non-programmers (MCQ + Short Answer)", "✗", RED),
            ("A per-category rating system alongside an overall rating", "✗", RED),
            ("Live timed contests designed for school-level students", "✗", RED),
            ("Content aligned with the Bangladeshi curriculum (SSC / HSC level)", "✗", RED),
            ("Performance analytics in Bangla (dashboard, progress tracking, weak topics)", "✗", RED),
        ], sz=16, gap=10))
gy = Inches(6.05)
rect(s, Inches(0.6), gy, Inches(12.1), Inches(0.85), fill=GREEN, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.08)
textbox(s, Inches(1.0), gy+Inches(0.16), Inches(11.3), Inches(0.6),
        [P([R("→  This is exactly the gap Onushiddhanto fills.", 18, WHITE, True)], sa=0)],
        anchor=MSO_ANCHOR.MIDDLE)

# =====================================================================
# SLIDE 7 — PROBLEM STATEMENT
# =====================================================================
s = new_slide(); chrome(s, "Problem Statement", "Problem Statement")
rect(s, Inches(0.6), Inches(1.8), Inches(12.1), Inches(1.15), fill=BG2, line=BORDER,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
textbox(s, Inches(0.95), Inches(2.0), Inches(11.4), Inches(0.8),
        [P([R("In Bangladesh's education system, there is a significant lack of focus on logical reasoning, "
              "problem-solving, and decision-making skills.", 17, TEXT, True)], sa=0, line=1.15)],
        anchor=MSO_ANCHOR.MIDDLE)
textbox(s, Inches(0.6), Inches(3.2), Inches(12), Inches(0.4),
        [P([R("Our goal is to build a platform that is:", 15, GREEN_DARK, True)], sa=0)])
goals = [("Curriculum-aligned", "relevant to what students already study"),
         ("Easy to start", "no coding, no language barrier"),
         ("Interactive", "so students can judge their own progress")]
for i, (h, d) in enumerate(goals):
    gx = Inches(0.6 + i * 4.07)
    rect(s, gx, Inches(3.7), Inches(3.85), Inches(1.25), fill=GREEN_TINT, line=BORDER,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.06)
    textbox(s, gx+Inches(0.25), Inches(3.9), Inches(3.4), Inches(0.9), [
        P([R(h, 16, GREEN_DARK, True)], sa=4),
        P([R(d, 12.5, MUTED)], sa=0, line=1.1)])
ry = Inches(5.35)
rect(s, Inches(0.6), ry, Inches(12.1), Inches(1.45), fill=AMBER_TINT, line=AMBER, line_w=1.25,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
textbox(s, Inches(0.95), ry+Inches(0.2), Inches(11.4), Inches(1.1), [
    P([R("RESEARCH QUESTION", 11, AMBER, True)], sa=5),
    P([R("How can we build a platform that lets Bangladeshi school and college students practice logical "
         "reasoning — in Bangla, without coding — while still providing the competitive experience that "
         "motivates continuous improvement?", 15, TEXT, True)], sa=0, line=1.12)])

# =====================================================================
# SLIDE 8 — OBJECTIVES
# =====================================================================
s = new_slide(); chrome(s, "Objectives", "Project Objectives")
objs = [
    ("Language-first design", "all content, UI & explanations in Bangla"),
    ("Inclusive problem format", "MCQ + Short Answer — no coding"),
    ("Adaptive rating system", "per-category sub-rating + overall (modified Elo)"),
    ("Live contest engine", "auto lifecycle + leaderboard + CF-style recalc"),
    ("Personalized recommendations", "matched to rating & weakest category"),
    ("Secure & scalable infra", "JWT rotation, rate limiting, BCrypt, RBAC"),
    ("Performance analytics", "6-month graph, activity heatmap, weak topics"),
    ("Maintainability", "layered architecture, caching, container-ready"),
]
for i, (h, d) in enumerate(objs):
    col, row = i % 2, i // 2
    gx = Inches(0.6 + col * 6.15)
    gy = Inches(1.85 + row * 1.27)
    rect(s, gx, gy, Inches(5.9), Inches(1.12), fill=BG2, line=BORDER,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.05)
    node(s, gx+Inches(0.2), gy+Inches(0.31), Inches(0.5), Inches(0.5), "✓",
         fill=GREEN, tcolor=WHITE, tsize=16, radius=0.25)
    textbox(s, gx+Inches(0.9), gy+Inches(0.16), Inches(4.85), Inches(0.85), [
        P([R(h, 15, GREEN_DARK, True)], sa=3),
        P([R(d, 12, MUTED)], sa=0, line=1.05)])

# =====================================================================
# SLIDE 9 — METHODOLOGY I
# =====================================================================
s = new_slide(); chrome(s, "Methodology", "Development Process & Architecture")
textbox(s, Inches(0.6), Inches(1.7), Inches(12), Inches(0.4),
        [P([R("Agile, iterative delivery across five phases:", 16, GREEN_DARK, True)], sa=0)])
phases = ["Phase 1\nAuth & Security", "Phase 2\nProblem Mgmt", "Phase 3\nSubmissions & Rating",
          "Phase 4\nContest Engine", "Phase 5\nDashboard & Leaderboards"]
pw = Inches(2.25)
for i, ph in enumerate(phases):
    px = Inches(0.6 + i * 2.45)
    title, sub = ph.split("\n")
    node(s, px, Inches(2.2), pw, Inches(1.0), title, sub, fill=GREEN if i % 2 == 0 else GREEN_DARK,
         tsize=13, ssize=11, scolor=RGBColor(0xDC,0xF5,0xEA), radius=0.08)
    if i < len(phases) - 1:
        arrow(s, px + pw + Inches(0.02), Inches(2.55), Inches(0.18), Inches(0.3), "right", AMBER)
textbox(s, Inches(0.6), Inches(3.75), Inches(12), Inches(0.4),
        [P([R("Three-tier, client-server architecture:", 16, GREEN_DARK, True)], sa=0)])
textbox(s, Inches(0.7), Inches(4.25), Inches(12), Inches(2.3), bullet_paras([
    ("Presentation tier — Next.js 14 single-page app rendered in the browser.",),
    ("Application tier — Spring Boot REST API: authentication, business logic, caching.",),
    ("Data tier — PostgreSQL 16 accessed via Hibernate/JPA with strategic indexes.",),
    ("Built for concurrent school-event load: Caffeine caching, HikariCP pooling, paginated APIs.",),
], sz=16, gap=10))

# =====================================================================
# SLIDE 10 — METHODOLOGY II
# =====================================================================
s = new_slide(); chrome(s, "Methodology", "Layered Design & Request Lifecycle")
textbox(s, Inches(0.6), Inches(1.75), Inches(6.0), Inches(0.4),
        [P([R("Layered backend", 16, GREEN_DARK, True)], sa=0)])
layers = ["Controller  (REST API)", "Service  (business logic)", "Repository  (Spring Data JPA)", "PostgreSQL 16"]
for i, l in enumerate(layers):
    ly = Inches(2.3 + i * 0.92)
    node(s, Inches(0.7), ly, Inches(5.4), Inches(0.62), l,
         fill=GREEN if i < 3 else GREEN_DARK, tsize=14, radius=0.1)
    if i < len(layers) - 1:
        arrow(s, Inches(3.15), ly + Inches(0.64), Inches(0.5), Inches(0.22), "down", AMBER)
textbox(s, Inches(0.7), Inches(6.35), Inches(5.6), Inches(0.7),
        [P([R("DTOs decouple the API from entities · MapStruct (compile-time mappers) · Lombok.",
             12, MUTED)], sa=0, line=1.1)])
# right: request lifecycle
textbox(s, Inches(6.8), Inches(1.75), Inches(6.0), Inches(0.4),
        [P([R("Request lifecycle", 16, GREEN_DARK, True)], sa=0)])
steps = [("1", "Browser sends request + JWT access token"),
         ("2", "JwtAuthenticationFilter validates token  →  401 if invalid"),
         ("3", "RateLimitFilter (Bucket4j)  →  429 if exceeded"),
         ("4", "Controller → Service → Repository"),
         ("5", "Caffeine cache read / DB query → JSON response")]
for i, (n_, t) in enumerate(steps):
    sy = Inches(2.3 + i * 0.72)
    node(s, Inches(6.9), sy, Inches(0.5), Inches(0.5), n_, fill=GREEN_TINT,
         tcolor=GREEN_DARK, tsize=15, radius=0.25)
    textbox(s, Inches(7.55), sy+Inches(0.02), Inches(5.2), Inches(0.6),
            [P([R(t, 13.5, TEXT)], sa=0, line=1.05)], anchor=MSO_ANCHOR.MIDDLE)
textbox(s, Inches(6.9), Inches(6.05), Inches(5.9), Inches(0.9),
        [P([R("Background: ContestScheduler runs every 60s and triggers the post-contest "
              "RatingCalculationService.", 12, MUTED)], sa=0, line=1.1)])

# =====================================================================
# SLIDE 11 — TOOLS: BACKEND
# =====================================================================
s = new_slide(); chrome(s, "Tools & Technologies", "Backend Stack")
add_table(s, Inches(0.6), Inches(1.85), Inches(12.1), Inches(4.9),
    ["Technology", "Version", "Purpose"],
    [["Java", "21 (LTS)", "Primary backend language"],
     ["Spring Boot", "3.4.1", "Application framework (REST, IoC, auto-config)"],
     ["Spring Security", "6", "Authentication, authorization, filter chain"],
     ["jjwt (JSON Web Token)", "0.12.6", "JWT generation & validation (HS256)"],
     ["Bucket4j", "8.10.1", "Token-bucket rate limiting"],
     ["Caffeine", "managed", "In-process L1 cache (8 named caches)"],
     ["MapStruct", "1.6.3", "Compile-time DTO mapping"],
     ["Lombok", "managed", "Boilerplate reduction"],
     ["Hibernate / JPA + HikariCP", "managed", "ORM & JDBC connection pooling"],
     ["PostgreSQL", "16", "Relational database"]],
    col_widths=[Inches(4.6), Inches(2.2), Inches(5.3)], fsize=12.5, hsize=12.5)

# =====================================================================
# SLIDE 12 — TOOLS: FRONTEND
# =====================================================================
s = new_slide(); chrome(s, "Tools & Technologies", "Frontend Stack")
add_table(s, Inches(0.6), Inches(1.85), Inches(12.1), Inches(4.9),
    ["Technology", "Version", "Purpose"],
    [["Next.js", "14.2", "React framework (App Router, SSR)"],
     ["React", "18", "UI library (concurrent features)"],
     ["TypeScript", "5", "End-to-end type safety"],
     ["Tailwind CSS", "3.4", "Utility-first styling"],
     ["shadcn/ui (Radix)", "custom", "Accessible component primitives"],
     ["Zustand", "5.0", "Global state (auth, contest)"],
     ["TanStack React Query", "5.1", "Server state, caching, refetching"],
     ["Recharts", "3.8", "Rating & activity charts"],
     ["React Hook Form + Zod", "—", "Forms & runtime validation"],
     ["Noto Sans Bengali", "5.2", "Bangla typography"]],
    col_widths=[Inches(4.6), Inches(2.2), Inches(5.3)], fsize=12.5, hsize=12.5)

# =====================================================================
# SLIDE 13 — KEY FEATURES I
# =====================================================================
s = new_slide(); chrome(s, "Key Features", "Authentication & Problem Solving")
textbox(s, Inches(0.6), Inches(1.75), Inches(7.6), Inches(4.8), [
    P([R("Authentication & access control", 15, GREEN_DARK, True)], sa=5)] + bullet_paras([
        ("Register / login; account lockout after 5 failed attempts.",),
        ("JWT access token (15 min) + rotating refresh token (7 days).",),
        ("Three roles: Student, Problem Setter, Admin (RBAC).",)], sz=14, gap=6) + [
    P([R("Problem browsing & solving", 15, GREEN_DARK, True)], sa=5, sb=8)] + bullet_paras([
        ("MCQ (4 Bangla options) + Short Answer (case/space-insensitive).",),
        ("Filter by category, difficulty and type; paginated list.",),
        ("Instant verdict (CORRECT / WRONG) + Bangla explanation.",)], sz=14, gap=6))
# categories card (Bangla)
cx, cy = Inches(8.5), Inches(1.8)
rect(s, cx, cy, Inches(4.2), Inches(4.85), fill=GREEN_TINT, line=BORDER,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, cx+Inches(0.3), cy+Inches(0.22), Inches(3.6), Inches(0.4),
        [P([R("Five reasoning categories", 14, GREEN_DARK, True)], sa=0)])
cats = [("গাণিতিক যুক্তি ও ধারা", "Mathematical Logic"),
        ("জ্যামিতিক বিশ্লেষণ", "Geometric Analysis"),
        ("অ্যালগরিদমিক চিন্তাধারা", "Algorithmic Thinking"),
        ("উপাত্ত বিশ্লেষণ", "Data Interpretation"),
        ("মানসিক দক্ষতা", "Mental Ability")]
for i, (bn, en) in enumerate(cats):
    ty = cy + Inches(0.72 + i * 0.78)
    textbox(s, cx+Inches(0.3), ty, Inches(3.6), Inches(0.7), [
        P([R(bn, 15, TEXT, True, BANGLA)], sa=0, line=1.0),
        P([R(en, 11.5, MUTED)], sa=0)])

# =====================================================================
# SLIDE 14 — KEY FEATURES II
# =====================================================================
s = new_slide(); chrome(s, "Key Features", "Rating System & Contests")
textbox(s, Inches(0.6), Inches(1.7), Inches(12), Inches(0.35),
        [P([R("Difficulty → numeric rating (Codeforces-style tiers):", 14, GREEN_DARK, True)], sa=0)])
tiers = [("800", "Beginner", T_NOV), ("1000", "Easy", T_RIS), ("1300", "Medium", T_SKI),
         ("1600", "Hard", T_EXP), ("1900", "Expert", T_MAS)]
for i, (r, lbl, col) in enumerate(tiers):
    tx = Inches(0.6 + i * 2.45)
    rect(s, tx, Inches(2.15), Inches(2.25), Inches(0.78), fill=col,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.12)
    textbox(s, tx, Inches(2.24), Inches(2.25), Inches(0.6), [
        P([R(r, 18, WHITE, True, SEGOE), R("  " + lbl, 12, WHITE, False, SEGOE)], align=PP_ALIGN.CENTER, sa=0, line=1.0)],
        anchor=MSO_ANCHOR.MIDDLE)
# two columns: practice / contest
px, cx2, cyy, cw = Inches(0.6), Inches(6.7), Inches(3.2), Inches(6.0)
rect(s, px, cyy, cw, Inches(2.05), fill=BG2, line=BORDER, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, px+Inches(0.3), cyy+Inches(0.2), cw-Inches(0.6), Inches(1.7), [
    P([R("Practice Mode — category sub-rating (modified Elo)", 14, GREEN_DARK, True)], sa=6)] + bullet_paras([
        ("Expected = 1 / (1 + 10^((problem − player)/400))",),
        ("Correct: Δ = K·(1 − Expected), minimum +5",),
        ("Wrong: −10 fixed · overall rating unchanged",)], sz=12.5, gap=5))
rect(s, cx2, cyy, cw, Inches(2.05), fill=BG2, line=BORDER, shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, cx2+Inches(0.3), cyy+Inches(0.2), cw-Inches(0.6), Inches(1.7), [
    P([R("Contest Mode — overall rating (Codeforces-style)", 14, GREEN_DARK, True)], sa=6)] + bullet_paras([
        ("Score = Σ solved difficulty + time bonus − penalties",),
        ("Δ = (seed − rank) × 400 / N, clamped to ±300",),
        ("×1.5 multiplier for ratings below 1000",)], sz=12.5, gap=5))
# lifecycle strip
ly = Inches(5.6)
textbox(s, Inches(0.6), ly, Inches(12), Inches(0.35),
        [P([R("Contest lifecycle (auto-managed every 60s):", 14, GREEN_DARK, True)], sa=0)])
states = ["DRAFT", "SCHEDULED", "LIVE", "ENDED", "RATED"]
for i, st in enumerate(states):
    sx = Inches(0.6 + i * 2.45)
    node(s, sx, Inches(6.0), Inches(2.05), Inches(0.6), st,
         fill=GREEN if st != "LIVE" else AMBER, tcolor=WHITE, tsize=14, radius=0.12)
    if i < len(states) - 1:
        arrow(s, sx + Inches(2.08), Inches(6.16), Inches(0.32), Inches(0.28), "right", MUTED)

# =====================================================================
# SLIDE 15 — KEY FEATURES III
# =====================================================================
s = new_slide(); chrome(s, "Key Features", "Dashboard, Leaderboard, Profile & Admin")
blocks = [
    ("Student Dashboard", ["Rating, global rank & solving streak", "6-month rating graph + 30-day activity",
                            "Category breakdown & weak topics", "Recommendations + upcoming contests"]),
    ("Leaderboards", ["Global ranking by overall rating", "Per-category leaderboards",
                      "Your rank pinned at the top", "Paginated, cached for speed"]),
    ("Profiles", ["Public profile (email never shown)", "Rating, solves, contests, bio",
                  "Edit own profile", "Username uniqueness validated"]),
    ("Admin / Problem Setter", ["Problem CRUD + publish workflow", "Contest create / schedule / cancel",
                                "Contest statistics & solve rates", "Manual rating-calculation trigger"]),
]
for i, (h, items) in enumerate(blocks):
    col, row = i % 2, i // 2
    gx = Inches(0.6 + col * 6.15)
    gy = Inches(1.85 + row * 2.45)
    rect(s, gx, gy, Inches(5.9), Inches(2.25), fill=BG2, line=BORDER,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
    textbox(s, gx+Inches(0.3), gy+Inches(0.2), Inches(5.3), Inches(1.9),
            [P([R(h, 15, GREEN_DARK, True)], sa=6)] +
            bullet_paras([(t,) for t in items], sz=12.5, gap=4))

# =====================================================================
# SLIDE 16 — SYSTEM DIAGRAM I (architecture)
# =====================================================================
s = new_slide(); chrome(s, "System Diagrams", "Three-Tier System Architecture")
# tier 1
node(s, Inches(3.4), Inches(1.8), Inches(6.5), Inches(0.95),
     "Presentation Tier — Browser", "Next.js 14 · React · Tailwind · shadcn/ui",
     fill=GREEN, tsize=15, ssize=11, scolor=RGBColor(0xDC,0xF5,0xEA), radius=0.06)
arrow(s, Inches(6.4), Inches(2.8), Inches(0.5), Inches(0.4), "down", AMBER)
textbox(s, Inches(7.0), Inches(2.82), Inches(4), Inches(0.35),
        [P([R("REST / HTTPS  +  JWT", 11, MUTED, True)], sa=0)])
# tier 2 container
rect(s, Inches(3.4), Inches(3.35), Inches(6.5), Inches(1.65), fill=GREEN_TINT, line=GREEN, line_w=1.25,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
textbox(s, Inches(3.6), Inches(3.45), Inches(6.1), Inches(0.3),
        [P([R("Application Tier — Spring Boot REST API", 13, GREEN_DARK, True)], align=PP_ALIGN.CENTER, sa=0)])
chips = ["JWT Filter", "Rate Limit", "Controllers", "Services", "Repositories"]
for i, c in enumerate(chips):
    node(s, Inches(3.62 + i * 1.235), Inches(3.95), Inches(1.13), Inches(0.85),
         c, fill=WHITE, tcolor=GREEN_DARK, tsize=10.5, radius=0.1, line=BORDER)
arrow(s, Inches(6.4), Inches(5.05), Inches(0.5), Inches(0.4), "down", AMBER)
textbox(s, Inches(7.0), Inches(5.07), Inches(4), Inches(0.35),
        [P([R("JPA / Hibernate  ·  HikariCP", 11, MUTED, True)], sa=0)])
# tier 3
node(s, Inches(3.4), Inches(5.6), Inches(6.5), Inches(0.9),
     "Data Tier — PostgreSQL 16", "11 tables · strategic indexes",
     fill=GREEN_DARK, tsize=15, ssize=11, scolor=RGBColor(0xDC,0xF5,0xEA), radius=0.06)
# side boxes
node(s, Inches(10.3), Inches(3.5), Inches(2.4), Inches(0.85),
     "Caffeine Cache", "8 caches · TTL 2–10 min", fill=AMBER, tcolor=RGBColor(0x3A,0x2A,0x00),
     tsize=12, ssize=10, scolor=RGBColor(0x3A,0x2A,0x00), radius=0.1)
node(s, Inches(10.3), Inches(4.5), Inches(2.4), Inches(0.85),
     "ContestScheduler", "auto state transitions", fill=AMBER, tcolor=RGBColor(0x3A,0x2A,0x00),
     tsize=12, ssize=10, scolor=RGBColor(0x3A,0x2A,0x00), radius=0.1)
node(s, Inches(0.65), Inches(3.95), Inches(2.4), Inches(0.85),
     "Client", "any modern browser", fill=WHITE, tcolor=GREEN_DARK, tsize=12,
     ssize=10, scolor=MUTED, radius=0.1, line=BORDER)

# =====================================================================
# SLIDE 17 — SYSTEM DIAGRAM II (flows)
# =====================================================================
s = new_slide(); chrome(s, "System Diagrams", "Request Flow & Contest State Machine")
textbox(s, Inches(0.6), Inches(1.7), Inches(12), Inches(0.35),
        [P([R("Request / response lifecycle", 15, GREEN_DARK, True)], sa=0)])
flow = ["Browser\n+ JWT", "JWT\nFilter", "Rate\nLimit", "Controller", "Service", "Repository", "PostgreSQL"]
fw = Inches(1.5)
for i, f in enumerate(flow):
    fx = Inches(0.6 + i * 1.78)
    t = f.split("\n")
    node(s, fx, Inches(2.25), fw, Inches(0.95), t[0], t[1] if len(t) > 1 else None,
         fill=GREEN if i % 2 == 0 else GREEN_DARK, tsize=12, ssize=10,
         scolor=RGBColor(0xDC,0xF5,0xEA), radius=0.1)
    if i < len(flow) - 1:
        arrow(s, fx + fw + Inches(0.0), Inches(2.58), Inches(0.26), Inches(0.3), "right", AMBER)
textbox(s, Inches(0.6), Inches(3.35), Inches(12), Inches(0.4),
        [P([R("401 if token invalid  ·  429 if rate exceeded  ·  responses may be served from Caffeine cache",
             11.5, MUTED)], sa=0)])
textbox(s, Inches(0.6), Inches(4.15), Inches(12), Inches(0.35),
        [P([R("Contest lifecycle state machine", 15, GREEN_DARK, True)], sa=0)])
sm = [("DRAFT", "admin schedules"), ("SCHEDULED", "start ≤ now"), ("LIVE", "end ≤ now"),
      ("ENDED", "ratings calc"), ("RATED", None)]
sw = Inches(2.0)
for i, (st, trans) in enumerate(sm):
    sx = Inches(0.7 + i * 2.45)
    node(s, sx, Inches(4.75), sw, Inches(0.75), st,
         fill=AMBER if st == "LIVE" else GREEN, tcolor=WHITE, tsize=15, radius=0.12)
    if trans:
        arrow(s, sx + sw + Inches(0.02), Inches(4.97), Inches(0.41), Inches(0.3), "right", MUTED)
        textbox(s, sx + sw - Inches(0.1), Inches(5.55), Inches(0.9), Inches(0.5),
                [P([R(trans, 9.5, MUTED)], align=PP_ALIGN.CENTER, sa=0, line=0.95)])
textbox(s, Inches(0.7), Inches(6.35), Inches(12), Inches(0.5),
        [P([R("ContestScheduler runs every 60 seconds with per-contest error isolation — one failing "
              "contest never blocks others.", 12, MUTED)], sa=0, line=1.1)])

# =====================================================================
# SLIDE 18 — SCREENSHOTS (placeholders)
# =====================================================================
s = new_slide(); chrome(s, "Screenshots", "Application Screenshots")
labels = ["Screenshot — Student Dashboard", "Screenshot — Problem Solving (MCQ)",
          "Screenshot — Live Contest Leaderboard", "Screenshot — Admin Problem Management"]
for i, lbl in enumerate(labels):
    col, row = i % 2, i // 2
    gx = Inches(0.7 + col * 6.2)
    gy = Inches(1.85 + row * 2.6)
    placeholder(s, gx, gy, Inches(5.75), Inches(2.35), lbl)

# =====================================================================
# SLIDE 19 — PROJECT DEMO VIDEO (placeholder)
# =====================================================================
s = new_slide(); chrome(s, "Demo", "Project Demo Video")
placeholder(s, Inches(2.4), Inches(2.0), Inches(8.5), Inches(4.4), "Project Demo Video", big=True)

# =====================================================================
# SLIDE 20 — PROJECT OVERVIEW
# =====================================================================
s = new_slide(); chrome(s, "Project Overview", "What Has Been Built")
cards = [
    ("Completeness", ["All 5 phases implemented", "Production-ready (free-tier cloud)", "~30 REST endpoints"]),
    ("Security", ["JWT + token rotation", "Bucket4j 10 / 5 / 100 per min", "BCrypt-12 · lockout · RBAC"]),
    ("Performance", ["8 Caffeine caches (2–10 min)", "HikariCP pooling", "Paginated APIs"]),
    ("Reliability", ["Automated ContestScheduler", "5-state contest lifecycle", "Per-contest error isolation"]),
]
for i, (h, items) in enumerate(cards):
    gx = Inches(0.6 + i * 3.08)
    rect(s, gx, Inches(1.95), Inches(2.92), Inches(4.4), fill=BG2, line=BORDER,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
    rect(s, gx, Inches(1.95), Inches(2.92), Inches(0.6), fill=GREEN,
         shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.04)
    textbox(s, gx, Inches(2.04), Inches(2.92), Inches(0.45),
            [P([R(h, 15, WHITE, True)], align=PP_ALIGN.CENTER, sa=0)], anchor=MSO_ANCHOR.MIDDLE)
    textbox(s, gx+Inches(0.28), Inches(2.8), Inches(2.4), Inches(3.4),
            bullet_paras([(t,) for t in items], sz=13, gap=10))

# =====================================================================
# SLIDE 21 — LIMITATIONS
# =====================================================================
s = new_slide(); chrome(s, "Limitations", "Current Limitations")
textbox(s, Inches(0.7), Inches(1.85), Inches(11.9), Inches(4.8),
        bullet_paras([
            ("In-process cache only — no horizontal scaling without a distributed cache (Redis).", "•", AMBER),
            ("No real-time push — leaderboard / dashboard refresh on navigation (no WebSocket).", "•", AMBER),
            ("schema.sql migrations — no Flyway / Liquibase for complex schema evolution yet.", "•", AMBER),
            ("No image or diagram support inside problem statements.", "•", AMBER),
            ("No email notifications (registration, password reset, contest reminders).", "•", AMBER),
            ("Single-node scheduler — duplicate transitions possible if scaled to many instances.", "•", AMBER),
            ("No plagiarism / answer-sharing detection between contest participants.", "•", AMBER),
        ], sz=16, gap=13))

# =====================================================================
# SLIDE 22 — FUTURE WORK
# =====================================================================
s = new_slide(); chrome(s, "Future Work", "Future Work")
fw_items = [
    "Image & LaTeX support in problems (KaTeX / MathJax)",
    "Real-time updates via WebSocket / Server-Sent Events",
    "Email notifications (Spring Mail + SMTP)",
    "Distributed caching with Redis",
    "Flyway / Liquibase database migrations",
    "Mobile app (React Native / Flutter, Android-first, offline)",
    "Social features — following, badges, streak achievements",
    "Teacher dashboard — classes, assignments, progress tracking",
    "AI-assisted Bangla problem generation for setters",
    "Advanced per-problem analytics & difficulty calibration",
]
for i, t in enumerate(fw_items):
    col, row = i % 2, i // 2
    gx = Inches(0.7 + col * 6.15)
    gy = Inches(1.9 + row * 0.96)
    node(s, gx, gy, Inches(0.45), Inches(0.45), "→", fill=GREEN_TINT, tcolor=GREEN_DARK,
         tsize=15, radius=0.2)
    textbox(s, gx+Inches(0.62), gy+Inches(0.0), Inches(5.3), Inches(0.7),
            [P([R(t, 13.5, TEXT)], sa=0, line=1.05)], anchor=MSO_ANCHOR.MIDDLE)

# =====================================================================
# SLIDE 23 — CONCLUSION
# =====================================================================
s = new_slide(); chrome(s, "Conclusion", "Conclusion")
textbox(s, Inches(0.7), Inches(1.85), Inches(11.9), Inches(4.0), bullet_paras([
    ("Onushiddhanto delivers a full competitive problem-solving experience — rating engine, live contests, "
     "recommendations and analytics — end-to-end in Bangla, with no coding required.",),
    ("It removes the two key barriers (language and programming) for Class 6–12 students.",),
    ("Technically robust: multi-layer security, modified Elo + Codeforces-style engine, Caffeine caching, "
     "and an automated contest scheduler.",),
    ("Central contribution: language accessibility as a first-class design concern.",),
], sz=17, gap=14))
cy2 = Inches(5.85)
rect(s, Inches(0.6), cy2, Inches(12.1), Inches(0.95), fill=GREEN,
     shape=MSO_SHAPE.ROUNDED_RECTANGLE, radius=0.06)
textbox(s, Inches(1.0), cy2+Inches(0.18), Inches(11.3), Inches(0.6),
        [P([R("A model for building localized educational technology in underserved language communities.",
             16, WHITE, True)], sa=0)], anchor=MSO_ANCHOR.MIDDLE)

# =====================================================================
# SLIDE 24 — THANK YOU / Q&A
# =====================================================================
s = new_slide()
rect(s, Inches(0), Inches(0), SW, SH, fill=GREEN)
rect(s, Inches(0), Inches(3.05), SW, Inches(0.06), fill=AMBER)
textbox(s, Inches(0), Inches(2.0), SW, Inches(1.3), [
    P([R("Thank You", 48, WHITE, True, SEGOE_SB)], align=PP_ALIGN.CENTER, sa=0, line=1.0)])
textbox(s, Inches(0), Inches(3.25), SW, Inches(0.6), [
    P([R("Questions & Discussion", 20, RGBColor(0xDC,0xF5,0xEA), True, SEGOE)], align=PP_ALIGN.CENTER, sa=0)])
textbox(s, Inches(0), Inches(4.6), SW, Inches(2.0), [
    P([R("Md. Abdul Ahad Sheikh  (CE21016)      ·      Md. Rashed Raihan  (CE21035)",
         15, WHITE, True)], align=PP_ALIGN.CENTER, sa=8),
    P([R("Supervised by Dr. Mostofa Kamal Nasir, Professor, Department of CSE", 13,
         RGBColor(0xCF,0xF5,0xE6))], align=PP_ALIGN.CENTER, sa=6),
    P([R("Mawlana Bhashani Science and Technology University", 13, RGBColor(0xCF,0xF5,0xE6))],
      align=PP_ALIGN.CENTER, sa=0),
])

OUT = r"C:\Users\rashe\Downloads\Onushiddhanto_Presentation.pptx"
prs.save(OUT)
print("SAVED:", OUT)
print("SLIDES:", len(prs.slides._sldIdLst))
