package notrustore.domain.usecase

import javax.inject.Inject
import notrustore.domain.model.AppInfo
import notrustore.domain.repository.AppRepository

class SaveAppDetailsUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(appDetails: AppInfo) = repository.saveAppDetails(appDetails)
}
