package net.querz.mcaselector.config;

import net.querz.mcaselector.io.WorldDirectories;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.File;
import static org.junit.jupiter.api.Assertions.assertEquals;

class WorldConfigTest {

	@Test
	void changingCacheDirectoryUpdatesAllZoomLevels(@TempDir File root) {
		WorldConfig config = new WorldConfig();
		config.setWorldDirs(new WorldDirectories(new File(root, "region"), null, null));
		String world = config.getCacheDir().getName();
		File output = new File(root, "output");
		config.setCacheDir(output);

		File cache = new File(output, world);
		assertEquals(cache, config.getCacheDir());
		for (int zoom = Config.MIN_ZOOM_LEVEL; zoom <= Config.MAX_ZOOM_LEVEL; zoom *= 2) {
			assertEquals(new File(cache, Integer.toString(zoom)), config.getCacheDir(zoom));
		}
	}
}
