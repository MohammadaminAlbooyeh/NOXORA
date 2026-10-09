package it.privapic.domain.usecase

import com.google.common.truth.Truth.assertThat
import it.privapic.domain.model.CleanOptions
import it.privapic.domain.model.CleanResult
import it.privapic.domain.model.GpsLocation
import it.privapic.domain.model.MediaItem
import it.privapic.domain.model.Metadata
import it.privapic.domain.repository.MediaRepository
import kotlinx.coroutines.test.runTest
import org.junit.Test

class CleanMetadataUseCaseTest {

    private val source = MediaItem("content://a/1.jpg", "image/jpeg", 1000, "1.jpg")
    private val dirty = Metadata(gps = GpsLocation(45.0, 9.0), dateTime = "2026:10:09 12:00:00", make = "Pixel")

    private class FakeRepo(
        private val before: Metadata,
        private val shouldFail: Boolean = false,
    ) : MediaRepository {
        override suspend fun resolve(uri: String) =
            MediaItem(uri, "image/jpeg", if (uri.startsWith("file")) 800 else 1000, "1.jpg")

        override suspend fun readMetadata(item: MediaItem) =
            if (item.uri.startsWith("file")) Metadata.EMPTY else before

        override suspend fun clean(item: MediaItem, options: CleanOptions, saveToGallery: Boolean): String {
            if (shouldFail) throw IllegalStateException("boom")
            return "file:///cache/clean_1.jpg"
        }
    }

    @Test
    fun successReportsBeforeAfterAndSavings() = runTest {
        val result = CleanMetadataUseCase(FakeRepo(dirty))(source)

        assertThat(result).isInstanceOf(CleanResult.Success::class.java)
        result as CleanResult.Success
        assertThat(result.before.hasSensitiveData).isTrue()
        assertThat(result.after.hasSensitiveData).isFalse()
        assertThat(result.bytesSaved).isEqualTo(200)
        assertThat(result.outputUri).startsWith("file://")
    }

    @Test
    fun failureIsWrappedNotThrown() = runTest {
        val result = CleanMetadataUseCase(FakeRepo(dirty, shouldFail = true))(source)

        assertThat(result).isInstanceOf(CleanResult.Failure::class.java)
        assertThat((result as CleanResult.Failure).error).hasMessageThat().isEqualTo("boom")
    }
}
