<template>
  <router-view />
</template>

<style>
:root {
  --color-bg: #f6f8fb;
  --color-surface: #ffffff;
  --color-surface-soft: #f8fafc;
  --color-primary-dark: #0f172a;
  --color-primary: #2563eb;
  --color-primary-hover: #1d4ed8;
  --color-text: #172033;
  --color-muted: #64748b;
  --color-border: #e2e8f0;
  --color-success: #15803d;
  --color-success-bg: #ecfdf5;
  --color-warning: #b45309;
  --color-warning-bg: #fffbeb;
  --color-danger: #b91c1c;
  --color-danger-bg: #fef2f2;
  --shadow-sm: 0 1px 2px rgba(15, 23, 42, 0.05);
  --shadow-md: 0 12px 32px rgba(15, 23, 42, 0.08);
  --radius: 12px;
}

* {
  box-sizing: border-box;
}

body {
  margin: 0;
  background: var(--color-bg);
}

#app {
  min-height: 100vh;
  font-family: Inter, ui-sans-serif, system-ui, -apple-system,
    BlinkMacSystemFont, "Segoe UI", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: var(--color-text);
}

a {
  color: var(--color-primary);
  font-weight: 700;
  text-decoration: none;
}

a:hover {
  color: var(--color-primary-hover);
}

button,
input,
select {
  font: inherit;
}

