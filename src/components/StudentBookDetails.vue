<template>
  <div class="content-stack">
    <header class="page-header">
      <h3>{{ book ? book.naslov : "Kartica knjige" }}</h3>
      <p v-if="book">{{ book.autor }}</p>
    </header>

    <nav class="page-actions" aria-label="Navigacija kartice knjige">
      <router-link class="action-link" to="/student/books">
        Natrag na knjige
      </router-link>
      <router-link class="action-link" to="/student">
        Studentski dashboard
      </router-link>
    </nav>

    <p v-if="isLoading" class="message-loading">Učitavanje knjige...</p>
    <p v-if="errorMessage" class="message message-error">{{ errorMessage }}</p>
    <p v-if="successMessage" class="message message-success">
      {{ successMessage }}
    </p>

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

      <div class="form-actions">
        <button
          v-if="book.dostupnoKopija > 0"
          type="button"
          :disabled="isReserving"
          @click="reserveBook"
        >
          Rezerviraj knjigu
        </button>
        <p v-else class="message message-error">
          Knjiga trenutno nije dostupna za rezervaciju.
        </p>
      </div>
    </section>
  </div>
</template>

<script>
export default {
  name: "StudentBookDetails",
  data() {
    return {
      book: null,
      isLoading: false,
      isReserving: false,
      errorMessage: "",
      successMessage: "",
    };
  },
  computed: {
    bookId() {
      return this.$route.params.id;
    },
    currentUserId() {
      return this.$store.state.user && this.$store.state.user.id;
    },
  },
  methods: {
    async fetchBook() {
      this.isLoading = true;
      this.errorMessage = "";
      this.book = null;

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
        this.isLoading = false;
      }
    },
    async reserveBook() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.currentUserId) {
        this.errorMessage =
          "Nije moguće odrediti trenutno prijavljenog korisnika.";
        return;
      }

      if (!window.confirm(`Rezervirati knjigu "${this.book.naslov}"?`)) {
        return;
      }

      this.isReserving = true;

      try {
        await this.$http.post(
          `/rezervacije/rezerviraj/korisnik/${this.currentUserId}/knjiga/${this.bookId}`
        );
        this.successMessage = "Rezervacija je uspješno izvršena.";
        await this.fetchBook();
      } catch {
        this.errorMessage =
          "Nije moguće rezervirati knjigu. Provjerite dostupnost ili postojeću aktivnu rezervaciju.";
      } finally {
        this.isReserving = false;
      }
    },
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez žanra";
    },
  },
  created() {
    this.fetchBook();
  },
  watch: {
    bookId() {
      this.fetchBook();
    },
  },
};
</script>
