package com.example.minimart.ui.screens.common


import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "No internet connection. Check your network and try again."
    is HttpException -> "Server error (${code()}). Please try again later."
    is SerializationException -> "We couldn't read the server's response."
    else -> "Something went wrong. Please try again."
}