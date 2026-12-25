Mallard Guard overrides

To use your client settings as the values the server applies to players, copy
config/mallard_guard/client.toml here as client.toml. On a dedicated server,
copy the client.toml from your Minecraft installation to this server's
config/mallard_guard/overrides/ folder. Turn overrides on in game as an OP.

When this file exists, it supplies the values in the Overrides category.
For Punchy presets and motion, also copy animations/config.toml into overrides/animations/config.toml.
Applying changes in the Overrides category also updates the copied files.
Categories that are not applied to players are not sent to them; players keep
their own values there. The original client file is not changed.
