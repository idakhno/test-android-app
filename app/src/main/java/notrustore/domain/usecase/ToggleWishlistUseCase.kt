package notrustore.domain.usecase

import javax.inject.Inject
import notrustore.domain.repository.AppRepository

class ToggleWishlistUseCase @Inject constructor(
    private val repository: AppRepository,
) {
    suspend operator fun invoke(id: String) = repository.toggleWishlist(id)
}
