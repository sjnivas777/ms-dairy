/* MS Dairy - Premium enhancements: 3D background, parallax, reveal, page transitions */
(function () {
  "use strict";
  const reduceMotion = window.matchMedia && window.matchMedia("(prefers-reduced-motion: reduce)").matches;

  // ---------- Page transition on internal links ----------
  document.addEventListener("click", function (e) {
    const a = e.target.closest("a");
    if (!a) return;
    const href = a.getAttribute("href");
    if (!href || href.startsWith("#") || a.target === "_blank" || a.hasAttribute("download")) return;
    if (a.href.startsWith("http") && !a.href.startsWith(location.origin)) return;
    if (href.startsWith("javascript:")) return;
    e.preventDefault();
    document.body.classList.add("page-leave");
    setTimeout(function () { location.href = a.href; }, reduceMotion ? 0 : 220);
  });

  // ---------- Scroll reveal ----------
  const revealObserver = "IntersectionObserver" in window ? new IntersectionObserver(function (entries) {
    entries.forEach(function (en) {
      if (en.isIntersecting) { en.target.classList.add("visible"); revealObserver.unobserve(en.target); }
    });
  }, { threshold: 0.08 }) : null;

  function observeReveal(root) {
    if (!revealObserver || reduceMotion) return;
    (root || document).querySelectorAll(".card, section > h2, section > h3").forEach(function (el) {
      if (el.dataset.revealed) return;
      el.dataset.revealed = "1";
      el.classList.add("reveal");
      revealObserver.observe(el);
    });
  }
  observeReveal(document);
  // Re-scan when dynamic content (products, orders) is rendered
  new MutationObserver(function (muts) {
    muts.forEach(function (m) {
      m.addedNodes.forEach(function (n) {
        if (n.nodeType === 1) observeReveal(n);
      });
    });
  }).observe(document.body, { childList: true, subtree: true });

  // ---------- Floating 3D CSS shapes in hero ----------
  const hero = document.querySelector(".hero");
  if (hero && !reduceMotion) {
    ["s1", "s2", "s3"].forEach(function (cls) {
      const s = document.createElement("div");
      s.className = "float-shape " + cls;
      hero.appendChild(s);
    });
  }

  // ---------- Mouse parallax ----------
  if (!reduceMotion) {
    let raf = null;
    document.addEventListener("mousemove", function (e) {
      if (raf) return;
      raf = requestAnimationFrame(function () {
        raf = null;
        const x = (e.clientX / window.innerWidth - 0.5);
        const y = (e.clientY / window.innerHeight - 0.5);
        document.querySelectorAll(".float-shape").forEach(function (el, i) {
          const depth = (i + 1) * 14;
          el.style.marginLeft = (x * depth) + "px";
          el.style.marginTop = (y * depth) + "px";
        });
      });
    });
  }

  // ---------- 3D tilt on product cards ----------
  if (!reduceMotion) {
    document.addEventListener("mousemove", function (e) {
      const card = e.target.closest(".product-card");
      if (!card) return;
      const r = card.getBoundingClientRect();
      const px = (e.clientX - r.left) / r.width;
      const py = (e.clientY - r.top) / r.height;
      card.style.setProperty("--ry", ((px - 0.5) * 14).toFixed(2) + "deg");
      card.style.setProperty("--rx", ((0.5 - py) * 14).toFixed(2) + "deg");
    });
    document.addEventListener("mouseout", function (e) {
      const card = e.target.closest(".product-card");
      if (card && !card.contains(e.relatedTarget)) {
        card.style.setProperty("--ry", "0deg");
        card.style.setProperty("--rx", "0deg");
      }
    });
  }

  // ---------- Three.js 3D background (home page only, desktop, lazy) ----------
  function init3D() {
    if (reduceMotion || window.innerWidth < 768 || window.innerWidth === 0) return;
    if (typeof window.THREE === "undefined") return;
    try {
      const canvas = document.createElement("canvas");
      canvas.id = "bg3d";
      document.body.appendChild(canvas);
      const renderer = new THREE.WebGLRenderer({ canvas: canvas, alpha: true, antialias: true });
      renderer.setPixelRatio(Math.min(window.devicePixelRatio, 1.6));
      renderer.setSize(window.innerWidth, window.innerHeight);
      const scene = new THREE.Scene();
      const camera = new THREE.PerspectiveCamera(60, window.innerWidth / window.innerHeight, 0.1, 100);
      camera.position.z = 7;

      scene.add(new THREE.AmbientLight(0xffffff, 0.9));
      const p1 = new THREE.PointLight(0x22c55e, 2.2, 30); p1.position.set(5, 5, 6); scene.add(p1);
      const p2 = new THREE.PointLight(0x14b8a6, 2.0, 30); p2.position.set(-6, -3, 4); scene.add(p2);

      const group = new THREE.Group();
      scene.add(group);
      const objects = [];
      const mats = [
        new THREE.MeshStandardMaterial({ color: 0x22c55e, metalness: 0.35, roughness: 0.25, transparent: true, opacity: 0.85, emissive: 0x064e3b, emissiveIntensity: 0.35 }),
        new THREE.MeshStandardMaterial({ color: 0x14b8a6, metalness: 0.45, roughness: 0.2, transparent: true, opacity: 0.8, emissive: 0x134e4a, emissiveIntensity: 0.35 }),
        new THREE.MeshStandardMaterial({ color: 0xa7f3d0, metalness: 0.2, roughness: 0.35, transparent: true, opacity: 0.75, emissive: 0x065f46, emissiveIntensity: 0.2 })
      ];
      const configs = [
        { geo: new THREE.TorusKnotGeometry(0.85, 0.26, 110, 16), pos: [-5.2, 2.1, -2.8], mat: 0 },
        { geo: new THREE.IcosahedronGeometry(1.05, 1), pos: [4.4, -1.4, -1.5], mat: 1 },
        { geo: new THREE.SphereGeometry(0.75, 32, 32), pos: [4.2, 2.2, -2.5], mat: 2 },
        { geo: new THREE.OctahedronGeometry(0.8, 0), pos: [-4.2, -2.0, -1.5], mat: 1 },
        { geo: new THREE.TorusGeometry(0.9, 0.28, 20, 48), pos: [-1.8, 2.4, -3], mat: 2 },
        { geo: new THREE.TetrahedronGeometry(0.75, 0), pos: [0.6, -3.1, -3.2], mat: 0 }
      ];
      configs.forEach(function (c, i) {
        const m = new THREE.Mesh(c.geo, mats[c.mat]);
        m.position.set(c.pos[0], c.pos[1], c.pos[2]);
        m.rotation.set(Math.random() * Math.PI, Math.random() * Math.PI, 0);
        m.userData = { baseY: c.pos[1], speed: 0.15 + i * 0.05, phase: i * 1.3 };
        group.add(m);
        objects.push(m);
      });

      let mouseX = 0, mouseY = 0;
      document.addEventListener("mousemove", function (e) {
        mouseX = (e.clientX / window.innerWidth - 0.5);
        mouseY = (e.clientY / window.innerHeight - 0.5);
      });

      let running = true;
      document.addEventListener("visibilitychange", function () { running = !document.hidden; });

      const clock = new THREE.Clock();
      function animate() {
        requestAnimationFrame(animate);
        if (!running) return;
        const t = clock.getElapsedTime();
        objects.forEach(function (m) {
          m.rotation.x += 0.0035;
          m.rotation.y += 0.0045;
          m.position.y = m.userData.baseY + Math.sin(t * m.userData.speed * 2 + m.userData.phase) * 0.45;
        });
        group.rotation.x += (mouseY * 0.25 - group.rotation.x) * 0.04;
        group.rotation.y += (mouseX * 0.35 - group.rotation.y) * 0.04;
        camera.position.x += (mouseX * 0.8 - camera.position.x) * 0.05;
        camera.position.y += (-mouseY * 0.6 - camera.position.y) * 0.05;
        camera.lookAt(0, 0, 0);
        renderer.render(scene, camera);
      }
      animate();

      window.addEventListener("resize", function () {
        camera.aspect = window.innerWidth / window.innerHeight;
        camera.updateProjectionMatrix();
        renderer.setSize(window.innerWidth, window.innerHeight);
      });
    } catch (err) {
      const c = document.getElementById("bg3d");
      if (c) c.remove();
    }
  }

  // Load Three.js lazily from CDN only on the home page
  const isHome = !!document.querySelector(".hero");
  if (isHome && !reduceMotion && window.innerWidth >= 768) {
    const script = document.createElement("script");
    script.src = "https://cdnjs.cloudflare.com/ajax/libs/three.js/r128/three.min.js";
    script.async = true;
    script.onload = init3D;
    script.onerror = function () { /* offline: CSS animations still work */ };
    document.head.appendChild(script);
  }
})();