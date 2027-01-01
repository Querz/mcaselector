package net.querz.mcaselector.cli;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class OpenModeTest {

	@TempDir
	Path temp;

	@Test
	void opensWorldWithSpaces() throws Exception {
		Path world = Files.createDirectory(temp.resolve("My World"));
		Files.createFile(Files.createDirectory(world.resolve("region")).resolve("r.0.0.mca"));
		ParamExecutor executor = new ParamExecutor(new String[]{"--mode", "open", "--world", world.toString()});
		assertNull(executor.run());
		assertEquals(world.toFile(), executor.getWorldToOpen());
		assertNull(executor.getDirectoriesToOpen());
	}

	@Test
	void opensExplicitDirectoriesWithoutWorld() throws Exception {
		Path region = Files.createDirectory(temp.resolve("chunks"));
		Path poi = Files.createDirectory(temp.resolve("poi"));
		Path entities = Files.createDirectory(temp.resolve("entities"));
		ParamExecutor executor = new ParamExecutor(new String[]{"--mode", "open", "--region", region.toString(),
			"--poi", poi.toString(), "--entities", entities.toString()});
		assertNull(executor.run());
		assertNull(executor.getWorldToOpen());
		assertEquals(region.toFile(), executor.getDirectoriesToOpen().getRegion());
		assertEquals(poi.toFile(), executor.getDirectoriesToOpen().getPoi());
		assertEquals(entities.toFile(), executor.getDirectoriesToOpen().getEntities());
	}

	@Test
	void opensRegionWithoutOptionalDirectories() throws Exception {
		ParamExecutor executor = new ParamExecutor(new String[]{"-m", "open", "--region", temp.toString()});
		assertNull(executor.run());
		assertEquals(temp.toFile(), executor.getDirectoriesToOpen().getRegion());
		assertNull(executor.getDirectoriesToOpen().getPoi());
		assertNull(executor.getDirectoriesToOpen().getEntities());
	}

	@Test
	void invalidDirectoriesDoNotLaunchTheGui() throws Exception {
		assertTrue(new ParamExecutor(new String[]{"--mode", "open"}).run().get());
		assertTrue(new ParamExecutor(new String[]{"--mode", "open", "--region", temp.toString(),
			"--poi", temp.resolve("missing").toString()}).run().get());
	}
}
