package com.example.ui.apps

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.utils.AudioPlayerController
import com.example.utils.AudioTrackItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private data class VideoMediaItem(
    val id: Long,
    val title: String,
    val durationMs: Long,
    val sizeBytes: Long,
    val uri: Uri
)

private fun requiredMediaPermissions(): Array<String> =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(Manifest.permission.READ_MEDIA_AUDIO, Manifest.permission.READ_MEDIA_VIDEO)
    } else {
        arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
    }

private fun hasMediaPermissions(context: Context): Boolean =
    requiredMediaPermissions().all {
        ContextCompat.checkSelfPermission(context, it) == PackageManager.PERMISSION_GRANTED
    }

private suspend fun queryAllAudio(context: Context): List<AudioTrackItem> = withContext(Dispatchers.IO) {
    val result = mutableListOf<AudioTrackItem>()
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.DISPLAY_NAME,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.DURATION,
        MediaStore.Audio.Media.SIZE
    )
    try {
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DISPLAY_NAME)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
                    ?: cursor.getString(nameCol)
                    ?: "Audio Track"
                val artist = cursor.getString(artistCol)?.takeIf { it.isNotBlank() } ?: "Unknown Artist"
                val dur = cursor.getLong(durCol)
                val size = cursor.getLong(sizeCol)
                val contentUri = ContentUris.withAppendedId(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id)
                result.add(AudioTrackItem(id, title, artist, dur, size, contentUri, contentUri.toString()))
            }
        }
    } catch (_: Exception) {
    }
    result
}

private suspend fun queryAllVideos(context: Context): List<VideoMediaItem> = withContext(Dispatchers.IO) {
    val result = mutableListOf<VideoMediaItem>()
    val projection = arrayOf(
        MediaStore.Video.Media._ID,
        MediaStore.Video.Media.DISPLAY_NAME,
        MediaStore.Video.Media.TITLE,
        MediaStore.Video.Media.DURATION,
        MediaStore.Video.Media.SIZE
    )
    try {
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            "${MediaStore.Video.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.TITLE)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() }
                    ?: cursor.getString(nameCol)
                    ?: "Video"
                val dur = cursor.getLong(durCol)
                val size = cursor.getLong(sizeCol)
                val contentUri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                result.add(VideoMediaItem(id, title, dur, size, contentUri))
            }
        }
    } catch (_: Exception) {
    }
    result
}

private fun formatDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}

private fun formatSize(bytes: Long): String = when {
    bytes >= 1024 * 1024 * 1024 -> String.format(Locale.US, "%.1f GB", bytes / (1024.0 * 1024.0 * 1024.0))
    bytes >= 1024 * 1024 -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
    bytes >= 1024 -> "${bytes / 1024} KB"
    else -> "$bytes B"
}

