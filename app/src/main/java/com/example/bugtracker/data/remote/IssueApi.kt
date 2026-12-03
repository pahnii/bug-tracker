
package com.example.bugtracker.data.remote

import retrofit2.http.*

data class IssueDto(
    val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val deleted: Boolean,
    val revision: Long
)

data class IssuePayload(
    val id: String,
    val title: String,
    val description: String,
    val priority: String,
    val status: String,
    val createdAt: Long,
    val expectedRevision: Long?
)

interface IssueApi {

    @GET("issues")
    suspend fun getIssues(): List<IssueDto>

    @POST("issues")
    suspend fun createIssue(
        @Body issue: IssuePayload
    ): IssueDto

    @PUT("issues/{id}")
    suspend fun updateIssue(
        @Path("id") id: String,
        @Body issue: IssuePayload
    ): IssueDto

    @DELETE("issues/{id}")
    suspend fun deleteIssue(
        @Path("id") id: String,
        @Query("expectedRevision") revision: Long?
    ): IssueDto
}
