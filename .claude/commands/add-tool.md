Add a new tool to the insurance agent. 

You must update THREE files:

1. **PolicyTools.java** — add the actual Java method with the logic
2. **AgentService.java `executeTool()`** — add a new case in the switch statement that calls the new method
3. **AgentService.java `getToolDefinitions()`** — add the tool definition with a clear name, description, and parameters so the AI knows when to use it

The description in getToolDefinitions is critical — the AI reads it to decide whether to call this tool. Make it specific and clear.

Ask me: what should the new tool be called, what does it do, and what parameters does it need?
