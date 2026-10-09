package it.privapic.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import it.privapic.data.media.MediaRepositoryImpl
import it.privapic.data.metadata.HeicCleaner
import it.privapic.data.metadata.JpegCleaner
import it.privapic.data.metadata.MetadataCleaner
import it.privapic.data.metadata.Mp4Cleaner
import it.privapic.data.metadata.PngCleaner
import it.privapic.data.metadata.WebpCleaner
import it.privapic.domain.repository.MediaRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AppModule {

    @Binds @Singleton
    abstract fun bindMediaRepository(impl: MediaRepositoryImpl): MediaRepository

    @Binds @IntoSet abstract fun jpeg(c: JpegCleaner): MetadataCleaner
    @Binds @IntoSet abstract fun png(c: PngCleaner): MetadataCleaner
    @Binds @IntoSet abstract fun webp(c: WebpCleaner): MetadataCleaner
    @Binds @IntoSet abstract fun heic(c: HeicCleaner): MetadataCleaner
    @Binds @IntoSet abstract fun mp4(c: Mp4Cleaner): MetadataCleaner
}
