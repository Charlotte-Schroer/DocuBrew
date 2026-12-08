package be.ehb.docubrew.service;

import dev.langchain4j.data.document.Document;
import dev.langchain4j.data.document.loader.FileSystemDocumentLoader;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.EmbeddingStoreIngestor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class DocumentService {

    private final EmbeddingStore<TextSegment> embeddingStore;

    public DocumentService(EmbeddingStore<TextSegment> embeddingStore){
        this.embeddingStore = embeddingStore;
    }

    public void index(MultipartFile file) throws IOException{
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("The uploaded file is empty.");
        }

        Path tempFile = Files.createTempFile("docubrew-", ".pdf");
        try {
            file.transferTo(tempFile);
            Document document = FileSystemDocumentLoader.loadDocument(tempFile);
            EmbeddingStoreIngestor.ingest(document, embeddingStore);
        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
