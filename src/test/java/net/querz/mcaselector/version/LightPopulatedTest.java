package net.querz.mcaselector.version;

import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.version.java_1_9.ChunkFilter_15w32a;
import net.querz.nbt.ByteTag;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.LongTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class LightPopulatedTest {

	private final ChunkFilter.Light light = new ChunkFilter_15w32a.Light();
	private final CompoundTag level = new CompoundTag();
	private final ChunkData data;

	LightPopulatedTest() {
		CompoundTag root = new CompoundTag();
		root.put("Level", level);
		RegionChunk chunk = new RegionChunk(new Point2i(0, 0));
		chunk.setData(root);
		data = new ChunkData(chunk, null, null, true);
	}

	@Test
	void writesAndReadsBothByteValues() {
		assertNull(light.getLightPopulated(data));
		for (byte value = 0; value <= 1; value++) {
			light.setLightPopulated(data, value);
			assertInstanceOf(ByteTag.class, level.get("LightPopulated"));
			assertEquals(value, light.getLightPopulated(data).asByte());
		}
	}

	@Test
	void readsPreviouslyWrittenLongFlagsWithoutChangingTheChunk() {
		for (byte value = 0; value <= 1; value++) {
			level.putLong("LightPopulated", value);
			assertEquals(value, light.getLightPopulated(data).asByte());
			assertInstanceOf(LongTag.class, level.get("LightPopulated"));
		}
		level.putLong("LightPopulated", 257);
		assertNull(light.getLightPopulated(data));
	}
}
