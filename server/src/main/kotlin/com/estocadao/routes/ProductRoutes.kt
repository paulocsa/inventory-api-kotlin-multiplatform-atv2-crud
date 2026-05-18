package com.estocadao.routes

import com.estocadao.models.ProductRequest
import com.estocadao.services.ProductService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Routing.productRoutes() {
    route("/products") {
        get {
            call.respond(ProductService.getAll())
        }
        get("/{id}") {
            val id = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "ID inválido")
            val product = ProductService.getById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, "Produto não encontrado")
            call.respond(product)
        }
        post {
            val req = call.receive<ProductRequest>()
            val created = ProductService.create(req)
            call.respond(HttpStatusCode.Created, created)
        }
        put("/{id}") {
            val id = call.parameters["id"]
                ?: return@put call.respond(HttpStatusCode.BadRequest, "ID inválido")
            val req = call.receive<ProductRequest>()
            val updated = ProductService.update(id, req)
                ?: return@put call.respond(HttpStatusCode.NotFound, "Produto não encontrado")
            call.respond(updated)
        }
        delete("/{id}") {
            val id = call.parameters["id"]
                ?: return@delete call.respond(HttpStatusCode.BadRequest, "ID inválido")
            ProductService.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}