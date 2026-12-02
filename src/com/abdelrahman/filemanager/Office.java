package com.abdelrahman.filemanager;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.zip.*;

/** Hand-written minimal empty OOXML files. */
final class Office {
    static final String H = "<?xml version='1.0' encoding='UTF-8' standalone='yes'?>\n";
    static final String R = "http://schemas.openxmlformats.org/officeDocument/2006/relationships";
    static final String PR = "http://schemas.openxmlformats.org/package/2006/relationships";
    static final String CT = "http://schemas.openxmlformats.org/package/2006/content-types";
    static final String A = "http://schemas.openxmlformats.org/drawingml/2006/main";
    static final String P = "http://schemas.openxmlformats.org/presentationml/2006/main";

    static void put(ZipOutputStream z, String n, String s) throws IOException {
        z.putNextEntry(new ZipEntry(n));
        z.write((H + s).getBytes(StandardCharsets.UTF_8));
        z.closeEntry();
    }
    static String rels(String... r) {
        StringBuilder b = new StringBuilder("<Relationships xmlns='" + PR + "'>");
        for (int i = 0; i < r.length; i += 3) b.append("<Relationship Id='").append(r[i]).append("' Type='").append(R).append('/').append(r[i + 1]).append("' Target='").append(r[i + 2]).append("'/>");
        return b.append("</Relationships>").toString();
    }
    static String ct(String... o) {
        StringBuilder b = new StringBuilder("<Types xmlns='" + CT + "'><Default Extension='rels' ContentType='application/vnd.openxmlformats-package.relationships+xml'/><Default Extension='xml' ContentType='application/xml'/>");
        for (int i = 0; i < o.length; i += 2) b.append("<Override PartName='").append(o[i]).append("' ContentType='").append(o[i + 1]).append("'/>");
        return b.append("</Types>").toString();
    }

