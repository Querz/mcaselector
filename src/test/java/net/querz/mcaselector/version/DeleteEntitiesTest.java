package net.querz.mcaselector.version;

import net.querz.mcaselector.changer.fields.DeleteEntitiesField;
import net.querz.mcaselector.io.mca.ChunkData;
import net.querz.mcaselector.io.mca.EntitiesChunk;
import net.querz.mcaselector.io.mca.RegionChunk;
import net.querz.mcaselector.util.point.Point2i;
import net.querz.mcaselector.util.range.Range;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class DeleteEntitiesTest {

	@BeforeAll
	static void init() {
		VersionHandler.init();
	}

	@ParameterizedTest
	@ValueSource(ints = {2730, 3465})
	void clearsSeparateEntitiesAndProtoEntities(int version) {
		RegionChunk region = new RegionChunk(new Point2i());
		CompoundTag root = new CompoundTag();
		root.putInt("DataVersion", version);
		ListTag protoEntities = entitiesAt(64);
		if (version == 2730) {
			CompoundTag level = new CompoundTag();
			level.put("Entities", protoEntities);
			root.put("Level", level);
		} else {
			root.put("entities", protoEntities);
		}
		region.setData(root);
		ListTag entities = entitiesAt(32);

		new DeleteEntitiesField().change(new ChunkData(region, null, entityChunk(version, entities), true));

		assertTrue(entities.isEmpty());
		assertTrue(protoEntities.isEmpty());
	}

	@Test
	void deletesOnlyEntitiesInMatchingSections() {
		ListTag entities = entitiesAt(-16.5, -0.5, 0, 16);
		ChunkData data = new ChunkData(null, null, entityChunk(3465, entities), true);
		VersionHandler.getImpl(data, ChunkFilter.Entities.class)
			.deleteEntities(data, List.of(new Range(-1, 0), new Range(0, 0)));

		assertEquals(2, entities.size());
		assertEquals(-16.5, entities.getCompound(0).getList("Pos").getDouble(1));
		assertEquals(16, entities.getCompound(1).getList("Pos").getDouble(1));
	}

	private static EntitiesChunk entityChunk(int version, ListTag entities) {
		EntitiesChunk chunk = new EntitiesChunk(new Point2i());
		CompoundTag root = new CompoundTag();
		root.putInt("DataVersion", version);
		root.put("Entities", entities);
		chunk.setData(root);
		return chunk;
	}

	private static ListTag entitiesAt(double... heights) {
		ListTag entities = new ListTag();
		for (double y : heights) {
			ListTag pos = new ListTag();
			pos.addDouble(0);
			pos.addDouble(y);
			pos.addDouble(0);
			CompoundTag entity = new CompoundTag();
			entity.put("Pos", pos);
			entities.add(entity);
		}
		return entities;
	}
}
