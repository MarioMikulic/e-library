<template>
  <div>
    <h3>Kartica studenta</h3>

    <nav>
      <router-link to="/knjiznicar/students">Natrag na studente</router-link>
      <router-link to="/knjiznicar">Knjiznicarski dashboard</router-link>
    </nav>

    <p v-if="isLoadingStudent">Ucitavanje studenta...</p>
    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <section v-if="student">
      <p><strong>Korisnicko ime:</strong> {{ student.korisnickoIme }}</p>
      <p><strong>Razina ovlasti:</strong> {{ student.razinaOvlasti }}</p>

      <p v-if="!isStudent">
        Odabrani korisnik nije student i ova kartica nije dostupna za njega.
      </p>
    </section>

    <template v-if="student && isStudent">
      <section>
        <h4>Aktivne rezervacije</h4>
        <p v-if="isLoadingReservations">Ucitavanje aktivnih rezervacija...</p>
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
            <p>
              Datum preuzimanja:
              {{ formatDate(reservation.datumPreuzimanja) || "Nije preuzeta" }}
            </p>
            <button
              v-if="!reservation.datumPreuzimanja"
              type="button"
              :disabled="isConfirmingPickup"
              @click="confirmPickup(reservation)"
            >
              Potvrdi preuzimanje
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
            <p v-if="loan.datumVracanja">
              Datum vracanja: {{ formatDate(loan.datumVracanja) }}
            </p>
            <button
              type="button"
              :disabled="isReturningBook"
              @click="returnBook(loan)"
            >
              Vrati knjigu
            </button>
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
  name: "LibrarianStudentPlaceholder",
  data() {
    return {
      student: null,
      activeReservations: [],
      activeLoans: [],
      loanHistory: [],
      isLoadingStudent: false,
      isLoadingReservations: false,
      isLoadingLoans: false,
      isLoadingHistory: false,
      isConfirmingPickup: false,
      isReturningBook: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    studentId() {
      return this.$route.params.id;
    },
    isStudent() {
      return this.student && this.student.razinaOvlasti === "Student";
    },
  },
  methods: {
    async loadStudentCard() {
      await this.fetchStudent();

      if (this.student && this.isStudent) {
        await Promise.all([
          this.fetchActiveReservations(),
          this.fetchActiveLoans(),
          this.fetchLoanHistory(),
        ]);
      }
    },
    async fetchStudent() {
      this.isLoadingStudent = true;
      this.errorMessage = "";
      this.successMessage = "";
      this.student = null;
      this.activeReservations = [];
      this.activeLoans = [];
      this.loanHistory = [];

      try {
        const { data } = await this.$http.get(`/korisnici/${this.studentId}`);
        if (!data) {
          this.errorMessage = "Student nije pronadjen.";
          return;
        }

        this.student = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti podatke o studentu.";
      } finally {
        this.isLoadingStudent = false;
      }
    },
    async fetchActiveReservations() {
      this.isLoadingReservations = true;

      try {
        const { data } = await this.$http.get(
          `/rezervacije/aktivne/korisnik/${this.studentId}`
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

      try {
        const { data } = await this.$http.get(
          `/posudbe/aktivne/korisnik/${this.studentId}`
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

      try {
        const { data } = await this.$http.get(
          `/povijestPosudbi/korisnik/${this.studentId}`
        );
        this.loanHistory = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti povijest posudbi.";
      } finally {
        this.isLoadingHistory = false;
      }
    },
    async confirmPickup(reservation) {
      this.errorMessage = "";
      this.successMessage = "";

      if (
        !window.confirm(
          `Potvrditi preuzimanje knjige "${this.getBookTitle(
            reservation.knjigaId
          )}"?`
        )
      ) {
        return;
      }

      this.isConfirmingPickup = true;

      try {
        await this.$http.post(`/rezervacije/${reservation.id}/preuzmi`);
        this.successMessage = "Preuzimanje je uspjesno potvrdjeno.";
        await Promise.all([
          this.fetchActiveReservations(),
          this.fetchActiveLoans(),
        ]);
      } catch {
        this.errorMessage = "Nije moguce potvrditi preuzimanje rezervacije.";
      } finally {
        this.isConfirmingPickup = false;
      }
    },
    async returnBook(loan) {
      this.errorMessage = "";
      this.successMessage = "";

      if (
        !window.confirm(
          `Potvrditi povrat knjige "${this.getBookTitle(loan.knjigaId)}"?`
        )
      ) {
        return;
      }

      this.isReturningBook = true;

      try {
        await this.$http.post(`/posudbe/${loan.id}/vrati`);
        this.successMessage = "Knjiga je uspjesno vracena.";
        await Promise.all([this.fetchActiveLoans(), this.fetchLoanHistory()]);
      } catch {
        this.errorMessage = "Nije moguce evidentirati povrat knjige.";
      } finally {
        this.isReturningBook = false;
      }
    },
    getBookRoute(book) {
      return book && book.id
        ? `/knjiznicar/books/${book.id}`
        : "/knjiznicar/books";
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
    this.loadStudentCard();
  },
  watch: {
    studentId() {
      this.loadStudentCard();
    },
  },
};
</script>
