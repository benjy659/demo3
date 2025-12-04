package com.example.demo3

import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.demo3.ui.theme.Demo3Theme
import java.util.Locale

/**
 * MainActivity - Main entry point for the Screen Reader application
 *
 * This app demonstrates an accessible screen reader feature that:
 * - Reads text aloud when tapped using Android's Text-to-Speech (TTS) API
 * - Shows a red border around the screen when screen reader mode is enabled
 * - Highlights currently reading text with visual feedback
 * - Allows users to toggle screen reader on/off
 */
class MainActivity : ComponentActivity() {
    // Text-to-Speech engine instance for converting text to spoken audio
    private lateinit var textToSpeech: TextToSpeech

    // Flag to track if TTS is successfully initialized and ready to use
    private var isTtsInitialized = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize Text-to-Speech engine
        textToSpeech = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = textToSpeech.setLanguage(Locale.US)
                isTtsInitialized = result != TextToSpeech.LANG_MISSING_DATA &&
                                   result != TextToSpeech.LANG_NOT_SUPPORTED

                if (isTtsInitialized) {
                    // Configure speech rate and pitch for clear speech
                    textToSpeech.setSpeechRate(0.9f)
                    textToSpeech.setPitch(1.0f)
                }
            }
        }

        // Setup UI
        enableEdgeToEdge()
        setContent {
            Demo3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    ScreenReaderApp(
                        modifier = Modifier.padding(innerPadding),
                        onSpeak = { text -> speakText(text) },
                        onStop = { stopSpeaking() }
                    )
                }
            }
        }
    }

    /**
     * Speaks the given text using Text-to-Speech
     * @param text The text to be spoken aloud
     */
    private fun speakText(text: String) {
        if (isTtsInitialized) {
            // QUEUE_FLUSH = stop any ongoing speech and start new speech immediately
            textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
        }
    }

    /**
     * Stops any currently ongoing speech
     */
    private fun stopSpeaking() {
        if (isTtsInitialized) {
            textToSpeech.stop()
        }
    }

    /**
     * Cleanup: Release TTS resources when activity is destroyed
     * Important to prevent memory leaks
     */
    override fun onDestroy() {
        textToSpeech.shutdown()
        super.onDestroy()
    }
}

/**
 * Main screen reader UI - shows red border when enabled and manages interaction state
 */
@Composable
fun ScreenReaderApp(
    modifier: Modifier = Modifier,
    onSpeak: (String) -> Unit,
    onStop: () -> Unit
) {
    // Track if screen reader is enabled/disabled
    var isScreenReaderEnabled by remember { mutableStateOf(true) }

    // Track which text is currently being read
    var currentlyReading by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (isScreenReaderEnabled) {
                        Modifier.padding(4.dp)
                    } else {
                        Modifier
                    }
                )
        ) {
            // Show red border when screen reader is enabled
            if (isScreenReaderEnabled) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    border = BorderStroke(4.dp, MaterialTheme.colorScheme.error),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ScreenReaderContent(
                        isScreenReaderEnabled = isScreenReaderEnabled,
                        currentlyReading = currentlyReading,
                        onToggle = { enabled ->
                            isScreenReaderEnabled = enabled
                            if (!enabled) {
                                onStop()
                                currentlyReading = ""
                            }
                        },
                        onSpeak = { text ->
                            if (isScreenReaderEnabled) {
                                currentlyReading = text
                                onSpeak(text)
                            }
                        },
                        onStop = {
                            onStop()
                            currentlyReading = ""
                        }
                    )
                }
            } else {
                ScreenReaderContent(
                    isScreenReaderEnabled = isScreenReaderEnabled,
                    currentlyReading = currentlyReading,
                    onToggle = { enabled ->
                        isScreenReaderEnabled = enabled
                        if (!enabled) {
                            onStop()
                            currentlyReading = ""
                        }
                    },
                    onSpeak = { text ->
                        if (isScreenReaderEnabled) {
                            currentlyReading = text
                            onSpeak(text)
                        }
                    },
                    onStop = {
                        onStop()
                        currentlyReading = ""
                    }
                )
            }
        }
    }
}

/**
 * Content area with all interactive elements - title, toggle switch, and sample text cards
 */
@Composable
fun ScreenReaderContent(
    isScreenReaderEnabled: Boolean,
    currentlyReading: String,
    onToggle: (Boolean) -> Unit,
    onSpeak: (String) -> Unit,
    onStop: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Clickable title - changes color when being read
        Text(
            text = "Screen Reader",
            style = MaterialTheme.typography.headlineLarge,
            color = if (isScreenReaderEnabled && currentlyReading == "Screen Reader")
                MaterialTheme.colorScheme.tertiary
            else
                MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 16.dp, bottom = 8.dp)
                .clickable(enabled = isScreenReaderEnabled) {
                    onSpeak("Screen Reader")
                }
        )

        // Instructions text
        Text(
            text = "Tap any text to hear it spoken aloud",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isScreenReaderEnabled && currentlyReading == "Tap any text to hear it spoken aloud")
                MaterialTheme.colorScheme.tertiary
            else
                MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .clickable(enabled = isScreenReaderEnabled) {
                    onSpeak("Tap any text to hear it spoken aloud")
                }
        )

        // Toggle switch card
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (isScreenReaderEnabled)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Screen Reader",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isScreenReaderEnabled) "ON" else "OFF",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isScreenReaderEnabled,
                    onCheckedChange = { enabled ->
                        onToggle(enabled)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Instruction for cards below
        Text(
            text = "Tap the items below:",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isScreenReaderEnabled && currentlyReading == "Tap the items below:")
                MaterialTheme.colorScheme.tertiary
            else
                MaterialTheme.colorScheme.onSurface,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
                .clickable(enabled = isScreenReaderEnabled) {
                    onSpeak("Tap the items below:")
                }
        )

        // Sample text cards to demonstrate screen reader
        val sampleTexts = listOf(
            "Welcome" to "Welcome to Screen Reader demo",
            "Hello World" to "Hello World! This is a screen reader application.",
            "Demo Complete" to "Thank you for watching this demonstration!"
        )

        sampleTexts.forEach { (title, content) ->
            ReadableTextCard(
                title = title,
                content = content,
                isEnabled = isScreenReaderEnabled,
                isCurrentlyReading = currentlyReading == content,
                onTap = { onSpeak(content) }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        // Stop button - only shown when something is being read
        if (currentlyReading.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { onStop() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("⏹ Stop Reading")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/**
 * Card component that reads text when tapped - highlights with border and color when reading
 */
@Composable
fun ReadableTextCard(
    title: String,
    content: String,
    isEnabled: Boolean,
    isCurrentlyReading: Boolean,
    onTap: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = isEnabled) { onTap() },
        colors = CardDefaults.cardColors(
            containerColor = when {
                isCurrentlyReading -> MaterialTheme.colorScheme.tertiaryContainer
                isEnabled -> MaterialTheme.colorScheme.surfaceVariant
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        border = if (isCurrentlyReading) {
            BorderStroke(2.dp, MaterialTheme.colorScheme.tertiary)
        } else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isCurrentlyReading)
                        MaterialTheme.colorScheme.tertiary
                    else
                        MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (isCurrentlyReading) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Reading",
                    tint = MaterialTheme.colorScheme.tertiary
                )
            }
        }
    }
}

