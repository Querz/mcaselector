package net.querz.mcaselector.version.java_1_9;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.ChunkFilter;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class ExtendedBlockIDTest {

	private static final String STONE = "minecraft:stone";
	private final ChunkFilter.Blocks blocks = new ChunkFilter_15w32a.Blocks();
	private final ChunkFilter.Palette palette = new ChunkFilter_15w32a.Palette();

	private static ChunkData chunk(byte[] ids, byte[] add) {
		CompoundTag section = new CompoundTag();
		section.putByte("Y", (byte) 0);
		section.putByteArray("Blocks", ids);
		section.putByteArray("Data", new byte[2048]);
		if (add != null) {
			section.putByteArray("Add", add);
		}
		ListTag sections = new ListTag();
		sections.add(section);
		CompoundTag level = new CompoundTag();
		level.put("Sections", sections);
		CompoundTag root = new CompoundTag();
		root.putInt("DataVersion", 1343);
		root.put("Level", level);
		RegionChunk region = new RegionChunk(new Point2i(0, 0));
		region.setData(root);
		return new ChunkData(region, null, null, false);
	}

	@Test
	void extendedIDsDoNotMatchTheirLowByte() {
		byte[] ids = new byte[4096];
		Arrays.fill(ids, (byte) 1);
		byte[] add = new byte[2048];
		Arrays.fill(add, (byte) 0xF1);
		ChunkData data = chunk(ids, add);
		assertFalse(blocks.matchBlockNames(data, List.of(STONE)));
		assertFalse(blocks.matchAnyBlockName(data, List.of(STONE)));
		assertFalse(palette.paletteEquals(data, List.of(STONE)));
		assertEquals(0, blocks.getBlockAmount(data, new String[]{STONE}));
	}

	@Test
	void countAndReplaceOnlyVanillaNeighbors() {
		byte[] ids = new byte[4096];
		Arrays.fill(ids, (byte) 1);
		byte[] add = new byte[2048];
		add[0] = (byte) 0xF0;
		add[1] = 1;
		ChunkData data = chunk(ids, add);
		assertTrue(blocks.matchBlockNames(data, List.of(STONE)));
		assertFalse(palette.paletteEquals(data, List.of(STONE)));
		assertEquals(4094, blocks.getBlockAmount(data, new String[]{STONE}));
		byte[] original = add.clone();
		blocks.replaceBlocks(data, Map.of(STONE, new ChunkFilter.BlockReplaceData("minecraft:dirt")));
		byte[] expected = new byte[4096];
		Arrays.fill(expected, (byte) 3);
		expected[1] = expected[2] = 1;
		assertArrayEquals(expected, ids);
		assertArrayEquals(original, add);
	}

	@Test
	void truncatedAddCannotTurnUnknownBlocksIntoStone() {
		byte[] ids = new byte[4096];
		Arrays.fill(ids, (byte) 1);
		byte[] original = ids.clone();
		assertEquals(4096, blocks.getBlockAmount(chunk(ids, null), new String[]{STONE}));
		ChunkData data = chunk(ids, new byte[1]);
		assertFalse(blocks.matchAnyBlockName(data, List.of(STONE)));
		blocks.replaceBlocks(data, Map.of(STONE, new ChunkFilter.BlockReplaceData("minecraft:dirt")));
		assertArrayEquals(original, ids);
	}

	@Test
	void legacyHeightmapIncludesExtendedBlocksWithAirAsLowByte() {
		byte[] ids = new byte[4096];
		byte[] add = new byte[2048];
		add[2047] = (byte) 0x80;
		ChunkData data = chunk(ids, add);
		new ChunkFilter_15w32a.Heightmap().worldSurface(data);
		int[] expected = new int[256];
		expected[255] = 16;
		assertArrayEquals(expected, data.region().getData().getCompoundTag("Level").getIntArray("HeightMap"));
	}

	@Test
	void heightsUseUnsignedIDsIncludingTheHighNibble() {
		byte[] ids = new byte[4096];
		Arrays.fill(ids, (byte) 166); // barrier
		assertEquals(0, blocks.getAverageHeight(chunk(ids, null)));
		byte[] add = new byte[2048];
		Arrays.fill(add, (byte) 0x11);
		assertEquals(15, blocks.getAverageHeight(chunk(ids, add)));
	}
}
