package com.mixcraft.app

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.weight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mixcraft.app.theme.MixCraftColors

@Composable
fun MixCraftApp() {
    var destination by rememberSaveable { mutableStateOf(AppDestination.CONNECT) }
    var selectedChannelId by rememberSaveable { mutableStateOf(ConsolePreviewData.selectedChannelId) }

    Scaffold(
        containerColor = MixCraftColors.Canvas,
        bottomBar = {
            if (destination != AppDestination.CONNECT) {
                MixCraftNavigationBar(
                    destination = destination,
                    onDestinationSelected = { destination = it }
                )
            }
        }
    ) { contentPadding ->
        when (destination) {
            AppDestination.CONNECT -> ConnectionScreen(
                modifier = Modifier.padding(contentPadding),
                onOpenPreview = { destination = AppDestination.CONSOLE }
            )
            AppDestination.CONSOLE -> ConsoleScreen(
                modifier = Modifier.padding(contentPadding),
                selectedChannelId = selectedChannelId,
                onSelectChannel = {
                    selectedChannelId = it
                    destination = AppDestination.CHANNEL_DETAIL
                }
            )
            AppDestination.CHANNEL_DETAIL -> ChannelInspectorScreen(
                modifier = Modifier.padding(contentPadding),
                channel = ConsolePreviewData.channelById(selectedChannelId),
                onBack = { destination = AppDestination.CONSOLE }
            )
            AppDestination.ANALYZER -> FeaturePlaceholder(
                modifier = Modifier.padding(contentPadding),
                title = "Analyzer",
                detail = "Audio capture and analysis are not included in this Android foundation build."
            )
            AppDestination.STUDIO -> FeaturePlaceholder(
                modifier = Modifier.padding(contentPadding),
                title = "Studio",
                detail = "Shows, snapshots and DSP workspace are not included in this foundation build."
            )
            AppDestination.MORE -> FeaturePlaceholder(
                modifier = Modifier.padding(contentPadding),
                title = "More",
                detail = "Mixer settings, audio devices and local-data tools will be added in later work packages."
            )
        }
    }
}

@Composable
private fun ConnectionScreen(
    modifier: Modifier = Modifier,
    onOpenPreview: () -> Unit
) {
    var host by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MixCraftColors.Canvas)
            .verticalScroll(rememberScrollState())
    ) {
        ConsoleHeader(
            title = "Connect mixer",
            subtitle = "Local-first · no cloud sign-in required",
            showDemoStatus = false
        )
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 17.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Connect to your Soundcraft Ui",
                color = MixCraftColors.TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Connect on the same local network as the mixer.",
                color = MixCraftColors.TextSecondary,
                fontSize = 12.sp
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MixCraftColors.Surface),
                border = BorderStroke(1.dp, MixCraftColors.Divider),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("NETWORK DISCOVERY", color = MixCraftColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Automatic discovery is not enabled in this foundation build.",
                        color = MixCraftColors.TextSecondary,
                        fontSize = 11.sp
                    )
                    Text("No network scan is performed.", color = MixCraftColors.TextSecondary, fontSize = 10.sp)
                }
            }
            Text(
                text = "OR CONNECT MANUALLY",
                color = MixCraftColors.TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedTextField(
                value = host,
                onValueChange = { host = it },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                label = { Text("Mixer IP address") },
                placeholder = { Text("Example: 192.168.1.1") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MixCraftColors.Raised,
                    unfocusedContainerColor = MixCraftColors.Raised,
                    disabledContainerColor = MixCraftColors.Raised
                )
            )
            Button(
                onClick = {},
                enabled = false,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                colors = ButtonDefaults.buttonColors(
                    disabledContainerColor = MixCraftColors.Raised,
                    disabledContentColor = MixCraftColors.TextSecondary
                )
            ) {
                Text("CONNECT TO MIXER")
            }
            Text(
                text = "Hardware networking and mixer identity checks are not implemented yet. The Connect action is intentionally disabled.",
                color = MixCraftColors.TextSecondary,
                fontSize = 11.sp
            )
            OutlinedButton(
                onClick = onOpenPreview,
                modifier = Modifier.fillMaxWidth().height(48.dp),
                border = BorderStroke(1.dp, MixCraftColors.Amber)
            ) {
                Text("OPEN CONSOLE LAYOUT PREVIEW", color = MixCraftColors.Amber)
            }
        }
    }
}

