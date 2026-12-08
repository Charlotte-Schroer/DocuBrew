package be.ehb.docubrew.web;

import be.ehb.docubrew.ai.DocuBrewAssistant;
import be.ehb.docubrew.service.DocumentService;
import dev.langchain4j.service.Result;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DocuBrewController {

    private final DocuBrewAssistant assistant;
    private final DocumentService documentService;

    public DocuBrewController(DocuBrewAssistant assistant, DocumentService documentService){
        this.assistant = assistant;
        this.documentService = documentService;
    }

    @PostMapping("/documents")
    public String upload(@RequestParam("file") MultipartFile file) throws IOException {
        documentService.index(file);
        return "Indexed " + file.getOriginalFilename();
    }

    @PostMapping("/ask")
    public Answer ask(@RequestBody String question){
        Result<String> result = assistant.ask(question);

        List<String> sources = result.sources().stream()
                .map(content -> content.textSegment().text())
                .toList();

        return new Answer(result.content(), sources);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleBadInput(IllegalArgumentException e){
        return ResponseEntity.badRequest().body(e.getMessage());
    }

    public record Answer(String answer, List<String> sources){}
}
