package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Dvr
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.model.PortalEntity
import com.example.data.model.PortalType
import kotlin.random.Random

@Composable
fun PortalsScreen(
    portals: List<PortalEntity>,
    activePortal: PortalEntity?,
    onSwitchPortal: (Long) -> Unit,
    onAddPortal: (name: String, url: String, type: PortalType, mac: String, m3uContent: String?) -> Unit,
    onDeletePortal: (Long) -> Unit,
    onSyncPortal: ((Long) -> Unit)? = null
) {
    var showAddDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Gestion des Portails STB & Playlists",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Portails Stalker (MAG/MAC) & Playlists M3U",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = { showAddDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier.testTag("add_portal_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Ajouter",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Nouveau Portail")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(portals, key = { it.id }) { portal ->
                val isActive = activePortal?.id == portal.id
                PortalCard(
                    portal = portal,
                    isActive = isActive,
                    onSelect = { onSwitchPortal(portal.id) },
                    onDelete = { onDeletePortal(portal.id) },
                    onSync = { onSyncPortal?.invoke(portal.id) }
                )
            }
        }
    }

    if (showAddDialog) {
        AddPortalDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, url, type, mac, m3uText ->
                onAddPortal(name, url, type, mac, m3uText)
                showAddDialog = false
            }
        )
    }
}

@Composable
fun PortalCard(
    portal: PortalEntity,
    isActive: Boolean,
    onSelect: () -> Unit,
    onDelete: () -> Unit,
    onSync: (() -> Unit)? = null
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onSelect)
            .testTag("portal_card_${portal.id}"),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (portal.type == PortalType.STALKER) Icons.Default.Dvr else Icons.Default.PlaylistPlay,
                        contentDescription = portal.type.name,
                        tint = if (isActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = portal.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (isActive) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "Actif",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = portal.url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (portal.type == PortalType.STALKER) {
                        Text(
                            text = "MAC: ${portal.macAddress}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onSync != null) {
                    IconButton(
                        onClick = onSync,
                        modifier = Modifier.testTag("sync_portal_${portal.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Recharger Chaînes & VOD",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("delete_portal_${portal.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Supprimer",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun AddPortalDialog(
    onDismiss: () -> Unit,
    onConfirm: (name: String, url: String, type: PortalType, mac: String, m3uContent: String?) -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) } // 0 = Stalker, 1 = M3U
    var name by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var macAddress by remember { mutableStateOf(generateRandomMac()) }
    var m3uContent by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp)),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = "Ajouter un Portail IPTV",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text("Stalker Portal (MAG)") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text("Playlist M3U") }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom du Portail") },
                    placeholder = { Text("Mon Portail IPTV 1") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("portal_name_input"),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (selectedTab == 0) {
                    // Stalker Form
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("URL du Portail Stalker") },
                        placeholder = { Text("http://portal.example.com/c/") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("portal_url_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = macAddress,
                            onValueChange = { macAddress = it },
                            label = { Text("Adresse MAC STB") },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("portal_mac_input"),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = { macAddress = generateRandomMac() },
                            modifier = Modifier.testTag("generate_mac_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Générer MAC",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    // M3U Form
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text("URL M3U / M3U8 (Optionnel)") },
                        placeholder = { Text("https://example.com/playlist.m3u") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("m3u_url_input"),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = m3uContent,
                        onValueChange = { m3uContent = it },
                        label = { Text("Ou collez le contenu M3U brut") },
                        placeholder = { Text("#EXTM3U\n#EXTINF:-1,Chaîne 1\nhttp://...") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .testTag("m3u_content_input")
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        )
                    ) {
                        Text("Annuler")
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val type = if (selectedTab == 0) PortalType.STALKER else PortalType.M3U
                                onConfirm(name, url, type, macAddress, m3uContent.ifBlank { null })
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.testTag("confirm_add_portal")
                    ) {
                        Text("Enregistrer")
                    }
                }
            }
        }
    }
}

fun generateRandomMac(): String {
    val hex = "0123456789ABCDEF"
    val sb = StringBuilder("00:1A:79:")
    for (i in 0..2) {
        sb.append(hex[Random.nextInt(16)])
        sb.append(hex[Random.nextInt(16)])
        if (i < 2) sb.append(":")
    }
    return sb.toString()
}
