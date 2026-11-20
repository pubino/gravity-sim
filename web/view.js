export const stepsPerFrame = 1;

/** @param {import("./protocol").Frame} frame */
export function draw([step, time, x0, y0, r0, x1, y1, r1]) {
  const canvas = document.querySelector("canvas");
  const context = canvas?.getContext("2d");
  const iteration = document.querySelector("#iteration");
  const simulatedTime = document.querySelector("#time");
  if (!canvas || !context || !iteration || !simulatedTime) return;

  const half = canvas.width / 2;
  const scale = half / 2;
  context.fillStyle = "#000";
  context.fillRect(0, 0, canvas.width, canvas.height);
  context.strokeStyle = "#243043";
  context.beginPath();
  context.moveTo(half, 0);
  context.lineTo(half, canvas.height);
  context.moveTo(0, half);
  context.lineTo(canvas.width, half);
  context.stroke();

  /** @type {[number, number, number, string][]} */
  const bodies = [[x0, y0, r0, "#7dbbff"], [x1, y1, r1, "#f4f7fa"]];
  for (const [x, y, radius, color] of bodies) {
    // The original viewport spans −2 to 2 on both axes.
    const px = x * scale + half;
    const py = half - y * scale;
    const size = Math.max(2, radius * scale);
    if (![px, py, size].every(Number.isFinite)) continue;
    if (px + size < 0 || px - size > canvas.width || py + size < 0 || py - size > canvas.height) continue;
    context.fillStyle = color;
    context.beginPath();
    context.arc(px, py, size, 0, 2 * Math.PI);
    context.fill();
  }
  iteration.textContent = String(step);
  simulatedTime.textContent = time.toFixed(2);
}
