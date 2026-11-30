package notrustore.data.repository

import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import notrustore.data.db.AppDetailsDao
import notrustore.data.mapper.toDomain
import notrustore.data.mapper.toEntity
import notrustore.data.network.CatalogApi
import notrustore.domain.model.AppInfo
import notrustore.domain.repository.AppRepository

class AppRepositoryImpl @Inject constructor(
    private val api: CatalogApi,
    private val appDetailsDao: AppDetailsDao,
) : AppRepository {

    override suspend fun getApps(): List<AppInfo> =
        api.getApps().map { it.toDomain() }

    override suspend fun getApp(id: String): AppInfo =
        api.getApp(id).toDomain()

    override suspend fun loadRatingsSequentially(ids: List<String>): Map<String, Float> =
        ids.associateWith { id -> api.getRating(id) }

    override suspend fun loadRatingsInParallel(ids: List<String>): Map<String, Float> =
        coroutineScope {
            ids.map { id ->
                async { id to api.getRating(id) }
            }.awaitAll().toMap()
        }

    override fun observeAppDetails(id: String): Flow<AppInfo> =
        appDetailsDao.getAppDetails(id)
            .filterNotNull()
            .map { it.toDomain() }

    override suspend fun saveAppDetails(appDetails: AppInfo) {
        val current = appDetailsDao.getAppDetails(appDetails.id).first()
        appDetailsDao.upsertAppDetails(
            appDetails.toEntity().copy(isInWishlist = current?.isInWishlist ?: false),
        )
    }

    override suspend fun toggleWishlist(id: String) {
        val isInWishlist = appDetailsDao.getAppDetails(id).first()?.isInWishlist ?: return
        appDetailsDao.updateWishlistStatus(id, !isInWishlist)
    }
}
