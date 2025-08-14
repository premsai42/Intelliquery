package com.intelliquery.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.Resource;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final VectorStore vectorStore;

    public void ingestPdfs() {
        try {
            var resolver = new PathMatchingResourcePatternResolver();
            Resource[] pdfs = resolver.getResources("classpath:/docs/*.pdf");
            if (pdfs.length == 0) {
                log.info("No PDFs found under classpath:/docs");
                return;
            }

            for (Resource pdf : pdfs) {
                log.info("Reading PDF: {}", pdf.getFilename());
                var reader = new PagePdfDocumentReader(pdf,
                        PdfDocumentReaderConfig.builder()
                                .withPageTopMargin(0)
                                .withPageBottomMargin(0)
                                .build());
                List<Document> pages = reader.get();
                for (int i = 0; i < pages.size(); i++) {
                    var m = new HashMap<>(pages.get(i).getMetadata());
                    m.put("source", pdf.getFilename() + "#page=" + (i + 1));
                    pages.set(i, new Document(pages.get(i).getContent(), m));
                }
                var splitter = new TokenTextSplitter();
                List<Document> chunks = splitter.apply(pages);
                vectorStore.add(chunks);
                log.info("Ingested {} chunks from {}", chunks.size(), pdf.getFilename());
            }
        } catch (Exception e) {
            log.error("Failed to ingest PDFs", e);
        }
    }

    public List<Document> search(String query, int topK) {
        // CORRECTED: The API for SearchRequest was slightly different in 0.8.1.
        // This uses the correct static factory method `defaults()`.
        return vectorStore.similaritySearch(
                SearchRequest.defaults()
                        .withQuery(query)
                        .withTopK(topK)
        );
    }

    public List<String> sourcesOf(List<Document> docs) {
        return docs.stream()
                .map(d -> Objects.toString(d.getMetadata().get("source"), "unknown"))
                .distinct()
                .collect(Collectors.toList());
    }
}
