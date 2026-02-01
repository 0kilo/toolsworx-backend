package com.americanworx.toolsworx_backend.services.fileconversion;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.stream.Stream;

/**
 * Wraps the UNO headless bridge so that conversions delegate to the
 * installed LibreOffice binary.
 */
@Component
public class FileConversionHelper {

    private static final Logger LOGGER = LoggerFactory.getLogger(FileConversionHelper.class);

    private final String libreOfficeBinary;

    public FileConversionHelper(
            @Value("${toolsworx.libreoffice.binary:/usr/bin/libreoffice}") String libreOfficeBinary) {
        this.libreOfficeBinary = libreOfficeBinary;
    }

    public Path convert(Path source, DocumentFormat sourceFormat, DocumentFormat targetFormat, Path outDir)
            throws IOException {
        Objects.requireNonNull(source, "source path is required");
        Objects.requireNonNull(targetFormat, "target format is required");
        if (!Files.isRegularFile(source)) {
            throw new IOException("Source file does not exist or is not a regular file: " + source);
        }
        Files.createDirectories(outDir);
        LOGGER.info("Converting file {} -> {} via LibreOffice", source, targetFormat);
        ProcessBuilder builder = new ProcessBuilder(
                libreOfficeBinary,
                "--headless",
                "--nologo",
                "--nofirststartwizard",
                "--norestore",
                "--nolockcheck",
                "--nodefault",
                "--convert-to",
                targetFormat.getExtension(),
                "--outdir",
                outDir.toAbsolutePath().toString(),
                source.toAbsolutePath().toString());
        if (sourceFormat == DocumentFormat.PDF && targetFormat == DocumentFormat.DOCX) {
            builder.command().add("--infilter=writer_pdf_import");
        }
        LOGGER.debug("LibreOffice command: {}", builder.command());
        builder.redirectErrorStream(true);
        // builder.environment().putIfAbsent("SAL_USE_VCLPLUGIN", "gen");
        
        builder.environment().putIfAbsent("PATH", System.getenv("PATH"));
        Process process;
        try {
            LOGGER.info("Builder pre-start: ");
            process = builder.start();
        } catch (IOException e) {
            LOGGER.error("Unable to start soffice binary at {}: {}", libreOfficeBinary, e.getMessage(), e);
            throw new IOException("Failed to launch LibreOffice binary: " + libreOfficeBinary, e);
        }
        LOGGER.info("Builder pre-reader");
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            reader.lines().forEach(line -> LOGGER.debug("LibreOffice: {}", line));
        }
        LOGGER.info("Builder post-reader");
        try {
            int exit = process.waitFor();
        LOGGER.info("LibreOffice exit code: {}", exit);
            if (exit != 0) {
                LOGGER.error("LibreOffice conversion exited with code {}", exit);
                throw new IOException("LibreOffice conversion failed (exit code " + exit + ")");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("LibreOffice conversion was interrupted", e);
        }
        Path candidate = outDir.resolve(changeExtension(source.getFileName().toString(), targetFormat.getExtension()));
        LOGGER.info("candidate: {}", candidate);
        if (!Files.exists(candidate)) {
            try (Stream<Path> matches = Files.list(outDir)) {
                candidate = matches
                        .filter(path -> path.toString().toLowerCase().endsWith("." + targetFormat.getExtension()))
                        .findFirst()
                        .orElseThrow(() -> new IOException("LibreOffice did not produce expected file"));
            }
        }
        return candidate;
    }

    private static String changeExtension(String fileName, String targetExtension) {
        int index = fileName.lastIndexOf('.');
        String base = index > -1 ? fileName.substring(0, index) : fileName;
        return base + "." + targetExtension;
    }
}
