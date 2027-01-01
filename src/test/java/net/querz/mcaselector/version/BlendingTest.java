package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w43a;
import net.querz.mcaselector.version.mapping.registry.BiomeRegistry;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BlendingTest {

	private final CompoundTag root = new CompoundTag();
	private final ListTag sections = new ListTag();

	private void height(int min, int count) {
		root.putInt("yPos", min);
		ListTag rows = new ListTag();
		for (int i = 0; i < count; i++) {
			rows.add(new ListTag());
		}
		root.put("PostProcessing", rows);
	}

	private CompoundTag section(int y) {
		CompoundTag tag = new CompoundTag();
		tag.putByte("Y", (byte) y);
		sections.add(tag);
		return tag;
	}

	private ChunkData data() {
		root.put("sections", sections);
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		return new ChunkData(chunk, null, null, true);
	}

	private void checkBounds(int min, int end) {
		root.put("Heightmaps", new CompoundTag());
		root.putByte("isLightOn", (byte) 1);
		new ChunkFilter_21w43a.Blending().forceBlending(data());
		CompoundTag bounds = (CompoundTag) root.get("blending_data");
		assertEquals(min, bounds.getInt("min_section"));
		assertEquals(end, bounds.getInt("max_section"));
		assertFalse(root.containsKey("Heightmaps"));
		assertFalse(root.containsKey("isLightOn"));
		assertSame(sections, root.get("sections"));
	}

	@Test
	void lightBeyondTheBuildLimitDoesNotExtendTheBlend() {
		height(-4, 24);
		section(-5).putByteArray("BlockLight", new byte[2048]);
		section(0).put("block_states", new CompoundTag());
		section(20).putByteArray("SkyLight", new byte[2048]);
		checkBounds(-4, 20);
	}

	private void forceForest() {
		new ChunkFilter_21w43a.Biomes().forceBiome(data(), new BiomeRegistry.BiomeIdentifier("minecraft:forest"));
	}

	@Test
	void forcedBiomeBeforeBlendingKeepsOnlyInteriorPalettes() {
		height(-4, 24);
		CompoundTag lower = section(-5);
		lower.putByteArray("BlockLight", new byte[2048]);
		CompoundTag middle = section(0);
		middle.putByteArray("SkyLight", new byte[2048]);
		CompoundTag upper = section(20);
		upper.putByteArray("SkyLight", new byte[2048]);
		forceForest();
		assertFalse(lower.containsKey("biomes"));
		assertTrue(middle.containsKey("biomes"));
		assertFalse(upper.containsKey("biomes"));
		checkBounds(-4, 20);
	}

	@Test
	void forcedBiomeWithNoHeightKeepsLightOnlySections() {
		CompoundTag lower = section(-5);
		lower.putByteArray("SkyLight", new byte[2048]);
		CompoundTag light = section(20);
		light.putByteArray("BlockLight", new byte[2048]);
		CompoundTag terrain = section(19);
		terrain.putByteArray("BlockLight", new byte[2048]);
		terrain.put("block_states", new CompoundTag());
		forceForest();
		assertFalse(lower.containsKey("biomes"));
		assertFalse(light.containsKey("biomes"));
		assertTrue(terrain.containsKey("biomes"));
		checkBounds(-4, 20);
	}

	@Test
	void sparseTallDimensionKeepsItsFullRange() {
		height(-8, 40);
		section(0).put("biomes", new CompoundTag());
		checkBounds(-8, 32);
	}

	@Test
	void shortDimensionDoesNotInheritOverworldBounds() {
		height(0, 16);
		section(15).put("block_states", new CompoundTag());
		checkBounds(0, 16);
	}

	@Test
	void highestTerrainSectionIsIncludedWithoutProcessingRows() {
		root.putInt("yPos", -8);
		section(-8).put("block_states", new CompoundTag());
		section(31).put("block_states", new CompoundTag());
		checkBounds(-8, 32);
	}

	@Test
	void incompleteRowListDoesNotCutOffTerrain() {
		height(-4, 16);
		section(19).put("biomes", new CompoundTag());
		checkBounds(-4, 20);
	}

	@Test
	void emptySectionsWithoutHeightKeepThePreviousFallback() {
		checkBounds(-4, 20);
	}
}
