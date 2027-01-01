package net.querz.mcaselector.io.mca;

import net.querz.mcaselector.selection.ChunkSet;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.util.point.Point3i;
import net.querz.mcaselector.util.range.Range;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MCAFileTest {

	@Test
	void deleteChunkPreservesUnpaddedFinalChunk(@TempDir Path tempDir) throws IOException {
		Path path = tempDir.resolve("r.0.0.mca");
		// Two uncompressed empty compounds. The last record has no sector padding.
		byte[] record = {0, 0, 0, 5, 3, 10, 0, 0, 0};
		try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "rw")) {
			file.writeInt(2 << 8 | 1);
			file.writeInt(3 << 8 | 1);
			file.seek(4096 + 4);
			file.writeInt(12345);
			file.seek(2 * 4096);
			file.write(record);
			file.seek(3 * 4096);
			file.write(record);
		}

		RegionMCAFile region = new RegionMCAFile(path.toFile());
		region.loadHeader();
		region.deleteChunk(0);
		region.deFragment();

		try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "r")) {
			assertEquals(3 * 4096, file.length());
			assertEquals(0, file.readInt());
			assertEquals(2 << 8 | 1, file.readInt());
			file.seek(4096 + 4);
			assertEquals(12345, file.readInt());
			file.seek(2 * 4096);
			byte[] sector = new byte[4096];
			file.readFully(sector);
			assertArrayEquals(java.util.Arrays.copyOf(record, 4096), sector);
		}
	}

	@Test
	void deFragmentRejectsTruncatedFinalChunk(@TempDir Path tempDir) throws IOException {
		Path path = tempDir.resolve("r.0.0.mca");
		try (RandomAccessFile file = new RandomAccessFile(path.toFile(), "rw")) {
			file.writeInt(2 << 8 | 1);
			file.seek(2 * 4096);
			file.writeInt(5);
			file.write(new byte[]{3, 10, 0, 0});
		}
		byte[] original = Files.readAllBytes(path);
		RegionMCAFile region = new RegionMCAFile(path.toFile());
		region.loadHeader();
		assertThrows(EOFException.class, region::deFragment);
		assertArrayEquals(original, Files.readAllBytes(path));
	}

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
