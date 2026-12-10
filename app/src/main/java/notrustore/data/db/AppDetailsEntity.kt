package notrustore.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import notrustore.domain.model.Category

@Entity(tableName = "app_details")
data class AppDetailsEntity(
    @PrimaryKey val id: String,
    val iconUrl: String,
    val name: String,
    val description: String,
    val category: Category,
    val developer: String,
    val ageRating: Int,
    val size: Float,
    val screenshotUrlList: List<String>,
    val isInWishlist: Boolean = false,
)
