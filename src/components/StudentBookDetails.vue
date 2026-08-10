<template>
  <div>
    <h3>Kartica knjige</h3>

    <nav>
      <router-link to="/student/books">Natrag na knjige</router-link>
      <router-link to="/student">Student dashboard</router-link>
    </nav>

    <p v-if="isLoading">Ucitavanje knjige...</p>
    <p v-if="errorMessage">{{ errorMessage }}</p>
    <p v-if="successMessage">{{ successMessage }}</p>

    <section v-if="book">
      <p><strong>Naslov:</strong> {{ book.naslov }}</p>
      <p><strong>Autor:</strong> {{ book.autor }}</p>
      <p><strong>Godina izdanja:</strong> {{ book.godinaIzdanja }}</p>
      <p><strong>Zanr:</strong> {{ getGenreName(book.zanrId) }}</p>
      <p><strong>Dostupno kopija:</strong> {{ book.dostupnoKopija }}</p>

      <button
        v-if="book.dostupnoKopija > 0"
        type="button"
        :disabled="isReserving"
        @click="reserveBook"
      >
        Rezerviraj knjigu
      </button>
      <p v-else>Knjiga trenutno nije dostupna za rezervaciju.</p>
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
          this.errorMessage = "Knjiga nije pronadjena.";
          return;
        }

        this.book = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti podatke o knjizi.";
      } finally {
        this.isLoading = false;
      }
    },
    async reserveBook() {
      this.errorMessage = "";
      this.successMessage = "";

      if (!this.currentUserId) {
        this.errorMessage =
          "Nije moguce odrediti trenutno prijavljenog korisnika.";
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
        this.successMessage = "Rezervacija je uspjesno izvrsena.";
        await this.fetchBook();
      } catch {
        this.errorMessage =
          "Nije moguce rezervirati knjigu. Provjerite dostupnost ili postojecu aktivnu rezervaciju.";
      } finally {
        this.isReserving = false;
      }
    },
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez zanra";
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
