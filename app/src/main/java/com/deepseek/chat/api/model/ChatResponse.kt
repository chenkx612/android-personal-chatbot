package com.deepseek.chat.api.model

import com.google.gson.annotations.SerializedName

data class ChatResponse(
    val id: String,
    @SerializedName("object")
    val object_name: String? = null,
    val created: Long,
    val model: String,
    val choices: List<Choice>,
    val usage: Usage? = null
) {
    val choicesList: List<Choice>
        get() = choices
}

data class Choice(
    val index: Int,
    val message: MessageResponse,
    val finish_reason: String? = null
)

data class MessageResponse(
    val role: String,
    val content: String
)

data class Usage(
    val prompt_tokens: Int,
    val completion_tokens: Int,
    val total_tokens: Int
)
