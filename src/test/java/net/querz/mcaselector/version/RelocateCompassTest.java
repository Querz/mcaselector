package net.querz.mcaselector.version;

import net.querz.mcaselector.util.point.Point3i;
import net.querz.mcaselector.version.java_1_18.ChunkFilter_21w43a;
import net.querz.mcaselector.version.java_1_20.ChunkFilter_24w10a;
import net.querz.nbt.CompoundTag;
import net.querz.nbt.ListTag;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class RelocateCompassTest {

	private final CompoundTag root = new CompoundTag();
	private final ListTag items = new ListTag();
	private final Point3i offset = new Point3i(16, 16, -32);

	RelocateCompassTest() {
		root.putInt("xPos", 0);
		root.putInt("zPos", 0);
		ListTag blockEntities = new ListTag();
		root.put("block_entities", blockEntities);
		CompoundTag chest = new CompoundTag();
		chest.putString("id", "minecraft:chest");
		chest.putInt("x", 4);
		chest.putInt("y", 64);
		chest.putInt("z", 5);
		chest.put("Items", items);
		blockEntities.add(chest);
	}

	@Test
	void movesLegacyLodestonePositionInChest() {
		CompoundTag tag = new CompoundTag();
		CompoundTag pos = new CompoundTag();
		pos.putInt("X", 3);
		pos.putInt("Y", 64);
		pos.putInt("Z", 5);
		tag.put("LodestonePos", pos);
		addCompass().put("tag", tag);

		new ChunkFilter_21w43a.Relocate().relocate(root, offset);

		assertEquals(19, pos.getInt("X"));
		assertEquals(80, pos.getInt("Y"));
		assertEquals(-27, pos.getInt("Z"));
	}

	@Test
	void movesTargetAfterCompassWithoutTarget() {
		CompoundTag unbound = addTracker();
		CompoundTag target = new CompoundTag();
		target.putString("dimension", "minecraft:overworld");
		target.putIntArray("pos", new int[]{3, 64, 5});
		addTracker().put("target", target);

		new ChunkFilter_24w10a.Relocate().relocate(root, offset);

		assertFalse(unbound.containsKey("target"));
		assertArrayEquals(new int[]{19, 80, -27}, target.getIntArray("pos"));
	}

	private CompoundTag addCompass() {
		CompoundTag item = new CompoundTag();
		item.putString("id", "minecraft:compass");
		item.putByte("Slot", (byte) items.size());
		items.add(item);
		return item;
	}

	private CompoundTag addTracker() {
		CompoundTag components = new CompoundTag();
		CompoundTag tracker = new CompoundTag();
		components.put("minecraft:lodestone_tracker", tracker);
		addCompass().put("components", components);
		return tracker;
	}
}