button,
.btn,
.action-link {
  align-items: center;
  border: 1px solid transparent;
  border-radius: 10px;
  cursor: pointer;
  display: inline-flex;
  font-weight: 800;
  justify-content: center;
  min-height: 42px;
  padding: 0 16px;
  transition: background-color 0.18s ease, border-color 0.18s ease,
    box-shadow 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

button:disabled {
  cursor: not-allowed;
  opacity: 0.6;
}

button:focus-visible,
a:focus-visible,
input:focus-visible,
select:focus-visible {
  outline: 3px solid rgba(37, 99, 235, 0.28);
  outline-offset: 2px;
}

button:not(.btn-secondary):not(.btn-danger):not(.btn-ghost),
.btn-primary {
  background: var(--color-primary);
  color: #ffffff;
}

button:not(.btn-secondary):not(.btn-danger):not(.btn-ghost):hover,
.btn-primary:hover {
  background: var(--color-primary-hover);
  color: #ffffff;
  transform: translateY(-1px);
}

.btn-secondary,
.action-link {
  background: #ffffff;
  border-color: var(--color-border);
  color: var(--color-primary-dark);
}

.btn-secondary:hover,
.action-link:hover {
  border-color: #bfdbfe;
  box-shadow: var(--shadow-sm);
  color: var(--color-primary);
  transform: translateY(-1px);
}

.btn-danger {
  background: #ffffff;
  border-color: #fecaca;
  color: var(--color-danger);
}

.btn-danger:hover {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.btn-ghost {
  background: transparent;
  border-color: transparent;
  color: #cbd5e1;
}

.btn-ghost:hover {
  background: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}

input,
select {
  background: #ffffff;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  color: var(--color-text);
  min-height: 44px;
  padding: 0 12px;
  width: 100%;
}

input::placeholder {
  color: #94a3b8;
}

input:focus,
select:focus {
  border-color: var(--color-primary);
  box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.08);
}

.app-shell {
  display: grid;
  grid-template-columns: 280px minmax(0, 1fr);
  min-height: 100vh;
}

.app-sidebar {
  background: var(--color-primary-dark);
  color: #ffffff;
  display: flex;
  flex-direction: column;
  gap: 28px;
  padding: 28px 20px;
}

.brand {
  font-size: 1.35rem;
  font-weight: 900;
  letter-spacing: 0;
}

.sidebar-user {
  background: rgba(255, 255, 255, 0.07);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: var(--radius);
  padding: 14px;
}

.sidebar-user strong {
  display: block;
}

.sidebar-user span {
  color: #cbd5e1;
  display: block;
  font-size: 0.88rem;
  margin-top: 4px;
}

.sidebar-nav {
  display: grid;
  gap: 8px;
}

.sidebar-nav a {
  align-items: center;
  border-radius: 10px;
  color: #cbd5e1;
  display: flex;
  gap: 10px;
  font-weight: 800;
  padding: 12px 14px;
}

.sidebar-nav a:hover,
.sidebar-nav a.router-link-exact-active {
  background: rgba(255, 255, 255, 0.1);
  color: #ffffff;
}

.sidebar-footer {
  margin-top: auto;
}

.nav-icon {
  color: currentColor;
  flex: 0 0 auto;
  height: 18px;
  opacity: 0.82;
  width: 18px;
}

.btn-ghost {
  gap: 10px;
}

.app-main {
  min-width: 0;
  padding: 32px;
}

.page-header {
  margin: 0 auto 24px;
  max-width: 1180px;
}

.page-header h1,
.page-header h2,
.page-header h3 {
  color: var(--color-primary-dark);
  font-size: clamp(1.7rem, 3vw, 2.35rem);
  line-height: 1.12;
  margin: 0;
}

.page-header p {
  color: var(--color-muted);
  line-height: 1.6;
  margin: 10px 0 0;
  max-width: 720px;
}

.content-stack,
.dashboard-grid,
.data-panel,
.detail-grid,
.section-grid {
  margin-left: auto;
  margin-right: auto;
  max-width: 1180px;
}

.content-stack {
  display: grid;
  gap: 20px;
}

.content-stack > .data-panel,
.content-stack > .form-panel,
.content-stack > .list-section,
.content-stack > .detail-card {
  width: 100%;
}

.dashboard-grid {
  display: grid;
  gap: 18px;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
}

.dashboard-card {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  box-shadow: var(--shadow-sm);
  color: var(--color-primary-dark);
  display: grid;
  gap: 10px;
  padding: 22px;
}

.dashboard-card:hover {
  border-color: #bfdbfe;
  box-shadow: var(--shadow-md);
  transform: translateY(-2px);
}

.card-icon {
  align-items: center;
  background: #eff6ff;
  border-radius: 10px;
  color: var(--color-primary);
  display: inline-flex;
  font-weight: 900;
  height: 42px;
  justify-content: center;
  width: 42px;
}

.card-icon svg {
  height: 22px;
  width: 22px;
}

.dashboard-card strong {
  font-size: 1.05rem;
}

.dashboard-card span:not(.card-icon),
.muted {
  color: var(--color-muted);
  font-weight: 400;
  line-height: 1.55;
}

.data-panel,
.detail-card,
.form-panel,
.list-section {
  background: var(--color-surface);
  border: 1px solid var(--color-border);
  border-radius: var(--radius);
  box-shadow: var(--shadow-sm);
  padding: 22px;
}

.panel-header {
  display: flex;
  gap: 16px;
  justify-content: space-between;
  margin-bottom: 18px;
}

.panel-header h3,
.panel-header h4 {
  color: var(--color-primary-dark);
  margin: 0;
}

.panel-header p {
  color: var(--color-muted);
  margin: 6px 0 0;
}

.toolbar,
.form-actions,
.row-actions,
.page-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.toolbar {
  align-items: end;
  margin-bottom: 18px;
}

.toolbar input {
  flex: 0 1 360px;
  min-width: min(360px, 100%);
}

.form-grid {
  display: grid;
  gap: 16px;
  grid-template-columns: repeat(auto-fit, minmax(210px, 1fr));
}

.form-field {
  display: grid;
  gap: 7px;
  text-align: left;
}

.form-field span {
  color: var(--color-primary-dark);
  font-size: 0.92rem;
  font-weight: 800;
}

.form-actions {
  margin-top: 18px;
}

.table-wrap {
  overflow-x: auto;
}

table {
  border-collapse: collapse;
  min-width: 720px;
  width: 100%;
}

th,
td {
  border-bottom: 1px solid var(--color-border);
  padding: 14px 16px;
  text-align: left;
  vertical-align: middle;
}

th {
  background: var(--color-surface-soft);
  color: var(--color-muted);
  font-size: 0.78rem;
  letter-spacing: 0;
  text-transform: uppercase;
}

tbody tr:hover {
  background: #f8fafc;
}

.message {
  border-radius: 10px;
  font-weight: 700;
  margin: 0;
  padding: 12px 14px;
}

.message-error {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.message-success {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.message-empty,
.message-loading {
  background: var(--color-surface-soft);
  border: 1px dashed var(--color-border);
  border-radius: var(--radius);
  color: var(--color-muted);
  margin: 0;
  padding: 18px;
}

.badge {
  background: #eff6ff;
  border-radius: 999px;
  color: var(--color-primary);
  display: inline-flex;
  font-size: 0.82rem;
  font-weight: 900;
  padding: 5px 10px;
}

.badge-success {
  background: var(--color-success-bg);
  color: var(--color-success);
}

.badge-warning {
  background: var(--color-warning-bg);
  color: var(--color-warning);
}

.badge-danger {
  background: var(--color-danger-bg);
  color: var(--color-danger);
}

.detail-grid,
.section-grid {
  display: grid;
  gap: 18px;
}

.metadata-grid {
  display: grid;
  gap: 12px;
  grid-template-columns: repeat(auto-fit, minmax(160px, 1fr));
}

.metadata-item {
  background: var(--color-surface-soft);
  border-radius: 10px;
  padding: 14px;
}

.metadata-item span {
  color: var(--color-muted);
  display: block;
  font-size: 0.84rem;
  font-weight: 800;
  margin-bottom: 5px;
}

.metadata-item strong {
  color: var(--color-primary-dark);
}

.item-list {
  display: grid;
  gap: 12px;
  list-style: none;
  margin: 0;
  padding: 0;
}

.list-item {
  background: var(--color-surface-soft);
  border: 1px solid var(--color-border);
  border-radius: 10px;
  padding: 16px;
}

.list-item-header {
  align-items: flex-start;
  display: flex;
  gap: 12px;
  justify-content: space-between;
}

.list-item-title {
  color: var(--color-primary-dark);
  font-weight: 900;
}

.list-item p {
  color: var(--color-muted);
  margin: 8px 0 0;
}

.login-page {
  align-items: center;
  background: radial-gradient(
      circle at 14% 18%,
      rgba(37, 99, 235, 0.14),
      transparent 28%
    ),
    linear-gradient(135deg, #f8fafc 0%, #eef4ff 100%);
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(360px, 480px);
  min-height: 100vh;
  padding: 44px;
}

.login-hero {
  color: var(--color-primary-dark);
  max-width: 620px;
  padding-right: 48px;
}

.login-brand {
  font-size: 1.25rem;
  font-weight: 950;
  margin-bottom: 72px;
}

.login-hero h1 {
  font-size: clamp(2.4rem, 5vw, 4.6rem);
  line-height: 1;
  margin: 0;
}

.login-hero p {
  color: var(--color-muted);
  font-size: 1.08rem;
  line-height: 1.7;
  max-width: 520px;
}

.login-visual {
  display: grid;
  gap: 10px;
  margin-top: 40px;
  max-width: 360px;
}

.book-line {
  background: #ffffff;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  box-shadow: var(--shadow-sm);
  height: 20px;
}

.book-line:nth-child(2) {
  margin-left: 34px;
  width: 84%;
}

.book-line:nth-child(3) {
  margin-left: 70px;
  width: 68%;
}

.login-card {
  background: rgba(255, 255, 255, 0.92);
  border: 1px solid rgba(226, 232, 240, 0.9);
  border-radius: 18px;
  box-shadow: var(--shadow-md);
  padding: 34px;
}

.login-card h2 {
  color: var(--color-primary-dark);
  font-size: 2rem;
  margin: 0 0 8px;
}

.login-card p {
  color: var(--color-muted);
}

.login-card form {
  display: grid;
  gap: 16px;
  margin-top: 22px;
}

@media (max-width: 900px) {
  .app-shell {
    grid-template-columns: 1fr;
  }

  .app-sidebar {
    position: static;
  }

  .sidebar-nav {
    grid-template-columns: repeat(auto-fit, minmax(140px, 1fr));
  }

  .sidebar-footer {
    margin-top: 0;
  }

  .app-main {
    padding: 24px 18px;
  }

  .login-page {
    grid-template-columns: 1fr;
    padding: 24px;
  }

  .login-hero {
    display: none;
  }
}

@media (max-width: 560px) {
  .panel-header,
  .list-item-header {
    display: grid;
  }

  .toolbar,
  .form-actions,
  .row-actions,
  .page-actions {
    display: grid;
  }

  button,
  .btn,
  .action-link {
    width: 100%;
  }

  .login-card {
    padding: 24px;
  }
}
</style>
