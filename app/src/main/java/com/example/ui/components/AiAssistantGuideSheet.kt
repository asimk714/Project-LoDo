package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.ui.ScreenTab
import com.example.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

data class ProcessStep(
    val id: Int,
    val title: String,
    val description: String,
    val tab: ScreenTab,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val keyTip: String
)

data class ChatMessage(
    val text: String,
    val isUser: Boolean,
    val timestamp: String = "Just now"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAssistantGuideSheet(
    isOpen: Boolean,
    onDismiss: () -> Unit,
    onNavigateToTab: (ScreenTab) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!isOpen) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableStateOf(0) } // 0: Guided Process Map, 1: AI Chat Assistant
    var userPrompt by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val processSteps = remember {
        listOf(
            ProcessStep(
                id = 1,
                title = "Create Credit Intent",
                description = "Define your capital requirement, preferred tenure, maximum target APR, and business purpose.",
                tab = ScreenTab.INTENT,
                icon = Icons.Default.AddCircle,
                keyTip = "Be transparent about revenue to get lower initial lender bids."
            ),
            ProcessStep(
                id = 2,
                title = "Live Reverse Auction",
                description = "Lenders bid competitively against each other in real-time to drive down your interest rate.",
                tab = ScreenTab.AUCTIONS,
                icon = Icons.Default.Gavel,
                keyTip = "Auctions run for 48 hours. Lowest APR wins top placement."
            ),
            ProcessStep(
                id = 3,
                title = "Compare APRs & Terms",
                description = "Evaluate total cost including processing fees, prepayment penalties, and monthly EMI schedules.",
                tab = ScreenTab.LENDER_COMPARISON,
                icon = Icons.Default.Compare,
                keyTip = "Watch out for hidden processing fees—use the side-by-side matrix."
            ),
            ProcessStep(
                id = 4,
                title = "Govt Scheme Finder",
                description = "Match your MSME profile with CGTMSE, Mudra, or StandUp India subsidies to slash borrowing costs.",
                tab = ScreenTab.SCHEME_FINDER,
                icon = Icons.Default.WorkspacePremium,
                keyTip = "Collateral-free guarantees can reduce risk premium by up to 1.5%."
            ),
            ProcessStep(
                id = 5,
                title = "Monitor Credit Standing",
                description = "Track your circular credit score gauge, payment history, and financial telemetry in real time.",
                tab = ScreenTab.OVERVIEW,
                icon = Icons.Default.Speed,
                keyTip = "Keep utilization under 30% to maintain exceptional score standing."
            )
        )
    }

    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(
                text = "Hello! I am your AI Financial Assistant. I can guide you through creating credit intents, reverse auctions, scheme subsidies, or analyzing loan terms. How can I assist you today?",
                isUser = false
            )
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = SurfaceContainer,
        contentColor = OnSurface,
        dragHandle = {
            BottomSheetDefaults.DragHandle(
                color = Outline
            )
        },
        modifier = modifier.testTag("ai_assistant_guide_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(PrimaryContainer, AccentNeonBlue)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "AI Assistant",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LoDo AI Assistant Guide",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = OnSurface
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = AccentGreenMatch.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "LIVE",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                    color = AccentGreenMatch,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = "Step-by-step guidance & Gemini intelligence",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_assistant_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Assistant",
                        tint = OnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Segmented Control
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("assistant_tab_row")
            ) {
                SegmentedButton(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Route,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Process Guide (5 Steps)")
                    }
                }

                SegmentedButton(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Ask AI Assistant")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            when (selectedTab) {
                0 -> ProcessGuideTab(
                    steps = processSteps,
                    onNavigateToTab = { tab ->
                        onNavigateToTab(tab)
                        onDismiss()
                    }
                )

                1 -> AiChatTab(
                    messages = chatMessages,
                    userPrompt = userPrompt,
                    onPromptChange = { userPrompt = it },
                    isLoading = isLoading,
                    onSendPrompt = { prompt ->
                        if (prompt.isNotBlank()) {
                            chatMessages.add(ChatMessage(text = prompt, isUser = true))
                            userPrompt = ""
                            isLoading = true

                            scope.launch {
                                val reply = queryGeminiAiAssistant(prompt)
                                chatMessages.add(ChatMessage(text = reply, isUser = false))
                                isLoading = false
                            }
                        }
                    },
                    onQuickQueryClick = { quickText ->
                        chatMessages.add(ChatMessage(text = quickText, isUser = true))
                        isLoading = true
                        scope.launch {
                            val reply = queryGeminiAiAssistant(quickText)
                            chatMessages.add(ChatMessage(text = reply, isUser = false))
                            isLoading = false
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ProcessGuideTab(
    steps: List<ProcessStep>,
    onNavigateToTab: (ScreenTab) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = LuminousPrimary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Tap any step below to jump directly to that section of the platform.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(steps) { step ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, OutlineVariant, RoundedCornerShape(14.dp))
                        .clickable { onNavigateToTab(step.tab) }
                        .testTag("process_step_${step.id}"),
                    colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(PrimaryContainer.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${step.id}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = LuminousPrimary
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = step.title,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = OnSurface
                                )
                            }

                            Button(
                                onClick = { onNavigateToTab(step.tab) },
                                shape = RoundedCornerShape(20.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SurfaceContainerHigh,
                                    contentColor = LuminousPrimary
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                modifier = Modifier.height(32.dp)
                            ) {
                                Text("Go", style = MaterialTheme.typography.labelMedium)
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = step.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SurfaceContainerHighest.copy(alpha = 0.6f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lightbulb,
                                    contentDescription = "Pro Tip",
                                    tint = AccentOrangeWarning,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Tip: ${step.keyTip}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurface
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiChatTab(
    messages: List<ChatMessage>,
    userPrompt: String,
    onPromptChange: (String) -> Unit,
    isLoading: Boolean,
    onSendPrompt: (String) -> Unit,
    onQuickQueryClick: (String) -> Unit
) {
    val quickQueries = listOf(
        "How do reverse auctions lower my loan interest rate?",
        "What government subsidies apply to MSME loans?",
        "How do I improve my credit score standing?",
        "Explain APR vs Nominal Interest Rate"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Chat Messages List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = false,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                val alignment = if (msg.isUser) Alignment.End else Alignment.Start
                val bubbleColor = if (msg.isUser) PrimaryContainer else SurfaceContainerHigh
                val textColor = if (msg.isUser) OnPrimaryContainer else OnSurface

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = alignment
                ) {
                    Surface(
                        shape = RoundedCornerShape(
                            topStart = 16.dp,
                            topEnd = 16.dp,
                            bottomStart = if (msg.isUser) 16.dp else 4.dp,
                            bottomEnd = if (msg.isUser) 4.dp else 16.dp
                        ),
                        color = bubbleColor,
                        modifier = Modifier.widthIn(max = 280.dp)
                    ) {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium,
                            color = textColor,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = AccentNeonBlue
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI thinking & fetching financial guidance...",
                            style = MaterialTheme.typography.labelSmall,
                            color = LuminousPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Quick Suggestions Horizontal Chips
        Text(
            text = "Suggested Questions:",
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant
        )
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            quickQueries.take(2).forEach { query ->
                SuggestionChip(
                    onClick = { onQuickQueryClick(query) },
                    label = { Text(query, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                    modifier = Modifier.testTag("quick_query_chip")
                )
            }
        }

        // Input Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = userPrompt,
                onValueChange = onPromptChange,
                placeholder = { Text("Ask anything about loan process...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("ai_assistant_input"),
                shape = RoundedCornerShape(24.dp),
                maxLines = 3,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LuminousPrimary,
                    unfocusedBorderColor = OutlineVariant,
                    focusedContainerColor = SurfaceContainerLow,
                    unfocusedContainerColor = SurfaceContainerLow
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            IconButton(
                onClick = { onSendPrompt(userPrompt) },
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (userPrompt.isNotBlank()) PrimaryContainer else SurfaceContainerHigh)
                    .testTag("send_prompt_button"),
                enabled = userPrompt.isNotBlank() && !isLoading
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (userPrompt.isNotBlank()) OnPrimaryContainer else Outline
                )
            }
        }
    }
}

private suspend fun queryGeminiAiAssistant(userPrompt: String): String = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY

    // If API key is placeholder or empty, fallback to rich offline domain response
    if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext getDomainFallbackResponse(userPrompt)
    }

    try {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        val json = JSONObject().apply {
            put("contents", JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", JSONArray().apply {
                        put(JSONObject().put("text", "You are an expert AI financial guide for LoDo, a reverse auction loan platform for MSMEs. Answer concisely in 2-3 paragraphs. Question: $userPrompt"))
                    })
                })
            })
        }

        val requestBody = json.toString().toRequestBody("application/json".toMediaType())
        val url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey"

        val request = Request.Builder()
            .url(url)
            .post(requestBody)
            .build()

        val response = client.newCall(request).execute()
        val responseBodyString = response.body?.string() ?: ""

        if (response.isSuccessful) {
            val responseJson = JSONObject(responseBodyString)
            val candidates = responseJson.optJSONArray("candidates")
            val firstCandidate = candidates?.optJSONObject(0)
            val content = firstCandidate?.optJSONObject("content")
            val parts = content?.optJSONArray("parts")
            val text = parts?.optJSONObject(0)?.optString("text")

            if (!text.isNullOrEmpty()) {
                return@withContext text
            }
        }

        return@withContext getDomainFallbackResponse(userPrompt)
    } catch (e: Exception) {
        return@withContext getDomainFallbackResponse(userPrompt)
    }
}

private fun getDomainFallbackResponse(prompt: String): String {
    val lower = prompt.lowercase()
    return when {
        lower.contains("reverse auction") || lower.contains("auction") ->
            "In a reverse auction, verified banks and NBFCs compete against each other for your loan request. Instead of you applying to individual lenders, lenders place bids with progressively lower interest rates (APRs) to win your business. This typically saves MSMEs 1.2% to 2.8% on average annual interest costs."

        lower.contains("scheme") || lower.contains("subsidy") || lower.contains("government") ->
            "The Indian government offers schemes like CGTMSE (collateral-free credit up to ₹5 Crore), PM Mudra Yojana (Tarun scheme up to ₹10 Lakhs), and StandUp India for SC/ST/Women entrepreneurs. LoDo automatically matches your turnover, sector, and operational age with active scheme benefits."

        lower.contains("score") || lower.contains("credit") || lower.contains("standing") ->
            "Your credit score is calculated using payment history (35%), credit utilization ratio (30%), credit history age (15%), total account diversity (10%), and hard inquiries (10%). Maintaining a score above 750 grants access to top-tier institutional lender pools."

        lower.contains("apr") || lower.contains("fee") || lower.contains("rate") ->
            "Annual Percentage Rate (APR) includes both the nominal interest rate AND upfront processing charges, documentation fees, and insurance costs. Comparing APR gives you the true total cost of borrowing across different lender proposals."

        else ->
            "To successfully secure capital on LoDo:\n1. Submit a clear Credit Intent with specified loan terms.\n2. Monitor live bids during the 48-hour auction window.\n3. Utilize the Comparison tool to check APRs.\n4. Apply scheme subsidies to lower overall repayment commitments."
    }
}
