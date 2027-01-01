package net.querz.mcaselector.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FileHelperTest {

	private static File dimension(Path dir) throws IOException {
		Path region = Files.createDirectories(dir.resolve("region"));
		Files.createFile(region.resolve("r.0.0.mca"));
		return dir.toFile();
	}

	@Test
	void findsNumberedDimensionWithoutAnOverworld(@TempDir Path world) throws IOException {
		File custom = dimension(world.resolve("DIM7"));
		assertEquals(List.of(custom), FileHelper.detectDimensionDirectories(world.toFile()));
	}

	@Test
	void validatesEachNumberedFolderAndKeepsVanillaOrder(@TempDir Path world) throws IOException {
		File overworld = dimension(world);
		File nether = dimension(world.resolve("DIM-1"));
		File end = dimension(world.resolve("DIM1"));
		File custom = dimension(world.resolve("DIM-42"));
		Files.createDirectories(world.resolve("DIM7/region"));
		Files.createFile(world.resolve("DIM8"));
		dimension(world.resolve("DIM9-old"));

		assertEquals(List.of(overworld, nether, end, custom),
				FileHelper.detectDimensionDirectories(world.toFile()));
	}
}
