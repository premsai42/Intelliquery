package com.intelliquery.services;

import com.intelliquery.dto.ChatRequest;
import com.intelliquery.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.document.Document;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor // Use Lombok's constructor injection
public class AiService {

    // Spring will now automatically inject the 'ollamaChatClient' bean
    private final ChatClient chatClient;
    private final DocumentService documentService;

    public ChatResponse chat(ChatRequest req, String username) {
        String context = "";
        List<String> sources = List.of();

        if (req.isUseRag()) {
            List<Document> docs = documentService.search(req.getMessage(), Math.max(1, req.getTopK()));
            context = docs.stream().map(Document::getContent).collect(Collectors.joining("\n\n"));
            sources = documentService.sourcesOf(docs);
        }

        var system = """
                You are IntelliQuery, an enterprise Q&A assistant.
                If context is provided, ALWAYS use it and cite sources by filename#page (from the provided list).
                If the answer is not present in context, say you don't know.
                Answer concisely.
                """;

        var tmpl = new PromptTemplate("""
                SYSTEM:
                {system}

                CONTEXT:
                {context}

                USER ({username}):
                {question}
                """);

        var prompt = tmpl.create(Map.of(
                "system", system,
                "context", context,
                "username", username,
                "question", req.getMessage()
        ));

        String answer = chatClient.call(new Prompt(prompt.getContents())).getResult().getOutput().getContent();

        if (!sources.isEmpty()) {
            answer = answer + "\n\nSources:\n- " + String.join("\n- ", sources);
        }

        return new ChatResponse(answer, sources);
    }
}
