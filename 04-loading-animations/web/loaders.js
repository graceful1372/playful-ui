/**
 * Playful UI — 20 Loading Animations (Web Component & Helper)
 * Usage:
 *   <playful-loader type="dual-ring" size="64" color="#FFE600" secondary="#FFFFFF"></playful-loader>
 */

const PLAYFUL_LOADERS = [
  { id: "dual-ring", name: "Dual Ring", theme: "dark" },
  { id: "wave-dots", name: "Wave Dots", theme: "light" },
  { id: "hourglass", name: "Hourglass", theme: "dark" },
  { id: "progress-ring", name: "Progress Ring", theme: "light" },
  { id: "striped-bar", name: "Striped Bar", theme: "dark" },
  { id: "heartbeat", name: "Heartbeat", theme: "dark" },
  { id: "square-grid", name: "Square Grid", theme: "light" },
  { id: "newton-cradle", name: "Newton Cradle", theme: "dark" },
  { id: "clock-spin", name: "Clock Spin", theme: "yellow" },
  { id: "twin-squares", name: "Twin Squares", theme: "dark" },
  { id: "stacking-blocks", name: "Stacking Blocks", theme: "light" },
  { id: "wifi-signal", name: "Wi-Fi Signal", theme: "dark" },
  { id: "download-arrow", name: "Download Arrow", theme: "light" },
  { id: "snake-path", name: "Snake Path", theme: "dark" },
  { id: "search-lens", name: "Search Lens", theme: "light" },
  { id: "triangle-trace", name: "Triangle Trace", theme: "dark" },
  { id: "ellipsis-text", name: "Ellipsis Text", theme: "dark" },
  { id: "countdown", name: "Countdown", theme: "yellow" },
  { id: "3d-cube", name: "3D Cube", theme: "dark" },
  { id: "progress-steps", name: "Progress Steps", theme: "light" },
];

