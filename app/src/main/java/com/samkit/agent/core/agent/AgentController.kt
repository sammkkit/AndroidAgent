package com.samkit.agent.core.agent

import com.samkit.agent.data.llm.GeminiService
import com.samkit.agent.domain.ToolRegistry
import kotlinx.coroutines.CoroutineScope
import org.json.JSONException
import org.json.JSONObject

class AgentController (
    private val geminiService: GeminiService,
    private val toolRegistry: ToolRegistry
){
    suspend fun process(userInput : String): String {
        val prompt =  buildPrompt(userInput)
        val llmResponse = geminiService.ask(prompt)
        return handleLLMrespoonse(llmResponse)
    }
    private suspend fun handleLLMrespoonse(llmResponse : String):String{
        return try {
            val json = JSONObject(llmResponse)
            val type = json.getString("type")
            if (type == "tool") {

                val toolName = json.getString("tool")
                val paramsJson = json.getJSONObject("params")

                val params = mutableMapOf<String, String>()

                paramsJson.keys().forEach {
                    params[it] = paramsJson.getString(it)
                }

                val tool = toolRegistry.getTool(toolName)

                tool?.execute(params) ?: "Tool not found"

            } else {
                json.getString("text")
            }
        }catch (e: JSONException) {
            return llmResponse
        }
    }
    private fun buildPrompt(userInput: String): String {

        val tools = toolRegistry.getAllTools()

        val toolDescriptions = tools.joinToString("\n\n") {

            """
            ${it.name}
            Description: ${it.description}
            """.trimIndent()
        }

        return """
            You are an intelligent assistant running inside an Android phone.
            
            Your job is to help the user. You can either:
            1. Answer the user normally
            2. Use a tool if the user is asking to perform an action on the phone.
            
            ----------------------
            AVAILABLE TOOLS
            ----------------------
            
            $toolDescriptions
            
            ----------------------
            WHEN TO USE TOOLS
            ----------------------
            
            Use a tool ONLY if the user is asking to perform an action that the phone should execute.
            
            Examples:
            - "set alarm for 7 am" → use set_alarm
            - "start timer for 5 minutes" → use set_timer
            
            If the user is asking a general question or chatting, DO NOT use tools.
            
            Examples:
            - "hello"
            - "how are you"
            - "what is android"
            - "tell me a joke"
            
            For these, respond normally with text.
            
            ----------------------
            RESPONSE FORMAT RULES
            ----------------------
            
            If you decide to use a tool, return ONLY valid JSON in this format:
            
            {
              "type": "tool",
              "tool": "tool_name",
              "params": {}
            }
            
            Do not include explanations or extra text.
            
            If no tool is needed, respond normally with plain text (NOT JSON).
            
            ----------------------
            USER REQUEST
            ----------------------
            
            $userInput
            """.trimIndent()
    }
}