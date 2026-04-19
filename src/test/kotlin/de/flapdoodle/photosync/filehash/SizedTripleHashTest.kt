package de.flapdoodle.photosync.filehash

import de.flapdoodle.photosync.ByteArrays
import org.assertj.core.api.Assertions
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Path

internal class SizedTripleHashTest : AbstractHashTest() {

    @Test
    fun emptyHash(@TempDir tempDir: Path) {
        val content = ByteArrays.zeros(0)
        with(SizedTripleHash, tempDir, content, content) { a, b ->
            assertThat(a).isEqualTo(b)
        }
    }

    @Test
    fun shortHash(@TempDir tempDir: Path) {
        val content = ByteArrays.random(random.nextInt(1,512 + 511))
        with(SizedTripleHash, tempDir, content, content) { a, b ->
            assertThat(a).isEqualTo(b)
        }
    }

    @Test
    fun sameContentHashMustMatch(@TempDir tempDir: Path) {
        val content = ByteArrays.random(random.nextInt(512, 2048))
        with(SizedTripleHash, tempDir, content, content) { a, b ->
            assertThat(a).isEqualTo(b)
        }
    }

    @Test
    fun sameContentInFirstAndSecondBlockWillHaveCollidingHash(@TempDir tempDir: Path) {
        val firstBlock = ByteArrays.random(512)
        val middle = ByteArrays.random(512)
        val lastBlock = ByteArrays.random(512)
        val first = firstBlock + ByteArrays.random(512) + middle + ByteArrays.random(512) + lastBlock
        val second = firstBlock + ByteArrays.random(512) + middle + ByteArrays.random(512) + lastBlock
        with(SizedTripleHash, tempDir, first, second) { a, b ->
            assertThat(a).isEqualTo(b)
        }
    }

    @Test
    fun differentContentInFirstBlockMustNotMatch(@TempDir tempDir: Path) {
        val first = ByteArrays.zeros(511) + 1
        val second = ByteArrays.zeros(511) + 2
        with(SizedTripleHash, tempDir, first, second) { a, b ->
            assertThat(a).isNotEqualTo(b)
        }
    }

    @Test
    fun differentContentInSecondBlockMustNotMatch(@TempDir tempDir: Path) {
        val first = ByteArrays.zeros(512) + 1
        val second = ByteArrays.zeros(512) + 2
        with(SizedTripleHash, tempDir, first, second) { a, b ->
            assertThat(a).isNotEqualTo(b)
        }
    }
}