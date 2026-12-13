package net.querz.mcaselector.io.mca;

import net.querz.mcaselector.selection.ChunkSet;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.util.point.Point3i;
import net.querz.mcaselector.util.range.Range;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MCAFileTest {

	@FunctionalInterface
	private interface SaveHandler {
		boolean save(RandomAccessFile raf) throws IOException;
	}

	private static final class TestMCAFile extends MCAFile<Chunk> {
		private final SaveHandler handler;

		TestMCAFile(SaveHandler handler) {
			super(new Point2i(0, 0));
			this.handler = handler;
		}

		@Override
		public boolean save(RandomAccessFile raf) throws IOException {
			return handler.save(raf);
		}

		@Override
		public void mergeChunksInto(MCAFile<Chunk> destination, Point3i offset, boolean overwrite, ChunkSet sourceChunks, ChunkSet targetChunks, List<Range> ranges) {
			throw new UnsupportedOperationException();
		}
	}

	@Test
	void saveWithTempFileReplacesTargetWithoutLeavingTempFiles(@TempDir Path tempDir) throws IOException {
		Path dest = tempDir.resolve("r.0.0.mca");
		Files.writeString(dest, "old");

		MCAFile<Chunk> mca = new TestMCAFile(raf -> {
			raf.writeBytes("new");
			return true;
		});

		assertTrue(mca.saveWithTempFile(dest.toFile()));
		assertEquals("new", Files.readString(dest));
		try (var entries = Files.list(tempDir)) {
			assertEquals(1, entries.count());
		}
	}

	@Test
	void saveWithTempFilePreservesTargetAndCleansUpTempFileOnFailure(@TempDir Path tempDir) throws IOException {
		Path dest = tempDir.resolve("r.0.0.mca");
		Files.writeString(dest, "original");

		MCAFile<Chunk> mca = new TestMCAFile(raf -> {
			raf.writeBytes("partial");
			throw new IOException("disk error");
		});

		assertThrows(IOException.class, () -> mca.saveWithTempFile(dest.toFile()));
		assertEquals("original", Files.readString(dest));
		try (var entries = Files.list(tempDir)) {
			assertEquals(1, entries.count());
		}
	}

	@Test
	void saveWithTempFileDeletesEmptyTargetAndTempFile(@TempDir Path tempDir) throws IOException {
		Path dest = tempDir.resolve("r.0.0.mca");
		Files.writeString(dest, "existing");

		MCAFile<Chunk> mca = new TestMCAFile(raf -> false);

		assertFalse(mca.saveWithTempFile(dest.toFile()));
		assertFalse(Files.exists(dest));
		try (var entries = Files.list(tempDir)) {
			assertEquals(0, entries.count());
		}
	}
}
