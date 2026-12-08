package be.ehb.docubrew.ai;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;
@AiService
public interface DocuBrewAssistant {
    @SystemMessage("You are DocuBrew, a helpful assistant.")
    String ask(String question);
}
