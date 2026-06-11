package com.biolagoon.monitor.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.navigation.Destination
import com.biolagoon.monitor.ui.theme.*

private data class NavItem(
    val destination: Destination,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navItems = listOf(
    NavItem(Destination.Map,      "Mapa",      Icons.Filled.Map,        Icons.Outlined.Map),
    NavItem(Destination.Chat,     "Chat",      Icons.Filled.ChatBubble, Icons.Outlined.ChatBubble),
    NavItem(Destination.AddBuoy,  "Agregar",   Icons.Filled.AddCircle,  Icons.Outlined.AddCircle),
    NavItem(Destination.MyBuoys,  "Mis Boyas", Icons.Filled.Favorite,   Icons.Outlined.FavoriteBorder),
)

@Composable
fun BioBottomBar(
    currentDestination: Destination,
    onNavigate: (Destination) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .background(Color.Transparent)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier        = Modifier.fillMaxWidth(),
            shape           = RoundedCornerShape(40.dp),
            color           = Primary.copy(alpha = 0.95f),
            tonalElevation  = 0.dp,
            shadowElevation = 0.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                navItems.forEach { item ->
                    NavPill(
                        icon     = if (currentDestination == item.destination) item.selectedIcon else item.unselectedIcon,
                        label    = item.label,
                        selected = currentDestination == item.destination,
                        onClick  = { onNavigate(item.destination) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NavPill(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val bgColor by animateColorAsState(
        targetValue    = if (selected) SecondaryFixed else Color.Transparent,
        animationSpec  = tween(durationMillis = 280),
        label          = "nav_bg"
    )
    val iconColor by animateColorAsState(
        targetValue    = if (selected) OnSecondaryFixed else OnPrimary.copy(alpha = 0.65f),
        animationSpec  = tween(durationMillis = 280),
        label          = "nav_icon"
    )

    Surface(
        onClick  = onClick,
        shape    = RoundedCornerShape(32.dp),
        color    = bgColor,
        modifier = Modifier.clip(RoundedCornerShape(32.dp))
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (selected) 16.dp else 14.dp,
                vertical   = 10.dp
            ),
            verticalAlignment     = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector        = icon,
                contentDescription = label,
                tint               = iconColor,
                modifier           = Modifier.size(22.dp)
            )
            AnimatedVisibility(
                visible = selected,
                enter   = expandHorizontally(spring(stiffness = 400f)) + fadeIn(tween(200)),
                exit    = shrinkHorizontally(spring(stiffness = 400f)) + fadeOut(tween(150))
            ) {
                Text(
                    text  = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSecondaryFixed
                )
            }
        }
    }
}