@Composable
private fun ConsoleScreen(
    modifier: Modifier = Modifier,
    selectedChannelId: String,
    onSelectChannel: (String) -> Unit
) {
    Column(modifier = modifier.fillMaxSize().background(MixCraftColors.Canvas)) {
        ConsoleHeader(title = "Console", subtitle = "Ui12 · local control")
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
                .background(MixCraftColors.Raised, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("MAIN LR / FOH MIX", color = MixCraftColors.Amber, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Surface(
                color = MixCraftColors.Surface,
                border = BorderStroke(1.dp, MixCraftColors.Divider),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    "SENDS",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = MixCraftColors.TextSecondary,
                    fontSize = 9.sp
                )
            }
        }
        Text(
            "INPUTS 01–04",
            modifier = Modifier.padding(start = 14.dp, top = 3.dp, bottom = 8.dp),
            color = MixCraftColors.TextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
        Row(
            modifier = Modifier.fillMaxWidth()
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ConsolePreviewData.channels.forEach { channel ->
                ChannelStrip(
                    channel = channel,
                    selected = channel.id == selectedChannelId,
                    onSelect = { onSelectChannel(channel.id) }
                )
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            colors = CardDefaults.cardColors(containerColor = MixCraftColors.Surface),
            border = BorderStroke(1.dp, MixCraftColors.Divider),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(Modifier.padding(13.dp)) {
                Text("MAIN LR", color = MixCraftColors.TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Master controls appear when a verified mixer session is available.",
                    color = MixCraftColors.TextSecondary,
                    fontSize = 10.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
        Text(
            "LAYOUT PREVIEW · METERS NOT CONNECTED",
            modifier = Modifier.padding(start = 14.dp, bottom = 8.dp),
            color = MixCraftColors.TextSecondary,
            fontSize = 9.sp
        )
    }
}

@Composable
private fun ChannelStrip(
    channel: ConsoleChannel,
    selected: Boolean,
    onSelect: () -> Unit
) {
    Surface(
        modifier = Modifier.width(88.dp).fillMaxHeight(),
        color = if (selected) MixCraftColors.Raised else MixCraftColors.Surface,
        border = BorderStroke(1.dp, if (selected) MixCraftColors.Amber else MixCraftColors.Divider),
        shape = RoundedCornerShape(7.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(5.dp)) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .clickable(onClick = onSelect)
                    .semantics { contentDescription = "Open channel ${channel.name} details" }
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    channel.name,
                    color = if (selected) MixCraftColors.Amber else MixCraftColors.TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(channel.kind, color = MixCraftColors.TextSecondary, fontSize = 8.sp)
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth().weight(1f)) {
                Box(
                    modifier = Modifier.align(Alignment.CenterStart)
                        .padding(top = 28.dp, bottom = 26.dp)
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(MixCraftColors.MeterTrack, RoundedCornerShape(3.dp))
                )
                Box(
                    modifier = Modifier.align(Alignment.CenterEnd)
                        .padding(top = 28.dp, bottom = 26.dp)
                        .width(6.dp)
                        .fillMaxHeight()
                        .background(MixCraftColors.Raised, RoundedCornerShape(3.dp))
                )
                Box(
                    modifier = Modifier.align(Alignment.CenterEnd)
                        .offset(x = (-2).dp, y = 36.dp)
                        .width(24.dp)
                        .height(14.dp)
                        .background(MixCraftColors.TextSecondary, RoundedCornerShape(4.dp))
                )
                Text("NO LIVE", modifier = Modifier.align(Alignment.BottomStart), color = MixCraftColors.TextSecondary, fontSize = 6.sp)
                Text("— dB", modifier = Modifier.align(Alignment.BottomEnd), color = MixCraftColors.TextPrimary, fontSize = 8.sp)
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(48.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DisabledControl("MUTE", Modifier.weight(1f))
                DisabledControl("SOLO", Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun DisabledControl(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.heightIn(min = 48.dp),
        color = MixCraftColors.Raised,
        border = BorderStroke(1.dp, MixCraftColors.Divider),
        shape = RoundedCornerShape(4.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(label, color = MixCraftColors.TextSecondary, fontSize = 7.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ChannelInspectorScreen(
    modifier: Modifier = Modifier,
    channel: ConsoleChannel?,
    onBack: () -> Unit
) {
    Column(
        modifier = modifier.fillMaxSize().background(MixCraftColors.Canvas)
            .verticalScroll(rememberScrollState())
    ) {
        ConsoleHeader(title = "Channel detail", subtitle = "Mixer state not connected")
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                channel?.let { "${it.name} · INPUT" } ?: "No channel selected",
                color = MixCraftColors.TextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "PREAMP · EQ · DYNAMICS · SENDS · ROUTING",
                color = MixCraftColors.Amber,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MixCraftColors.Surface),
                border = BorderStroke(1.dp, MixCraftColors.Divider)
            ) {
                Column(Modifier.fillMaxWidth().padding(16.dp)) {
                    Text("CHANNEL PROCESSING", color = MixCraftColors.TextPrimary, fontWeight = FontWeight.SemiBold)
                    Text(
                        "No mixer state loaded. Processing parameters and EQ curves remain unavailable until actual mixer feedback is connected.",
                        modifier = Modifier.padding(top = 10.dp),
                        color = MixCraftColors.TextSecondary,
                        fontSize = 12.sp
                    )
                    Text("NO EQ DATA LOADED", modifier = Modifier.padding(top = 24.dp), color = MixCraftColors.TextSecondary, fontSize = 10.sp)
                }
            }
            listOf("PREAMP", "EQ", "DYNAMICS", "SENDS", "ROUTING").forEach { section ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MixCraftColors.Raised),
                    border = BorderStroke(1.dp, MixCraftColors.Divider)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(section, color = MixCraftColors.TextPrimary, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.weight(1f))
                        Text("UNAVAILABLE", color = MixCraftColors.TextSecondary, fontSize = 8.sp)
                    }
                }
            }
            OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Text("BACK TO CONSOLE", color = MixCraftColors.Amber)
            }
        }
    }
}

@Composable
private fun FeaturePlaceholder(
    modifier: Modifier = Modifier,
    title: String,
    detail: String
) {
    Column(modifier.fillMaxSize().background(MixCraftColors.Canvas)) {
        ConsoleHeader(title = title, subtitle = "MixCraft foundation")
        Column(Modifier.fillMaxWidth().padding(20.dp)) {
            Text(title.uppercase(), color = MixCraftColors.Amber, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text(detail, modifier = Modifier.padding(top = 12.dp), color = MixCraftColors.TextSecondary, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ConsoleHeader(
    title: String,
    subtitle: String,
    showDemoStatus: Boolean = true
) {
    Row(
        modifier = Modifier.fillMaxWidth().height(58.dp)
            .background(MixCraftColors.Surface)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("MIXCRAFT", color = MixCraftColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(24.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = MixCraftColors.TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = MixCraftColors.TextSecondary, fontSize = 9.sp, maxLines = 1)
        }
        if (showDemoStatus) {
            Text(
                "DEMO · NO MIXER",
                color = MixCraftColors.TextSecondary,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun MixCraftNavigationBar(
    destination: AppDestination,
    onDestinationSelected: (AppDestination) -> Unit
) {
    NavigationBar(containerColor = MixCraftColors.Surface) {
        val items = listOf(
            AppDestination.CONSOLE to "CONSOLE",
            AppDestination.ANALYZER to "ANALYZER",
            AppDestination.STUDIO to "STUDIO",
            AppDestination.MORE to "MORE"
        )
        items.forEach { (item, label) ->
            NavigationBarItem(
                selected = destination == item || (destination == AppDestination.CHANNEL_DETAIL && item == AppDestination.CONSOLE),
                onClick = { onDestinationSelected(item) },
                icon = {},
                label = { Text(label, fontSize = 9.sp) },
                alwaysShowLabel = true
            )
        }
    }
}
