package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_9.ChunkFilter_15w32a;
import net.querz.mcaselector.version.java_1_13.ChunkFilter_18w06a;
import net.querz.mcaselector.version.java_1_15.ChunkFilter_19w36a;
import net.querz.mcaselector.version.java_1_17.ChunkFilter_21w06a;
import net.querz.mcaselector.version.mapping.registry.BiomeRegistry.BiomeIdentifier;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class LegacyBiomeTest {

	private final CompoundTag level = new CompoundTag();

	private ChunkData chunk() {
		CompoundTag root = new CompoundTag();
		root.put("Level", level);
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		return new ChunkData(chunk, null, null, true);
	}

	@Test
	void byteArrayFilters() {
		ChunkData chunk = chunk();
		byte[] bytes = new byte[256];
		bytes[0] = 1;
		bytes[1] = (byte) 165;
		bytes[2] = -1;
		level.putByteArray("Biomes", bytes);
		var biomes = new ChunkFilter_15w32a.Biomes();
		var plains = new BiomeIdentifier(1);
		var eroded = new BiomeIdentifier(165);
		var missing = new BiomeIdentifier(129);
		assertTrue(biomes.matchBiomes(chunk, List.of(plains, eroded)));
		assertTrue(biomes.matchAnyBiome(chunk, List.of(missing, eroded)));
		assertFalse(biomes.matchBiomes(chunk, List.of(plains, missing)));
		assertFalse(biomes.matchAnyBiome(chunk, List.of(missing)));
		assertTrue(biomes.matchBiomes(chunk, List.of(new BiomeIdentifier(-1))));
	}

	@Test
	void forcedColumn() {
		check(new ChunkFilter_18w06a.Biomes(), 256);
	}

	@Test
	void forcedGrid() {
		check(new ChunkFilter_19w36a.Biomes(), 1024);
	}

	@Test
	void forcedVariableHeightGrid() {
		ListTag sections = new ListTag();
		for (int y : new int[]{-4, 19}) {
			CompoundTag section = new CompoundTag();
			section.putByte("Y", (byte) y);
			section.putByteArray("SkyLight", new byte[2048]);
			sections.add(section);
		}
		level.put("Sections", sections);
		check(new ChunkFilter_21w06a.Biomes(), 24 * 64);
	}

	private void check(ChunkFilter.Biomes biomes, int size) {
		ChunkData chunk = chunk();
		for (int id : new int[]{1, 165, 300, -1}) {
			var biome = new BiomeIdentifier(id);
			biomes.forceBiome(chunk, biome);
			int[] values = level.getIntArray("Biomes");
			assertEquals(size, values.length);
			for (int value : values) {
				assertEquals(id, value);
			}
			assertTrue(biomes.matchBiomes(chunk, List.of(biome)));
		}
	}
}
