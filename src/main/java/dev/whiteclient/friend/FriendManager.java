package dev.whiteclient.friend;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class FriendManager {
	private final Set<String> friends = new HashSet<>();

	public void add(String name) {
		String normalized = normalize(name);
		if (normalized != null) {
			friends.add(normalized);
		}
	}

	public void remove(String name) {
		String normalized = normalize(name);
		if (normalized != null) {
			friends.remove(normalized);
		}
	}

	public boolean isFriend(String name) {
		String normalized = normalize(name);
		return normalized != null && friends.contains(normalized);
	}

	public Set<String> getAll() {
		return Set.copyOf(friends);
	}

	private static String normalize(String name) {
		if (name == null) {
			return null;
		}
		String normalized = name.trim().toLowerCase(Locale.ROOT);
		return normalized.isEmpty() ? null : normalized;
	}
}
