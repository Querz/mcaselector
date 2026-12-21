package net.querz.mcaselector.ui.dialog;

import net.querz.mcaselector.util.math.Bits;

import java.util.Objects;

// Unsigned fields in the array dialog are at most 32 bits wide.
record PackedArray(long[] words, int bits, boolean overlapping) {

	PackedArray {
		if (bits < 1 || bits > 32) {
			throw new IllegalArgumentException("invalid field width: " + bits);
		}
	}

	int size() {
		return overlapping
			? Math.toIntExact((long) words.length * 64 / bits)
			: Math.multiplyExact(words.length, 64 / bits);
	}

	long maxValue() {
		return (1L << bits) - 1;
	}

	private long start(int index) {
		Objects.checkIndex(index, size());
		// A partial trailing field must not affect the stride.
		if (overlapping) {
			return (long) index * bits;
		}
		int perWord = 64 / bits;
		return (long) (index / perWord) * 64 + (index % perWord) * bits;
	}

	long get(int index) {
		long start = start(index);
		int word = (int) (start / 64);
		int shift = (int) (start % 64);
		long result = words[word] >>> shift;
		if (shift + bits > 64) {
			result |= words[word + 1] << (64 - shift);
		}
		return result & maxValue();
	}

	void set(int index, long value) {
		if (value < 0 || value > maxValue()) {
			throw new IllegalArgumentException("value does not fit field: " + value);
		}
		long start = start(index);
		int word = (int) (start / 64);
		int shift = (int) (start % 64);
		words[word] = Bits.setBits(value, words[word], shift, Math.min(shift + bits, 64));
		if (shift + bits > 64) {
			words[word + 1] = Bits.setBits(value >>> (64 - shift), words[word + 1], 0, shift + bits - 64);
		}
	}
}
