package com.example

import android.app.Application
import android.net.Uri
import android.os.Bundle
import android.widget.MediaController
import android.widget.VideoView
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.data.VideoGeneration
import com.example.ui.VideoViewModel
import java.text.SimpleDateFormat
import java.util.*

// Custom Brand Colors for KB Editz (Clean Minimalism Theme)
val MinimalBg = Color(0xFFFEF7FF)
val MinimalText = Color(0xFF1D1B20)
val MinimalSurface = Color(0xFFF3EDF7)
val MinimalAccent = Color(0xFFE8DEF8)
val MinimalPrimary = Color(0xFF4F378B)
val MinimalBorder = Color(0xFFCAC4D0)
val MinimalTextDim = Color(0xFF49454F)
val MinimalRed = Color(0xFFB3261E)
val MinimalGreen = Color(0xFF2E7D32)
val MinimalYellow = Color(0xFFED6C02)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KBEditzTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = MinimalBg
                ) { innerPadding ->
                    KBEditzAppScreen(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun KBEditzTheme(content: @Composable () -> Unit) {
    val lightColorScheme = lightColorScheme(
        primary = MinimalPrimary,
        onPrimary = Color.White,
        primaryContainer = MinimalAccent,
        onPrimaryContainer = MinimalPrimary,
        secondary = MinimalTextDim,
        background = MinimalBg,
        surface = MinimalSurface,
        onBackground = MinimalText,
        onSurface = MinimalText
    )

    MaterialTheme(
        colorScheme = lightColorScheme,
        content = content
    )
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun KBEditzAppScreen(
    modifier: Modifier = Modifier,
    viewModel: VideoViewModel = viewModel()
) {
    val context = LocalContext.current
    val imageUri by viewModel.selectedImageUri.collectAsState()
    val prompt by viewModel.prompt.collectAsState()
    val aspectRatio by viewModel.aspectRatio.collectAsState()
    val isGenerating by viewModel.isGenerating.collectAsState()
    val history by viewModel.history.collectAsState()
    val playingVideo by viewModel.playingVideo.collectAsState()
    val error by viewModel.error.collectAsState()

    // Activity Result Launcher for picking images
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.setSelectedImageUri(uri)
        }
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // Header Logo & Branding
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Glow Dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(MinimalPrimary)
                        .shadow(4.dp, CircleShape, spotColor = MinimalPrimary)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "KB EDITZ",
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 24.sp,
                        color = MinimalPrimary,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "VEO 3.1 IMAGE ANIMATOR",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 10.sp,
                        color = MinimalTextDim,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1.0f))
                // Social Join Button
                IconButton(
                    onClick = {
                        val intent = android.content.Intent(
                            android.content.Intent.ACTION_VIEW,
                            Uri.parse("https://whatsapp.com/channel/0029Vb8bSXbAe5VmJGmBrV3h")
                        )
                        context.startActivity(intent)
                    },
                    modifier = Modifier
                        .border(1.dp, MinimalBorder, RoundedCornerShape(50))
                        .padding(horizontal = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Join WhatsApp",
                        tint = MinimalPrimary
                    )
                }
            }

            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .weight(1.0f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                // Photo upload and selector card
                item {
                    Text(
                        text = "1. UPLOAD PHOTO TO ANIMATE",
                        color = MinimalText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MinimalSurface)
                            .border(
                                BorderStroke(
                                    1.dp,
                                    if (imageUri != null) MinimalPrimary else MinimalBorder
                                ),
                                RoundedCornerShape(16.dp)
                            )
                            .clickable {
                                imagePickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (imageUri != null) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AsyncImage(
                                    model = imageUri,
                                    contentDescription = "Selected Photo",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                                // Clear image button
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .clip(CircleShape)
                                        .background(MinimalText.copy(alpha = 0.8f))
                                        .clickable { viewModel.setSelectedImageUri(null) }
                                        .padding(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear Image",
                                        tint = MinimalBg,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        } else {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PhotoCamera,
                                    contentDescription = "Camera Icon",
                                    tint = MinimalPrimary,
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "TAP TO CHOOSE PHOTO",
                                    color = MinimalText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Supports JPEG, PNG up to 10MB",
                                    color = MinimalTextDim,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                // Presets & Templates section
                item {
                    Text(
                        text = "CHOOSE SAMPLE PRESETS",
                        color = MinimalText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.setPrompt("Cinematic flag of Pakistan waving in mountain background with dramatic golden hour rays, panning camera, highly detailed")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MinimalSurface),
                            border = BorderStroke(1.dp, MinimalBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pak Flag Wave", fontSize = 10.sp, color = MinimalPrimary)
                        }
                        Button(
                            onClick = {
                                viewModel.setPrompt("Subtle portrait animation, soft breath movement, hair slowly blowing, dramatic cinemagraph style, 4k")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MinimalSurface),
                            border = BorderStroke(1.dp, MinimalBorder),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Portrait Cinemagraph", fontSize = 10.sp, color = MinimalPrimary)
                        }
                    }
                }

                // Animation prompt text box
                item {
                    Text(
                        text = "2. ENTER ANIMATION PROMPT",
                        color = MinimalText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { viewModel.setPrompt(it) },
                        placeholder = {
                            Text(
                                "Describe how you want to animate this photo. E.g., 'Make the clouds drift slowly, epic camera zoom and cinematic lighting'",
                                color = MinimalTextDim.copy(alpha = 0.6f),
                                fontSize = 13.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("prompt_input"),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MinimalPrimary,
                            unfocusedBorderColor = MinimalBorder,
                            focusedContainerColor = MinimalSurface,
                            unfocusedContainerColor = MinimalSurface,
                            focusedTextColor = MinimalText,
                            unfocusedTextColor = MinimalText,
                            cursorColor = MinimalPrimary
                        ),
                        maxLines = 4
                    )
                }

                // Aspect Ratio Selector
                item {
                    Text(
                        text = "3. SELECT VIDEO ASPECT RATIO",
                        color = MinimalText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 16:9 Landscape Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MinimalSurface)
                                .border(
                                    BorderStroke(
                                        if (aspectRatio == "16:9") 2.dp else 1.dp,
                                        if (aspectRatio == "16:9") MinimalPrimary else MinimalBorder
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setAspectRatio("16:9") }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CropLandscape,
                                    contentDescription = "Landscape",
                                    tint = if (aspectRatio == "16:9") MinimalPrimary else MinimalTextDim,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "16:9 Landscape",
                                    fontSize = 12.sp,
                                    color = if (aspectRatio == "16:9") MinimalPrimary else MinimalTextDim,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // 9:16 Portrait Card
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MinimalSurface)
                                .border(
                                    BorderStroke(
                                        if (aspectRatio == "9:16") 2.dp else 1.dp,
                                        if (aspectRatio == "9:16") MinimalPrimary else MinimalBorder
                                    ),
                                    RoundedCornerShape(12.dp)
                                )
                                .clickable { viewModel.setAspectRatio("9:16") }
                                .padding(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.CropPortrait,
                                    contentDescription = "Portrait",
                                    tint = if (aspectRatio == "9:16") MinimalPrimary else MinimalTextDim,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "9:16 Portrait",
                                    fontSize = 12.sp,
                                    color = if (aspectRatio == "9:16") MinimalPrimary else MinimalTextDim,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Trigger button
                item {
                    Button(
                        onClick = { viewModel.triggerGeneration() },
                        enabled = !isGenerating,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("generate_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MinimalPrimary,
                            contentColor = Color.White,
                            disabledContainerColor = MinimalAccent
                        ),
                        shape = RoundedCornerShape(12.dp),
                        elevation = ButtonDefaults.buttonElevation(
                            defaultElevation = 2.dp,
                            pressedElevation = 0.dp
                        )
                    ) {
                        if (isGenerating) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                color = Color.White,
                                strokeWidth = 2.5.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                "SUBMITTING TO VEO...",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 14.sp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.MovieFilter,
                                contentDescription = "Animate",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "GENERATE MOVIE",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.SansSerif,
                                fontSize = 14.sp
                            )
                        }
                    }
                }

                // Masterpieces / History Section
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "MY MASTERPIECES",
                            color = MinimalText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(MinimalAccent, RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${history.size}",
                                color = MinimalPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (history.isEmpty()) {
                    item {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "Empty History",
                                tint = MinimalBorder,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No video creations yet",
                                color = MinimalTextDim,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "Submit a photo to create your first masterpiece!",
                                color = MinimalTextDim.copy(alpha = 0.7f),
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                } else {
                    items(history) { video ->
                        VideoHistoryItem(
                            video = video,
                            onPlay = { viewModel.selectVideoToPlay(video) },
                            onDelete = { viewModel.deleteGeneration(video.id) }
                        )
                    }
                }
            }
        }

        // Active Overlay Alert Banner (For Errors)
        AnimatedVisibility(
            visible = error != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MinimalRed),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Error,
                        contentDescription = "Error",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = error ?: "",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1.0f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { viewModel.clearError() },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        // Native Video Player Dialog Overlay
        if (playingVideo != null && playingVideo?.videoUrl != null) {
            VideoPlayerOverlay(
                videoUrl = playingVideo!!.videoUrl!!,
                title = playingVideo!!.prompt,
                onDismiss = { viewModel.selectVideoToPlay(null) }
            )
        }
    }
}

@Composable
fun VideoHistoryItem(
    video: VideoGeneration,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val formatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }
    val dateStr = remember(video.timestamp) { formatter.format(Date(video.timestamp)) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("video_item_${video.id}"),
        colors = CardDefaults.cardColors(containerColor = MinimalSurface),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(
            1.dp,
            when (video.status) {
                "success" -> MinimalPrimary.copy(alpha = 0.4f)
                "pending" -> MinimalYellow.copy(alpha = 0.4f)
                else -> MinimalRed.copy(alpha = 0.4f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left - Thumbnail placeholder or source image
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MinimalAccent),
                contentAlignment = Alignment.Center
            ) {
                if (video.inputImageUri != null) {
                    AsyncImage(
                        model = video.inputImageUri,
                        contentDescription = "Source Image",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Default Thumbnail",
                        tint = MinimalTextDim,
                        modifier = Modifier.size(36.dp)
                    )
                }

                // If success, display a Play icon overlay
                if (video.status == "success") {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.4f))
                            .clickable { onPlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(MinimalPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play Video",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                } else if (video.status == "pending") {
                    // Loading indicator
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MinimalYellow,
                            strokeWidth = 2.dp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Middle - Info & Prompts
            Column(modifier = Modifier.weight(1.0f)) {
                // Status badge & Ratio
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                color = when (video.status) {
                                    "success" -> MinimalGreen.copy(alpha = 0.15f)
                                    "pending" -> MinimalYellow.copy(alpha = 0.15f)
                                    else -> MinimalRed.copy(alpha = 0.15f)
                                },
                                shape = RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = video.status.uppercase(),
                            color = when (video.status) {
                                "success" -> MinimalGreen
                                "pending" -> MinimalYellow
                                else -> MinimalRed
                            },
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Text(
                        text = video.aspectRatio,
                        color = MinimalTextDim,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = video.prompt,
                    color = MinimalText,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = dateStr,
                    color = MinimalTextDim,
                    fontSize = 10.sp
                )

                if (video.error != null) {
                    Text(
                        text = video.error,
                        color = MinimalRed,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Right - Delete button
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete",
                    tint = MinimalTextDim.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun VideoPlayerOverlay(
    videoUrl: String,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnBackPress = true,
            dismissOnClickOutside = true,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MinimalBg.copy(alpha = 0.98f))
                .padding(20.dp)
        ) {
            // Close Button
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
                    .clip(CircleShape)
                    .background(MinimalAccent.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close Player",
                    tint = MinimalPrimary
                )
            }

            // Central Video Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = MinimalText,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black)
                        .border(1.dp, MinimalPrimary, RoundedCornerShape(8.dp))
                ) {
                    AndroidView(
                        factory = { context ->
                            VideoView(context).apply {
                                setVideoURI(Uri.parse(videoUrl))
                                setMediaController(MediaController(context).apply {
                                    setAnchorView(this@apply)
                                })
                                setOnPreparedListener { mediaPlayer ->
                                    mediaPlayer.isLooping = true
                                    start()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Streaming live from Veo Cloud Engine",
                    color = MinimalPrimary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}
