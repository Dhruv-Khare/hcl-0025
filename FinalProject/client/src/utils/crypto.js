const ENC_PREFIX = "ENC:";

const arrayBufferToBase64 = (buffer) => {
  const bytes = new Uint8Array(buffer);
  let binary = "";
  for (let i = 0; i < bytes.byteLength; i += 1) {
    binary += String.fromCharCode(bytes[i]);
  }
  return btoa(binary);
};

const base64ToUint8Array = (base64) => {
  const binary = atob(base64);
  const bytes = new Uint8Array(binary.length);
  for (let i = 0; i < binary.length; i += 1) {
    bytes[i] = binary.charCodeAt(i);
  }
  return bytes;
};

const getSubtleCrypto = () => {
  if (typeof window === "undefined" || !window.crypto?.subtle) {
    throw new Error("Web Crypto API requires a secure context (localhost or HTTPS)");
  }
  return window.crypto.subtle;
};

const deriveAesKey = async (secret) => {
  const subtle = getSubtleCrypto();
  const encoded = new TextEncoder().encode(secret);
  const hash = await subtle.digest("SHA-256", encoded);
  return subtle.importKey("raw", hash, { name: "AES-GCM" }, false, [
    "encrypt",
    "decrypt",
  ]);
};

export const getDirectChatKey = (chatId) => {
  if (!chatId) return "";
  return localStorage.getItem(`direct_chat_key_${chatId}`) || "";
};

export const setDirectChatKey = (chatId, secret) => {
  if (!chatId) return;
  const trimmed = (secret || "").trim();
  if (trimmed) {
    localStorage.setItem(`direct_chat_key_${chatId}`, trimmed);
  } else {
    localStorage.removeItem(`direct_chat_key_${chatId}`);
  }
};

export const isEncryptedPayload = (content) =>
  typeof content === "string" && content.startsWith(ENC_PREFIX);

export const encryptDirectMessage = async (plaintext, secret) => {
  if (!secret) return plaintext;
  const subtle = getSubtleCrypto();
  const key = await deriveAesKey(secret);
  const iv = window.crypto.getRandomValues(new Uint8Array(12));
  const encoded = new TextEncoder().encode(plaintext);
  const ciphertext = await subtle.encrypt({ name: "AES-GCM", iv }, key, encoded);

  return `${ENC_PREFIX}${arrayBufferToBase64(iv)}:${arrayBufferToBase64(ciphertext)}`;
};

export const decryptDirectMessage = async (content, secret) => {
  if (!isEncryptedPayload(content)) {
    return { text: content, encrypted: false, locked: false };
  }
  if (!secret) {
    return {
      text: "🔒 [Encrypted message - Direct-chat key required]",
      encrypted: true,
      locked: true,
    };
  }

  try {
    const parts = content.slice(ENC_PREFIX.length).split(":");
    if (parts.length !== 2) {
      return {
        text: "🔒 [Unable to decrypt message - Invalid key]",
        encrypted: true,
        locked: true,
      };
    }

    const subtle = getSubtleCrypto();
    const key = await deriveAesKey(secret);
    const iv = base64ToUint8Array(parts[0]);
    const ciphertext = base64ToUint8Array(parts[1]);
    const decrypted = await subtle.decrypt({ name: "AES-GCM", iv }, key, ciphertext);
    const text = new TextDecoder().decode(decrypted);
    return { text, encrypted: true, locked: false };
  } catch {
    return {
      text: "🔒 [Unable to decrypt message - Invalid key]",
      encrypted: true,
      locked: true,
    };
  }
};