    static void write(String kind, File out) throws IOException {
        try (ZipOutputStream z = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(out)))) {
            if (kind.equals("docx")) {
                put(z, "[Content_Types].xml", ct("/word/document.xml", "application/vnd.openxmlformats-officedocument.wordprocessingml.document.main+xml"));
                put(z, "_rels/.rels", rels("rId1", "officeDocument", "word/document.xml"));
                put(z, "word/document.xml", "<w:document xmlns:w='http://schemas.openxmlformats.org/wordprocessingml/2006/main'><w:body><w:p/><w:sectPr><w:pgSz w:w='11906' w:h='16838'/><w:pgMar w:top='1440' w:right='1440' w:bottom='1440' w:left='1440' w:header='708' w:footer='708' w:gutter='0'/></w:sectPr></w:body></w:document>");
            } else if (kind.equals("xlsx")) {
                put(z, "[Content_Types].xml", ct("/xl/workbook.xml", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml",
                    "/xl/worksheets/sheet1.xml", "application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"));
                put(z, "_rels/.rels", rels("rId1", "officeDocument", "xl/workbook.xml"));
                put(z, "xl/workbook.xml", "<workbook xmlns='http://schemas.openxmlformats.org/spreadsheetml/2006/main' xmlns:r='" + R + "'><sheets><sheet name='Sheet1' sheetId='1' r:id='rId1'/></sheets></workbook>");
                put(z, "xl/_rels/workbook.xml.rels", rels("rId1", "worksheet", "worksheets/sheet1.xml"));
                put(z, "xl/worksheets/sheet1.xml", "<worksheet xmlns='http://schemas.openxmlformats.org/spreadsheetml/2006/main'><sheetData/></worksheet>");
            } else {
                String ns = "xmlns:a='" + A + "' xmlns:r='" + R + "' xmlns:p='" + P + "'";
                String grp = "<p:nvGrpSpPr><p:cNvPr id='1' name=''/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr><p:grpSpPr><a:xfrm><a:off x='0' y='0'/><a:ext cx='0' cy='0'/><a:chOff x='0' y='0'/><a:chExt cx='0' cy='0'/></a:xfrm></p:grpSpPr>";
                put(z, "[Content_Types].xml", ct("/ppt/presentation.xml", "application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml",
                    "/ppt/slideMasters/slideMaster1.xml", "application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml",
                    "/ppt/slideLayouts/slideLayout1.xml", "application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml",
                    "/ppt/slides/slide1.xml", "application/vnd.openxmlformats-officedocument.presentationml.slide+xml",
                    "/ppt/theme/theme1.xml", "application/vnd.openxmlformats-officedocument.theme+xml"));
                put(z, "_rels/.rels", rels("rId1", "officeDocument", "ppt/presentation.xml"));
                put(z, "ppt/presentation.xml", "<p:presentation " + ns + "><p:sldMasterIdLst><p:sldMasterId id='2147483648' r:id='rId1'/></p:sldMasterIdLst><p:sldIdLst><p:sldId id='256' r:id='rId2'/></p:sldIdLst><p:sldSz cx='9144000' cy='6858000' type='screen4x3'/><p:notesSz cx='6858000' cy='9144000'/></p:presentation>");
                put(z, "ppt/_rels/presentation.xml.rels", rels("rId1", "slideMaster", "slideMasters/slideMaster1.xml", "rId2", "slide", "slides/slide1.xml", "rId3", "theme", "theme/theme1.xml"));
                put(z, "ppt/slideMasters/slideMaster1.xml", "<p:sldMaster " + ns + "><p:cSld><p:bg><p:bgRef idx='1001'><a:schemeClr val='bg1'/></p:bgRef></p:bg><p:spTree>" + grp + "</p:spTree></p:cSld><p:clrMap bg1='lt1' tx1='dk1' bg2='lt2' tx2='dk2' accent1='accent1' accent2='accent2' accent3='accent3' accent4='accent4' accent5='accent5' accent6='accent6' hlink='hlink' folHlink='folHlink'/><p:sldLayoutIdLst><p:sldLayoutId id='2147483649' r:id='rId1'/></p:sldLayoutIdLst></p:sldMaster>");
                put(z, "ppt/slideMasters/_rels/slideMaster1.xml.rels", rels("rId1", "slideLayout", "../slideLayouts/slideLayout1.xml", "rId2", "theme", "../theme/theme1.xml"));
                put(z, "ppt/slideLayouts/slideLayout1.xml", "<p:sldLayout " + ns + " type='blank' preserve='1'><p:cSld name='Blank'><p:spTree>" + grp + "</p:spTree></p:cSld><p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sldLayout>");
                put(z, "ppt/slideLayouts/_rels/slideLayout1.xml.rels", rels("rId1", "slideMaster", "../slideMasters/slideMaster1.xml"));
                put(z, "ppt/slides/slide1.xml", "<p:sld " + ns + "><p:cSld><p:spTree>" + grp + "</p:spTree></p:cSld><p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sld>");
                put(z, "ppt/slides/_rels/slide1.xml.rels", rels("rId1", "slideLayout", "../slideLayouts/slideLayout1.xml"));
                String fill = "<a:solidFill><a:schemeClr val='phClr'/></a:solidFill>";
                String ln = "<a:ln w='9525'>" + fill + "</a:ln>";
                put(z, "ppt/theme/theme1.xml", "<a:theme xmlns:a='" + A + "' name='Office'><a:themeElements><a:clrScheme name='Office'>"
                    + "<a:dk1><a:srgbClr val='000000'/></a:dk1><a:lt1><a:srgbClr val='FFFFFF'/></a:lt1><a:dk2><a:srgbClr val='44546A'/></a:dk2><a:lt2><a:srgbClr val='E7E6E6'/></a:lt2>"
                    + "<a:accent1><a:srgbClr val='4472C4'/></a:accent1><a:accent2><a:srgbClr val='ED7D31'/></a:accent2><a:accent3><a:srgbClr val='A5A5A5'/></a:accent3><a:accent4><a:srgbClr val='FFC000'/></a:accent4><a:accent5><a:srgbClr val='5B9BD5'/></a:accent5><a:accent6><a:srgbClr val='70AD47'/></a:accent6>"
                    + "<a:hlink><a:srgbClr val='0563C1'/></a:hlink><a:folHlink><a:srgbClr val='954F72'/></a:folHlink></a:clrScheme>"
                    + "<a:fontScheme name='Office'><a:majorFont><a:latin typeface='Calibri'/><a:ea typeface=''/><a:cs typeface=''/></a:majorFont><a:minorFont><a:latin typeface='Calibri'/><a:ea typeface=''/><a:cs typeface=''/></a:minorFont></a:fontScheme>"
                    + "<a:fmtScheme name='Office'><a:fillStyleLst>" + fill + fill + fill + "</a:fillStyleLst><a:lnStyleLst>" + ln + ln + ln + "</a:lnStyleLst>"
                    + "<a:effectStyleLst><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle><a:effectStyle><a:effectLst/></a:effectStyle></a:effectStyleLst>"
                    + "<a:bgFillStyleLst>" + fill + fill + fill + "</a:bgFillStyleLst></a:fmtScheme></a:themeElements></a:theme>");
            }
        }
    }
}
