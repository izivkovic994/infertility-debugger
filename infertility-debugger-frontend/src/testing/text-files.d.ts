/** A page or style sheet read as text, with `with { loader: 'text' }`. */
declare module '*.html' {
  const text: string;
  export default text;
}

declare module '*.css' {
  const text: string;
  export default text;
}
