import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import AdmZip from 'adm-zip';

/**
 * Minecraft's own block states, models, block and item textures and English names, for scenes and icons of vanilla blocks. They are
 * read from the Minecraft client jar that NeoForge's Gradle build downloads (or MINECRAFT_CLIENT_JAR) and extracted
 * once into .generated/vanilla/<version>. Returns the assets folder, or undefined (with a warning) without the jar.
 */
/** Changes when the extracted files change, so that an older extraction is redone */
const MARKER = '.complete-2';

export function vanillaAssets(repoRoot: string, cacheDir: string): string | undefined {
  const props = fs.readFileSync(path.join(repoRoot, 'gradle.properties'), 'utf8');
  const version = props.match(/^minecraft_version=(.*)$/m)?.[1].trim();
  if (!version) return undefined;
  const target = path.join(cacheDir, version);
  const assets = path.join(target, 'assets');
  if (fs.existsSync(path.join(target, MARKER))) return assets;

  const jar =
    process.env.MINECRAFT_CLIENT_JAR ??
    path.join(os.homedir(), '.gradle/caches/neoformruntime/artifacts', `minecraft_${version}_client.jar`);
  if (!fs.existsSync(jar)) {
    console.warn(
      `[mod-data] Minecraft ${version} client jar not found at ${jar}: vanilla blocks have no textures. ` +
        'Run a Gradle task of a mod once (for example ./gradlew :fab-core:compileJava) or set MINECRAFT_CLIENT_JAR.',
    );
    return undefined;
  }
  fs.rmSync(target, {recursive: true, force: true});
  const wanted = /^assets\/minecraft\/(blockstates\/|models\/|textures\/(block|item)\/|lang\/en_us\.json$)/;
  for (const entry of new AdmZip(jar).getEntries()) {
    if (entry.isDirectory || !wanted.test(entry.entryName)) continue;
    const file = path.join(target, entry.entryName);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, entry.getData());
  }
  fs.writeFileSync(path.join(target, MARKER), jar);
  return assets;
}
