import fs from 'node:fs';
import path from 'node:path';

export interface InstanceRecord {
  id: string;
  name: string;
  mcVersion: '1.21.11' | '26.2' | string;
  loader: 'fabric';
  instanceDir: string;
  ramMb: number;
  autoInject7xair: boolean;
  jvmProfile: 'zgc-low-latency' | 'g1gc-balanced';
}

const SUPPORTED_BUNDLED_VERSIONS: Record<string, string> = {
  '1.21.11': '7xair-ingame-1.21.11.jar',
  '26.2': '7xair-ingame-26.2.jar',
};

/**
 * Resolves the bundled 7xair In-Game Client JAR and synchronizes it into
 * the target instance's /mods directory before every launch.
 */
export function ensure7xairIngameInjected(
  instance: InstanceRecord,
  bundledModsRoot: string
): { injectedJarPath: string; jvmArgs: string[] } {
  const modsDir = path.join(instance.instanceDir, 'mods');
  fs.mkdirSync(modsDir, { recursive: true });

  // Clean stale 7xair jars from earlier updates
  for (const file of fs.readdirSync(modsDir)) {
    if (file.startsWith('7xair-ingame-') && file.endsWith('.jar')) {
      fs.unlinkSync(path.join(modsDir, file));
    }
  }

  const jarFilename =
    SUPPORTED_BUNDLED_VERSIONS[instance.mcVersion] ?? '7xair-ingame-1.21.11.jar';
  const sourceJar = path.join(bundledModsRoot, jarFilename);
  const targetJar = path.join(modsDir, jarFilename);

  if (fs.existsSync(sourceJar)) {
    fs.copyFileSync(sourceJar, targetJar);
  }

  const jvmArgs = buildOptimizedJvmArgs(instance.ramMb, instance.jvmProfile);
  return { injectedJarPath: targetJar, jvmArgs };
}

export function buildOptimizedJvmArgs(
  ramMb: number,
  profile: 'zgc-low-latency' | 'g1gc-balanced'
): string[] {
  const base = [
    `-Xms${Math.min(ramMb, 2048)}M`,
    `-Xmx${ramMb}M`,
    '-XX:+UnlockExperimentalVMOptions',
    '-XX:+AlwaysPreTouch',
    '-D7xair.client.autoinject=true',
    '-D7xair.render.hudBatching=true',
    '-D7xair.memory.offHeapPool=true',
  ];

  if (profile === 'zgc-low-latency') {
    return [
      ...base,
      '-XX:+UseZGC',
      '-XX:+ZGenerational',
      '-XX:SoftMaxHeapSize=' + Math.floor(ramMb * 0.85) + 'M',
    ];
  }

  return [
    ...base,
    '-XX:+UseG1GC',
    '-XX:G1NewSizePercent=20',
    '-XX:G1ReservePercent=15',
    '-XX:MaxGCPauseMillis=25',
    '-XX:G1HeapRegionSize=32M',
  ];
}
