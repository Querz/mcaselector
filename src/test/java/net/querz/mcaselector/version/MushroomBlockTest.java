package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_9.ChunkFilter_15w32a;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

class MushroomBlockTest {

	@Test
	void distinguishCapsAndStems() {
		check(99, "minecraft:brown_mushroom_block");
		check(100, "minecraft:red_mushroom_block");
	}

	private void check(int id, String cap) {
		ChunkFilter.Blocks filter = new ChunkFilter_15w32a.Blocks();
		CompoundTag root = new CompoundTag();
		CompoundTag level = new CompoundTag();
		root.put("Level", level);
		ListTag sections = new ListTag();
		level.put("Sections", sections);
		CompoundTag section = new CompoundTag();
		sections.add(section);
		byte[] blocks = new byte[4096];
		Arrays.fill(blocks, (byte) id);
		section.putByteArray("Blocks", blocks);
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		ChunkData data = new ChunkData(chunk, null, null, true);

		for (int meta = 0; meta < 16; meta++) {
			byte[] values = new byte[2048];
			Arrays.fill(values, (byte) (meta | meta << 4));
			section.putByteArray("Data", values);
			String state = id + ":" + meta;
			boolean isCap = meta <= 9 || meta == 14;
			boolean isStem = meta == 10 || meta == 15;
			assertEquals(isCap, filter.matchBlockNames(data, List.of(cap)), state);
			assertEquals(isStem, filter.matchAnyBlockName(data, List.of("minecraft:mushroom_stem")), state);
			assertEquals(isCap ? 4096 : 0, filter.getBlockAmount(data, new String[]{cap}), state);
			assertEquals(isStem ? 4096 : 0, filter.getBlockAmount(data, new String[]{"minecraft:mushroom_stem"}), state);
		}
	}
}
