package com.example.studyfolder.navigation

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.studyfolder.ui.theme.Ink
import com.example.studyfolder.ui.theme.Lime
import com.example.studyfolder.ui.theme.White

/** Empat tab di bar navigasi. Tombol kamera di tengah bukan tab. */
enum class BottomTab(val label: String, val icon: ImageVector) {
    Home("Beranda", Icons.Rounded.Home),
    Folder("Folder", Icons.Rounded.Folder),
    Notes("Catatan", Icons.Rounded.Description),
    Progress("Progres", Icons.Rounded.LocalFireDepartment),
}

/** Bar navigasi pil gelap, 5 item, tombol kamera menonjol di tengah. */
@Composable
fun BottomNavBar(
    selectedTab: BottomTab,
    onTabClick: (BottomTab) -> Unit,
    onCameraClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(96.dp)
            .padding(horizontal = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
                .fillMaxWidth()
                .height(64.dp)
                .clip(RoundedCornerShape(32.dp))
                .background(Ink)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            NavIcon(BottomTab.Home, selectedTab, onTabClick)
            NavIcon(BottomTab.Folder, selectedTab, onTabClick)
            Spacer(Modifier.width(68.dp)) // tempat tombol kamera
            NavIcon(BottomTab.Notes, selectedTab, onTabClick)
            NavIcon(BottomTab.Progress, selectedTab, onTabClick)
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .size(68.dp)
                .clip(CircleShape)
                .background(Lime)
                .border(4.dp, Ink, CircleShape)
                .clickable { onCameraClick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PhotoCamera, contentDescription = "Foto", tint = Ink)
        }
    }
}

@Composable
private fun NavIcon(tab: BottomTab, selectedTab: BottomTab, onTabClick: (BottomTab) -> Unit) {
    val selected = tab == selectedTab
    Column(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable { onTabClick(tab) },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = tab.icon,
            contentDescription = tab.label,
            tint = if (selected) Lime else White.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .size(5.dp)
                .clip(CircleShape)
                .background(if (selected) Lime else Color.Transparent),
        )
    }
}
