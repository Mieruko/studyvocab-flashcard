export function cleanSelectedWord(text) {
  if (!text) return "";

  return text
    .trim()
    .replace(/\s+/g, " ")
    .replace(/[“”"']/g, "")
    .replace(/[.,!?;:(){}\[\]]$/g, "");
}

export function isValidWord(text) {
  const clean = cleanSelectedWord(text);

  if (!clean) return false;
  if (clean.length > 80) return false;

  return true;
}