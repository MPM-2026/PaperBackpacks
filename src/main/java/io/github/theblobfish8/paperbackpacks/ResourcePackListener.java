package io.github.theblobfish8.paperbackpacks;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Sends the resource pack to players when they join and logs the result.
 * <p>
 * stolen from AnythingSandwich
 */
final class ResourcePackListener implements Listener {

	// A fixed UUID that identifies THIS pack. Keep it constant between versions
	// of the same pack so you can replace/remove it later. Generate your own once.
	private static final UUID PACK_ID =
			UUID.fromString("89343cec-52f8-4cd1-bac1-696dad76e4cd");

	// Direct download link to the zip (see the GitHub steps).
	private static final String PACK_URL =
			"https://raw.githubusercontent.com/MPM-2026/PaperBackpacksResourcePack/refs/heads/main/PaperBackpacks.zip";

	// SHA-1 of that exact zip, as 40 hex characters (lowercase, no spaces).
//	private static final String PACK_SHA1 = "e4ed901c355775c627a526c695bfdedf7d3bc70f";

	// Text shown on the download screen.
	private static final String PROMPT = "Download the backpack pack to see custom items instead of just sticks for backpacks";

	private static final String PACK_NAME = "PaperBackpacks";

	// true = players who decline are disconnected. false = the pack is optional.
	private static final boolean REQUIRED = true;

	// The hash is computed in the background. 'volatile' makes the value written
	// by the async thread visible to the main thread right away.
	private volatile byte[] packHash;

	private final PaperBackpacks plugin;

	public ResourcePackListener(PaperBackpacks plugin) {
		this.plugin = plugin;

		// Hash the pack off the main thread so a slow download can't freeze the server.
		Bukkit.getScheduler().runTaskAsynchronously(plugin, this::computeHash);
	}

	/**
	 * Downloads the zip from PACK_URL and stores its SHA-1. Runs asynchronously.
	 */
	private void computeHash() {
		try {
			// GitHub release links redirect to another host, so follow redirects.
			HttpClient client = HttpClient.newBuilder()
					.followRedirects(HttpClient.Redirect.NORMAL)
					.build();
			HttpRequest request = HttpRequest.newBuilder(URI.create(PACK_URL)).GET().build();
			HttpResponse<InputStream> response =
					client.send(request, HttpResponse.BodyHandlers.ofInputStream());

			if (response.statusCode() != 200) {
				plugin.getLogger().severe(PACK_NAME + " download failed, HTTP " + response.statusCode());
				return;
			}

			// Stream through the digest so the whole file is never held in memory.
			MessageDigest sha1 = MessageDigest.getInstance("SHA-1");
			try (InputStream in = new DigestInputStream(response.body(), sha1)) {
				in.transferTo(java.io.OutputStream.nullOutputStream()); // discard bytes, keep hash
			}
			packHash = sha1.digest();
			plugin.getLogger().info(PACK_NAME + " pack SHA-1 computed.");
		} catch (Exception e) {
			plugin.getLogger().severe(PACK_NAME + "Could not compute pack hash: " + e);
		}
	}

	/**
	 * Runs whenever a player joins: send them the pack.
	 */
	@EventHandler
	public void onJoin(PlayerJoinEvent event) {
		byte[] hash = packHash;
		if (hash == null) {
			// The async hash isn't ready (or failed), so skip rather than send a bad hash.
			plugin.getLogger().warning(PACK_NAME + " hash not ready; not sending pack to "
					+ event.getPlayer().getName());
			return;
		}
		Player player = event.getPlayer();
		player.addResourcePack(PACK_ID, PACK_URL, hash, PROMPT, REQUIRED);
	}

	/**
	 * Called as the player's client reports progress (accepted, loaded, failed...).
	 */
	@EventHandler
	public void onPackStatus(PlayerResourcePackStatusEvent event) {
		// Several packs can be active, so ignore status events for other packs.
		if (!PACK_ID.equals(event.getID())) {
			return;
		}

		switch (event.getStatus()) {
			case SUCCESSFULLY_LOADED ->
					plugin.getLogger().info(event.getPlayer().getName() + " loaded the " + PACK_NAME + " pack.");
			case DECLINED, FAILED_DOWNLOAD, FAILED_RELOAD, INVALID_URL ->
					plugin.getLogger().warning(event.getPlayer().getName()
							+ " did not load the " + PACK_NAME + " pack: " + event.getStatus());
			default -> {
				// ACCEPTED, DOWNLOADED, DISCARDED: nothing to do.
			}
		}
	}
}