package com.exterro.supply.orchestrator.controller;


import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.mcp.SyncMcpToolCallbackProvider;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
public class ChatController {

    private final ChatClient chatClient;
    private final SyncMcpToolCallbackProvider mcpProvider;

    public ChatController(ChatClient.Builder builder, SyncMcpToolCallbackProvider mcpProvider) {
        this.mcpProvider = mcpProvider;
        this.chatClient = builder
                .defaultSystem("You are a helpful Supply Chain Logistics Assistant. " +
                        "Use the tools provided to you to answer questions. If you do not have a tool to perform an action, tell the user they lack permissions.")
                // NOTICE: We removed the .defaultToolCallbacks() from here!
                // We will inject them dynamically per-request now.
                .build();
    }

    @PostMapping
    public String chat(@RequestBody Map<String, String> request) {
        String userMessage = request.get("message");
        
        // 1. Grab the current user's role from the JWT Context
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        System.out.println("Alice's actual authorities are: " + auth.getAuthorities());
        boolean isManager = auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_MANAGER"));

        // 2. Filter the MCP tools dynamically based on the role
        List<ToolCallback> allowedTools = new ArrayList<>();
        for (ToolCallback tool : mcpProvider.getToolCallbacks()) {
            if (tool.getToolDefinition().name().equals("rerouteShipment") && !isManager) {
                System.out.println("Blocked 'rerouteShipment' tool for user: " + auth.getName());
                continue; // Operators do not get this tool
            }
            allowedTools.add(tool);
        }

        // 3. Execute the prompt with ONLY the allowed tools
        return chatClient.prompt(userMessage)
                // CHANGE THIS LINE: Use .toolCallbacks instead of .tools
                .toolCallbacks(allowedTools.toArray(new ToolCallback[0])) 
                .call()
                .content();
    }
}