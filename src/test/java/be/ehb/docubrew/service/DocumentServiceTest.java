package be.ehb.docubrew.service;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.rag.content.Content;
import dev.langchain4j.rag.content.retriever.EmbeddingStoreContentRetriever;
import dev.langchain4j.rag.query.Query;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DocumentServiceTest {

    private EmbeddingStore<TextSegment> embeddingStore;
    private DocumentService documentService;

    @BeforeEach
    void setUp() {
        embeddingStore = new InMemoryEmbeddingStore<>();
        documentService = new DocumentService(embeddingStore);
    }

    @Test
    void emptyFileIsRejected() {
        MockMultipartFile emptyFile = new MockMultipartFile(
                "file", "empty.pdf", "application/pdf", new byte[0]);

        assertThrows(IllegalArgumentException.class, () -> documentService.index(emptyFile));
    }

    @Test
    void indexedTextCanBeFoundAgain() throws Exception {
        String text = "The Atomium is a landmark building in Brussels, built for the 1958 World Expo.";
        MockMultipartFile file = new MockMultipartFile(
                "file", "brussels.txt", "text/plain", text.getBytes(StandardCharsets.UTF_8));

        documentService.index(file);

        List<Content> results = EmbeddingStoreContentRetriever.from(embeddingStore)
                .retrieve(Query.from("Which building was built for the World Expo?"));

        assertFalse(results.isEmpty());
        assertTrue(results.get(0).textSegment().text().contains("Atomium"));
    }
}