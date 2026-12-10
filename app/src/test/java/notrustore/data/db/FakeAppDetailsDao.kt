package notrustore.data.db

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

class FakeAppDetailsDao : AppDetailsDao {

    private val entities = mutableMapOf<String, AppDetailsEntity>()
    private val revision = MutableStateFlow(0)

    override fun getAppDetails(id: String): Flow<AppDetailsEntity?> =
        revision.map { entities[id] }

    override suspend fun upsertAppDetails(entity: AppDetailsEntity) {
        entities[entity.id] = entity
        revision.value++
    }

    override suspend fun updateWishlistStatus(id: String, isInWishlist: Boolean) {
        entities[id]?.let { entities[id] = it.copy(isInWishlist = isInWishlist) }
        revision.value++
    }
}
