package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_13.ChunkFilter_17w47a;
import net.querz.mcaselector.version.java_1_17.ChunkFilter_21w06a;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w37a;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w43a;
import net.querz.mcaselector.version.java_26.ChunkFilter_26_3_snapshot_7;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockReplacementTest {

	@Test
	void matchingUsesOriginalNamesAndMapOrder() {
		check(new ChunkFilter_17w47a.Blocks(), 1631);
		check(new ChunkFilter_21w37a.Blocks(), 2834);
		check(new ChunkFilter_21w43a.Blocks(), 3465);
		check(new ChunkFilter_26_3_snapshot_7.Blocks(), 5141);
	}

	@Test
	void readsSectionsDirectlyInsideLevelIn21w06a() {
		check(new ChunkFilter_21w06a.Blocks(), 2694);
	}

	private void check(ChunkFilter.Blocks filter, int version) {
		CompoundTag root = new CompoundTag();
		root.putInt("DataVersion", version);
		boolean nested = version < 2844;
		CompoundTag body = nested ? new CompoundTag() : root;
		if (nested) {
			root.put("Level", body);
		}
		body.putInt("xPos", 0);
		body.putInt("zPos", 0);
		ListTag sections = new ListTag();
		body.put(nested ? "Sections" : "sections", sections);
		CompoundTag section = new CompoundTag();
		section.putByte("Y", (byte) 0);
		sections.add(section);
		ListTag palette = new ListTag();
		for (String name : new String[]{"minecraft:stone", "minecraft:andesite", "minecraft:stone_bricks"}) {
			if (version >= 5009) {
				palette.addString(name);
			} else {
				CompoundTag state = new CompoundTag();
				state.putString("Name", name);
				palette.add(state);
			}
		}
		long[] indices = new long[256];
		indices[0] = 0x210;
		if (version < 2834) {
			section.put("Palette", palette);
			section.putLongArray("BlockStates", indices);
		} else {
			CompoundTag states = new CompoundTag();
			states.put("palette", palette);
			states.putLongArray("data", indices);
			section.put("block_states", states);
		}
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		ChunkData data = new ChunkData(chunk, null, null, true);

		Map<String, ChunkFilter.BlockReplaceData> rules = new LinkedHashMap<>();
		rules.put("minecraft:(stone|andesite)", new ChunkFilter.BlockReplaceData("minecraft:dirt"));
		rules.put("minecraft:stone", new ChunkFilter.BlockReplaceData("minecraft:quartz_block"));
		rules.put("minecraft:quartz_block", new ChunkFilter.BlockReplaceData("minecraft:diamond_block"));
		filter.replaceBlocks(data, rules);
		assertEquals(4094, filter.getBlockAmount(data, new String[]{"minecraft:quartz_block"}), "version " + version);
		assertEquals(1, filter.getBlockAmount(data, new String[]{"minecraft:dirt"}));
		assertEquals(1, filter.getBlockAmount(data, new String[]{"minecraft:stone_bricks"}));

		// Reusing the filter with another rule must also forget negative matches.
		filter.replaceBlocks(data, Map.of("minecraft:stone_bricks", new ChunkFilter.BlockReplaceData("minecraft:sand")));
		assertEquals(1, filter.getBlockAmount(data, new String[]{"minecraft:sand"}));
	}
}
