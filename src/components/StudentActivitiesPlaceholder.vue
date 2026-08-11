<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>Moje aktivnosti</h3>
      <p>Pregled aktivnih rezervacija, posudbi i prethodnih zaduženja.</p>
    </header>

    <nav class="page-actions" aria-label="Studentska navigacija">
      <router-link class="action-link" to="/student">
        Studentski dashboard
      </router-link>
      <router-link class="action-link" to="/student/books">Knjige</router-link>
    </nav>

    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

    <p v-if="!currentUserId" class="message message-error">
      Nije moguće odrediti trenutno prijavljenog korisnika.
    </p>

    <template v-else>
      <section class="list-section">
        <div class="panel-header">
          <div>
            <h4>Moje rezervacije</h4>
            <p>Rezervacije koje čekaju preuzimanje u knjižnici.</p>
          </div>
        </div>

        <p v-if="isLoadingReservations" class="message-loading">
          Učitavanje rezervacija...
        </p>
        <ul v-else-if="activeReservations.length" class="item-list">
          <li
            v-for="reservation in activeReservations"
            :key="reservation.id"
            class="list-item"
          >
            <div class="list-item-header">
              <div>
                <router-link
                  class="list-item-title"
                  :to="getBookRoute(reservation.knjigaId)"
                >
                  {{ getBookTitle(reservation.knjigaId) }}
                </router-link>
                <p>{{ getBookAuthor(reservation.knjigaId) }}</p>
                <p>
                  Datum rezervacije:
                  {{ formatDate(reservation.datumRezervacije) }}
                </p>
                <p>Čeka preuzimanje u knjižnici.</p>
              </div>
              <span class="badge badge-warning">Rezervirano</span>
            </div>
            <div class="form-actions">
              <button
                type="button"
                class="btn-danger"
                :disabled="isCancelingReservation"
                @click="cancelReservation(reservation)"
              >
                Otkaži rezervaciju
              </button>
            </div>
          </li>
        </ul>
        <p v-else class="message-empty">Nema aktivnih rezervacija.</p>
      </section>

      <section class="list-section">
        <div class="panel-header">
          <div>
            <h4>Aktivne posudbe</h4>
            <p>Knjige koje su trenutno zadužene.</p>
          </div>
        </div>

        <p v-if="isLoadingLoans" class="message-loading">
          Učitavanje aktivnih posudbi...
        </p>
        <ul v-else-if="activeLoans.length" class="item-list">
          <li v-for="loan in activeLoans" :key="loan.id" class="list-item">
            <div class="list-item-header">
              <div>
                <router-link
                  class="list-item-title"
                  :to="getBookRoute(loan.knjigaId)"
                >
                  {{ getBookTitle(loan.knjigaId) }}
                </router-link>
                <p>{{ getBookAuthor(loan.knjigaId) }}</p>
                <p>Datum posudbe: {{ formatDate(loan.datumPosudbe) }}</p>
              </div>
              <span class="badge">Posuđeno</span>
            </div>
          </li>
        </ul>
        <p v-else class="message-empty">Nema aktivnih posudbi.</p>
      </section>

      <section class="list-section">
        <div class="panel-header">
          <div>
            <h4>Povijest posudbi</h4>
            <p>Knjige koje ste ranije posuđivali i vratili.</p>
          </div>
        </div>

        <p v-if="isLoadingHistory" class="message-loading">
          Učitavanje povijesti posudbi...
        </p>
        <ul v-else-if="loanHistory.length" class="item-list">
          <li
            v-for="historyItem in loanHistory"
            :key="historyItem.id"
            class="list-item"
          >
            <div class="list-item-header">
              <div>
                <router-link
                  class="list-item-title"
                  :to="getBookRoute(historyItem.knjigaId)"
                >
                  {{ getBookTitle(historyItem.knjigaId) }}
                </router-link>
                <p>{{ getBookAuthor(historyItem.knjigaId) }}</p>
                <p>Datum posudbe: {{ formatDate(historyItem.datumPosudbe) }}</p>
                <p>
                  Datum vraćanja: {{ formatDate(historyItem.datumVracanja) }}
                </p>
                <p>Trajanje: {{ getLoanDuration(historyItem) }}</p>
              </div>
              <span class="badge badge-success">Vraćeno</span>
            </div>
          </li>
        </ul>
        <p v-else class="message-empty">Nema prethodnih posudbi.</p>
      </section>
    </template>
  </div>