function createLoaderMarkup(type) {
  switch (type) {
    case "dual-ring":
      return `<div class="pl-dual-ring"><span></span><span></span></div>`;

    case "wave-dots":
      return `<div class="pl-wave-dots">${Array.from({ length: 7 }, (_, i) => `<span style="--i:${i}"></span>`).join("")}</div>`;

    case "hourglass":
      return `
        <svg class="pl-hourglass" viewBox="0 0 64 80" aria-hidden="true">
          <path d="M14 8 H50 M14 72 H50" stroke="var(--pl-secondary)" stroke-width="4" stroke-linecap="round"/>
          <path d="M18 8 L18 22 C18 32 30 38 30 40 C30 42 18 48 18 58 L18 72 M46 8 L46 22 C46 32 34 38 34 40 C34 42 46 48 46 58 L46 72"
                fill="none" stroke="var(--pl-secondary)" stroke-width="3.2" stroke-linejoin="round"/>
          <polygon class="pl-sand-top" points="21,16 43,16 32,37" fill="var(--pl-color)"/>
          <line class="pl-sand-stream" x1="32" y1="39" x2="32" y2="66" stroke="var(--pl-color)" stroke-width="2.2" stroke-dasharray="3 3"/>
          <polygon class="pl-sand-bottom" points="21,69 43,69 32,53" fill="var(--pl-color)"/>
        </svg>`;

    case "progress-ring":
      return `
        <div class="pl-progress-ring">
          <svg viewBox="0 0 100 100" aria-hidden="true">
            <circle class="pl-ring-track" cx="50" cy="50" r="40"></circle>
            <circle class="pl-ring-fill" cx="50" cy="50" r="40" stroke-dasharray="251.2" stroke-dashoffset="251.2"></circle>
          </svg>
          <span class="pl-ring-text">0%</span>
        </div>`;

    case "striped-bar":
      return `<div class="pl-striped-bar"><div class="pl-striped-bar-fill"></div></div>`;

    case "heartbeat":
      return `
        <svg class="pl-heartbeat" viewBox="0 0 140 60" aria-hidden="true">
          <polyline class="pl-hb-base" points="4,34 42,34 52,10 64,52 74,24 82,34 136,34"/>
          <polyline class="pl-hb-pulse" points="4,34 42,34 52,10 64,52 74,24 82,34 136,34"/>
        </svg>`;

    case "square-grid": {
      const delays = [0, 1, 2, 7, 0, 3, 6, 5, 4];
      return `<div class="pl-square-grid">${delays
        .map((d, idx) => (idx === 4 ? `<span class="is-center"></span>` : `<span style="--i:${d}"></span>`))
        .join("")}</div>`;
    }

    case "newton-cradle":
      return `<div class="pl-newton-cradle">${Array.from({ length: 5 }, () => `<div class="pl-newton-ball"></div>`).join("")}</div>`;

    case "clock-spin":
      return `<div class="pl-clock-spin"></div>`;

    case "twin-squares":
      return `<div class="pl-twin-squares"><span></span><span></span></div>`;

    case "stacking-blocks":
      return `<div class="pl-stacking-blocks"><span></span><span></span></div>`;

    case "wifi-signal":
      return `
        <svg class="pl-wifi-signal" viewBox="0 0 80 68" aria-hidden="true">
          <path class="pl-wifi-arc pl-wifi-arc-3" d="M10 24 C27 8, 53 8, 70 24"/>
          <path class="pl-wifi-arc pl-wifi-arc-2" d="M20 35 C31 24, 49 24, 60 35"/>
          <path class="pl-wifi-arc pl-wifi-arc-1" d="M30 46 C36 40, 44 40, 50 46"/>
          <circle class="pl-wifi-dot" cx="40" cy="56" r="5"/>
        </svg>`;

    case "download-arrow":
      return `
        <svg class="pl-download-arrow" viewBox="0 0 64 64" aria-hidden="true">
          <path class="pl-dl-tray" d="M12 40 L12 50 C12 52 14 54 16 54 L48 54 C50 54 52 52 52 50 L52 40"/>
          <g class="pl-dl-arrow">
            <line x1="32" y1="12" x2="32" y2="40"/>
            <polyline points="21,30 32,41 43,30"/>
          </g>
        </svg>`;

    case "snake-path":
      return `<div class="pl-snake-path">${Array.from({ length: 16 }, () => `<span></span>`).join("")}</div>`;

    case "search-lens":
      return `
        <svg class="pl-search-lens" viewBox="0 0 64 64" aria-hidden="true">
          <circle cx="27" cy="27" r="15"/>
          <line x1="38" y1="38" x2="54" y2="54"/>
        </svg>`;

    case "triangle-trace":
      return `
        <svg class="pl-triangle-trace" viewBox="0 0 64 64" aria-hidden="true">
          <polygon class="pl-tri-track" points="32,10 56,52 8,52"/>
          <polygon class="pl-tri-fill" points="32,10 56,52 8,52"/>
        </svg>`;

    case "ellipsis-text":
      return `<div class="pl-ellipsis-text">Loading<span style="--i:0"></span><span style="--i:1"></span><span style="--i:2"></span></div>`;

    case "countdown":
      return `
        <div class="pl-countdown">
          <svg viewBox="0 0 100 100" aria-hidden="true">
            <circle class="pl-cd-track" cx="50" cy="50" r="38"></circle>
            <circle class="pl-cd-arc" cx="50" cy="50" r="38"></circle>
          </svg>
          <span class="pl-cd-num">3</span>
        </div>`;

    case "3d-cube":
      return `<svg class="pl-3d-cube" viewBox="-40 -40 80 80" aria-hidden="true"></svg>`;

    case "progress-steps":
      return `
        <div class="pl-progress-steps">
          <div class="pl-step-node is-active"></div>
          <div class="pl-step-line"></div>
          <div class="pl-step-node"></div>
          <div class="pl-step-line"></div>
          <div class="pl-step-node"></div>
          <div class="pl-step-line"></div>
          <div class="pl-step-node"></div>
        </div>`;

    default:
      return `<div class="pl-dual-ring"><span></span><span></span></div>`;
  }
}

class PlayfulLoaderElement extends HTMLElement {
  static get observedAttributes() {
    return ["type", "size", "color", "secondary", "track", "speed", "progress"];
  }

  constructor() {
    super();
    this._raf = null;
    this._timer = null;
  }

  connectedCallback() {
    if (!this.hasAttribute("role")) this.setAttribute("role", "status");
    if (!this.hasAttribute("aria-label")) this.setAttribute("aria-label", "Loading");
    this.render();
  }

  disconnectedCallback() {
    this._cleanup();
  }

  attributeChangedCallback() {
    if (this.isConnected) this.render();
  }

  _cleanup() {
    if (this._raf) cancelAnimationFrame(this._raf);
    if (this._timer) clearInterval(this._timer);
    this._raf = null;
    this._timer = null;
  }

  render() {
    this._cleanup();
    const type = this.getAttribute("type") || "dual-ring";
    const size = this.getAttribute("size");
    const color = this.getAttribute("color");
    const secondary = this.getAttribute("secondary");
    const track = this.getAttribute("track");
    const speed = this.getAttribute("speed");

    this.classList.add("pl-loader");
    if (size) this.style.setProperty("--pl-size", `${Number(size)}px`);
    if (color) this.style.setProperty("--pl-color", color);
    if (secondary) this.style.setProperty("--pl-secondary", secondary);
    if (track) this.style.setProperty("--pl-track", track);
    if (speed) this.style.setProperty("--pl-speed", speed);

    this.innerHTML = createLoaderMarkup(type);
    this._setupDynamicBehavior(type);
  }

