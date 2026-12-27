/** A page read as text, with `with { loader: 'text' }`. */
declare module '*.html' {
  const text: string;
  export default text;
}
