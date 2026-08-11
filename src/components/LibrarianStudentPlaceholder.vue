<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>Kartica studenta</h3>
      <p v-if="student">{{ student.korisnickoIme }}</p>
    </header>

    <nav class="page-actions" aria-label="Navigacija kartice studenta">
      <router-link class="action-link" to="/knjiznicar/students">
        Natrag na studente
      </router-link>
      <router-link class="action-link" to="/knjiznicar">
        Knjižničarski dashboard
      </router-link>
    </nav>

    <p v-if="isLoadingStudent" class="message-loading">
      Učitavanje studenta...
    </p>
    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

    <section v-if="student" class="detail-card">
      <div class="panel-header">
        <div>
          <h3>{{ student.korisnickoIme }}</h3>
          <p>Korisnička kartica i pregled aktivnosti.</p>
        </div>
        <span class="badge">{{ displayRole(student.razinaOvlasti) }}</span>
      </div>

      <p v-if="!isStudent" class="message message-error">
        Odabrani korisnik nije student i ova kartica nije dostupna za njega.
      </p>
    </section>

    <template v-if="student && isStudent">
      <section class="list-section">
        <div class="panel-header">
          <div>
            <h4>Aktivne rezervacije</h4>
            <p>Rezervacije koje čekaju fizičko preuzimanje.</p>
          </div>
        </div>

        <p v-if="isLoadingReservations" class="message-loading">
          Učitavanje aktivnih rezervacija...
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
                <p>
                  Datum preuzimanja:
                  {{
                    formatDate(reservation.datumPreuzimanja) || "Nije preuzeta"
                  }}
                </p>
              </div>
              <span class="badge badge-warning">Rezervirano</span>
            </div>
            <div class="form-actions">
              <button
                v-if="!reservation.datumPreuzimanja"
                type="button"
                :disabled="isConfirmingPickup"
                @click="confirmPickup(reservation)"
              >
                Potvrdi preuzimanje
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
            <p>Knjige koje su trenutno zadužene kod studenta.</p>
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
                <p v-if="loan.datumVracanja">
                  Datum vraćanja: {{ formatDate(loan.datumVracanja) }}
                </p>
              </div>
              <span class="badge">Posuđeno</span>
            </div>
            <div class="form-actions">
              <button
                type="button"
                :disabled="isReturningBook"
                @click="returnBook(loan)"
              >
                Vrati knjigu
              </button>
            </div>
          </li>
        </ul>
        <p v-else class="message-empty">Nema aktivnih posudbi.</p>
      </section>

      <section class="list-section">
        <div class="panel-header">
          <div>
            <h4>Povijest posudbi</h4>
            <p>Knjige koje je student ranije posuđivao.</p>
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
          this.errorMessage = "Student nije pronađen.";
          return;
        }

        this.student = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti podatke o studentu.";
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
        this.errorMessage = "Nije moguće dohvatiti aktivne rezervacije.";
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
        this.errorMessage = "Nije moguće dohvatiti aktivne posudbe.";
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
        this.errorMessage = "Nije moguće dohvatiti povijest posudbi.";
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
        this.successMessage = "Preuzimanje je uspješno potvrđeno.";
        await Promise.all([
          this.fetchActiveReservations(),
          this.fetchActiveLoans(),
        ]);
      } catch {
        this.errorMessage = "Nije moguće potvrditi preuzimanje rezervacije.";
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
        this.successMessage = "Knjiga je uspješno vraćena.";
        await Promise.all([this.fetchActiveLoans(), this.fetchLoanHistory()]);
      } catch {
        this.errorMessage = "Nije moguće evidentirati povrat knjige.";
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
    displayRole(role) {
      if (role === "Knjiznicar") {
        return "Knjižničar";
      }

      return role;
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