  _setupDynamicBehavior(type) {
    const speed = Math.max(0.1, Number(this.getAttribute("speed") || 1));

    if (type === "progress-ring") {
      const fill = this.querySelector(".pl-ring-fill");
      const text = this.querySelector(".pl-ring-text");
      const circumference = 2 * Math.PI * 40;
      const fixedProgress = this.getAttribute("progress");
      if (fixedProgress !== null) {
        const pct = Math.max(0, Math.min(100, Number(fixedProgress)));
        fill.style.strokeDashoffset = `${circumference * (1 - pct / 100)}`;
        text.textContent = `${Math.round(pct)}%`;
      } else {
        let pct = 0;
        this._timer = setInterval(() => {
          pct = (pct + 2) % 102;
          const clamped = Math.min(100, pct);
          fill.style.strokeDashoffset = `${circumference * (1 - clamped / 100)}`;
          text.textContent = `${clamped}%`;
        }, 55 / speed);
      }
    }

    if (type === "countdown") {
      const numEl = this.querySelector(".pl-cd-num");
      let count = 3;
      this._timer = setInterval(() => {
        count = count > 1 ? count - 1 : 3;
        numEl.textContent = String(count);
      }, 1000 / speed);
    }

    if (type === "snake-path") {
      const cells = Array.from(this.querySelectorAll("span"));
      // Continuous snake perimeter + inner loop across 4x4 grid
      const path = [0, 1, 2, 3, 7, 11, 15, 14, 13, 12, 8, 4, 5, 6, 10, 9];
      let headIdx = 0;
      const tick = () => {
        cells.forEach((c) => (c.className = ""));
        for (let t = 0; t < 4; t++) {
          const pos = path[(headIdx - t + path.length) % path.length];
          cells[pos].classList.add(t === 0 ? "is-head" : `is-tail-${t}`);
        }
        headIdx = (headIdx + 1) % path.length;
      };
      tick();
      this._timer = setInterval(tick, 110 / speed);
    }

    if (type === "progress-steps") {
      const nodes = Array.from(this.querySelectorAll(".pl-step-node"));
      const lines = Array.from(this.querySelectorAll(".pl-step-line"));
      let step = 0;
      const tick = () => {
        nodes.forEach((n, i) => {
          n.classList.toggle("is-done", i < step);
          n.classList.toggle("is-active", i === step);
        });
        lines.forEach((l, i) => l.classList.toggle("is-filled", i < step));
        step = (step + 1) % nodes.length;
      };
      tick();
      this._timer = setInterval(tick, 650 / speed);
    }

    if (type === "3d-cube") {
      const svg = this.querySelector(".pl-3d-cube");
      const vertices = [
        [-1, -1, -1], [1, -1, -1], [1, 1, -1], [-1, 1, -1],
        [-1, -1, 1], [1, -1, 1], [1, 1, 1], [-1, 1, 1],
      ];
      const edges = [
        [0, 1], [1, 2], [2, 3], [3, 0],
        [4, 5], [5, 6], [6, 7], [7, 4],
        [0, 4], [1, 5], [2, 6], [3, 7],
      ];
      const lines = edges.map(() => {
        const line = document.createElementNS("http://www.w3.org/2000/svg", "line");
        svg.appendChild(line);
        return line;
      });
      let angle = 0;
      const animate = () => {
        angle += 0.028 * speed;
        const cosY = Math.cos(angle);
        const sinY = Math.sin(angle);
        const cosX = Math.cos(angle * 0.6);
        const sinX = Math.sin(angle * 0.6);

        const projected = vertices.map(([x, y, z]) => {
          const x1 = x * cosY - z * sinY;
          const z1 = x * sinY + z * cosY;
          const y1 = y * cosX - z1 * sinX;
          const z2 = y * sinX + z1 * cosX;
          const scale = 22 / (3.4 + z2 * 0.35);
          return [x1 * scale * 2.1, y1 * scale * 2.1];
        });

        edges.forEach(([a, b], idx) => {
          lines[idx].setAttribute("x1", projected[a][0].toFixed(1));
          lines[idx].setAttribute("y1", projected[a][1].toFixed(1));
          lines[idx].setAttribute("x2", projected[b][0].toFixed(1));
          lines[idx].setAttribute("y2", projected[b][1].toFixed(1));
        });

        this._raf = requestAnimationFrame(animate);
      };
      this._raf = requestAnimationFrame(animate);
    }
  }
}

if (!customElements.get("playful-loader")) {
  customElements.define("playful-loader", PlayfulLoaderElement);
}

window.PLAYFUL_LOADERS = PLAYFUL_LOADERS;
