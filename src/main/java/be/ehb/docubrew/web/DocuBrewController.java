package be.ehb.docubrew.web;

import be.ehb.docubrew.ai.DocuBrewAssistant;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class DocuBrewController {

    private final DocuBrewAssistant assistant;

    public DocuBrewController(DocuBrewAssistant assistant){
        this.assistant = assistant;
    }

    @PostMapping("/ask")
    public String ask(@RequestBody String question){
        return assistant.ask(question);
    }
}
