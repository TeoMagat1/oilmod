package com.oilmod.oil;

import com.mojang.serialization.Codec;
import com.oilmod.OilMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/** Saves how much oil was already pumped out of each deposit (key = "rx,rz"). */
public class OilData extends SavedData {
	public static final Codec<OilData> CODEC = Codec.unboundedMap(Codec.STRING, Codec.INT)
			.xmap(OilData::fromMap, d -> d.used);
	public static final SavedDataType<OilData> TYPE = new SavedDataType<>(OilMod.id("oil_deposits"),
			OilData::new, CODEC, null);

	private final Map<String, Integer> used;

	public OilData() {
		this.used = new HashMap<>();
	}

	private static OilData fromMap(Map<String, Integer> map) {
		OilData data = new OilData();
		data.used.putAll(map);
		return data;
	}

	public int getUsed(String key) {
		return used.getOrDefault(key, 0);
	}

	public void addUsed(String key, int amount) {
		used.merge(key, amount, Integer::sum);
		setDirty();
	}
}
