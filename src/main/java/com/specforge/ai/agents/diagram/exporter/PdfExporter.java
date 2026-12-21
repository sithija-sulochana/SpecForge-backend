package com.specforge.ai.agents.diagram.exporter;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.specforge.ai.agents.diagram.dto.SrsDocument;
import com.specforge.ai.agents.diagram.exporter.impl.DocumentExporter;
import com.specforge.ai.enums.DocumentFormat;
import java.io.ByteArrayOutputStream;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.springframework.stereotype.Component;

import javax.swing.text.html.HTMLDocument;
import java.nio.charset.StandardCharsets;
import java.util.List;
@Component
public class PdfExporter implements DocumentExporter {
    private final MarkdownExporter markdownExporter;

    public PdfExporter(MarkdownExporter markdownExporter) {
        this.markdownExporter = markdownExporter;
    }

    @Override
    public DocumentFormat suppoertFormat() {
        return DocumentFormat.PDF;
    }

    @Override
    public byte[] exporter(SrsDocument document) {
        String markdown = new String(markdownExporter.exporter(document), StandardCharsets.UTF_8);
        String html = converToHTML(markdown);
        String styledHtml = buildHtmlDocument(html);
        return generatePdf(styledHtml);
    }
    public String converToHTML(String markdown){
        List<Extension> extensions = List.of(TablesExtension.create());
        Parser parser = Parser.builder().extensions(extensions).build();
        HtmlRenderer reader = HtmlRenderer.builder().extensions(extensions).sanitizeUrls(true).escapeHtml(true).build();
        return reader.render(parser.parse(markdown));
    }
    private String buildHtmlDocument(String content) {

        return """
                <html xmlns="http://www.w3.org/1999/xhtml">
                    <head>
                        <style>
                            @page {
                                size: A4;
                                margin: 20mm;
                            }

                            body {
                                font-family: serif;
                                font-size: 11pt;
                                line-height: 1.5;
                                color: #222222;
                            }

                            h1, h2, h3 {
                                color: #222222;
                                page-break-after: avoid;
                            }

                            table {
                                width: 100%%;
                                border-collapse: collapse;
                            }

                            th, td {
                                border: 1px solid #aaaaaa;
                                padding: 6px;
                            }

                            th {
                                background-color: #eeeeee;
                            }

                            thead {
                                display: table-header-group;
                            }
                        </style>
                    </head>
                    <body>
                        %s
                    </body>
                </html>
                """.formatted(content);
    }
    private byte[] generatePdf(String html){
        try(ByteArrayOutputStream output = new ByteArrayOutputStream()){
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.withHtmlContent(html, null);
            builder.useExternalResourceAccessControl((uri,type)->false, null);
            builder.toStream(output);
            builder.run();

            return output.toByteArray();
        }catch (Exception e){
            throw new RuntimeException("Failed to generate PDF", e);
        }
    }
}
