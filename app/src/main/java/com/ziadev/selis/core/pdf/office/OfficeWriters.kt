package com.ziadev.selis.core.pdf.office

import java.io.OutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object ZipWriter {
    fun escapeXml(text: String): String = buildString(text.length) {
        for (ch in text) {
            when (ch) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&apos;")
                else -> append(ch)
            }
        }
    }

    fun writeZip(out: OutputStream, entries: Map<String, String>) {
        ZipOutputStream(out).use { zos ->
            entries.forEach { (path, content) ->
                zos.putNextEntry(ZipEntry(path))
                zos.write(content.toByteArray(Charsets.UTF_8))
                zos.closeEntry()
            }
        }
    }
}

/** Pure ZipOutputStream DOCX writer with Arabic RTL (<w:bidi/> and <w:rtl/>) support */
object DocxWriter {
    fun write(lines: List<String>, out: OutputStream) {
        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/word/document.xml" ContentType="application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"/>
</Types>"""

        val rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="word/document.xml"/>
</Relationships>"""

        val docRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"/>"""

        val paragraphs = lines.joinToString("\n") { line ->
            val hasArabic = line.any { it in '\u0600'..'\u06FF' }
            val escaped = ZipWriter.escapeXml(line)
            if (hasArabic) {
                """    <w:p><w:pPr><w:bidi/></w:pPr><w:r><w:rPr><w:rtl/></w:rPr><w:t xml:space="preserve">$escaped</w:t></w:r></w:p>"""
            } else {
                """    <w:p><w:r><w:t xml:space="preserve">$escaped</w:t></w:r></w:p>"""
            }
        }

        val documentXml = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<w:document xmlns:w="http://schemas.openxmlformats.org/wordprocessingml/2006/main">
  <w:body>
$paragraphs
    <w:sectPr/>
  </w:body>
</w:document>"""

        ZipWriter.writeZip(
            out,
            mapOf(
                "[Content_Types].xml" to contentTypes,
                "_rels/.rels" to rels,
                "word/_rels/document.xml.rels" to docRels,
                "word/document.xml" to documentXml
            )
        )
    }
}

/** Pure ZipOutputStream XLSX writer using inlineStr cells and A..Z..AA column naming */
object XlsxWriter {

    /** 1-based column index to Excel column name (1->A, 26->Z, 27->AA, 28->AB) */
    fun columnName(index1Based: Int): String {
        var n = index1Based
        val sb = StringBuilder()
        while (n > 0) {
            val rem = (n - 1) % 26
            sb.append(('A' + rem))
            n = (n - 1) / 26
        }
        return sb.reverse().toString()
    }

    fun write(lines: List<String>, out: OutputStream) {
        val contentTypes = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
</Types>"""

        val rels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>"""

        val workbook = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets><sheet name="Selis" sheetId="1" r:id="rId1"/></sheets>
</workbook>"""

        val wbRels = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
</Relationships>"""

        val rowsXml = buildString {
            lines.forEachIndexed { rIdx, line ->
                val rowNum = rIdx + 1
                val cells = line.split("  ").map { it.trim() }.filter { it.isNotEmpty() }
                if (cells.isEmpty()) return@forEachIndexed
                append("""    <row r="$rowNum">""")
                cells.forEachIndexed { cIdx, cellText ->
                    val ref = "${columnName(cIdx + 1)}$rowNum"
                    append("""<c r="$ref" t="inlineStr"><is><t>${ZipWriter.escapeXml(cellText)}</t></is></c>""")
                }
                append("</row>\n")
            }
        }

        val sheet1 = """<?xml version="1.0" encoding="UTF-8" standalone="yes"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>
$rowsXml  </sheetData>
</worksheet>"""

        ZipWriter.writeZip(
            out,
            mapOf(
                "[Content_Types].xml" to contentTypes,
                "_rels/.rels" to rels,
                "xl/workbook.xml" to workbook,
                "xl/_rels/workbook.xml.rels" to wbRels,
                "xl/worksheets/sheet1.xml" to sheet1
            )
        )
    }
}
