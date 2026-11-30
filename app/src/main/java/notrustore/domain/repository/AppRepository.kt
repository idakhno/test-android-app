package notrustore.domain.repository

import kotlinx.coroutines.flow.Flow
import notrustore.domain.model.AppInfo

interface AppRepository {
    suspend fun getApps(): List<AppInfo>
    suspend fun getApp(id: String): AppInfo
    suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float>
    suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float>
    fun observeAppDetails(id: String): Flow<AppInfo>
    suspend fun saveAppDetails(appDetails: AppInfo)
    suspend fun toggleWishlist(id: String)
}
