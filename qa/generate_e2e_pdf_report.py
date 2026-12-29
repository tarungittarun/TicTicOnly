#!/usr/bin/env python3
"""
Pure-Python CI PDF Report Generator for TicTicOnly E2E runs (ReportLab + Pillow).
Zero system Pango/GTK dependencies so GitHub Actions ubuntu-latest never fails on PDF export.
"""
import argparse
import json
import os
from datetime import datetime, timezone

from reportlab.lib import colors
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import mm
from reportlab.platypus import Image, PageBreak, Paragraph, SimpleDocTemplate, Spacer, Table, TableStyle


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--results", required=True)
    parser.add_argument("--junit", required=False)
    parser.add_argument("--screenshots", required=True)
    parser.add_argument("--logcat", required=False)
    parser.add_argument("--output", required=True)
    args = parser.parse_args()

    os.makedirs(os.path.dirname(os.path.abspath(args.output)), exist_ok=True)
    if os.path.exists(args.results):
        with open(args.results, "r", encoding="utf-8") as f:
            data = json.load(f)
    else:
        data = {
            "generated_at": datetime.now(timezone.utc).isoformat(),
            "package": "app.tictic.clock",
            "total": 0,
            "passed": 0,
            "failed": 1,
            "cases": [{
                "id": "bootstrap",
                "title": "E2E Harness Execution",
                "status": "FAIL",
                "duration_s": 0.0,
                "detail": "results.json was not produced (check emulator boot or install step logs).",
                "screenshot": "",
            }],
        }

    doc = SimpleDocTemplate(
        args.output,
        pagesize=A4,
        leftMargin=18 * mm,
        rightMargin=18 * mm,
        topMargin=18 * mm,
        bottomMargin=18 * mm,
        title="TicTicOnly E2E Test Report",
    )
    styles = getSampleStyleSheet()
    title_style = ParagraphStyle("T", parent=styles["Heading1"], fontSize=20, textColor=colors.HexColor("#173C3A"), spaceAfter=6)
    h2_style = ParagraphStyle("H2", parent=styles["Heading2"], fontSize=14, textColor=colors.HexColor("#173C3A"), spaceBefore=12, spaceAfter=6)
    body_style = ParagraphStyle("B", parent=styles["BodyText"], fontSize=10, leading=14, textColor=colors.HexColor("#1F2937"))
    code_style = ParagraphStyle("C", parent=styles["Code"], fontSize=8, leading=10, textColor=colors.HexColor("#374151"))

    story = []
    story.append(Paragraph("TicTicOnly — Automated Android E2E Test Report", title_style))
    story.append(Paragraph(
        f"Package: <b>{data.get('package', 'app.tictic.clock')}</b> &nbsp;|&nbsp; "
        f"Generated: {data.get('generated_at', '')} &nbsp;|&nbsp; "
        f"Total: <b>{data.get('total', 0)}</b> &nbsp;|&nbsp; "
        f"Passed: <font color='#0F766E'><b>{data.get('passed', 0)}</b></font> &nbsp;|&nbsp; "
        f"Failed: <font color='#B91C1C'><b>{data.get('failed', 0)}</b></font>",
        body_style,
    ))
    story.append(Spacer(1, 8))

    rows = [["Case ID", "End-User Journey", "Status", "Time (s)", "Result Summary"]]
    for c in data.get("cases", []):
        rows.append([
            Paragraph(str(c.get("id", "")), body_style),
            Paragraph(str(c.get("title", "")), body_style),
            Paragraph(f"<b>{c.get('status', '')}</b>", body_style),
            f"{c.get('duration_s', 0):.2f}",
            Paragraph(str(c.get("detail", "")), body_style),
        ])

    tbl = Table(rows, colWidths=[28 * mm, 44 * mm, 18 * mm, 16 * mm, 68 * mm], repeatRows=1)
    tbl.setStyle(TableStyle([
        ("BACKGROUND", (0, 0), (-1, 0), colors.HexColor("#173C3A")),
        ("TEXTCOLOR", (0, 0), (-1, 0), colors.white),
        ("GRID", (0, 0), (-1, -1), 0.5, colors.HexColor("#CBD5E1")),
        ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, colors.HexColor("#F1F5F3")]),
        ("VALIGN", (0, 0), (-1, -1), "TOP"),
        ("TOPPADDING", (0, 0), (-1, -1), 5),
        ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
    ]))
    story.append(tbl)

    # Embed captured screenshots
    shots = [c for c in data.get("cases", []) if c.get("screenshot") and os.path.exists(os.path.join(args.screenshots, c["screenshot"]))]
    if shots:
        story.append(PageBreak())
        story.append(Paragraph("Captured End-User Screen Evidence", h2_style))
        for c in shots:
            img_path = os.path.join(args.screenshots, c["screenshot"])
            story.append(Paragraph(f"<b>{c['id']} — {c['title']}</b> ({c['status']})", body_style))
            story.append(Spacer(1, 3))
            story.append(Image(img_path, width=62 * mm, height=124 * mm, kind="proportional"))
            story.append(Spacer(1, 8))

    # Append tail of logcat if any test failed
    if data.get("failed", 0) > 0 and args.logcat and os.path.exists(args.logcat):
        story.append(PageBreak())
        story.append(Paragraph("Failure Logcat Excerpt (Last 60 Lines)", h2_style))
        with open(args.logcat, "r", encoding="utf-8", errors="ignore") as lf:
            tail = "".join(lf.readlines()[-60:])
        safe = tail.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\n", "<br/>")
        story.append(Paragraph(safe, code_style))

    doc.build(story)
    print(f"Generated CI E2E PDF report: {args.output}")


if __name__ == "__main__":
    main()
