package com.austodotracker.app.util

import com.austodotracker.app.data.Trip
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

object XlsxExporter {

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())

    fun export(trips: List<Trip>, outputStream: OutputStream) {
        val sharedStrings = mutableListOf<String>()
        fun si(s: String): Int {
            val existing = sharedStrings.indexOf(s)
            return if (existing >= 0) existing else sharedStrings.size.also { sharedStrings.add(s) }
        }

        val headers = listOf(
            "Date", "Registration", "Start (km)", "End (km)", "Distance (km)",
            "Type", "Purpose", "Destination", "Client / Project", "Notes"
        )
        data class Cell(val value: String, val isString: Boolean)

        val headerRow = headers.map { Cell(it, true) }
        val dataRows = trips.map { trip ->
            listOf(
                Cell(dateFormat.format(Date(trip.date)), true),
                Cell(trip.vehicleRego ?: "", true),
                Cell(trip.startOdometer.toString(), false),
                Cell(trip.endOdometer?.toString() ?: "", false),
                Cell(trip.distanceKm?.toString() ?: "", false),
                Cell(trip.tripType?.replaceFirstChar { it.uppercase() } ?: "", true),
                Cell(trip.purpose ?: "", true),
                Cell(trip.destination ?: "", true),
                Cell(trip.clientProject ?: "", true),
                Cell(trip.notes ?: "", true)
            )
        }
        val allRows = listOf(headerRow) + dataRows
        allRows.forEach { row -> row.forEach { cell -> if (cell.isString && cell.value.isNotEmpty()) si(cell.value) } }

        fun rowXml(rowIndex: Int, cells: List<Cell>): String {
            val sb = StringBuilder("<row r=\"${rowIndex + 1}\">")
            cells.forEachIndexed { colIndex, cell ->
                val colLetter = ('A' + colIndex)
                val ref = "$colLetter${rowIndex + 1}"
                if (cell.value.isEmpty()) return@forEachIndexed
                if (cell.isString) sb.append("<c r=\"$ref\" t=\"s\"><v>${sharedStrings.indexOf(cell.value)}</v></c>")
                else sb.append("<c r=\"$ref\"><v>${cell.value}</v></c>")
            }
            sb.append("</row>")
            return sb.toString()
        }

        ZipOutputStream(outputStream).use { zip ->
            zip.putNextEntry(ZipEntry("[Content_Types].xml"))
            zip.write("""<?xml version="1.0" encoding="UTF-8"?>
<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">
  <Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>
  <Default Extension="xml" ContentType="application/xml"/>
  <Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/>
  <Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/>
  <Override PartName="/xl/sharedStrings.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sharedStrings+xml"/>
  <Override PartName="/xl/styles.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml"/>
</Types>""".trimIndent().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("_rels/.rels"))
            zip.write("""<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument" Target="xl/workbook.xml"/>
</Relationships>""".trimIndent().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/workbook.xml"))
            zip.write("""<?xml version="1.0" encoding="UTF-8"?>
<workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main"
          xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
  <sheets><sheet name="Vehicle Log" sheetId="1" r:id="rId1"/></sheets>
</workbook>""".trimIndent().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/_rels/workbook.xml.rels"))
            zip.write("""<?xml version="1.0" encoding="UTF-8"?>
<Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet" Target="worksheets/sheet1.xml"/>
  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/sharedStrings" Target="sharedStrings.xml"/>
  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles" Target="styles.xml"/>
</Relationships>""".trimIndent().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/styles.xml"))
            zip.write("""<?xml version="1.0" encoding="UTF-8"?>
<styleSheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <fonts count="2">
    <font><sz val="11"/><name val="Calibri"/></font>
    <font><b/><sz val="11"/><name val="Calibri"/></font>
  </fonts>
  <fills count="2">
    <fill><patternFill patternType="none"/></fill>
    <fill><patternFill patternType="gray125"/></fill>
  </fills>
  <borders count="1"><border><left/><right/><top/><bottom/><diagonal/></border></borders>
  <cellStyleXfs count="1"><xf numFmtId="0" fontId="0" fillId="0" borderId="0"/></cellStyleXfs>
  <cellXfs count="2">
    <xf numFmtId="0" fontId="0" fillId="0" borderId="0" xfId="0"/>
    <xf numFmtId="0" fontId="1" fillId="0" borderId="0" xfId="0"/>
  </cellXfs>
</styleSheet>""".trimIndent().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/sharedStrings.xml"))
            val ssXml = StringBuilder("""<?xml version="1.0" encoding="UTF-8"?>
<sst xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" count="${sharedStrings.size}" uniqueCount="${sharedStrings.size}">""")
            sharedStrings.forEach { s -> ssXml.append("<si><t>${s.xmlEscape()}</t></si>") }
            ssXml.append("</sst>")
            zip.write(ssXml.toString().toByteArray()); zip.closeEntry()

            zip.putNextEntry(ZipEntry("xl/worksheets/sheet1.xml"))
            val wsXml = StringBuilder("""<?xml version="1.0" encoding="UTF-8"?>
<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">
  <sheetData>""")
            allRows.forEachIndexed { rowIndex, cells -> wsXml.append(rowXml(rowIndex, cells)) }
            wsXml.append("</sheetData></worksheet>")
            zip.write(wsXml.toString().toByteArray()); zip.closeEntry()
        }
    }

    private fun String.xmlEscape(): String = this
        .replace("&", "&amp;").replace("<", "&lt;")
        .replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&apos;")
}
