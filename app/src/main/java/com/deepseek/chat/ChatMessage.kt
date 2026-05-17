package com.deepseek.chat

import java.util.UUID

data class ChatMessage(
    val role: String,
    val content: String,
    val id: String = UUID.randomUUID().toString(),
    val topicId: String? = null,
    val topicTitle: String? = null
) {
    companion object {
        const val ROLE_USER = "user"
        const val ROLE_ASSISTANT = "assistant"
        const val ROLE_TOPIC_DIVIDER = "topic_divider"
    }
}
