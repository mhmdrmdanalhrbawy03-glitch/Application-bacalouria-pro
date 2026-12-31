package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber600
import com.example.ui.theme.Sapphire900

private const val DEVELOPER_WHATSAPP_LOCAL = "01500492203"
private const val DEVELOPER_WHATSAPP_INTL = "201500492203"
private const val DEVELOPER_CREDIT_TEXT = "powerd by :- mohamed Ramadan alherbawy"

/**
 * Opens a direct WhatsApp chat with the developer (01500492203 -> +201500492203)
 * with graceful fallback if WhatsApp is not installed.
 */
fun openDeveloperWhatsApp(context: Context, onFeedback: ((String) -> Unit)? = null) {
    val msg = Uri.encode("السلام عليكم أستاذ محمد، أتواصل معك بخصوص تطبيق نور القرآن.")
    val waUri = Uri.parse("https://wa.me/$DEVELOPER_WHATSAPP_INTL?text=$msg")
    val waIntent = Intent(Intent.ACTION_VIEW, waUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching {
        context.startActivity(waIntent)
    }.onFailure {
        val text = "رقم واتساب المطور: $DEVELOPER_WHATSAPP_LOCAL"
        if (onFeedback != null) {
            onFeedback(text)
        } else {
            Toast.makeText(context, text, Toast.LENGTH_LONG).show()
        }
    }
}

/**
 * Branded clickable developer credit footer placed at the bottom of main screens.
 * Tapping opens WhatsApp chat with 01500492203.
 */
@Composable
fun PoweredByWhatsAppFooter(
    modifier: Modifier = Modifier,
    onFeedback: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val whatsAppGreen = Color(0xFF1E9E56)

    Surface(
        onClick = { openDeveloperWhatsApp(context, onFeedback) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 860.dp)
            .heightIn(min = 56.dp)
            .testTag("powered_by_whatsapp_footer")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(whatsAppGreen.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Chat,
                    contentDescription = "تواصل عبر واتساب",
                    tint = whatsAppGreen,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = DEVELOPER_CREDIT_TEXT,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Start
                )
                Text(
                    text = "اضغط للتواصل عبر واتساب • $DEVELOPER_WHATSAPP_LOCAL",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = whatsAppGreen.copy(alpha = 0.14f),
                border = BorderStroke(0.8.dp, whatsAppGreen.copy(alpha = 0.45f))
            ) {
                Text(
                    text = "واتساب",
                    color = whatsAppGreen,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                )
            }
        }
    }
}
