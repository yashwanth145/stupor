#!/usr/bin/env python3
"""Write src/test/resources/testdata.xlsx without third-party packages."""

import zipfile
from pathlib import Path
from xml.sax.saxutils import escape

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "src" / "test" / "resources" / "testdata.xlsx"

SHEETS = {
    "Products": [
        ["TestId", "SearchQuery", "Category", "Token"],
        ["TC001", "Samsung Galaxy", "Mobile", "samsung"],
        ["TC002", "Apple iPhone", "Mobile", "iphone"],
        ["TC003", "HP Laptop", "Laptop", "hp"],
        ["TC004", "Dell Laptop", "Laptop", "dell"],
        ["TC005", "Wireless Headphones", "Electronics", "headphone"],
    ],
    "Pincodes": [
        ["TestId", "Pincode", "Kind"],
        ["TC-AV-01", "560103", "valid"],
        ["TC-AV-02", "110001", "valid"],
        ["TC-AV-03", "000000", "invalid"],
        ["TC-AV-04", "12345", "invalid"],
    ],
    "NegativeSearch": [
        ["TestId", "SearchQuery", "Kind"],
        ["TC-SR-EMPTY", "", "empty"],
        ["TC-SR-BAD", "zzqqxxnonexistentitem987654", "invalid"],
    ],
    "Suggestions": [
        ["TestId", "Prefix", "Token"],
        ["TC-SG-01", "iph", "iphone"],
    ],
    "Comparison": [
        ["TestId", "SearchQuery", "Category"],
        ["TC-CMP-01", "Samsung Galaxy", "Mobile"],
        ["TC-CMP-02", "HP Laptop", "Laptop"],
    ],
}


def col(index):
    name = ""
    n = index + 1
    while n:
        n, rem = divmod(n - 1, 26)
        name = chr(65 + rem) + name
    return name


def sheet_xml(rows):
    body = ['<?xml version="1.0" encoding="UTF-8" standalone="yes"?>',
            '<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"><sheetData>']
    for r, row in enumerate(rows, start=1):
        body.append(f'<row r="{r}">')
        for c, value in enumerate(row):
            ref = f"{col(c)}{r}"
            text = escape(value if value is not None else "")
            body.append(f'<c r="{ref}" t="inlineStr"><is><t>{text}</t></is></c>')
        body.append("</row>")
    body.append("</sheetData></worksheet>")
    return "".join(body)


def main():
    sheet_names = list(SHEETS)
    content_types = [
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>',
        '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">',
        '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>',
        '<Default Extension="xml" ContentType="application/xml"/>',
        '<Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>',
        '<Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>',
    ]
    overrides = []
    workbook_sheets = []
    rels = []
    for i, name in enumerate(sheet_names, start=1):
        overrides.append(
            f'<Override PartName="/xl/worksheets/sheet{i}.xml" '
            f'ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>'
        )
        workbook_sheets.append(f'<sheet name="{escape(name)}" sheetId="{i}" r:id="rId{i}"/>')
        rels.append(
            f'<Relationship Id="rId{i}" '
            f'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" '
            f'Target="worksheets/sheet{i}.xml"/>'
        )
    content_types.extend(overrides)
    content_types.append("</Types>")
    rels.append(
        '<Relationship Id="rIdStyles" '
        'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" '
        'Target="styles.xml"/>'
    )
    workbook = (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" '
        'xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">'
        f'<sheets>{"".join(workbook_sheets)}</sheets></workbook>'
    )
    workbook_rels = (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
        f'{"".join(rels)}</Relationships>'
    )
    root_rels = (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">'
        '<Relationship Id="rId1" '
        'Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" '
        'Target="xl/workbook.xml"/></Relationships>'
    )
    styles = (
        '<?xml version="1.0" encoding="UTF-8" standalone="yes"?>'
        '<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">'
        '<fonts count="1"><font><sz val="11"/><name val="Calibri"/></font></fonts>'
        '<fills count="1"><fill><patternFill patternType="none"/></fill></fills>'
        '<borders count="1"><border/></borders>'
        '<cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>'
        '<cellXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/></cellXfs>'
        '</styleSheet>'
    )
    OUT.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(OUT, "w", compression=zipfile.ZIP_DEFLATED) as zf:
        zf.writestr("[Content_Types].xml", "".join(content_types))
        zf.writestr("_rels/.rels", root_rels)
        zf.writestr("xl/workbook.xml", workbook)
        zf.writestr("xl/_rels/workbook.xml.rels", workbook_rels)
        zf.writestr("xl/styles.xml", styles)
        for i, name in enumerate(sheet_names, start=1):
            zf.writestr(f"xl/worksheets/sheet{i}.xml", sheet_xml(SHEETS[name]))
    print(OUT)


if __name__ == "__main__":
    main()
