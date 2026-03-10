package com.samkit.agent.domain

class ToolRegistry (
    private val tools : List<Tool>
){
    private val tool_map = tools.associateBy { it.name }

    fun getTool(name: String): Tool? {
        return tool_map[name]
    }

    fun getAllTools(): List<Tool>{
        return tools
    }
}
