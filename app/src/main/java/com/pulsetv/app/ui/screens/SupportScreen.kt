package com.pulsetv.app.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pulsetv.app.R

/** USDT deposit address (Ethereum / ERC20). Verified against the QR code in donate_binance.png. */
const val DONATE_USDT_ERC20 = "0xe2fc94839f52c54021aebc3234c17cf6daa03bb0"

@Composable
fun SupportScreen(onBack: () -> Unit) {
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            Text("Support Pulse TV", style = MaterialTheme.typography.titleLarge)
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.VolunteerActivism, null, tint = Color(0xFFFF5C8A), modifier = Modifier.padding(top = 8.dp))
            Spacer(Modifier.height(8.dp))
            Text(
                "Pulse TV is free with no ads. If you enjoy it, a small donation helps keep it improving. Thank you! 💜",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(16.dp))
            Image(
                painterResource(R.drawable.donate_binance),
                contentDescription = "USDT deposit QR code",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Color.White),
            )
            Spacer(Modifier.height(16.dp))
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("USDT · Ethereum (ERC20)", style = MaterialTheme.typography.titleMedium)
                    Text(DONATE_USDT_ERC20, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
                    Button(onClick = {
                        clipboard.setText(AnnotatedString(DONATE_USDT_ERC20))
                        Toast.makeText(context, "Address copied", Toast.LENGTH_SHORT).show()
                    }) {
                        Icon(Icons.Filled.ContentCopy, null)
                        Spacer(Modifier.padding(start = 6.dp))
                        Text("Copy address")
                    }
                }
            }
            Row(Modifier.padding(vertical = 16.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Filled.WarningAmber, null, tint = Color(0xFFFFB86B))
                Spacer(Modifier.padding(start = 8.dp))
                Text(
                    "Send only USDT on the Ethereum (ERC20) network to this address. Other coins or networks may be lost. Don't send NFTs.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
