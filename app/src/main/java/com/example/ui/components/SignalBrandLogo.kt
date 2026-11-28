package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.SignalOrange
import com.example.ui.theme.SignalOrangeBorder
import com.example.ui.theme.SignalOrangeContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

/**
 * Renders the standalone S-and-signal symbol.
 */
@Composable
fun SignalSymbol(
    size: Dp = 64.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.22f))
            .background(Color(0xFF141618))
            .border(1.dp, SignalOrangeBorder, RoundedCornerShape(size * 0.22f)),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_signal_s_symbol),
            contentDescription = "Signal S Icon",
            modifier = Modifier.size(size * 0.82f)
        )
    }
}

/**
 * Complete logo for Splash Screen and Onboarding:
 * Combines the S-and-signal symbol with the complete wordmark and Earshot audio/radar indicator.
 */
@Composable
fun SignalCompleteLogo(
    symbolSize: Dp = 72.dp,
    showSubtext: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
    ) {
        // Complete emblem with radiating signal aura
        Box(
            contentAlignment = Alignment.Center
        ) {
            // Subtle ambient warm orange halo
            Box(
                modifier = Modifier
                    .size(symbolSize + 24.dp)
                    .clip(CircleShape)
                    .background(SignalOrangeContainer)
            )

            SignalSymbol(size = symbolSize)
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Complete Wordmark with Earshot Orange accent
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "SIGNAL",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = TextPrimary,
                letterSpacing = (-0.5).sp
            )
            Text(
                text = "BRIEF",
                fontSize = 32.sp,
                fontWeight = FontWeight.Black,
                color = SignalOrange,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(SignalOrange)
            )
        }

        if (showSubtext) {
            Spacer(modifier = Modifier.height(8.dp))

            // Tech metadata badge in Earshot monospace style
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF16181B))
                    .border(1.dp, Color(0xFF26292D), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = "AI INTELLIGENCE RADAR // 44.1 kHz",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextMuted,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
