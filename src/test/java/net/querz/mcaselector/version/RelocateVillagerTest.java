package net.querz.mcaselector.version;

import net.querz.mcaselector.util.point.Point3i;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RelocateVillagerTest {

	@BeforeAll
	static void init() {
		VersionHandler.init();
	}

	// 1.14, 1.15
	@ParameterizedTest
	@ValueSource(ints = {1952, 2225})
	void plainMemories(int dataVersion) {
		check(dataVersion, false, "minecraft:home", "minecraft:job_site", "minecraft:meeting_point");
	}

	// 1.16, 1.17, 1.18, 1.21.5, 1.21.11, 26.3-snapshot-3
	@ParameterizedTest
	@ValueSource(ints = {2566, 2724, 2860, 4325, 4671, 5001})
	void wrappedMemories(int dataVersion) {
		check(dataVersion, true, "minecraft:home", "minecraft:job_site", "minecraft:potential_job_site", "minecraft:meeting_point");
	}

	private void check(int dataVersion, boolean wrapped, String... names) {
		CompoundTag memories = new CompoundTag();
		for (String name : names) {
			CompoundTag globalPos = new CompoundTag();
			globalPos.putString("dimension", "minecraft:overworld");
			globalPos.putIntArray("pos", new int[]{10, 64, -20});
			CompoundTag memory = globalPos;
			if (wrapped) {
				memory = new CompoundTag();
				memory.put("value", globalPos);
			}
			memories.put(name, memory);
		}
		CompoundTag brain = new CompoundTag();
		brain.put("memories", memories);
		CompoundTag villager = new CompoundTag();
		villager.putString("id", "minecraft:villager");
		villager.put("Brain", brain);
		ListTag entities = new ListTag();
		entities.add(villager);

		CompoundTag root = new CompoundTag();
		Point3i offset = new Point3i(512, 16, -1024);
		// entities have their own region files since 20w45a
		if (dataVersion < 2681) {
			CompoundTag level = new CompoundTag();
			level.putInt("xPos", 0);
			level.putInt("zPos", -2);
			level.put("Entities", entities);
			root.put("Level", level);
			assertTrue(VersionHandler.getImpl(dataVersion, ChunkFilter.Relocate.class).relocate(root, offset));
		} else {
			root.putIntArray("Position", new int[]{0, -2});
			root.put("Entities", entities);
			assertTrue(VersionHandler.getImpl(dataVersion, ChunkFilter.RelocateEntities.class).relocate(root, offset));
		}

		for (String name : names) {
			CompoundTag memory = memories.getCompound(name);
			int[] pos = (wrapped ? memory.getCompound("value") : memory).getIntArray("pos");
			assertArrayEquals(new int[]{522, 80, -1044}, pos, name);
		}
	}
}
