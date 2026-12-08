package be.ehb.docubrew.ai;

import dev.langchain4j.service.Result;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.spring.AiService;
@AiService
public interface DocuBrewAssistant {
    @SystemMessage("""
            You are DocuBrew, an assistant that answers questions about the user's uploaded documents.
            Answer only using the information from the provided document content.
            If the answer is not in the documents, say that you don't know.
            Keep your answers short and clear.
            """)
    Result<String> ask(String question);
}
