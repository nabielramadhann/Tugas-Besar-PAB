package com.example.projectuts

import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.DELETE
import retrofit2.http.Body
import retrofit2.http.Path

data class HelloResponse(
    val message: String,
    val time: String
)

data class Ticket(
    val id: String,
    val namaPenumpang: String,
    val tujuan: String,
    val tanggal: String,
    val jam: String,
    val harga: String
)

data class TicketsResponse(
    val data: List<Ticket>
)

data class CreateTicketRequest(
    val id: String,
    val namaPenumpang: String,
    val tujuan: String,
    val tanggal: String,
    val jam: String,
    val harga: String
)

data class Destination(
    val id: String,
    val rute: String,
    val harga: String,
    val durasi: String,
    val tanggal: String,
    val jam: String
)

interface ApiService {
    @GET("api/hello")
    suspend fun getHello(): HelloResponse

    @GET("api/tickets")
    suspend fun getTickets(): TicketsResponse

    @GET("api/tickets/{id}")
    suspend fun getTicket(@Path("id") id: String): Ticket

    @POST("api/tickets")
    suspend fun createTicket(@Body body: CreateTicketRequest): Ticket

    @PUT("api/tickets/{id}")
    suspend fun updateTicket(@Path("id") id: String, @Body body: CreateTicketRequest): Ticket

    @DELETE("api/tickets/{id}")
    suspend fun deleteTicket(@Path("id") id: String)

    @DELETE("api/tickets")
    suspend fun clearAllTickets()
}


