/** Title-cases the path of an id that no lang file names, for example minecraft:wheat_seeds -> Wheat Seeds. */
export function fallbackItemName(id: string): string {
  const path = id.includes(':') ? id.split(':')[1] : id;
  return path
    .split(/[_/]/)
    .map((w) => w.charAt(0).toUpperCase() + w.slice(1))
    .join(' ');
}
