// Prepares a photo for the assistant.

const MAX_SIDE = 1280; // pixels
const MAX_BYTES = 2_000_000;

/**
 * Draws the photo again as a smaller JPEG. This makes it quick to send, and it also removes
 * hidden details that phones store inside photos, such as where the photo was taken.
 */
export async function preparePhoto(file: File): Promise<string> {
  let image: ImageBitmap;
  try {
    image = await createImageBitmap(file);
  } catch {
    throw new Error("This photo can't be opened. Please try a JPG or PNG.");
  }
  const scale = Math.min(1, MAX_SIDE / Math.max(image.width, image.height));
  const canvas = document.createElement("canvas");
  canvas.width = Math.max(1, Math.round(image.width * scale));
  canvas.height = Math.max(1, Math.round(image.height * scale));
  const context = canvas.getContext("2d");
  if (!context) throw new Error("Your browser can't prepare this photo.");
  context.fillStyle = "white"; // JPEG has no transparent parts.
  context.fillRect(0, 0, canvas.width, canvas.height);
  context.drawImage(image, 0, 0, canvas.width, canvas.height);
  image.close();

  const dataUrl = canvas.toDataURL("image/jpeg", 0.85); // "data:image/jpeg;base64,..."
  if (dataUrl.length * 0.75 > MAX_BYTES) throw new Error("This photo is too big. Please try another one.");
  return dataUrl;
}
