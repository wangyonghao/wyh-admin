export function exampleCode(source: string): string {
  return source.replace(/^\n/, '').replace(/\n[ \t]*$/, '');
}
