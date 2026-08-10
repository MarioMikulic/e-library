<template>
  <div>
    <h3>Kartica knjige</h3>

    <nav>
      <router-link to="/knjiznicar/books">Natrag na knjige</router-link>
      <router-link to="/knjiznicar">Knjiznicarski dashboard</router-link>
    </nav>

    <p v-if="isLoadingBook">Ucitavanje knjige...</p>
    <p v-if="errorMessage">{{ errorMessage }}</p>

    <section v-if="book">
      <p><strong>Naslov:</strong> {{ book.naslov }}</p>
      <p><strong>Autor:</strong> {{ book.autor }}</p>
      <p><strong>Godina izdanja:</strong> {{ book.godinaIzdanja }}</p>
      <p><strong>Zanr:</strong> {{ getGenreName(book.zanrId) }}</p>
      <p><strong>Dostupno kopija:</strong> {{ book.dostupnoKopija }}</p>
    </section>

    <section v-if="book">
      <h4>Povijest posudbi knjige</h4>
      <p v-if="isLoadingHistory">Ucitavanje povijesti posudbi...</p>
      <ul v-else-if="loanHistory.length">
        <li v-for="historyItem in loanHistory" :key="historyItem.id">
          <p>
            Student:
            <router-link
              v-if="historyItem.korisnikId && historyItem.korisnikId.id"
              :to="`/knjiznicar/students/${historyItem.korisnikId.id}`"
            >
              {{ getStudentUsername(historyItem.korisnikId) }}
            </router-link>
            <span v-else>{{ getStudentUsername(historyItem.korisnikId) }}</span>
          </p>
          <p>Datum posudbe: {{ formatDate(historyItem.datumPosudbe) }}</p>
          <p>Datum vracanja: {{ formatDate(historyItem.datumVracanja) }}</p>
          <p>Trajanje: {{ getLoanDuration(historyItem) }}</p>
        </li>
      </ul>
      <p v-else>Nema prethodnih posudbi.</p>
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
          this.errorMessage = "Knjiga nije pronadjena.";
          return;
        }

        this.book = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti podatke o knjizi.";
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
        this.errorMessage = "Nije moguce dohvatiti povijest posudbi knjige.";
      } finally {
        this.isLoadingHistory = false;
      }
    },
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez zanra";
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
