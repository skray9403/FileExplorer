package com.explorer.fileexplorer.core.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.DataObject
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.explorer.fileexplorer.core.designsystem.*
import com.explorer.fileexplorer.core.designsystem.R as DesignSystemR
import com.explorer.fileexplorer.core.model.FileItem

@Composable
fun FileIcon(
    item: FileItem,
    modifier: Modifier = Modifier,
) {
    val (icon, _) = getFileIconAndColor(item)
    val scheme = MaterialTheme.colorScheme
    val (containerColor, contentColor) = when {
        item.isDirectory -> scheme.surfaceContainerHigh to scheme.onSurfaceVariant
        item.isImage || item.isVideo || item.isAudio -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        item.mimeType.contains("pdf") -> scheme.errorContainer.copy(alpha = 0.7f) to scheme.onErrorContainer
        item.isText || item.mimeType.contains("document") -> scheme.secondaryContainer to scheme.onSecondaryContainer
        item.isArchive || item.isApk -> scheme.primaryContainer.copy(alpha = 0.75f) to scheme.onPrimaryContainer
        item.isSymlink -> scheme.tertiaryContainer to scheme.onTertiaryContainer
        else -> scheme.surfaceContainerHighest to scheme.onSurfaceVariant
    }
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = containerColor,
        modifier = modifier.size(38.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = stringResource(
                    if (item.isDirectory) DesignSystemR.string.folder_icon_description
                    else DesignSystemR.string.file_icon_description,
                    item.extension.ifBlank { item.mimeType },
                ),
                tint = contentColor,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

fun getFileIconAndColor(item: FileItem): Pair<ImageVector, Color> {
    return when {
        item.isDirectory -> Icons.Filled.Folder to ColorFolder
        item.isSymlink -> Icons.Filled.Link to AccentPurple
        item.isApk -> Icons.Filled.Android to ColorApk
        item.isImage -> Icons.Filled.Image to ColorImage
        item.isVideo -> Icons.Filled.VideoFile to ColorVideo
        item.isAudio -> Icons.Filled.AudioFile to ColorAudio
        item.isArchive -> Icons.Filled.FolderZip to ColorArchive
        item.isText -> Icons.Filled.Description to ColorCode
        item.mimeType.contains("pdf") -> Icons.Filled.PictureAsPdf to AccentRed
        item.mimeType.contains("spreadsheet") || item.extension in setOf("xlsx", "xls", "csv") ->
            Icons.Filled.TableChart to AccentGreen
        item.mimeType.contains("presentation") || item.extension in setOf("pptx", "ppt") ->
            Icons.Filled.Slideshow to AccentOrange
        item.mimeType.contains("document") || item.extension in setOf("docx", "doc") ->
            Icons.AutoMirrored.Filled.Article to ColorDocument
        item.extension in setOf("db", "sqlite", "sqlite3") -> Icons.Filled.Storage to AccentPurple
        item.extension in setOf("json", "xml", "yaml", "yml", "toml") ->
            Icons.Filled.DataObject to ColorCode
        else -> Icons.AutoMirrored.Filled.InsertDriveFile to ColorDefault
    }
}
