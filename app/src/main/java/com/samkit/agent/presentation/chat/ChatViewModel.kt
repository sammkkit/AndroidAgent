package com.samkit.agent.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samkit.agent.core.agent.AgentController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ChatViewModel(
    private val agentController: AgentController
) : ViewModel() {

    private val _messages   = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading  = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun sendMessage(text: String) {

        if (text.isBlank() || _isLoading.value) return

        _messages.value = _messages.value + ChatMessage(text = text, isUser = true)

        viewModelScope.launch {

            _isLoading.value = true

            try {
                val response = agentController.process(text)
                _messages.value = _messages.value + ChatMessage(text = response, isUser = false)
            } catch (e: Exception) {
                _messages.value = _messages.value + ChatMessage(
                    text   = "Sorry, something went wrong. Please try again.",
                    isUser = false
                )
            } finally {
                _isLoading.value = false
            }
        }
    }
}