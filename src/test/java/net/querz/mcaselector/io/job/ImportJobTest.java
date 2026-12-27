package net.querz.mcaselector.io.job;

import net.querz.mcaselector.cli.CLIProgress;
import net.querz.mcaselector.config.ConfigProvider;
import net.querz.mcaselector.config.WorldConfig;
import net.querz.mcaselector.io.WorldDirectories;
import net.querz.mcaselector.util.point.Point3i;
import net.querz.mcaselector.util.property.DataProperty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class ImportJobTest {

	private WorldDirectories directories(Path root) throws IOException {
		return new WorldDirectories(
			Files.createDirectories(root.resolve("region")).toFile(),
			Files.createDirectories(root.resolve("poi")).toFile(),
			Files.createDirectories(root.resolve("entities")).toFile());
	}

	@Test
	void importIntoEmptyDestination(@TempDir Path temp) throws Exception {
		WorldDirectories source = directories(temp.resolve("src"));
		WorldDirectories target = directories(temp.resolve("dst"));
		String name = "r.-1.2.mca";
		byte[] header = new byte[8192];
		Files.write(source.getRegion().toPath().resolve(name), header);

		WorldConfig previous = ConfigProvider.WORLD;
		try {
			ConfigProvider.WORLD = new WorldConfig();
			ConfigProvider.WORLD.setWorldDirs(target);
			CountDownLatch done = new CountDownLatch(1);
			CLIProgress progress = new CLIProgress("import");
			progress.onDone(done::countDown);
			ImportJob.importChunks(source, progress, true, false, null, null, null, new Point3i(), new DataProperty<>());
			assertTrue(done.await(10, TimeUnit.SECONDS));
			assertArrayEquals(header, Files.readAllBytes(target.getRegion().toPath().resolve(name)));
		} finally {
			ConfigProvider.WORLD = previous;
		}
	}
}
