package com.samkit.agent.domain

interface Tool {

    val name: String
    val description: String

    suspend fun execute(params: Map<String, String>): String
}