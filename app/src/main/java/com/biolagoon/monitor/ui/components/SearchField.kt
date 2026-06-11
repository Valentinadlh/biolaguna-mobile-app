package com.biolagoon.monitor.ui.components

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.biolagoon.monitor.ui.theme.OnSurfaceVariant
import com.biolagoon.monitor.ui.theme.SurfaceContainerLowest

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    containerColor: Color   = SurfaceContainerLowest,
    contentColor: Color     = OnSurfaceVariant,
    placeholderColor: Color = OnSurfaceVariant.copy(alpha = 0.6f)
) {
    TextField(
        value         = value,
        onValueChange = onValueChange,
        placeholder   = {
            Text(
                text  = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = placeholderColor
            )
        },
        leadingIcon = {
            Icon(
                imageVector        = Icons.Outlined.Search,
                contentDescription = null,
                tint               = contentColor.copy(alpha = 0.7f)
            )
        },
        singleLine = true,
        shape      = RoundedCornerShape(40.dp),
        colors     = TextFieldDefaults.colors(
            focusedContainerColor      = containerColor,
            unfocusedContainerColor    = containerColor,
            focusedIndicatorColor      = Color.Transparent,
            unfocusedIndicatorColor    = Color.Transparent,
            disabledIndicatorColor     = Color.Transparent,
            focusedTextColor           = contentColor,
            unfocusedTextColor         = contentColor,
            cursorColor                = contentColor,
            focusedLeadingIconColor    = contentColor.copy(alpha = 0.7f),
            unfocusedLeadingIconColor  = contentColor.copy(alpha = 0.7f),
        ),
        modifier = modifier
    )
}
