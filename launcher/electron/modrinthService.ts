import fs from 'node:fs';
import path from 'node:path';

export interface ModrinthSearchHit {
  project_id: string;
  slug: string;
  title: string;
  description: string;
  downloads: number;
  icon_url?: string;
  versions: string[];
}

export async function searchModrinthMods(
  query: string,
  mcVersion: string
): Promise<ModrinthSearchHit[]> {
  const facets = encodeURIComponent(
    JSON.stringify([['project_type:mod'], ['categories:fabric'], [`versions:${mcVersion}`]])
  );
  const url = `https://api.modrinth.com/v2/search?query=${encodeURIComponent(query)}&facets=${facets}&limit=20`;
  const res = await fetch(url, {
    headers: { 'User-Agent': '7xair-Client-Launcher/2.4.0' },
  });
  if (!res.ok) throw new Error(`Modrinth API error: ${res.status}`);
  const payload = await res.json();
  return payload.hits ?? [];
}

export async function installModrinthProject(
  projectId: string,
  mcVersion: string,
  instanceDir: string
): Promise<string> {
  const versionsUrl = `https://api.modrinth.com/v2/project/${projectId}/version?loaders=["fabric"]&game_versions=["${mcVersion}"]`;
  const res = await fetch(versionsUrl, {
    headers: { 'User-Agent': '7xair-Client-Launcher/2.4.0' },
  });
  if (!res.ok) throw new Error('Unable to resolve compatible Fabric mod version');
  const versions = await res.json();
  const primaryFile = versions?.[0]?.files?.find((f: { primary: boolean }) => f.primary) ?? versions?.[0]?.files?.[0];
  if (!primaryFile?.url) throw new Error(`No compatible file found for ${mcVersion}`);

  const modBytes = Buffer.from(await (await fetch(primaryFile.url)).arrayBuffer());
  const dest = path.join(instanceDir, 'mods', primaryFile.filename);
  fs.mkdirSync(path.dirname(dest), { recursive: true });
  fs.writeFileSync(dest, modBytes);
  return dest;
}
