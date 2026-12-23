import crypto from 'node:crypto';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import AdmZip from 'adm-zip';

/**
 * Minecraft's own block states, models, block and item textures and English names, for scenes and icons of vanilla blocks. They are
 * read from the Minecraft client jar that NeoForge's Gradle build downloads (or MINECRAFT_CLIENT_JAR), or without one
 * from Mojang's server, and extracted once into .generated/vanilla/<version>. Returns the assets folder, or undefined
 * (with a warning) without the jar.
 */
/** Changes when the extracted files change, so that an older extraction is redone */
const MARKER = '.complete-2';

export async function vanillaAssets(repoRoot: string, cacheDir: string): Promise<string | undefined> {
  const props = fs.readFileSync(path.join(repoRoot, 'gradle.properties'), 'utf8');
  const version = props.match(/^minecraft_version=(.*)$/m)?.[1].trim();
  if (!version) return undefined;
  const target = path.join(cacheDir, version);
  const assets = path.join(target, 'assets');
  if (fs.existsSync(path.join(target, MARKER))) return assets;

  const jar =
    process.env.MINECRAFT_CLIENT_JAR ??
    path.join(os.homedir(), '.gradle/caches/neoformruntime/artifacts', `minecraft_${version}_client.jar`);
  let source: string | Buffer = jar;
  if (!fs.existsSync(jar)) {
    try {
      source = await downloadClient(version);
    } catch (error) {
      console.warn(
        `[mod-data] Minecraft ${version} client jar not found at ${jar} and not downloaded (${error}): vanilla blocks ` +
          'have no textures. Run a Gradle task of a mod once (for example ./gradlew :fab-core:compileJava) or set MINECRAFT_CLIENT_JAR.',
      );
      return undefined;
    }
  }
  fs.rmSync(target, {recursive: true, force: true});
  const wanted = /^assets\/minecraft\/(blockstates\/|models\/|textures\/(block|item)\/|lang\/en_us\.json$)/;
  for (const entry of new AdmZip(source).getEntries()) {
    if (entry.isDirectory || !wanted.test(entry.entryName)) continue;
    const file = path.join(target, entry.entryName);
    fs.mkdirSync(path.dirname(file), {recursive: true});
    fs.writeFileSync(file, entry.getData());
  }
  fs.writeFileSync(path.join(target, MARKER), jar);
  return assets;
}

/** The client jar as the game's launcher downloads it. */
async function downloadClient(version: string): Promise<Buffer> {
  const get = async (url: string) => {
    const response = await fetch(url);
    if (!response.ok) throw new Error(`${url}: ${response.status}`);
    return response;
  };
  const manifest: any = await (await get('https://piston-meta.mojang.com/mc/game/version_manifest_v2.json')).json();
  const entry = manifest.versions.find((v: {id: string}) => v.id === version);
  if (!entry) throw new Error(`no version ${version}`);
  const {client} = ((await (await get(entry.url)).json()) as any).downloads;
  const jar = Buffer.from(await (await get(client.url)).arrayBuffer());
  if (crypto.createHash('sha1').update(jar).digest('hex') !== client.sha1) throw new Error('wrong checksum');
  return jar;
}
