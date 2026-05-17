# Insurance Policy Assistant Agent

A Spring Boot AI agent that answers insurance-related questions using tool calling, RAG, and a subagent architecture.

## What it does

The agent receives a customer question and intelligently decides which tools to call to answer it accurately — without hardcoding any logic.

**Example:**
> "I am 45 years old, am I covered for water damage on the basic plan and how much will it cost?"

The agent:
1. Finds relevant policy documents (RAG)
2. Calls `check_coverage("water")` → covered under basic plan
3. Calls `calculate_premium(45, "basic")` → 375 NIS/month
4. Returns a complete, accurate answer

## AI Concepts Demonstrated

| Concept | Implementation |
|---------|---------------|
| **Agentic loop** | Agent calls tools, evaluates results, loops until done |
| **Tool calling / Function calling** | OpenAI decides which tools to call and with what parameters |
| **Orchestration** | Main agent delegates complex calculations to a subagent |
| **RAG (Retrieval Augmented Generation)** | Relevant policy documents are retrieved and injected into the prompt before calling the AI |
| **Long memory** | Conversation history persists per session across multiple requests |
| **Short memory** | Full message history passed to OpenAI on each call |

## Architecture

```
AgentController        → REST endpoint (POST /agent/chat)
AgentService           → Main agentic loop + long memory + RAG
PolicyTools            → Tools: check_coverage, calculate_premium, get_policy_details
PolicyDocuments        → Simplified RAG: keyword-based document retrieval
PremiumAgent           → Subagent: handles complex premium calculations with property value
```

## Tools Available

- `check_coverage(damage_type)` — checks if water, fire, theft, flood, earthquake is covered
- `calculate_premium(age, plan)` — calculates monthly premium
- `get_policy_details(policy_name)` — returns full plan details
- `calculate_detailed_premium(age, plan, property_value)` — delegates to subagent for detailed breakdown

## Tech Stack

- Java 17
- Spring Boot 3.5
- OpenAI GPT-4o-mini
- RestTemplate for HTTP calls

## Setup

1. Clone the repo
2. Add your OpenAI API key to `src/main/resources/application-local.properties`:
```
openai.api.key=your-key-here
```
3. Run:
```
mvn spring-boot:run
```

## Example Request

```bash
POST /agent/chat
{
  "sessionId": "user1",
  "question": "Am I covered for water damage?"
}
```

```json
{
  "sessionId": "user1",
  "answer": "Yes, you are covered for water damage under both the Basic and Premium plans..."
}
```
