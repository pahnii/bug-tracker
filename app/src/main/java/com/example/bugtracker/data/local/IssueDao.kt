
package com.example.bugtracker.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface IssueDao {

    @Query("""
        SELECT * FROM issues
        WHERE deleted = 0
        ORDER BY createdAt DESC
    """)
    fun observeIssues(): Flow<List<IssueEntity>>

    @Query("SELECT * FROM issues WHERE id = :id")
    suspend fun getById(id: String): IssueEntity?

    @Query("SELECT * FROM issues WHERE dirty = 1")
    suspend fun getPending(): List<IssueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun save(issue: IssueEntity)

    @Update
    suspend fun update(issue: IssueEntity)

    @Delete
    suspend fun delete(issue: IssueEntity)

    @Query("""
        UPDATE issues
        SET dirty = 0, serverRevision = :revision
        WHERE id = :id AND localVersion = :version
    """)
    suspend fun markSynced(
        id: String,
        version: Long,
        revision: Long
    ): Int
}
