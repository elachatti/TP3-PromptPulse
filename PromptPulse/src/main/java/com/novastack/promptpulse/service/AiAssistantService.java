package com.novastack.promptpulse.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;     // si rouge : Alt+Entrée
import org.springframework.ai.session.SessionService;               // si rouge : Alt+Entrée
import org.springframework.ai.session.advisor.SessionAdvisors;      // si rouge : Alt+Entrée
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
@Service
public class AiAssistantService {

    private static final String SYSTEM_PROMPT = """
            You are the PromptPulse assistant of NovaStack.
            You help engineers understand their AI token usage and monthly quotas.
            Never invent usage figures, token counts or quotas from the database.
            When a question is about an engineer's token usage or quota,
            call the getMonthlyUsage tool with the engineer's full name
            and answer only with the figures it returns.
            Answer briefly.
            """;

    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider tools;   // les outils du serveur MCP

    public AiAssistantService(ChatClient.Builder builder,
                              SessionService sessionService,
                              SyncMcpToolCallbackProvider tools) {
        this.chatClient = builder
                .defaultAdvisors(SessionAdvisors.builder(sessionService).build())  // mémoire
                .build();
        this.tools = tools;
    }

    public String ask(String question, String conversationId) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)                              // instruction système
                .user(question)                                     // question
                .tools(tools)                                       // outils MCP
                .advisors(SessionAdvisors.session(conversationId))  // id de session
                .call()
                .content();
    }

    public Flux<String> stream(String question, String conversationId) {
        return chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(question)
                .tools(tools)
                .advisors(SessionAdvisors.session(conversationId))
                .stream()
                .content();
    }
}