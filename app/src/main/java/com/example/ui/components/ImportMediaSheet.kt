package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.CarbonSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.GunmetalGrey
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverGrey
import com.example.ui.theme.SlatePanel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportMediaSheet(
    onDismiss: () -> Unit,
    onPickGallery: () -> Unit,
    onPickFiles: () -> Unit,
    onPickFolder: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CarbonSurface,
        contentColor = PureWhite,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .testTag("import_media_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "IMPORT TO FLIK VAULT",
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite,
                )
                TelemetryChip(text = "ZERO-PERM SAF", highlighted = true)
            }

            Text(
                text = "Choose a source to bring photos and videos into your FLIK carousel.",
                style = MaterialTheme.typography.bodyMedium,
                color = SilverGrey,
            )

            ImportOptionCard(
                icon = Icons.Filled.PhotoLibrary,
                title = "Media Gallery",
                subtitle = "Select photos and videos from your device library",
                badge = "PICKER",
                contentDescription = stringResource(R.string.cd_import_gallery),
                onClick = onPickGallery,
                modifier = Modifier.testTag("import_option_gallery"),
            )

            ImportOptionCard(
                icon = Icons.Filled.InsertDriveFile,
                title = "Import Files",
                subtitle = "Browse and select image or video files from device storage",
                badge = "FILES",
                contentDescription = stringResource(R.string.cd_import_files),
                onClick = onPickFiles,
                modifier = Modifier.testTag("import_option_files"),
            )

            ImportOptionCard(
                icon = Icons.Filled.FolderOpen,
                title = "Import Folder",
                subtitle = "Scan a folder and subfolders for all photos and videos",
                badge = "FOLDER",
                contentDescription = stringResource(R.string.cd_import_folder),
                onClick = onPickFolder,
                modifier = Modifier.testTag("import_option_folder"),
            )

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun ImportOptionCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(14.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(shape)
            .background(SlatePanel)
            .border(1.dp, GunmetalGrey, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(PitchBlack)
                .border(1.dp, ElectricCyan.copy(alpha = 0.65f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = ElectricCyan,
                modifier = Modifier.size(22.dp),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureWhite,
                )
                TelemetryChip(text = badge, highlighted = true)
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SilverGrey,
            )
        }

        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = SilverGrey,
            modifier = Modifier.size(20.dp),
        )
    }
}