@Composable
fun FileManagerApp(
    accentColor: Color,
    initialTab: Int = 0,
    onClose: () -> Unit
) {
    BackHandler { onClose() }

    val context = LocalContext.current
    val playbackState by AudioPlayerController.state.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(initialTab) }
    var searchQuery by remember { mutableStateOf("") }
    var hasPermission by remember { mutableStateOf(hasMediaPermissions(context)) }
    var audioTracks by remember { mutableStateOf<List<AudioTrackItem>>(emptyList()) }
    var videos by remember { mutableStateOf<List<VideoMediaItem>>(emptyList()) }
    var currentDir by remember { mutableStateOf(Environment.getExternalStorageDirectory()) }
    var reloadKey by remember { mutableIntStateOf(0) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        hasPermission = grants.values.any { it } || hasMediaPermissions(context)
        if (hasPermission) {
            reloadKey++
        } else {
            Toast.makeText(context, "Allow Music, Audio & Video permission to browse media", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(hasPermission, reloadKey) {
        if (hasPermission) {
            val loadedAudio = queryAllAudio(context)
            audioTracks = loadedAudio
            AudioPlayerController.setPlaylist(loadedAudio)
            videos = queryAllVideos(context)
        }
    }

    val dirFiles = remember(currentDir, searchQuery) {
        val list = try {
            currentDir.listFiles()?.toList()?.sortedWith(
                compareByDescending<File> { it.isDirectory }.thenBy { it.name.lowercase() }
            ) ?: emptyList()
        } catch (_: Exception) {
            emptyList()
        }
        if (searchQuery.isBlank()) list
        else list.filter { it.name.contains(searchQuery, ignoreCase = true) }
    }

    val filteredAudio = remember(audioTracks, searchQuery) {
        if (searchQuery.isBlank()) audioTracks
        else audioTracks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.artist.contains(searchQuery, ignoreCase = true)
        }
    }

    val filteredVideos = remember(videos, searchQuery) {
        if (searchQuery.isBlank()) videos
        else videos.filter { it.title.contains(searchQuery, ignoreCase = true) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF0E1018), Color(0xFF151924))))
            .statusBarsPadding()
            .padding(12.dp)
            .testTag("file_manager_app_screen")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF1D202B),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.FolderOpen, contentDescription = null, tint = accentColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text("File Manager", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            Text("All phone music, audio, videos & files", color = Color.White.copy(alpha = 0.65f), fontSize = 11.sp)
                        }
                    }

                    Row {
                        IconButton(onClick = { reloadKey++ }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh", tint = Color.White)
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("file_manager_close_button")) {
                            Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                        }
                    }
                }
            }

            // Search bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search music, audio, videos, files...", color = Color.Gray, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = Color.Gray) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accentColor,
                    unfocusedBorderColor = Color.DarkGray,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0xFF212430),
                    unfocusedContainerColor = Color(0xFF212430)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            // Tabs: Music & Audio | Videos | Files
            val tabs = listOf(
                "Music (${audioTracks.size})",
                "Videos (${videos.size})",
                "Files"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                tabs.forEachIndexed { idx, label ->
                    val selected = selectedTab == idx
                    Surface(
                        onClick = { selectedTab = idx },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) accentColor else Color(0xFF242836),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("file_manager_tab_$idx")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }

            // Permission Banner for Music / Audio / Videos
            if (!hasPermission && selectedTab != 2) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFF252A3B),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Default.LibraryMusic, contentDescription = null, tint = accentColor, modifier = Modifier.size(40.dp))
                        Text(
                            text = "Allow Music, Audio & Video Access",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Grant access so the built-in File Manager can list and play all music, audio recordings, and videos on your phone.",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp
                        )
                        Button(
                            onClick = { permissionLauncher.launch(requiredMediaPermissions()) },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            modifier = Modifier.testTag("grant_media_permission_button")
                        ) {
                            Text("Grant Media Access")
                        }
                    }
                }
            } else {
                // Tab content
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    when (selectedTab) {
                        0 -> {
                            if (filteredAudio.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No music or audio files found on this device", color = Color.Gray, fontSize = 13.sp)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filteredAudio, key = { it.id }) { track ->
                                        val isCurrent = playbackState.currentTrack?.id == track.id
                                        Surface(
                                            onClick = {
                                                if (isCurrent) AudioPlayerController.togglePlayPause()
                                                else AudioPlayerController.playTrack(context, track, audioTracks)
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (isCurrent) accentColor.copy(alpha = 0.25f) else Color(0xFF1E222E),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(if (isCurrent) accentColor else Color(0xFF2D3244)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = if (isCurrent && playbackState.isPlaying) Icons.Default.Pause else Icons.Default.Audiotrack,
                                                        contentDescription = null,
                                                        tint = Color.White
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(track.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "${track.artist}  •  ${formatDuration(track.durationMs)}  •  ${formatSize(track.sizeBytes)}",
                                                        color = Color.White.copy(alpha = 0.65f),
                                                        fontSize = 11.sp,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        1 -> {
                            if (filteredVideos.isEmpty()) {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("No videos found on this device", color = Color.Gray, fontSize = 13.sp)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(filteredVideos, key = { it.id }) { video ->
                                        Surface(
                                            onClick = {
                                                try {
                                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                                        setDataAndType(video.uri, "video/*")
                                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                                    }
                                                    context.startActivity(intent)
                                                } catch (_: Exception) {
                                                    Toast.makeText(context, "No video player found", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = Color(0xFF1E222E),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .background(Color(0xFF392842)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.VideoLibrary, contentDescription = null, tint = Color(0xFFCE93D8))
                                                }
                                                Spacer(modifier = Modifier.width(12.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(video.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(
                                                        "${formatDuration(video.durationMs)}  •  ${formatSize(video.sizeBytes)}",
                                                        color = Color.White.copy(alpha = 0.65f),
                                                        fontSize = 11.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp)
                                ) {
                                    if (currentDir.parentFile != null) {
                                        IconButton(onClick = { currentDir.parentFile?.let { currentDir = it } }) {
                                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Up folder", tint = accentColor)
                                        }
                                    }
                                    Text(
                                        text = currentDir.absolutePath,
                                        color = Color.White.copy(alpha = 0.7f),
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                if (dirFiles.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Folder empty or restricted", color = Color.Gray, fontSize = 13.sp)
                                    }
                                } else {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        items(dirFiles, key = { it.absolutePath }) { file ->
                                            Surface(
                                                onClick = {
                                                    if (file.isDirectory) {
                                                        currentDir = file
                                                    } else {
                                                        val ext = file.extension.lowercase()
                                                        if (ext in listOf("mp3", "wav", "m4a", "ogg", "flac", "aac")) {
                                                            val track = AudioTrackItem(
                                                                id = file.absolutePath.hashCode().toLong(),
                                                                title = file.name,
                                                                artist = "Local Audio",
                                                                durationMs = 0L,
                                                                sizeBytes = file.length(),
                                                                uri = Uri.fromFile(file),
                                                                path = file.absolutePath
                                                            )
                                                            AudioPlayerController.playTrack(context, track)
                                                        } else {
                                                            Toast.makeText(context, file.name, Toast.LENGTH_SHORT).show()
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = Color(0xFF1E222E),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = if (file.isDirectory) Icons.Default.Folder else Icons.Default.InsertDriveFile,
                                                        contentDescription = null,
                                                        tint = if (file.isDirectory) Color(0xFFFFC107) else Color.LightGray
                                                    )
                                                    Spacer(modifier = Modifier.width(12.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(file.name, color = Color.White, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                        if (!file.isDirectory) {
                                                            Text(formatSize(file.length()), color = Color.Gray, fontSize = 10.sp)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Now Playing Mini Bar
            playbackState.currentTrack?.let { current ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accentColor.copy(alpha = 0.28f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Audiotrack, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(current.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(current.artist, color = Color.White.copy(alpha = 0.7f), fontSize = 10.sp, maxLines = 1)
                        }
                        IconButton(onClick = { AudioPlayerController.playPrevious(context) }) {
                            Icon(Icons.Default.SkipPrevious, contentDescription = "Previous", tint = Color.White)
                        }
                        IconButton(onClick = { AudioPlayerController.togglePlayPause() }) {
                            Icon(
                                if (playbackState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Play/Pause",
                                tint = Color.White
                            )
                        }
                        IconButton(onClick = { AudioPlayerController.playNext(context) }) {
                            Icon(Icons.Default.SkipNext, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}
