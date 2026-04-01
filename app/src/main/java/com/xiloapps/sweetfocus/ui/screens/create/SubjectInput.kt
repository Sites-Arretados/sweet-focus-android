package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.SoftPurple

@Composable
fun SubjectInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = {
            Text(
                text = stringResource(R.string.subject_placeholder),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color(0xFFB8A5CC),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            )
        },
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .border(1.5.dp, Color(0xFFE0D6EC), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = SoftPurple
        ),
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Edit,
                contentDescription = null,
                tint = Color(0xFFB8A5CC),
                modifier = Modifier.size(18.dp)
            )
        },
        singleLine = true
    )
}
