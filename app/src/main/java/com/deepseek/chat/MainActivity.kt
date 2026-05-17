package com.deepseek.chat

import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.deepseek.chat.api.ApiClient
import com.deepseek.chat.api.model.ChatRequest
import com.deepseek.chat.api.model.Message
import com.deepseek.chat.databinding.ActivityMainBinding
import com.deepseek.chat.databinding.DialogSettingsBinding
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val viewModel: ChatViewModel by viewModels()
    private lateinit var adapter: ChatAdapter
    private var isFirstLaunch = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)

        setupRecyclerView()
        setupClickListeners()
        observeViewModel()
        
        viewModel.loadSavedSettings(this)
        viewModel.loadMessages(this)
        
        if (viewModel.apiKey.isEmpty()) {
            showSettingsDialog(true)
        }
    }

    private fun setupRecyclerView() {
        adapter = ChatAdapter(mutableListOf())
        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = this@MainActivity.adapter
        }
    }

    private fun setupClickListeners() {
        binding.sendButton.setOnClickListener {
            sendMessage()
        }
    }

    private fun sendMessage() {
        val messageText = binding.messageEditText.text.toString().trim()
        if (messageText.isEmpty()) return

        binding.messageEditText.text.clear()
        viewModel.sendMessage(messageText, this)
    }

    private fun observeViewModel() {
        viewModel.messages.observe(this, Observer { messages ->
            adapter.setMessages(messages)
            if (messages.isNotEmpty()) {
                binding.recyclerView.smoothScrollToPosition(messages.size - 1)
            }
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.sendButton.isEnabled = !isLoading
        })

        viewModel.error.observe(this, Observer { error ->
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show()
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                showSettingsDialog()
                true
            }
            R.id.action_new_topic -> {
                showNewTopicDialog()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showNewTopicDialog() {
        val editText = EditText(this).apply {
            hint = getString(R.string.topic_name_hint)
            setPadding(48, 32, 48, 32)
        }
        
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.start_new_topic))
            .setMessage(getString(R.string.new_topic_message))
            .setView(editText)
            .setPositiveButton(getString(R.string.start_new_topic)) { _, _ ->
                val topicTitle = editText.text.toString().trim()
                viewModel.startNewTopic(if (topicTitle.isEmpty()) null else topicTitle, this)
            }
            .setNegativeButton("取消", null)
            .show()
    }

    private fun showSettingsDialog(isFirstSetup: Boolean = false) {
        val dialogBinding = DialogSettingsBinding.inflate(layoutInflater)
        val builder = AlertDialog.Builder(this)
            .setTitle(if (isFirstSetup) "欢迎使用 DeepSeek Chat" else getString(R.string.settings))
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val apiKey = dialogBinding.apiKeyEditText.text.toString().trim()
                val systemPrompt = dialogBinding.systemPromptEditText.text.toString().trim()
                if (isFirstSetup && apiKey.isEmpty()) {
                    Toast.makeText(this, "请输入 API Key 才能使用应用", Toast.LENGTH_LONG).show()
                    showSettingsDialog(true)
                    return@setPositiveButton
                }
                viewModel.saveSettings(this, apiKey, systemPrompt)
                Toast.makeText(this, "设置已保存！", Toast.LENGTH_SHORT).show()
            }
        
        if (!isFirstSetup) {
            builder.setNegativeButton("取消", null)
        } else {
            builder.setCancelable(false)
        }
        
        val dialog = builder.create()

        dialogBinding.apiKeyEditText.setText(viewModel.apiKey)
        dialogBinding.systemPromptEditText.setText(viewModel.systemPrompt)

        dialog.show()
    }
}

class ChatViewModel : ViewModel() {
    private val _messages = androidx.lifecycle.MutableLiveData<MutableList<ChatMessage>>(mutableListOf())
    val messages: androidx.lifecycle.LiveData<MutableList<ChatMessage>> = _messages

    private val _isLoading = androidx.lifecycle.MutableLiveData<Boolean>(false)
    val isLoading: androidx.lifecycle.LiveData<Boolean> = _isLoading

    private val _error = androidx.lifecycle.MutableLiveData<String?>(null)
    val error: androidx.lifecycle.LiveData<String?> = _error

    var apiKey: String = ""
        private set

    var systemPrompt: String = "You are a helpful assistant."
        private set

    private val conversationHistory = mutableListOf<Message>()
    private var currentTopicId: String? = null
    
    companion object {
        private const val PREFS_NAME = "DeepSeekChatPrefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_SYSTEM_PROMPT = "system_prompt"
        private const val KEY_MESSAGES = "chat_messages"
        private const val KEY_CURRENT_TOPIC_ID = "current_topic_id"
    }

    fun loadSavedSettings(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        apiKey = prefs.getString(KEY_API_KEY, "") ?: ""
        systemPrompt = prefs.getString(KEY_SYSTEM_PROMPT, "You are a helpful assistant.") ?: "You are a helpful assistant."
    }

