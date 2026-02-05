package com.americanworx.toolsworx_backend.services.fileconversion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * Spring-managed bean responsible for converting between known document formats.
 * Each conversion method delegates to OpenOffice headless automation for
 * fidelity across the canonical conversion pairs.
 */
@Service
public class FileConversionService {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileConversionService.class);

    private final FileConversionHelper openOfficeHelper;

    public FileConversionService(FileConversionHelper openOfficeHelper) {
        this.openOfficeHelper = openOfficeHelper;
    }

    /* Word → PDF */
    public Path convertDocxToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOCX, DocumentFormat.PDF, source, target);
    }

    public Path convertDocToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOC, DocumentFormat.PDF, source, target);
    }

    /* PDF → Word */
    public Path convertPdfToDocx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.DOCX, source, target);
    }

    public Path convertPdfToDoc(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.DOC, source, target);
    }

    /* Excel → PDF */
    public Path convertXlsxToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLSX, DocumentFormat.PDF, source, target);
    }

    public Path convertXlsToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLS, DocumentFormat.PDF, source, target);
    }

    /* PDF → Excel */
    public Path convertPdfToXlsx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.XLSX, source, target);
    }

    public Path convertPdfToXls(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.XLS, source, target);
    }

    /* Word ↔ Excel */
    public Path convertDocxToXlsx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOCX, DocumentFormat.XLSX, source, target);
    }

    public Path convertDocToXlsx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOC, DocumentFormat.XLSX, source, target);
    }

    public Path convertXlsxToDocx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLSX, DocumentFormat.DOCX, source, target);
    }

    public Path convertXlsToDoc(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLS, DocumentFormat.DOC, source, target);
    }

    /* ODF → PDF */
    public Path convertOdtToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODT, DocumentFormat.PDF, source, target);
    }

    public Path convertOdsToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODS, DocumentFormat.PDF, source, target);
    }

    /* PDF → ODF */
    public Path convertPdfToOdt(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.ODT, source, target);
    }

    public Path convertPdfToOds(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.ODS, source, target);
    }

    /* Word ↔ ODF */
    public Path convertOdtToDocx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODT, DocumentFormat.DOCX, source, target);
    }

    public Path convertDocxToOdt(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOCX, DocumentFormat.ODT, source, target);
    }

    /* Spreadsheet ↔ ODF */
    public Path convertOdsToXlsx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODS, DocumentFormat.XLSX, source, target);
    }

    public Path convertXlsxToOds(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLSX, DocumentFormat.ODS, source, target);
    }

    /* RTF ↔ ODF */
    public Path convertOdtToRtf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODT, DocumentFormat.RTF, source, target);
    }

    public Path convertRtfToOdt(Path source, Path target) throws IOException {
        return convert(DocumentFormat.RTF, DocumentFormat.ODT, source, target);
    }

    /* RTF ↔ PDF */
    public Path convertRtfToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.RTF, DocumentFormat.PDF, source, target);
    }

    public Path convertPdfToRtf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.RTF, source, target);
    }

    /* Text / CSV / HTML ↔ DOCX */
    public Path convertTxtToDocx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.TXT, DocumentFormat.DOCX, source, target);
    }

    public Path convertDocxToTxt(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOCX, DocumentFormat.TXT, source, target);
    }

    public Path convertCsvToXlsx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.CSV, DocumentFormat.XLSX, source, target);
    }

    public Path convertXlsxToCsv(Path source, Path target) throws IOException {
        return convert(DocumentFormat.XLSX, DocumentFormat.CSV, source, target);
    }

    public Path convertHtmlToDocx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.HTML, DocumentFormat.DOCX, source, target);
    }

    public Path convertDocxToHtml(Path source, Path target) throws IOException {
        return convert(DocumentFormat.DOCX, DocumentFormat.HTML, source, target);
    }

    /* Text / CSV / HTML → PDF */
    public Path convertTxtToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.TXT, DocumentFormat.PDF, source, target);
    }

    public Path convertCsvToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.CSV, DocumentFormat.PDF, source, target);
    }

    public Path convertHtmlToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.HTML, DocumentFormat.PDF, source, target);
    }

    /* Presentations / PDF */
    public Path convertOdpToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.ODP, DocumentFormat.PDF, source, target);
    }

    public Path convertPptxToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PPTX, DocumentFormat.PDF, source, target);
    }

    public Path convertPdfToOdp(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.ODP, source, target);
    }

    public Path convertPdfToPptx(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.PPTX, source, target);
    }

    /* EPUB ↔ PDF */
    public Path convertEpubToPdf(Path source, Path target) throws IOException {
        return convert(DocumentFormat.EPUB, DocumentFormat.PDF, source, target);
    }

    public Path convertPdfToEpub(Path source, Path target) throws IOException {
        return convert(DocumentFormat.PDF, DocumentFormat.EPUB, source, target);
    }

    public String encodeFileToBase64(Path source) throws IOException {
        byte[] bytes = Files.readAllBytes(source);
        return Base64.getEncoder().encodeToString(bytes);
    }

    public Path convert(DocumentFormat sourceFormat, DocumentFormat targetFormat, Path source, Path target) throws IOException {
        ensureSourceFormatMatches(sourceFormat, source);
        Path tempDir = Files.createTempDirectory("oo-conversion-");
        try {
            Path produced = openOfficeHelper.convert(source, sourceFormat, targetFormat, tempDir);
            Path parent = target.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            return Files.move(produced, target, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            deleteDirectory(tempDir);
        }
    }

    private void ensureSourceFormatMatches(DocumentFormat expected, Path source) {
        DocumentFormat.fromExtension(getExtension(source))
                .filter(actual -> actual != expected)
                .ifPresent(actual -> LOGGER.warn("source file {} differs from expected format {}; continuing anyway", source, expected));
    }

    private String getExtension(Path source) {
        String fileName = source.getFileName().toString();
        int index = fileName.lastIndexOf('.');
        return index == -1 ? "" : fileName.substring(index + 1);
    }

    private void deleteDirectory(Path tempDir) {
        if (tempDir == null || !Files.exists(tempDir)) {
            return;
        }
        try (Stream<Path> walk = Files.walk(tempDir)) {
            walk.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException e) {
                            LOGGER.debug("Failed to delete {} during cleanup: {}", path, e.getMessage());
                        }
                    });
        } catch (IOException e) {
            LOGGER.debug("Failed to walk temp directory {}: {}", tempDir, e.getMessage());
        }
    }
}
