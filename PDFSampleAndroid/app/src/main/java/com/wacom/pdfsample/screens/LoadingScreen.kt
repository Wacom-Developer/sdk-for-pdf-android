package com.wacom.pdfsample.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.room.util.copy
import com.wacom.pdfsample.R

class LoadingScreen {

    companion object {
        @Composable
        fun LoadingOverlay(
            isVisible: Boolean,
            message: String = stringResource(R.string.loading)
        ) {
            if (!isVisible) return

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .zIndex(1f)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                awaitPointerEvent()
                            }
                        }
                    }
            ) {
                Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(color = Color.White)

                    TitleText(
                        text = message,
                        color = Color.White,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }

        @Composable
        fun TitleText(
            text: String,
            modifier: Modifier = Modifier,
            style: TextStyle = MaterialTheme.typography.titleLarge,
            color: Color = Color.Unspecified,
            textAlign: TextAlign? = null,
            fontSize: TextUnit = TextUnit.Unspecified,
            maxLines: Int = 1,
            overflow: TextOverflow = TextOverflow.Ellipsis
        ) {
            Text(
                text = text,
                modifier = modifier,
                style = style.copy(fontSize = if (fontSize != TextUnit.Unspecified) fontSize else style.fontSize),
                color = color,
                textAlign = textAlign,
                maxLines = maxLines,
                overflow = overflow
            )
        }
    }
}