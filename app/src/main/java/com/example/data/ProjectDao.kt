package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects WHERE isDeleted = 0 ORDER BY createdAt DESC")
    fun getActiveProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE isDeleted = 1 ORDER BY deletedAt DESC")
    fun getDeletedProjects(): Flow<List<ProjectEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    @Query("DELETE FROM projects WHERE name = :name")
    suspend fun permanentlyDeleteProject(name: String)

    // Points queries
    @Query("SELECT * FROM points WHERE projectName = :projectName ORDER BY pointNumber ASC")
    fun getPointsForProject(projectName: String): Flow<List<PointEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoint(point: PointEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPoints(points: List<PointEntity>)

    @Query("DELETE FROM points WHERE id = :id")
    suspend fun deletePointById(id: Int)

    @Query("DELETE FROM points WHERE projectName = :projectName")
    suspend fun deletePointsForProject(projectName: String)

    @Query("SELECT * FROM points WHERE projectName = :projectName ORDER BY pointNumber DESC LIMIT 1")
    suspend fun getLastPointForProject(projectName: String): PointEntity?

    @Query("SELECT COUNT(*) FROM points WHERE projectName = :projectName")
    suspend fun getPointCountForProject(projectName: String): Int
}