    fun loadMessages(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val messagesJson = prefs.getString(KEY_MESSAGES, null)
        
        if (messagesJson != null) {
            try {
                val jsonArray = JSONArray(messagesJson)
                val loadedMessages = mutableListOf<ChatMessage>()
                
                for (i in 0 until jsonArray.length()) {
                    val msgObj = jsonArray.getJSONObject(i)
                    val chatMessage = ChatMessage(
                        role = msgObj.getString("role"),
                        content = msgObj.getString("content"),
                        id = msgObj.optString("id", UUID.randomUUID().toString()),
                        topicId = if (msgObj.has("topicId") && !msgObj.isNull("topicId")) msgObj.getString("topicId") else null,
                        topicTitle = if (msgObj.has("topicTitle") && !msgObj.isNull("topicTitle")) msgObj.getString("topicTitle") else null
                    )
                    loadedMessages.add(chatMessage)
                    
                    if (chatMessage.role == ChatMessage.ROLE_USER || chatMessage.role == ChatMessage.ROLE_ASSISTANT) {
                        conversationHistory.add(Message(chatMessage.role, chatMessage.content))
                    }
                }
                
                _messages.value = loadedMessages
                currentTopicId = prefs.getString(KEY_CURRENT_TOPIC_ID, null)
            } catch (e: Exception) {
                e.printStackTrace()
                _messages.value = mutableListOf()
            }
        } else {
            currentTopicId = UUID.randomUUID().toString()
        }
    }

    private fun saveMessages(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val messagesList = _messages.value ?: return
        
        val jsonArray = JSONArray()
        for (msg in messagesList) {
            val msgObj = JSONObject().apply {
                put("role", msg.role)
                put("content", msg.content)
                put("id", msg.id)
                put("topicId", msg.topicId ?: JSONObject.NULL)
                put("topicTitle", msg.topicTitle ?: JSONObject.NULL)
            }
            jsonArray.put(msgObj)
        }
        
        prefs.edit()
            .putString(KEY_MESSAGES, jsonArray.toString())
            .putString(KEY_CURRENT_TOPIC_ID, currentTopicId)
            .apply()
    }

    fun startNewTopic(topicTitle: String?, context: Context) {
        currentTopicId = UUID.randomUUID().toString()
        
        val title = topicTitle ?: run {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            "新话题 ${dateFormat.format(Date())}"
        }
        
        val divider = ChatMessage(
            role = ChatMessage.ROLE_TOPIC_DIVIDER,
            content = "topic_divider",
            topicId = currentTopicId,
            topicTitle = title
        )
        
        addMessage(divider)
        conversationHistory.clear()
        saveMessages(context)
    }

    fun sendMessage(content: String, context: Context) {
        if (apiKey.isEmpty()) {
            _error.value = "请先设置 API Key"
            return
        }

        _isLoading.value = true
        _error.value = null

        val userMessage = ChatMessage(
            role = ChatMessage.ROLE_USER, 
            content = content,
            topicId = currentTopicId
        )
        addMessage(userMessage)
        conversationHistory.add(Message(ChatMessage.ROLE_USER, content))

        viewModelScope.launch {
            try {
                val messagesToSend = mutableListOf<Message>()
                if (systemPrompt.isNotEmpty()) {
                    messagesToSend.add(Message("system", systemPrompt))
                }
                messagesToSend.addAll(conversationHistory)

                val request = ChatRequest(
                    messages = messagesToSend,
                    temperature = 0.7
                )

                val response = ApiClient.apiService.chatCompletion(
                    authHeader = "Bearer $apiKey",
                    request = request
                )

                if (response.isSuccessful) {
                    val chatResponse = response.body()
                    chatResponse?.choicesList?.firstOrNull()?.let { choice ->
                        val assistantMessage = ChatMessage(
                            role = ChatMessage.ROLE_ASSISTANT,
                            content = choice.message.content,
                            topicId = currentTopicId
                        )
                        addMessage(assistantMessage)
                        conversationHistory.add(
                            Message(ChatMessage.ROLE_ASSISTANT, choice.message.content)
                        )
                        saveMessages(context)
                    }
                } else {
                    _error.value = "错误: ${response.code()} - ${response.message()}"
                }
            } catch (e: Exception) {
                _error.value = "错误: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun addMessage(message: ChatMessage) {
        val currentList = _messages.value?.toMutableList() ?: mutableListOf()
        currentList.add(message)
        _messages.value = currentList
    }

    fun saveSettings(context: Context, apiKey: String, systemPrompt: String) {
        this.apiKey = apiKey
        this.systemPrompt = systemPrompt.ifEmpty { "You are a helpful assistant." }
        
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_API_KEY, apiKey)
            .putString(KEY_SYSTEM_PROMPT, this.systemPrompt)
            .apply()
    }
}
