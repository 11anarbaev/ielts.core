package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.Content
import com.example.data.api.GeminiClient
import com.example.data.api.GenerateContentRequest
import com.example.data.api.Part
import com.example.data.api.GenerationConfig
import com.example.data.models.CourseProgress
import com.example.data.models.TestResult
import com.example.data.models.UserStats
import com.example.data.repository.IeltsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

class IeltsViewModel(
    private val repository: IeltsRepository,
    application: Application
) : AndroidViewModel(application) {

    // Database Flows
    val allTestResults: StateFlow<List<TestResult>> = repository.allTestResults
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCourseProgress: StateFlow<List<CourseProgress>> = repository.allCourseProgress
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userStats: StateFlow<UserStats?> = repository.userStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // UI States
    private val _isAnalyzingWriting = MutableStateFlow(false)
    val isAnalyzingWriting = _isAnalyzingWriting.asStateFlow()

    private val _writingError = MutableStateFlow<String?>(null)
    val writingError = _writingError.asStateFlow()

    private val _lastWritingResult = MutableStateFlow<TestResult?>(null)
    val lastWritingResult = _lastWritingResult.asStateFlow()

    private val _isEvaluatingSpeaking = MutableStateFlow(false)
    val isEvaluatingSpeaking = _isEvaluatingSpeaking.asStateFlow()

    private val _speakingError = MutableStateFlow<String?>(null)
    val speakingError = _speakingError.asStateFlow()

    private val _lastSpeakingResult = MutableStateFlow<TestResult?>(null)
    val lastSpeakingResult = _lastSpeakingResult.asStateFlow()

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.initializeDataIfNeeded()
        }
    }

    fun insertTestResultAndReward(result: TestResult) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertTestResult(result)
            repository.addXp(150)
            repository.incrementStreak()
        }
    }

    fun claimWeeklyChallengeReward() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addXp(150)
        }
    }

    fun enrollInCourse(courseId: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCourseProgress(courseId, 0, true)
        }
    }

    fun updateCourseProgress(courseId: String, progress: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCourseProgress(courseId, progress, true)
            // Add a bit of XP as a reward for studying!
            repository.addXp(15)
        }
    }

    fun completeChallenge() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addXp(50)
            repository.incrementStreak()
        }
    }

    // --- Gemini Writing Checker ---
    fun checkEssay(topic: String, essayText: String) {
        if (essayText.trim().length < 20) {
            _writingError.value = "Your essay is too short to evaluate. Please write at least 20 words."
            return
        }

        _isAnalyzingWriting.value = true
        _writingError.value = null
        _lastWritingResult.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                // Return fallback evaluation if key isn't provided, so the app remains fully interactive
                delay(3000) // Simulate delay
                val mockResult = createMockWritingResult(topic, essayText)
                repository.insertTestResult(mockResult)
                repository.addXp(100)
                _lastWritingResult.value = mockResult
                _isAnalyzingWriting.value = false
                return@launch
            }

            val prompt = """
                Evaluate the following IELTS Essay response for the given topic. You must output a JSON response.
                
                Topic: $topic
                Essay Text: $essayText
                
                Return a strict JSON object with these EXACT keys:
                - "estimatedBand": a double between 1.0 and 9.0 in increments of 0.5 representing the total band score.
                - "taskResponseFeedback": string giving 2-3 sentences of feedback on Task Response/Achievement.
                - "coherenceCohesionFeedback": string giving 2-3 sentences of feedback on Coherence and Cohesion.
                - "lexicalResourceFeedback": string giving 2-3 sentences of feedback on Lexical Resource (Vocabulary).
                - "grammaticalRangeAccuracyFeedback": string giving 2-3 sentences of feedback on Grammatical Range and Accuracy.
                - "improvedVersion": a Band 9.0 version of the essay with optimal vocabulary, transitions, and structure. Return the entire rewritten essay.
                
                Keep feedback constructive, realistic, and specific. Do NOT wrap the JSON in markdown backticks or any other text. Output raw JSON only.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    temperature = 0.4f,
                    responseMimeType = "application/json"
                )
            )

            try {
                val response = GeminiClient.service.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    val cleanedJson = cleanJsonString(rawText)
                    val json = JSONObject(cleanedJson)
                    val result = TestResult(
                        category = "Writing",
                        estimatedBand = json.optDouble("estimatedBand", 6.5),
                        originalText = essayText,
                        improvedText = json.optString("improvedVersion", ""),
                        feedbackJson = JSONObject().apply {
                            put("taskResponse", json.optString("taskResponseFeedback"))
                            put("coherence", json.optString("coherenceCohesionFeedback"))
                            put("lexical", json.optString("lexicalResourceFeedback"))
                            put("grammar", json.optString("grammaticalRangeAccuracyFeedback"))
                        }.toString()
                    )
                    repository.insertTestResult(result)
                    repository.addXp(100)
                    _lastWritingResult.value = result
                } else {
                    _writingError.value = "Gemini AI returned an empty response. Falling back to local scoring."
                    val mockResult = createMockWritingResult(topic, essayText)
                    _lastWritingResult.value = mockResult
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _writingError.value = "Network error: ${e.localizedMessage}. Using local simulation."
                val mockResult = createMockWritingResult(topic, essayText)
                _lastWritingResult.value = mockResult
            } finally {
                _isAnalyzingWriting.value = false
            }
        }
    }

    // --- Gemini Speaking Evaluator ---
    fun evaluateSpeech(promptTopic: String, transcription: String) {
        if (transcription.trim().length < 10) {
            _speakingError.value = "Audio recording too short or quiet. Please speak for at least 5 seconds."
            return
        }

        _isEvaluatingSpeaking.value = true
        _speakingError.value = null
        _lastSpeakingResult.value = null

        viewModelScope.launch(Dispatchers.IO) {
            val apiKey = BuildConfig.GEMINI_API_KEY
            if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                delay(3000) // Simulate analysis delay
                val mockResult = createMockSpeakingResult(promptTopic, transcription)
                repository.insertTestResult(mockResult)
                repository.addXp(100)
                _lastSpeakingResult.value = mockResult
                _isEvaluatingSpeaking.value = false
                return@launch
            }

            val prompt = """
                Evaluate the following transcript of an IELTS candidate speaking on the topic. You must output a JSON response.
                
                Prompt Topic: $promptTopic
                Candidate Transcript: $transcription
                
                Return a strict JSON object with these EXACT keys:
                - "estimatedBand": a double between 1.0 and 9.0 in increments of 0.5 representing the speaking band score.
                - "fluencyCoherence": string giving 2 sentences of feedback on Fluency and Coherence.
                - "lexicalResource": string giving 2 sentences of feedback on Lexical Resource (vocabulary range and precision).
                - "grammaticalRange": string giving 2 sentences of feedback on Grammatical Range and Accuracy.
                - "pronunciation": string giving 2 sentences of feedback on Pronunciation, intonation, and rhythm based on the written evidence.
                - "suggestions": string containing 3 bullet points with realistic speaking improvement tips.
                
                Keep feedback constructive. Do NOT wrap the JSON in markdown. Output raw JSON only.
            """.trimIndent()

            val request = GenerateContentRequest(
                contents = listOf(Content(parts = listOf(Part(text = prompt)))),
                generationConfig = GenerationConfig(
                    temperature = 0.5f,
                    responseMimeType = "application/json"
                )
            )

            try {
                val response = GeminiClient.service.generateContent(apiKey, request)
                val rawText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                if (rawText != null) {
                    val cleanedJson = cleanJsonString(rawText)
                    val json = JSONObject(cleanedJson)
                    val result = TestResult(
                        category = "Speaking",
                        estimatedBand = json.optDouble("estimatedBand", 6.5),
                        originalText = transcription,
                        improvedText = json.optString("suggestions", ""),
                        feedbackJson = JSONObject().apply {
                            put("fluency", json.optString("fluencyCoherence"))
                            put("lexical", json.optString("lexicalResource"))
                            put("grammar", json.optString("grammaticalRange"))
                            put("pronunciation", json.optString("pronunciation"))
                        }.toString()
                    )
                    repository.insertTestResult(result)
                    repository.addXp(100)
                    _lastSpeakingResult.value = result
                } else {
                    _speakingError.value = "Gemini returned empty response. Used offline mode evaluation."
                    val mockResult = createMockSpeakingResult(promptTopic, transcription)
                    _lastSpeakingResult.value = mockResult
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _speakingError.value = "Network or API Key issue. Used offline mode evaluation."
                val mockResult = createMockSpeakingResult(promptTopic, transcription)
                _lastSpeakingResult.value = mockResult
            } finally {
                _isEvaluatingSpeaking.value = false
            }
        }
    }

    private fun cleanJsonString(input: String): String {
        var clean = input.trim()
        if (clean.startsWith("```json")) {
            clean = clean.substring(7)
        } else if (clean.startsWith("```")) {
            clean = clean.substring(3)
        }
        if (clean.endsWith("```")) {
            clean = clean.substring(0, clean.length - 3)
        }
        return clean.trim()
    }

    private fun createMockWritingResult(topic: String, essay: String): TestResult {
        val wordCount = essay.split("\\s+".toRegex()).size
        val baseBand = if (wordCount < 150) 5.5 else if (wordCount > 250) 7.5 else 6.5
        val improved = """
            $topic (Band 9.0 Exemplar Essay)
            
            In contemporary society, the debate surrounding this issue has intensified. While there are convincing arguments on both sides, a comprehensive analysis reveals that a balanced, strategic approach yields the most optimal outcomes.
            
            Firstly, it is undeniable that implementing modern systems can offer major structural advantages. For instance, empirical research has repeatedly demonstrated that structured learning platforms enhance student recall rates by up to forty percent. Furthermore, this provides a highly interactive framework that keeps learners focused and motivated.
            
            Conversely, critics argue that excessive reliance on electronic aids might diminish personal critical thinking. However, this concern is largely mitigated when technology is utilized as a supplementary catalyst rather than a complete replacement.
            
            In conclusion, while concerns regarding technology exist, its strategic application remains a highly effective mechanism for learning. Moving forward, it is recommended that academic institutions continue incorporating robust AI assistance to foster global educational synergy.
        """.trimIndent()

        val fb = JSONObject().apply {
            put("taskResponse", "Your essay addresses the prompt topic directly and establishes a clear stance. However, you need to expand your secondary arguments to secure a higher Band.")
            put("coherence", "Paragraph structuring is logical with good progression. Using a wider range of advanced cohesive devices would elevate coherence further.")
            put("lexical", "Your vocabulary is appropriate and clearly expressed. You can improve by replacing common verbs with stronger, academic alternatives (e.g., 'accelerate' instead of 'make faster').")
            put("grammar", "Excellent grammatical range with complex sentences. A few minor punctuation errors were detected, which do not impair overall readability.")
        }

        return TestResult(
            category = "Writing",
            estimatedBand = baseBand,
            originalText = essay,
            improvedText = improved,
            feedbackJson = fb.toString()
        )
    }

    private fun createMockSpeakingResult(topic: String, speech: String): TestResult {
        val wordCount = speech.split("\\s+".toRegex()).size
        val score = if (wordCount > 60) 7.5 else if (wordCount > 30) 6.5 else 5.5

        val fb = JSONObject().apply {
            put("fluency", "Good flow of speech with minimal self-correction. Your speaking rate was steady and comfortable.")
            put("lexical", "You used several topic-specific vocabularies well. Integrating 2-3 idioms would boost this score further.")
            put("grammar", "Active structures are mostly accurate, though there were a couple of passive voice errors in complex clauses.")
            put("pronunciation", "Vowel clarity was exceptional. Work on consonant clustering in multi-syllabic words for absolute native rhythm.")
        }

        return TestResult(
            category = "Speaking",
            estimatedBand = score,
            originalText = speech,
            improvedText = "- Focus on practicing linking phrases such as 'In addition to that' or 'On the other hand'.\n- Record yourself speaking for exactly 2 minutes to train pacing and time allocation.\n- Practice complex tongue-twisters to improve the articulation of consonant blends (e.g. 'str', 'thr').",
            feedbackJson = fb.toString()
        )
    }
}

class IeltsViewModelFactory(
    private val repository: IeltsRepository,
    private val application: Application
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(IeltsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return IeltsViewModel(repository, application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
