package com.example.minimart.ui.screens.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@Composable
fun LoadingState(modifier: Modifier = Modifier){
    Box(modifier.fillMaxSize(),
        contentAlignment = Alignment.Center){

        CircularProgressIndicator()

    }
}

@Composable
fun MessageState(
    message : String,
    modifier: Modifier = Modifier,
    onRetry : (() -> Unit)? = null
){

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(message,textAlign = TextAlign.Center)

        if(onRetry != null){
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = onRetry
            ) {
                Text("Retry")
            }
        }
    }

}