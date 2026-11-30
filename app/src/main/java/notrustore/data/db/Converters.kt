package notrustore.data.db

import androidx.room.TypeConverter

class Converters {

    @TypeConverter
    fun fromScreenshotUrlList(value: List<String>): String = value.joinToString(SEPARATOR)

    @TypeConverter
    fun toScreenshotUrlList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        const val SEPARATOR = "\n"
    }
}
