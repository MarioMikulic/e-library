<template>
  <div class="app-shell">
    <aside class="app-sidebar">
      <div class="brand">E-Knjižnica</div>

      <div class="sidebar-user">
        <strong>{{ currentUsername }}</strong>
        <span>Knjižničar</span>
      </div>

      <nav class="sidebar-nav" aria-label="Knjižničarska navigacija">
        <router-link to="/knjiznicar">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M4 5.5A1.5 1.5 0 0 1 5.5 4h4A1.5 1.5 0 0 1 11 5.5v4A1.5 1.5 0 0 1 9.5 11h-4A1.5 1.5 0 0 1 4 9.5v-4Zm9 0A1.5 1.5 0 0 1 14.5 4h4A1.5 1.5 0 0 1 20 5.5v4a1.5 1.5 0 0 1-1.5 1.5h-4A1.5 1.5 0 0 1 13 9.5v-4ZM4 14.5A1.5 1.5 0 0 1 5.5 13h4a1.5 1.5 0 0 1 1.5 1.5v4A1.5 1.5 0 0 1 9.5 20h-4A1.5 1.5 0 0 1 4 18.5v-4Zm9 0a1.5 1.5 0 0 1 1.5-1.5h4a1.5 1.5 0 0 1 1.5 1.5v4a1.5 1.5 0 0 1-1.5 1.5h-4a1.5 1.5 0 0 1-1.5-1.5v-4Z"
              fill="currentColor"
            />
          </svg>
          Dashboard
        </router-link>
        <router-link to="/knjiznicar/books">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M5 4.8C5 3.8 5.8 3 6.8 3H19v15.2c0 1-.8 1.8-1.8 1.8H6.8A1.8 1.8 0 0 1 5 18.2V4.8Zm2 0v11.4c.5-.2 1-.2 1.6-.2H17V5H7Zm1.6 13.2c-.9 0-1.6.4-1.6.9s.7.9 1.6.9H17V18H8.6Z"
              fill="currentColor"
            />
          </svg>
          Knjige
        </router-link>
        <router-link to="/knjiznicar/students">
          <svg class="nav-icon" viewBox="0 0 24 24" aria-hidden="true">
            <path
              d="M8.5 11a3.5 3.5 0 1 1 0-7 3.5 3.5 0 0 1 0 7Zm7-1a3 3 0 1 1 0-6 3 3 0 0 1 0 6ZM3 18.5C3 15.5 5.5 13 8.5 13S14 15.5 14 18.5V20H3v-1.5Zm12.2.2c-.1-1.9-.9-3.6-2.2-4.9.8-.5 1.7-.8 2.7-.8 2.9 0 5.3 2.2 5.3 5V20h-5.8v-1.3Z"
              fill="currentColor"
            />
          </svg>
          Studenti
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
      <template v-if="$route.path === '/knjiznicar'">
        <header class="page-header">
          <h1>Knjižničarski dashboard</h1>
          <p>
            Brz pristup knjigama, studentima, rezervacijama i evidenciji
            posudbi.
          </p>
        </header>

        <section class="dashboard-grid" aria-label="Knjižničarske akcije">
          <router-link class="dashboard-card" to="/knjiznicar/books">
            <span class="card-icon">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M5 4.8C5 3.8 5.8 3 6.8 3H19v15.2c0 1-.8 1.8-1.8 1.8H6.8A1.8 1.8 0 0 1 5 18.2V4.8Zm2 0v11.4c.5-.2 1-.2 1.6-.2H17V5H7Zm1.6 13.2c-.9 0-1.6.4-1.6.9s.7.9 1.6.9H17V18H8.6Z"
                  fill="currentColor"
                />
              </svg>
            </span>
            <strong>Knjige</strong>
            <span>Pregled, pretraga i uređivanje ponude knjiga knjižnice.</span>
          </router-link>

          <router-link class="dashboard-card" to="/knjiznicar/students">
            <span class="card-icon">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  d="M8.5 11a3.5 3.5 0 1 1 0-7 3.5 3.5 0 0 1 0 7Zm7-1a3 3 0 1 1 0-6 3 3 0 0 1 0 6ZM3 18.5C3 15.5 5.5 13 8.5 13S14 15.5 14 18.5V20H3v-1.5Zm12.2.2c-.1-1.9-.9-3.6-2.2-4.9.8-.5 1.7-.8 2.7-.8 2.9 0 5.3 2.2 5.3 5V20h-5.8v-1.3Z"
                  fill="currentColor"
                />
              </svg>
            </span>
            <strong>Studenti</strong>
            <span>Pretraga studenata i otvaranje kartice za zaduženja.</span>
          </router-link>
        </section>
      </template>

      <router-view></router-view>
    </main>
  </div>
</template>

<script>
export default {
  name: "LibrarianDashboard",
  computed: {
    currentUsername() {
      return (
        (this.$store.state.user && this.$store.state.user.username) ||
        "Knjižničar"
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
