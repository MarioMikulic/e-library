<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>{{ book ? book.naslov : "Kartica knjige" }}</h3>
      <p v-if="book">{{ book.autor }}</p>
    </header>

    <nav class="page-actions" aria-label="Navigacija kartice knjige">
      <router-link class="action-link" to="/knjiznicar/books">
        Natrag na knjige
      </router-link>
      <router-link class="action-link" to="/knjiznicar">
        Knjižničarski dashboard
      </router-link>
    </nav>

    <p v-if="isLoadingBook" class="message-loading">Učitavanje knjige...</p>
    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>

    <section v-if="book" class="detail-card">
      <div class="panel-header">
        <div>
          <h3>{{ book.naslov }}</h3>
          <p>{{ book.autor }}</p>
        </div>
        <span
          class="badge"
          :class="book.dostupnoKopija > 0 ? 'badge-success' : 'badge-danger'"
        >
          {{ book.dostupnoKopija > 0 ? "Dostupno" : "Nedostupno" }}
        </span>
      </div>

      <div class="metadata-grid">
        <div class="metadata-item">
          <span>Godina izdanja</span>
          <strong>{{ book.godinaIzdanja }}</strong>
        </div>
        <div class="metadata-item">
          <span>Žanr</span>
          <strong>{{ getGenreName(book.zanrId) }}</strong>
        </div>
        <div class="metadata-item">
          <span>Dostupno kopija</span>
          <strong>{{ book.dostupnoKopija }}</strong>
        </div>
      </div>
    </section>

    <section v-if="book" class="list-section">
      <div class="panel-header">
        <div>
          <h4>Povijest posudbi knjige</h4>
          <p>Tko je posuđivao knjigu i koliko dugo ju je zadržao.</p>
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
              <p>
                Student:
                <router-link
                  v-if="historyItem.korisnikId && historyItem.korisnikId.id"
                  :to="`/knjiznicar/students/${historyItem.korisnikId.id}`"
                >
                  {{ getStudentUsername(historyItem.korisnikId) }}
                </router-link>
                <span v-else>{{
                  getStudentUsername(historyItem.korisnikId)
                }}</span>
              </p>
              <p>Datum posudbe: {{ formatDate(historyItem.datumPosudbe) }}</p>
              <p>Datum vraćanja: {{ formatDate(historyItem.datumVracanja) }}</p>
              <p>Trajanje: {{ getLoanDuration(historyItem) }}</p>
            </div>
            <span class="badge badge-success">Vraćeno</span>
          </div>
        </li>
      </ul>
      <p v-else class="message-empty">Nema prethodnih posudbi.</p>
    </section>
  </div>
</template>

<script>
export default {
  name: "LibrarianBookDetails",
  data() {
    return {
      book: null,
      loanHistory: [],
      isLoadingBook: false,
      isLoadingHistory: false,
      errorMessage: "",
    };
  },
  computed: {
    bookId() {
      return this.$route.params.id;
    },
  },
  methods: {
    async loadBookDetails() {
      await this.fetchBook();

      if (this.book) {
        await this.fetchLoanHistory();
      }
    },
    async fetchBook() {
      this.isLoadingBook = true;
      this.errorMessage = "";
      this.book = null;
      this.loanHistory = [];

      try {
        const { data } = await this.$http.get(`/knjige/${this.bookId}`);
        if (!data) {
          this.errorMessage = "Knjiga nije pronađena.";
          return;
        }

        this.book = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti podatke o knjizi.";
      } finally {
        this.isLoadingBook = false;
      }
    },
    async fetchLoanHistory() {
      this.isLoadingHistory = true;

      try {
        const { data } = await this.$http.get(
          `/povijestPosudbi/knjiga/${this.bookId}`
        );
        this.loanHistory = data;
      } catch {
        this.errorMessage = "Nije moguće dohvatiti povijest posudbi knjige.";
      } finally {
        this.isLoadingHistory = false;
      }
    },
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez žanra";
    },
    getStudentUsername(user) {
      return user && user.korisnickoIme
        ? user.korisnickoIme
        : "Nepoznat student";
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
    this.loadBookDetails();
  },
  watch: {
    bookId() {
      this.loadBookDetails();
    },
  },
};
</script>
