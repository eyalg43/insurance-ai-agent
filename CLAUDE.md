# Insurance Policy Assistant Agent

## What This Project Is
A Spring Boot AI agent that answers insurance questions using an agentic loop, tool calling, RAG, long/short memory, and a subagent. Built to demonstrate real AI integration patterns.

## Architecture
```
AgentController     → REST endpoint (POST /agent/chat)
AgentService        → Agentic loop + session memory (ConcurrentHashMap) + RAG
PolicyDocuments     → RAG: keyword-based document retrieval (simplified vector search)
PolicyTools         → Tools: check_coverage, calculate_premium, get_policy_details
PremiumAgent        → Subagent: detailed premium calculation via its own OpenAI call
```

## How the Agentic Loop Works
1. RAG: find relevant policy documents and inject into the prompt
2. Send full conversation history + tool definitions to OpenAI
3. If finish_reason = "tool_calls" → execute tools → add results → loop again
4. If finish_reason = "stop" → return final answer to customer

## Running the Project
```bash
mvn spring-boot:run
```
Requires `src/main/resources/application-local.properties` with:
```
openai.api.key=your-key-here
```

## Key Rules When Modifying
- Never change the agentic loop structure in AgentService
- New tools must be added in THREE places: PolicyTools method + executeTool switch + getToolDefinitions list
- Keep tool descriptions clear — the AI uses them to decide which tool to call
- application-local.properties is gitignored — never commit the real API key

## API
```
POST /agent/chat
Body: { "sessionId": "user1", "question": "Am I covered for water damage?" }

DELETE /agent/session/{sessionId}
Clears conversation memory for this session
```
