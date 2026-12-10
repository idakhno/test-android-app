package notrustore.domain.repository

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import notrustore.domain.model.AppInfo

class FakeAppRepository : AppRepository {

    var apps: List<AppInfo> = emptyList()
    var details: Map<String, AppInfo> = emptyMap()
    var ratings: Map<String, Float> = emptyMap()
    var error: Exception? = null

    val requestedAppIds = mutableListOf<String>()
    val sequentialRequests = mutableListOf<List<String>>()
    val parallelRequests = mutableListOf<List<String>>()
    private val storedDetails = mutableMapOf<String, AppInfo>()

    override suspend fun getApps(): List<AppInfo> {
        error?.let { throw it }
        return apps
    }

    override suspend fun getApp(id: String): AppInfo {
        error?.let { throw it }
        requestedAppIds += id
        return details.getValue(id)
    }

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> {
        error?.let { throw it }
        sequentialRequests += ids
        return ids.associateWith { ratings.getValue(it) }
    }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> {
        error?.let { throw it }
        parallelRequests += ids
        return ids.associateWith { ratings.getValue(it) }
    }

    override fun observeAppDetails(id: String): Flow<AppInfo> = flow {
        storedDetails[id]?.let { emit(it) }
    }

    override suspend fun saveAppDetails(appDetails: AppInfo) {
        error?.let { throw it }
        storedDetails[appDetails.id] = appDetails
    }

    override suspend fun toggleWishlist(id: String) {
        error?.let { throw it }
        storedDetails[id]?.let {
            storedDetails[id] = it.copy(isInWishlist = !it.isInWishlist)
        }
    }
}
