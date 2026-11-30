package notrustore.domain.usecase

import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import notrustore.domain.model.AppInfo
import notrustore.domain.repository.AppRepository

class ObserveAppDetailsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    operator fun invoke(id: String): Flow<AppInfo> = repository.observeAppDetails(id)
}
