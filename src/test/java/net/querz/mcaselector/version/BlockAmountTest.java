package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w37a;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w43a;
import net.querz.mcaselector.version.java_26.ChunkFilter_26_3_snapshot_7;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class BlockAmountTest {

	@Test
	void nestedSections() {
		check(new ChunkFilter_21w37a.Blocks(), true, false);
	}

	@Test
	void rootSections() {
		check(new ChunkFilter_21w43a.Blocks(), false, false);
	}

	@Test
	void stringPalette() {
		check(new ChunkFilter_26_3_snapshot_7.Blocks(), false, true);
	}

	private void check(ChunkFilter.Blocks filter, boolean nested, boolean strings) {
		CompoundTag root = new CompoundTag();
		CompoundTag body = nested ? new CompoundTag() : root;
		if (nested) {
			root.put("Level", body);
		}
		ListTag sections = new ListTag();
		body.put(nested ? "Sections" : "sections", sections);
		CompoundTag section = new CompoundTag();
		sections.add(section);
		CompoundTag states = new CompoundTag();
		section.put("block_states", states);
		ListTag palette = new ListTag();
		states.put("palette", palette);
		addBlock(palette, "minecraft:deepslate", strings);

		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		ChunkData data = new ChunkData(chunk, null, null, true);
		String[] blocks = {"minecraft:deepslate"};
		assertEquals(0, filter.getBlockAmount(data, new String[]{"minecraft:sand"}));
		assertEquals(4096, filter.getBlockAmount(data, blocks));

		addBlock(palette, "minecraft:sand", strings);
		assertEquals(0, filter.getBlockAmount(data, blocks));
		long[] indices = new long[256];
		indices[0] = 1;
		states.putLongArray("data", indices);
		assertEquals(4095, filter.getBlockAmount(data, blocks));
	}

	private void addBlock(ListTag palette, String name, boolean strings) {
		if (strings) {
			palette.addString(name);
		} else {
			CompoundTag block = new CompoundTag();
			block.putString("Name", name);
			palette.add(block);
		}
	}
}
