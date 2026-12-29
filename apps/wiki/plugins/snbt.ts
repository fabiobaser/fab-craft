/**
 * A reader for SNBT, the text form of Minecraft's NBT, as GuideME's structure files use it. Numbers lose their type
 * suffix (1b, 1.0f) and become JavaScript numbers; typed arrays ([I; 1, 2]) become arrays. Entries may also be separated by
 * line breaks alone, as in the files of the FTB mods.
 */
export function parseSnbt(text: string): any {
  let i = 0;
  const ws = () => {
    while (i < text.length && /\s/.test(text[i])) i++;
  };
  const fail = (what: string): never => {
    throw new Error(`SNBT: ${what} at ${i}: ${text.slice(Math.max(0, i - 20), i + 20)}`);
  };

  function value(): any {
    ws();
    const c = text[i];
    if (c === '{') return compound();
    if (c === '[') return list();
    if (c === '"' || c === "'") return quoted();
    return scalar();
  }

  function compound(): Record<string, any> {
    i++;
    const result: Record<string, any> = {};
    ws();
    if (text[i] === '}') {
      i++;
      return result;
    }
    for (;;) {
      ws();
      const key = text[i] === '"' || text[i] === "'" ? quoted() : bare();
      ws();
      if (text[i] !== ':') fail('expected :');
      i++;
      result[key] = value();
      ws();
      if (text[i] === ',') {
        i++;
        ws();
        if (text[i] === '}') {
          i++;
          return result;
        }
        continue;
      }
      if (text[i] === '}') {
        i++;
        return result;
      }
      if (i >= text.length) fail('expected , or }');
    }
  }

  function list(): any[] {
    i++;
    ws();
    if (/[BIL]/.test(text[i]) && text[i + 1] === ';') i += 2;
    const result: any[] = [];
    ws();
    if (text[i] === ']') {
      i++;
      return result;
    }
    for (;;) {
      result.push(value());
      ws();
      if (text[i] === ',') {
        i++;
        ws();
        if (text[i] === ']') {
          i++;
          return result;
        }
        continue;
      }
      if (text[i] === ']') {
        i++;
        return result;
      }
      if (i >= text.length) fail('expected , or ]');
    }
  }

  function quoted(): string {
    const quote = text[i++];
    let result = '';
    while (i < text.length && text[i] !== quote) {
      if (text[i] === '\\') i++;
      result += text[i++];
    }
    i++;
    return result;
  }

  function bare(allowColon = false): string {
    const start = i;
    const allowed = allowColon ? /[A-Za-z0-9._+\-:]/ : /[A-Za-z0-9._+\-]/;
    while (i < text.length && allowed.test(text[i])) i++;
    if (i === start) fail('expected a name');
    return text.slice(start, i);
  }

  function scalar(): any {
    const token = bare(true);
    if (token === 'true') return true;
    if (token === 'false') return false;
    const number = token.match(/^([+-]?(?:\d+\.?\d*|\.\d+)(?:e[+-]?\d+)?)[bslfdBSLFD]?$/);
    return number ? Number(number[1]) : token;
  }

  const result = value();
  ws();
  return result;
}
