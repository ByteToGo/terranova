# Ownership

Read src/main/resources/fabric.mod.json for entry points and mixin configs. Look under src/main/java/tech/bytetogo for common initialization, generator hooks and decoration. Rendering and datagen entry points live under src/client/java/tech/bytetogo/client.

Use gradle.properties for versions and mise.toml for local tasks. The design baseline is Fabric for Minecraft 26.4.1 on Java 25. Verify the checkout before applying API examples.

Registry data lives under src/main/resources/data and assets under src/main/resources/assets. Check the source of generated data before editing. The optional .reference directory is a local read-only vanilla reference.
