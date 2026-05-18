package com.estocadao.services

import com.estocadao.models.Product
import com.estocadao.models.ProductRequest
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

object ProductService {
    private val base get() = "${SupabaseClient.url}/rest/v1/products"

    suspend fun getAll(): List<Product> =
        SupabaseClient.client.get(base) {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }.body()

    suspend fun getById(id: String): Product? {
        val list: List<Product> = SupabaseClient.client.get("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }.body()
        return list.firstOrNull()
    }

    suspend fun create(req: ProductRequest): Product {
        val list: List<Product> = SupabaseClient.client.post(base) {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()
        return list.first()
    }

    suspend fun update(id: String, req: ProductRequest): Product? {
        val list: List<Product> = SupabaseClient.client.patch("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
            contentType(ContentType.Application.Json)
            setBody(req)
        }.body()
        return list.firstOrNull()
    }

    suspend fun delete(id: String) {
        SupabaseClient.client.delete("$base?id=eq.$id") {
            SupabaseClient.headers().forEach { (k, v) -> headers.append(k, v) }
        }
    }
}