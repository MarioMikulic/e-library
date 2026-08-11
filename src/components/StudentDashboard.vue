<template>
  <div class="app-shell">
    <aside class="app-sidebar">
      <div class="brand">E-Knjižnica</div>

      <div class="sidebar-user">
        <strong>{{ currentUsername }}</strong>
        <span>Student</span>
      </div>

      <nav class="sidebar-nav" aria-label="Studentska navigacija">
        <router-link to="/student">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M4 5.5A1.5 1.5 0 0 1 5.5 4h4A1.5 1.5 0 0 1 11 5.5v4A1.5 1.5 0 0 1 9.5 11h-4A1.5 1.5 0 0 1 4 9.5v-4Zm9 0A1.5 1.5 0 0 1 14.5 4h4A1.5 1.5 0 0 1 20 5.5v4a1.5 1.5 0 0 1-1.5 1.5h-4A1.5 1.5 0 0 1 13 9.5v-4ZM4 14.5A1.5 1.5 0 0 1 5.5 13h4a1.5 1.5 0 0 1 1.5 1.5v4A1.5 1.5 0 0 1 9.5 20h-4A1.5 1.5 0 0 1 4 18.5v-4Zm9 0a1.5 1.5 0 0 1 1.5-1.5h4a1.5 1.5 0 0 1 1.5 1.5v4a1.5 1.5 0 0 1-1.5 1.5h-4a1.5 1.5 0 0 1-1.5-1.5v-4Z"
              fill="currentColor"
            />
          </svg>
          Dashboard
        </router-link>
        <router-link to="/student/books">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M5 4.8C5 3.8 5.8 3 6.8 3H19v15.2c0 1-.8 1.8-1.8 1.8H6.8A1.8 1.8 0 0 1 5 18.2V4.8Zm2 0v11.4c.5-.2 1-.2 1.6-.2H17V5H7Zm1.6 13.2c-.9 0-1.6.4-1.6.9s.7.9 1.6.9H17V18H8.6Z"
              fill="currentColor"
            />
          </svg>
          Knjige
        </router-link>
        <router-link to="/student/activities">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M6 4h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2Zm1 4.5h10v-2H7v2Zm0 4.5h10v-2H7v2Zm0 4.5h6v-2H7v2Z"
              fill="currentColor"
            />
          </svg>
          Moje aktivnosti
        </router-link>
      </nav>

      <div class="sidebar-footer">
        <button type="button" class="btn-ghost" @click="logout">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M5 4.8C5 3.8 5.8 3 6.8 3H12v2H7v14h5v2H6.8A1.8 1.8 0 0 1 5 19.2V4.8Zm10.7 3.5 3.9 3.9-3.9 3.9-1.4-1.4 1.5-1.5H10v-2h5.8l-1.5-1.5 1.4-1.4Z"
              fill="currentColor"
            />
          </svg>
          Odjava
        </button>
      </div>
    </aside>

    <main class="app-main">
      <template v-if="$route.path === '/student'">
        <header class="page-header">
          <h1>Studentski dashboard</h1>
          <p>
            Pretražite knjige, otvorite karticu knjige i pratite vlastite
            rezervacije i posudbe.
          </p>
        </header>

        <section class="dashboard-grid" aria-label="Studentske akcije">
          <router-link class="dashboard-card" to="/student/books">
            <span class="card-icon">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M5 4.8C5 3.8 5.8 3 6.8 3H19v15.2c0 1-.8 1.8-1.8 1.8H6.8A1.8 1.8 0 0 1 5 18.2V4.8Zm2 0v11.4c.5-.2 1-.2 1.6-.2H17V5H7Zm1.6 13.2c-.9 0-1.6.4-1.6.9s.7.9 1.6.9H17V18H8.6Z"
                  fill="currentColor"
                />
              </svg>
            </span>
            <strong>Knjige</strong>
            <span
              >Pregled kataloga, pretraga i rezervacija dostupnih knjiga.</span
            >
          </router-link>

          <router-link class="dashboard-card" to="/student/activities">
            <span class="card-icon">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M6 4h12a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2Zm1 4.5h10v-2H7v2Zm0 4.5h10v-2H7v2Zm0 4.5h6v-2H7v2Z"
                  fill="currentColor"
                />
              </svg>
            </span>
            <strong>Moje aktivnosti</strong>
            <span>Aktivne rezervacije, posudbe i povijest posudbi.</span>
          </router-link>
        </section>
      </template>

      <router-view></router-view>
    </main>
  </div>
</template>

<script>
export default {
  name: "StudentDashboard",
  computed: {
    currentUsername() {
      return (
        (this.$store.state.user && this.$store.state.user.username) || "Student"
      );
    },
  },
  methods: {
    async logout() {
      await this.$store.dispatch("logout");
      this.$router.push("/login");
    },
  },
};
</script>
