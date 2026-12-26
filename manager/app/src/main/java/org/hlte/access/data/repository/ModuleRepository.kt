package org.hlte.access.data.repository

import org.hlte.access.data.model.Module
import org.hlte.access.data.model.ModuleUpdateInfo

interface ModuleRepository {
    suspend fun getModules(): Result<List<Module>>
    suspend fun checkUpdate(module: Module): Result<ModuleUpdateInfo>
}
