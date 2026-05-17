package com.deepseek.chat

import java.util.Date

data class Memory(
    val id: String = generateId(),
    val key: String,
    val value: String,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) {
    companion object {
        private fun generateId(): String {
            return "mem_${System.currentTimeMillis()}_${(0..1000).random()}"
        }
    }
}
