<template>
  <div>
    <h3>Moje aktivnosti</h3>

    <nav>
      <router-link to="/student">Student dashboard</router-link>
      <router-link to="/student/books">Knjige</router-link>
    </nav>

    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <p v-if="!currentUserId">
      Nije moguce odrediti trenutno prijavljenog korisnika.
    </p>

    <template v-else>
      <section>
        <h4>Moje rezervacije</h4>
        <p v-if="isLoadingReservations">Ucitavanje rezervacija...</p>
        <ul v-else-if="activeReservations.length">
          <li v-for="reservation in activeReservations" :key="reservation.id">
            <p>
              <router-link :to="getBookRoute(reservation.knjigaId)">
                <strong>{{ getBookTitle(reservation.knjigaId) }}</strong>
              </router-link>
              <span> - {{ getBookAuthor(reservation.knjigaId) }}</span>
            </p>
            <p>
              Datum rezervacije: {{ formatDate(reservation.datumRezervacije) }}
            </p>
            <p>Ceka preuzimanje u knjiznici.</p>
            <button
              type="button"
              :disabled="isCancelingReservation"
              @click="cancelReservation(reservation)"
            >
              Otkazi rezervaciju
            </button>
          </li>
        </ul>
        <p v-else>Nema aktivnih rezervacija.</p>
      </section>

      <section>
        <h4>Aktivne posudbe</h4>
        <p v-if="isLoadingLoans">Ucitavanje aktivnih posudbi...</p>
        <ul v-else-if="activeLoans.length">
          <li v-for="loan in activeLoans" :key="loan.id">
            <p>
              <router-link :to="getBookRoute(loan.knjigaId)">
                <strong>{{ getBookTitle(loan.knjigaId) }}</strong>
              </router-link>
              <span> - {{ getBookAuthor(loan.knjigaId) }}</span>
            </p>
            <p>Datum posudbe: {{ formatDate(loan.datumPosudbe) }}</p>
          </li>
        </ul>
        <p v-else>Nema aktivnih posudbi.</p>
      </section>

      <section>
        <h4>Povijest posudbi</h4>
        <p v-if="isLoadingHistory">Ucitavanje povijesti posudbi...</p>
        <ul v-else-if="loanHistory.length">
          <li v-for="historyItem in loanHistory" :key="historyItem.id">
            <p>
              <router-link :to="getBookRoute(historyItem.knjigaId)">
                <strong>{{ getBookTitle(historyItem.knjigaId) }}</strong>
              </router-link>
              <span> - {{ getBookAuthor(historyItem.knjigaId) }}</span>
            </p>
            <p>Datum posudbe: {{ formatDate(historyItem.datumPosudbe) }}</p>
            <p>Datum vracanja: {{ formatDate(historyItem.datumVracanja) }}</p>
            <p>Trajanje: {{ getLoanDuration(historyItem) }}</p>
          </li>
        </ul>
        <p v-else>Nema prethodnih posudbi.</p>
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
        this.errorMessage = "Nije moguce dohvatiti aktivne rezervacije.";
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
        this.errorMessage = "Nije moguce dohvatiti aktivne posudbe.";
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
        this.errorMessage = "Nije moguce dohvatiti povijest posudbi.";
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
        this.successMessage = "Rezervacija je uspjesno otkazana.";
        await this.fetchActiveReservations();
      } catch {
        this.errorMessage = "Nije moguce otkazati rezervaciju.";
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
