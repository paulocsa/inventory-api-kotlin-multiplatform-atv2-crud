package com.estocadao.services

import com.estocadao.models.StockItem
import com.estocadao.models.StockSummary
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

object StockService {
    private val base get() = "${SupabaseClient.url}/rest/v1/stock_items"
    private val summaryUrl get() = "${SupabaseClient.url}/rest/v1/stock_summary"

    suspend fun getAll(): List<StockItem> =
        SupabaseClient.client.get(base) {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }.body()

    suspend fun getById(id: String): StockItem? {
        val list: List<StockItem> = SupabaseClient.client.get("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }.body()
        return list.firstOrNull()
    }

    suspend fun create(item: StockItem): StockItem {
        val list: List<StockItem> = SupabaseClient.client.post(base) {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
            contentType(ContentType.Application.Json)
            setBody(item)
        }.body()
        return list.first()
    }

    suspend fun update(id: String, item: StockItem): StockItem? {
        val list: List<StockItem> = SupabaseClient.client.patch("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
            contentType(ContentType.Application.Json)
            setBody(item)
        }.body()
        return list.firstOrNull()
    }

    suspend fun delete(id: String) {
        SupabaseClient.client.delete("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }
    }

    suspend fun getSummary(): List<StockSummary> =
        SupabaseClient.client.get(summaryUrl) {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }.body()
}