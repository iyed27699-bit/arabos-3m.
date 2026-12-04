package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.CoralRose
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldAmber
import com.example.ui.theme.IndigoAccent

enum class VoiceCharacter(
    val id: String,
    val arabicName: String,
    val roleLabel: String,
    val description: String,
    val samplePhrase: String,
    val aiVoiceDirection: String,
    val localPitch: Float,
    val localRateFactor: Float,
    val preferFemaleVoice: Boolean,
    val accentColor: Color,
    @DrawableRes val avatarRes: Int
) {
    ZAID(
        id = "zaid",
        arabicName = "الأستاذ زيد",
        roleLabel = "الشّرح والقواعد والإعراب",
        description = "صوتٌ رجاليٌّ وقورٌ، عميقٌ، ومتّزنٌ وطبيعيٌّ للشّرح والنّصوص والإعراب.",
        samplePhrase = "السَّلامُ عَلَيْكُمْ أَبْنائي التَّلاميذَ، مَعَكُمُ الأُسْتاذُ زَيْدٌ؛ سَنَتَعَلَّمُ مَعاً قَواعِدَ اللُّغَةِ العَرَبِيَّةِ بِوُضوحٍ وَإِتْقانٍ.",
        aiVoiceDirection = "Speak in Modern Standard Arabic with accurate full diacritics (tashkeel), shaddas, and natural pauses. Use a dignified, warm, deep, calm, natural adult male professor voice without exaggeration or distortion.",
        localPitch = 0.86f,
        localRateFactor = 0.94f,
        preferFemaleVoice = false,
        accentColor = IndigoAccent,
        avatarRes = R.drawable.img_char_zaid_1796378554821
    ),
    ARABOS(
        id = "arabos",
        arabicName = "عربوس",
        roleLabel = "التّميمة الرّئيسيّة والاحتفالات",
        description = "صوتٌ مَرِحٌ وحيويٌّ يرافقك في المسار ويحتفل بإنجازاتك.",
        samplePhrase = "مَرْحَباً بِكَ في عَرَبوس! هَيّا نَنْطَلِقْ في رِحْلَةٍ مُمْتِعَةٍ لِإِتْقانِ اللُّغَةِ العَرَبِيَّةِ!",
        aiVoiceDirection = "Speak in cheerful, friendly, lively Modern Standard Arabic with clear diacritics and enthusiastic mascot warmth.",
        localPitch = 1.14f,
        localRateFactor = 1.04f,
        preferFemaleVoice = false,
        accentColor = EmeraldPrimary,
        avatarRes = R.drawable.img_char_arabos_1796378554830
    ),
    SARA(
        id = "sara",
        arabicName = "سارة",
        roleLabel = "النّصوص والملخّصات والتّعبير",
        description = "صوتٌ أنثويٌّ عَذْبٌ ومُعَبِّرٌ لقراءة النّصوص والملخّصات والتّعبير الكتابيّ.",
        samplePhrase = "أَهْلاً بِكُمْ أَصْدِقائي، أَنا سارَةُ؛ سَأَقْرَأُ لَكُمُ النُّصوصَ وَالمُلَخَّصاتِ بِأُسْلوبٍ عَذْبٍ وَمُعَبِّرٍ.",
        aiVoiceDirection = "Speak in warm, gentle, articulate, expressive female Modern Standard Arabic with full tashkeel and smooth literary pacing.",
        localPitch = 1.08f,
        localRateFactor = 0.97f,
        preferFemaleVoice = true,
        accentColor = CoralRose,
        avatarRes = R.drawable.img_char_sara_1796378556353
    ),
    AMIN(
        id = "amin",
        arabicName = "أمين",
        roleLabel = "التّمارين والتّحدّيات السّريعة",
        description = "صوتٌ شابٌّ سريعٌ وحماسيٌّ للتّمارين وتحدّي الإعراب السّريع.",
        samplePhrase = "هَيّا بِنا يا بَطَلُ! أَنا أَمينٌ، لِنَبْدَأْ تَحَدّي التَّمارينِ وَنَجْمَعْ أَكْبَرَ عَدَدٍ مِنَ النُّجومِ!",
        aiVoiceDirection = "Speak in energetic, upbeat, slightly brisk young male Modern Standard Arabic with crisp pronunciation and encouraging challenge energy.",
        localPitch = 1.03f,
        localRateFactor = 1.10f,
        preferFemaleVoice = false,
        accentColor = GoldAmber,
        avatarRes = R.drawable.img_char_amin_1796378556794
    );

    companion object {
        fun fromId(id: String): VoiceCharacter =
            entries.firstOrNull { it.id == id } ?: ARABOS
    }
}

enum class MainTab(val title: String) {
    PATH("المسار"),
    TEXTBOOK("كتابي"),
    SUMMARIES("الملخّصات"),
    EXAMS("الاختبارات"),
    YOUTUBE("يوتيوب")
}

data class UserProfile(
    val name: String = "تلميذ عربوس",
    val selectedCharacter: VoiceCharacter = VoiceCharacter.ARABOS,
    val isGuest: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val xp: Int = 50,
    val stars: Int = 3,
    val streakDays: Int = 1,
    val lastStudyEpochDay: Long = 0L,
    val completedLessonIds: Set<String> = emptySet(),
    val claimedChestIds: Set<String> = emptySet(),
    val examScores: Map<String, Int> = emptyMap(),
    val fastIrabBestScore: Int = 0
)

data class AudioSettings(
    val useAiVoicesWhenOnline: Boolean = true,
    val speechSpeed: Float = 1.0f,
    val autoPlayGreeting: Boolean = true,
    val enabledCharacters: Set<VoiceCharacter> = VoiceCharacter.entries.toSet()
)

