/* ==========================================================================
   SIGMUD - INTERACCIONES Y MICROANIMACIONES DE PRECISIÓN
   ========================================================================== */

document.addEventListener('DOMContentLoaded', () => {
  initMobileSidebar();
  initStaggeredReveals();
  initAnimatedCounters();
  initAutoDismissAlerts();
  initTableQuickSearch();
  highlightActiveNav();
});

/* 1. Menú lateral responsive */
function initMobileSidebar() {
  const toggleBtn = document.getElementById('menuToggle');
  const sidebar = document.getElementById('sidebar');
  if (!toggleBtn || !sidebar) return;

  toggleBtn.addEventListener('click', (e) => {
    e.stopPropagation();
    sidebar.classList.toggle('open');
  });

  document.addEventListener('click', (e) => {
    if (window.innerWidth <= 992 && sidebar.classList.contains('open')) {
      if (!sidebar.contains(e.target) && !toggleBtn.contains(e.target)) {
        sidebar.classList.remove('open');
      }
    }
  });
}

/* 2. Animación escalonada en tarjetas y filas de tabla */
function initStaggeredReveals() {
  const elements = document.querySelectorAll('.kpi-card, .card, tbody tr');
  elements.forEach((el, index) => {
    el.style.opacity = '0';
    el.style.animation = `fadeSlideUp 0.55s cubic-bezier(0.16, 1, 0.3, 1) ${Math.min(index * 45, 550)}ms forwards`;
  });
}

/* 3. Contadores numéricos animados en el Dashboard */
function initAnimatedCounters() {
  const counters = document.querySelectorAll('.kpi-value[data-count], .kpi-value');
  counters.forEach((counter) => {
    const rawText = counter.textContent.trim();
    const match = rawText.match(/^([^\d.-]*)([\d.,]+)(.*)$/);
    if (!match) return;

    const prefix = match[1];
    const numStr = match[2].replace(/,/g, '');
    const suffix = match[3];
    const target = parseFloat(numStr);

    if (isNaN(target) || target === 0) return;

    const isDecimal = numStr.includes('.');
    const duration = 900;
    const startTime = performance.now();

    function update(now) {
      const elapsed = now - startTime;
      const progress = Math.min(elapsed / duration, 1);
      const eased = 1 - Math.pow(1 - progress, 4);
      const current = target * eased;

      counter.textContent = prefix + (isDecimal ? current.toFixed(2) : Math.floor(current)) + suffix;

      if (progress < 1) {
        requestAnimationFrame(update);
      } else {
        counter.textContent = rawText;
      }
    }

    requestAnimationFrame(update);
  });
}

/* 4. Ocultar alertas flash suavemente después de 5 segundos */
function initAutoDismissAlerts() {
  const alerts = document.querySelectorAll('.alert');
  alerts.forEach((alert) => {
    setTimeout(() => {
      alert.style.transition = 'opacity 0.5s ease, transform 0.5s ease';
      alert.style.opacity = '0';
      alert.style.transform = 'translateY(-8px)';
      setTimeout(() => alert.remove(), 500);
    }, 5000);
  });
}

/* 5. Buscador instantáneo para tablas con id="tableSearch" */
function initTableQuickSearch() {
  const searchInput = document.getElementById('tableSearch');
  if (!searchInput) return;

  searchInput.addEventListener('input', () => {
    const term = searchInput.value.toLowerCase().trim();
    const rows = document.querySelectorAll('table tbody tr');
    rows.forEach((row) => {
      const text = row.textContent.toLowerCase();
      row.style.display = text.includes(term) ? '' : 'none';
    });
  });
}

/* 6. Marcar enlace activo en el Sidebar según la ruta actual */
function highlightActiveNav() {
  const currentPath = window.location.pathname;
  const links = document.querySelectorAll('.sidebar-nav .nav-link');
  links.forEach((link) => {
    const href = link.getAttribute('href');
    if (href && href !== '/' && currentPath.startsWith(href)) {
      link.classList.add('active');
    } else if (href === '/dashboard' && currentPath === '/dashboard') {
      link.classList.add('active');
    }
  });
}

/* 7. Toggle de contraseña en Login y Perfil */
function togglePassword(inputId, btn) {
  const input = document.getElementById(inputId);
  if (!input) return;
  const isPass = input.type === 'password';
  input.type = isPass ? 'text' : 'password';
  const icon = btn.querySelector('i');
  if (icon) {
    icon.className = isPass ? 'bi bi-eye-slash' : 'bi bi-eye';
  }
}

document.addEventListener('DOMContentLoaded', () => {
  // Buscador en vivo para tablas
  const searchInput = document.getElementById('tableSearch');
  if (searchInput) {
    searchInput.addEventListener('keyup', function () {
      const filter = this.value.toLowerCase();
      const rows = document.querySelectorAll('table tbody tr');
      rows.forEach(row => {
        if (row.cells.length === 1) return;
        const text = row.textContent.toLowerCase();
        row.style.display = text.includes(filter) ? '' : 'none';
      });
    });
  }

  // Validación y bloqueo estricto en tiempo real para todos los formularios
  document.querySelectorAll('input').forEach(input => {
    const id = (input.id || '').toLowerCase();
    const name = (input.name || '').toLowerCase();
    const key = id + ' ' + name;

    // Solo números: DNI (máx 8)
    if (key.includes('dni')) {
      input.maxLength = 8;
      input.addEventListener('input', () => {
        input.value = input.value.replace(/[^0-9]/g, '').slice(0, 8);
      });
    }
    // Solo números: RUC (máx 11)
    else if (key.includes('ruc')) {
      input.maxLength = 11;
      input.addEventListener('input', () => {
        input.value = input.value.replace(/[^0-9]/g, '').slice(0, 11);
      });
    }
    // Solo números: Teléfono / Celular (máx 9)
    else if (key.includes('telefono') || key.includes('celular')) {
      input.maxLength = 9;
      input.addEventListener('input', () => {
        input.value = input.value.replace(/[^0-9]/g, '').slice(0, 9);
      });
    }
    // Solo letras y espacios: Nombres / Apellidos
    else if (key.includes('nombrecompleto') || key.includes('nombres') || key.includes('apellidos')) {
      input.maxLength = 120;
      input.addEventListener('input', () => {
        input.value = input.value.replace(/[^a-zA-ZáéíóúÁÉÍÓÚñÑüÜ\s]/g, '');
      });
    }
  });
});