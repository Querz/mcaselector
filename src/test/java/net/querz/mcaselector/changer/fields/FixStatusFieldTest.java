package net.querz.mcaselector.changer.fields;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.VersionHandler;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FixStatusFieldTest {

	@BeforeAll
	static void init() {
		VersionHandler.init();
	}

	@Test
	void repairsChunksWithSectionsAcrossLayouts() {
		assertEquals("full", apply(2843, "empty", true).getString("Status"));
		assertEquals("full", apply(2844, "empty", true).getString("Status"));
		assertEquals("minecraft:full", apply(3465, "minecraft:empty", true).getString("Status"));
	}

	@Test
	void skipsMissingStatusAndChunksWithoutTerrain() {
		assertFalse(apply(3465, null, true).containsKey("Status"));
		assertEquals("empty", apply(3465, "empty", false).getString("Status"));
		assertEquals("minecraft:spawn", apply(3465, "minecraft:spawn", true).getString("Status"));
	}

	private static CompoundTag apply(int version, String status, boolean populated) {
		CompoundTag root = new CompoundTag();
		root.putInt("DataVersion", version);
		CompoundTag body = root;
		if (version < 2844) {
			body = new CompoundTag();
			root.put("Level", body);
		}
		if (status != null) {
			body.putString("Status", status);
		}
		ListTag sections = new ListTag();
		if (populated) {
			sections.add(new CompoundTag());
		}
		body.put(version < 2844 ? "Sections" : "sections", sections);

		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		new FixStatusField().change(new ChunkData(chunk, null, null, true));
		return body;
	}
}
