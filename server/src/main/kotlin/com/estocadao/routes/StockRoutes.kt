package com.estocadao.routes

import com.estocadao.models.StockItem
import com.estocadao.services.StockService
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Routing.stockRoutes() {
    route("/stock") {
        // /summary DEVE vir antes de /{id}
        get("/summary") {
            call.respond(StockService.getSummary())
        }
        get {
            call.respond(StockService.getAll())
        }
        get("/{id}") {
            val id = call.parameters["id"]
                ?: return@get call.respond(HttpStatusCode.BadRequest, "ID inválido")
            val item = StockService.getById(id)
                ?: return@get call.respond(HttpStatusCode.NotFound, "Item não encontrado")
            call.respond(item)
        }
        post {
            val item = call.receive<StockItem>()
            val created = StockService.create(item)
            call.respond(HttpStatusCode.Created, created)
        }
        put("/{id}") {
            val id = call.parameters["id"]
                ?: return@put call.respond(HttpStatusCode.BadRequest, "ID inválido")
            val item = call.receive<StockItem>()
            val updated = StockService.update(id, item)
                ?: return@put call.respond(HttpStatusCode.NotFound, "Item não encontrado")
            call.respond(updated)
        }
        delete("/{id}") {
            val id = call.parameters["id"]
                ?: return@delete call.respond(HttpStatusCode.BadRequest, "ID inválido")
            StockService.delete(id)
            call.respond(HttpStatusCode.NoContent)
        }
    }
}