package notrustore.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import notrustore.data.db.AppDatabase
import notrustore.data.db.AppDetailsDao

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "notrustore.db").build()

    @Provides
    fun provideAppDetailsDao(database: AppDatabase): AppDetailsDao = database.appDetailsDao()
}
