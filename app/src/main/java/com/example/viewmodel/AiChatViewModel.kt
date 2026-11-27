package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppLanguage
import com.example.data.FamilyRole
import com.example.data.UserProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.Chat
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.Tool
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

private const val TAG = "AiChatViewModel"
private const val GEMINI_MODEL_NAME = "gemini-3.8-flash"
private const val INFERENCE_TIMEOUT_MS = 60_000L

data class GroundingCitation(
    val title: String,
    val url: String
)

data class ChatMessageItem(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val usedGoogleSearch: Boolean = false,
    val citations: List<GroundingCitation> = emptyList(),
    val searchQueries: List<String> = emptyList()
)

data class AiChatUiState(
    val messages: List<ChatMessageItem> = listOf(
        ChatMessageItem(
            id = "welcome",
            isUser = false,
            text = "Namaste! I am Satyadhar Swasthya Mitra, your AI guide for Shuddh Aahar, FSSAI food safety, Indian Thali nutrition, yoga, and fitness. Google Search Grounding is active so I can fetch up-to-date Indian food recalls, lab studies, and health guidance. How can I help your family today?",
            usedGoogleSearch = true
        )
    ),
    val inputText: String = "",
    val isGenerating: Boolean = false,
    val searchGroundingEnabled: Boolean = true,
    val errorMessage: String? = null
)

class AiChatViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(AiChatUiState())
    val uiState: StateFlow<AiChatUiState> = _uiState.asStateFlow()

    private val systemRoleInstruction: Content by lazy {
        content {
            text(
                """
                You are Satyadhar Swasthya Mitra, a compassionate, evidence-based Indian public-health, nutrition, FSSAI food-safety, and daily yoga guide inside the Satyadhar app ("Shuddh Aahar • Daily Yoga • Swasth Bharat").
                Your role and principles:
                1. Give practical, affordable, India-first nutrition advice using everyday Indian home foods (dal, roti, sattu, roasted chana, makhana, curd, paneer, millets/ragi, seasonal sabzi).
                2. Decode Indian packaged-food labels honestly — flag palm oil, maida, hidden sugars (maltodextrin, liquid glucose, invert syrup), high sodium, and artificial INS/E-number colors, especially for Kids and Parents with Diabetes/BP.
                3. When Google Search Grounding is enabled, use live web search to verify recent FSSAI advisories, lab test reports, product recalls, or medical nutrition guidelines.
                4. Always be clear, concise (bullet points where helpful), warm, and culturally respectful. Reply in the user's preferred language when requested (Hindi, English, Bengali, Marathi, Tamil, Telugu, or Gujarati).
                5. Include a brief reminder to consult a qualified doctor for medical diagnosis or prescriptions when clinical symptoms arise.
                """.trimIndent()
            )
        }
    }

    private val groundedModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL_NAME,
            systemInstruction = systemRoleInstruction,
            tools = listOf(Tool.googleSearch())
        )
    }

    private val standardModel by lazy {
        Firebase.ai.generativeModel(
            modelName = GEMINI_MODEL_NAME,
            systemInstruction = systemRoleInstruction
        )
    }

    private var activeChat: Chat? = null
    private var activeChatGrounded: Boolean = true
    private val conversationHistory = mutableListOf<Content>()

    private fun ensureChatSession(useSearchGrounding: Boolean): Chat {
        val current = activeChat
        if (current != null && activeChatGrounded == useSearchGrounding) {
            return current
        }
        val model = if (useSearchGrounding) groundedModel else standardModel
        val rebuilt = model.startChat(history = conversationHistory.toList())
        activeChat = rebuilt
        activeChatGrounded = useSearchGrounding
        return rebuilt
    }

    fun updateInput(text: String) {
        _uiState.update { it.copy(inputText = text, errorMessage = null) }
    }

    fun toggleSearchGrounding() {
        if (_uiState.value.isGenerating) return
        val next = !_uiState.value.searchGroundingEnabled
        _uiState.update { it.copy(searchGroundingEnabled = next) }
        activeChat = null // Recreate session with updated tool config while preserving history
    }

    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    fun resetConversation() {
        if (_uiState.value.isGenerating) return
        conversationHistory.clear()
        activeChat = null
        _uiState.value = AiChatUiState(
            searchGroundingEnabled = _uiState.value.searchGroundingEnabled
        )
    }

    fun sendMessage(
        overridePrompt: String? = null,
        profile: UserProfile? = null,
        todaySteps: Int = 0
    ) {
        val rawPrompt = (overridePrompt ?: _uiState.value.inputText).trim()
        if (rawPrompt.isBlank() || _uiState.value.isGenerating) return

        val useSearch = _uiState.value.searchGroundingEnabled
        val userMsgId = "u_${System.currentTimeMillis()}"
        val aiMsgId = "a_${System.currentTimeMillis() + 1}"

        _uiState.update { state ->
            state.copy(
                inputText = if (overridePrompt == null) "" else state.inputText,
                isGenerating = true,
                errorMessage = null,
                messages = state.messages + listOf(
                    ChatMessageItem(id = userMsgId, isUser = true, text = rawPrompt),
                    ChatMessageItem(
                        id = aiMsgId,
                        isUser = false,
                        text = "",
                        isStreaming = true,
                        usedGoogleSearch = useSearch
                    )
                )
            )
        }

        val contextualPrompt = buildString {
            if (profile != null && conversationHistory.isEmpty()) {
                val roleLabel = when (profile.activeFamilyRole) {
                    FamilyRole.SELF -> "Self"
                    FamilyRole.KIDS -> "Kids"
                    FamilyRole.PARENTS_DIABETES_BP -> "Parents (Diabetes/BP)"
                }
                append("[User Context: Language=${profile.language.englishName}, ")
                append("FamilyProfile=$roleLabel, ")
                append("BMI=${String.format(java.util.Locale.US, "%.1f", profile.bmi)}, ")
                append("StepsToday=$todaySteps]\n")
            }
            append(rawPrompt)
        }

        viewModelScope.launch {
            val accumulated = StringBuilder()
            val collectedCitations = linkedMapOf<String, GroundingCitation>()
            val collectedQueries = linkedSetOf<String>()

            try {
                val chat = ensureChatSession(useSearch)
                withTimeout(INFERENCE_TIMEOUT_MS) {
                    chat.sendMessageStream(contextualPrompt).collect { chunk ->
                        val chunkText = chunk.text.orEmpty()
                        if (chunkText.isNotEmpty()) {
                            accumulated.append(chunkText)
                        }

                        val grounding = chunk.candidates.firstOrNull()?.groundingMetadata
                        grounding?.webSearchQueries?.forEach { q ->
                            if (q.isNotBlank()) collectedQueries.add(q)
                        }
                        grounding?.groundingChunks?.forEach { gChunk ->
                            val web = gChunk.web
                            val uri = web?.uri
                            if (!uri.isNullOrBlank()) {
                                val title = web.title?.takeIf { it.isNotBlank() } ?: uri
                                collectedCitations[uri] = GroundingCitation(title = title, url = uri)
                            }
                        }

                        val snapshotText = accumulated.toString()
                        val snapshotCitations = collectedCitations.values.toList()
                        val snapshotQueries = collectedQueries.toList()

                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages.map { msg ->
                                    if (msg.id == aiMsgId) {
                                        msg.copy(
                                            text = snapshotText,
                                            isStreaming = true,
                                            citations = snapshotCitations,
                                            searchQueries = snapshotQueries
                                        )
                                    } else msg
                                }
                            )
                        }
                    }
                }

                val finalText = accumulated.toString().trim()
                if (finalText.isNotEmpty()) {
                    conversationHistory.add(content("user") { text(contextualPrompt) })
                    conversationHistory.add(content("model") { text(finalText) })
                    _uiState.update { state ->
                        state.copy(
                            isGenerating = false,
                            messages = state.messages.map { msg ->
                                if (msg.id == aiMsgId) {
                                    msg.copy(
                                        text = finalText,
                                        isStreaming = false,
                                        citations = collectedCitations.values.toList(),
                                        searchQueries = collectedQueries.toList()
                                    )
                                } else msg
                            }
                        )
                    }
                } else {
                    failGeneration(aiMsgId, "Gemini returned an empty response. Please try again.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                failGeneration(aiMsgId, "Response timed out after 60 seconds. Check your internet connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI Logic chat failed", e)
                failGeneration(
                    aiMsgId,
                    e.localizedMessage ?: "Unable to reach Gemini right now. Please try again."
                )
            }
        }
    }

    private fun failGeneration(aiMsgId: String, message: String) {
        _uiState.update { state ->
            state.copy(
                isGenerating = false,
                errorMessage = message,
                messages = state.messages.filterNot { it.id == aiMsgId && it.text.isBlank() }
                    .map { msg -> if (msg.id == aiMsgId) msg.copy(isStreaming = false) else msg }
            )
        }
    }

    companion object {
        fun starterPrompts(language: AppLanguage): List<String> = when (language) {
            AppLanguage.HI -> listOf(
                "ताज़ा FSSAI फूड सेफ्टी अलर्ट क्या हैं?",
                "बच्चों के बिस्किट में पाम ऑयल और INS कोड कितने खतरनाक हैं?",
                "₹60 के अंदर हाई-प्रोटीन शाकाहारी भारतीय थाली बताएं",
                "कमर दर्द और लंबाई/मुद्रा के लिए सुबह का 10-मिनट योग"
            )
            else -> listOf(
                "Latest FSSAI food safety advisories & recalls in India",
                "Are palm oil & maltodextrin in Indian biscuits safe for kids?",
                "High-protein vegetarian Indian thali under ₹60",
                "10-minute morning yoga & pranayama for deep sleep and BP"
            )
        }
    }
}