enum class AudioPlaybackSource(val arabicBadge: String) {
    NONE(""),
    AI_LIVE("صوت ذكي مباشر"),
    AI_CACHED("صوت ذكي محفوظ"),
    LOCAL_TTS("صوت محلي فوري")
}

data class AudioPlayerState(
    val isPlaying: Boolean = false,
    val isPaused: Boolean = false,
    val isLoading: Boolean = false,
    val activeCharacter: VoiceCharacter = VoiceCharacter.ZAID,
    val activeTitle: String = "",
    val currentChunkIndex: Int = 0,
    val totalChunks: Int = 0,
    val source: AudioPlaybackSource = AudioPlaybackSource.NONE,
    val speed: Float = 1.0f,
    val statusNote: String? = null
)

enum class LessonCategory(val label: String) {
    SPOKEN_TEXT("فهم المنطوق"),
    WRITTEN_TEXT("فهم المكتوب"),
    GRAMMAR("قواعد اللّغة"),
    WRITING("تعبير كتابيّ"),
    INTEGRATION("إدماج ومشروع")
}

data class ExplanationCard(
    val heading: String,
    val body: String,
    val highlightFormula: String? = null
)

sealed interface LessonExercise {
    val id: String
    val prompt: String
    val explanation: String
    val character: VoiceCharacter

    data class MultipleChoice(
        override val id: String,
        override val prompt: String,
        val options: List<String>,
        val correctIndex: Int,
        override val explanation: String,
        override val character: VoiceCharacter = VoiceCharacter.AMIN
    ) : LessonExercise

    data class FillBlankShadda(
        override val id: String,
        override val prompt: String,
        val sentenceWithBlank: String,
        val shaddaHint: String,
        val choices: List<String>,
        val correctChoice: String,
        override val explanation: String,
        override val character: VoiceCharacter = VoiceCharacter.ZAID
    ) : LessonExercise

    data class WordOrder(
        override val id: String,
        override val prompt: String,
        val correctOrder: List<String>,
        override val explanation: String,
        override val character: VoiceCharacter = VoiceCharacter.AMIN
    ) : LessonExercise

    data class MatchPairs(
        override val id: String,
        override val prompt: String,
        val pairs: List<Pair<String, String>>,
        override val explanation: String,
        override val character: VoiceCharacter = VoiceCharacter.SARA
    ) : LessonExercise

    data class MidLessonPractice(
        override val id: String,
        override val prompt: String,
        val targetSentence: String,
        val questionText: String,
        val options: List<String>,
        val correctIndex: Int,
        override val explanation: String,
        override val character: VoiceCharacter = VoiceCharacter.ZAID
    ) : LessonExercise
}

data class Lesson(
    val id: String,
    val unitId: String,
    val title: String,
    val subtitle: String,
    val pageRef: String,
    val category: LessonCategory,
    val narrator: VoiceCharacter,
    val readingPassageTitle: String? = null,
    val readingPassage: String? = null,
    val explanationCards: List<ExplanationCard>,
    val exercises: List<LessonExercise>,
    val xpReward: Int = 30,
    val starReward: Int = 2
)

data class LearningUnit(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val subtitle: String,
    val pageRange: String,
    val badgeText: String,
    val isCollapsibleReview: Boolean = false,
    val lessons: List<Lesson>,
    val chestId: String,
    val chestTitle: String,
    val chestXp: Int = 50,
    val chestStars: Int = 3
)

data class TextbookPage(
    val pageNumber: Int,
    val unitNumber: Int,
    val unitTitle: String,
    val sectionLabel: String,
    val title: String,
    val introNote: String,
    val contentBlocks: List<String>,
    val vocabularyList: List<Pair<String, String>> = emptyList(),
    val questions: List<String> = emptyList(),
    val grammarOrSkillBox: String? = null,
    val narrator: VoiceCharacter = VoiceCharacter.ZAID
)

data class IrabRow(
    val word: String,
    val parsing: String
)

data class SummaryCardData(
    val id: String,
    val unitNumber: Int,
    val title: String,
    val category: String,
    val pageRef: String,
    val accentIndex: Int,
    val narrator: VoiceCharacter,
    val keyRuleTitle: String,
    val keyRuleBody: String,
    val diagramNodes: List<Pair<String, String>>,
    val examples: List<String>,
    val irabModels: List<IrabRow>,
    val practiceQuestion: String,
    val practiceOptions: List<String>,
    val practiceCorrectIndex: Int,
    val practiceFeedback: String
)

data class ExamQuestion(
    val id: String,
    val sectionLabel: String,
    val points: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val reason: String
)

data class ExamPaper(
    val id: String,
    val title: String,
    val termBadge: String,
    val unitFocus: String,
    val maxScore: Int = 20,
    val durationMinutes: Int = 60,
    val readingTitle: String,
    val readingText: String,
    val questions: List<ExamQuestion>
)

data class ShortQuiz(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val questions: List<ExamQuestion>
)

data class IrabChallengeQuestion(
    val id: String,
    val sentence: String,
    val highlightedWord: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

enum class YouTubeCategoryTab(val label: String) {
    TERM2_TESTS("فروض الفصل 2"),
    TERM1_EXAMS("اختبارات الفصل 1"),
    TERM2_EXAMS("اختبارات الفصل 2"),
    GRAMMAR_LESSONS("دروس القواعد"),
    TERM3_REVIEW("الفصل 3 والمراجعة")
}

data class YouTubeRevisionCard(
    val id: String,
    val tab: YouTubeCategoryTab,
    val title: String,
    val subtitle: String,
    val durationBadge: String,
    val topicTag: String,
    val searchQuery: String
)
