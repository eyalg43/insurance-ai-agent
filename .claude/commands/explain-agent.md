Explain how the agentic loop works in this project from start to finish.

Cover:
1. How a customer request comes in through AgentController
2. How the session memory (ConcurrentHashMap) works — long memory vs short memory
3. How RAG works — PolicyDocuments keyword search and prompt injection
4. The while(true) loop in AgentService — what happens each iteration
5. How finish_reason "stop" vs "tool_calls" works
6. How executeTool() routes to the right method in PolicyTools or PremiumAgent
7. What PremiumAgent does differently as a subagent

Use the actual code from the files to illustrate each step.