</template>

<script>
export default {
  name: "StudentActivitiesPlaceholder",
  data() {
    return {
      activeReservations: [],
      activeLoans: [],
      loanHistory: [],
      isLoadingReservations: false,
      isLoadingLoans: false,
      isLoadingHistory: false,
      isCancelingReservation: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    currentUserId() {
      return this.$store.state.user && this.$store.state.user.id;
    },
  },
  methods: {
    async loadActivities() {
      if (!this.currentUserId) {
        return;
      }

      await Promise.all([
        this.fetchActiveReservations(),
        this.fetchActiveLoans(),
        this.fetchLoanHistory(),
      ]);
    },
    async fetchActiveReservations() {
      this.isLoadingReservations = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get(
          `/rezervacije/aktivne/korisnik/${this.currentUserId}`
        );
        this.activeReservations = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti aktivne rezervacije.";
      } finally {
        this.isLoadingReservations = false;
      }
    },
    async fetchActiveLoans() {
      this.isLoadingLoans = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get(
          `/posudbe/aktivne/korisnik/${this.currentUserId}`
        );
        this.activeLoans = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti aktivne posudbe.";
      } finally {
        this.isLoadingLoans = false;
      }
    },
    async fetchLoanHistory() {
      this.isLoadingHistory = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get(
          `/povijestPosudbi/korisnik/${this.currentUserId}`
        );
        this.loanHistory = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti povijest posudbi.";
      } finally {
        this.isLoadingHistory = false;
      }
    },
    async cancelReservation(reservation) {
      this.errorMessage = "";
      this.successMessage = "";

      if (
        !window.confirm(
          `Otkazati rezervaciju knjige "${this.getBookTitle(
            reservation.knjigaId
          )}"?`
        )
      ) {
        return;
      }

      this.isCancelingReservation = true;

      try {
        await this.$http.post(
          `/rezervacije/otkaziRezervaciju/korisnik/${this.currentUserId}/knjiga/${reservation.knjigaId.id}`
        );
        this.successMessage = "Rezervacija je uspješno otkazana.";
        await this.fetchActiveReservations();
      } catch {
        this.errorMessage = "Nije moguće otkazati rezervaciju.";
      } finally {
        this.isCancelingReservation = false;
      }
    },
    getBookRoute(book) {
      return book && book.id ? `/student/books/${book.id}` : "/student/books";
    },
    getBookTitle(book) {
      return book && book.naslov ? book.naslov : "Nepoznata knjiga";
    },
    getBookAuthor(book) {
      return book && book.autor ? book.autor : "Nepoznat autor";
    },
    formatDate(value) {
      if (!value) {
        return "";
      }

      return new Date(value).toLocaleDateString("hr-HR");
    },
    getLoanDuration(historyItem) {
      if (!historyItem.datumPosudbe || !historyItem.datumVracanja) {
        return "Nije dostupno";
      }

      const start = new Date(historyItem.datumPosudbe);
      const end = new Date(historyItem.datumVracanja);
      const millisecondsPerDay = 1000 * 60 * 60 * 24;
      const days = Math.max(
        1,
        Math.ceil((end.getTime() - start.getTime()) / millisecondsPerDay)
      );

      return days === 1 ? "1 dan" : `${days} dana`;
    },
  },
  created() {
    this.loadActivities();
  },
};
</script>
