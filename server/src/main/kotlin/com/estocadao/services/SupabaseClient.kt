package com.estocadao.services

import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json
import java.io.File

object SupabaseClient {

    private val env: Map<String, String> by lazy {
        val map = mutableMapOf<String, String>()
        val candidates = listOf(
            File(".env"),
            File("../.env"),
            File("../../.env")
        )
        val found = candidates.firstOrNull { it.exists() }
        found?.forEachLine { line ->
            val trimmed = line.trim()
            if (trimmed.isNotEmpty() && !trimmed.startsWith("#") && "=" in trimmed) {
                val idx = trimmed.indexOf("=")
                val k = trimmed.substring(0, idx).trim()
                val v = trimmed.substring(idx + 1).trim()
                map[k] = v
            }
        }
        map
    }

    val url: String by lazy {
        env["SUPABASE_URL"]
            ?: System.getenv("SUPABASE_URL")
            ?: error("SUPABASE_URL não encontrada. Verifique o arquivo .env na raiz do projeto.")
    }

    val key: String by lazy {
        env["SUPABASE_KEY"]
            ?: System.getenv("SUPABASE_KEY")
            ?: error("SUPABASE_KEY não encontrada. Verifique o arquivo .env na raiz do projeto.")
    }

    val client = HttpClient(CIO) {
        expectSuccess = true
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true })
        }
    }

    fun headers(): Map<String, String> = mapOf(
        "apikey" to key,
        "Authorization" to "Bearer $key",
        "Content-Type" to "application/json",
        "Prefer" to "return=representation"
    )
}