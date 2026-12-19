package dev.nexzor;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashSet;
import java.util.Set;

public final class FeatureGuard {

	private static final Logger LOGGER = LoggerFactory.getLogger("nexzor");
	private static final Set<String> LOGGED = new HashSet<>();

	private FeatureGuard() {
	}

	// a failing feature logs one warning and is left disabled by its caller
	public static synchronized void logOnce(String feature, Throwable error) {
		if (LOGGED.add(feature)) {
			LOGGER.warn("Nexzor: {} is disabled for this session after an error: {}", feature, error.toString());
		}
	}
}
