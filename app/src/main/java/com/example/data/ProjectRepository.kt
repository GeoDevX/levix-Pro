package com.example.data

import kotlinx.coroutines.flow.Flow

class ProjectRepository(private val projectDao: ProjectDao) {
    val activeProjects: Flow<List<ProjectEntity>> = projectDao.getActiveProjects()
    val deletedProjects: Flow<List<ProjectEntity>> = projectDao.getDeletedProjects()

    fun getPointsForProject(projectName: String): Flow<List<PointEntity>> =
        projectDao.getPointsForProject(projectName)

    suspend fun insertProject(name: String): Boolean {
        projectDao.insertProject(ProjectEntity(name = name))
        return true
    }

    suspend fun markProjectDeleted(name: String) {
        val lastPoint = projectDao.getLastPointForProject(name)
        projectDao.updateProject(ProjectEntity(name = name, isDeleted = true, deletedAt = System.currentTimeMillis()))
    }

    suspend fun restoreProject(name: String) {
        projectDao.updateProject(ProjectEntity(name = name, isDeleted = false, deletedAt = null))
    }

    suspend fun permanentlyDeleteProject(name: String) {
        projectDao.permanentlyDeleteProject(name)
        projectDao.deletePointsForProject(name)
    }

    suspend fun insertPoint(point: PointEntity) {
        projectDao.insertPoint(point)
    }

    suspend fun insertPoints(points: List<PointEntity>) {
        projectDao.insertPoints(points)
    }

    suspend fun deletePointById(id: Int) {
        projectDao.deletePointById(id)
    }

    suspend fun deletePointsForProject(projectName: String) {
        projectDao.deletePointsForProject(projectName)
    }

    suspend fun getPointCount(projectName: String): Int =
        projectDao.getPointCountForProject(projectName)

    suspend fun getLastPoint(projectName: String): PointEntity? =
        projectDao.getLastPointForProject(projectName)
}
