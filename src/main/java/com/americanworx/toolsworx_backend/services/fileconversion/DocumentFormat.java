package com.americanworx.toolsworx_backend.services.fileconversion;

import java.util.Arrays;
import java.util.Collections;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Supported document formats for conversion flows.
 */
public enum DocumentFormat {
    DOCX("docx"),
    DOC("doc"),
    PDF("pdf"),
    XLSX("xlsx"),
    XLS("xls"),
    ODT("odt"),
    ODS("ods"),
    RTF("rtf"),
    TXT("txt"),
    CSV("csv"),
    HTML("html"),
    ODP("odp"),
    PPTX("pptx"),
    EPUB("epub");

    private static final Map<String, DocumentFormat> BY_EXTENSION;

    static {
        BY_EXTENSION = Collections.unmodifiableMap(
                Arrays.stream(values())
                        .collect(Collectors.toUnmodifiableMap(
                                format -> format.extension,
                                format -> format
                        ))
        );
    }

    private final String extension;

    DocumentFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }

    public static Optional<DocumentFormat> fromExtension(String extension) {
        if (extension == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(BY_EXTENSION.get(extension.toLowerCase()));
    }
}
