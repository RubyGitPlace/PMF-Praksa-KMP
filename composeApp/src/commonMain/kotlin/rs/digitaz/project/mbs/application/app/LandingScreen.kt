package rs.digitaz.project.mbs.application.app

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun LandingScreen(
    onNavigateToLogin: () -> Unit = {}
) {
    MaterialTheme {
        Column(modifier = Modifier) {
            Text(
                text = "Book Recaps Photo goes here",
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(
            modifier = Modifier
                .background(MaterialTheme.colorScheme.primaryContainer)
                .safeContentPadding()
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Welcome to your",
                    style = MaterialTheme.typography.headlineLarge,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier,
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Book Recaps",
                    style = MaterialTheme.typography.headlineLarge,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Button(
                onClick = onNavigateToLogin,
                shape = MaterialTheme.shapes.extraLarge,
                modifier = Modifier.padding(10.dp).size(160.dp, 50.dp),
                elevation = ButtonDefaults.buttonElevation()
            ) {
                Text("Lets begin")
            }
        }
    }
}

@Preview
@Composable
private fun LandingScreenPreview() {
    LandingScreen()
}

