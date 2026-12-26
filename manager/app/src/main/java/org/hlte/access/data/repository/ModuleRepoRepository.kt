package org.hlte.access.data.repository

import org.hlte.access.data.model.RepoModule

interface ModuleRepoRepository {
    suspend fun fetchModules(): Result<List<RepoModule>>
}
