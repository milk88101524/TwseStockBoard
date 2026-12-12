package dev.milk.twsestockboard.data

import kotlinx.serialization.json.Json

val stockJson = Json {
    ignoreUnknownKeys = true
}