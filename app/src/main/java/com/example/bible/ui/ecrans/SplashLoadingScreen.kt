package com.example.bible.ui.ecrans

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bible.ui.theme.DeepGreen
import com.example.bible.ui.theme.SoftGold

@Composable
fun SplashLoadingScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepGreen),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(SoftGold.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Bible",
                    tint = SoftGold,
                    modifier = Modifier.size(42.dp),
                )
            }

            Text(
                text = "La Sainte Bible",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = SoftGold,
            )

            Text(
                text = "Traduction Louis Segond",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f),
            )

            Spacer(modifier = Modifier.height(24.dp))

            CircularProgressIndicator(
                color = SoftGold,
                modifier = Modifier.size(38.dp),
                strokeWidth = 3.5.dp,
            )

            Text(
                text = "Préparation de votre bibliothèque...",
                style = MaterialTheme.typography.bodySmall,
                color = SoftGold.copy(alpha = 0.9f),
                fontSize = 13.sp,
            )
        }
    }
}
