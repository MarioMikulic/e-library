<template>
  <div>
    <h3>Knjige</h3>

    <p v-if="errorMessage">{{ errorMessage }}</p>

    <form @submit.prevent="searchBooks">
      <input
        v-model.trim="searchTerm"
        placeholder="Pretrazi po naslovu ili autoru"
      />
      <button type="submit">Pretrazi</button>
      <button v-if="searchTerm" type="button" @click="clearSearch">
        Ocisti
      </button>
    </form>

    <p v-if="isLoading">Ucitavanje knjiga...</p>

    <table v-else-if="books.length">
      <thead>
        <tr>
          <th>Naslov</th>
          <th>Autor</th>
          <th>Godina izdanja</th>
          <th>Zanr</th>
          <th>Dostupno kopija</th>
          <th>Akcije</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="book in books" :key="book.id">
          <td>{{ book.naslov }}</td>
          <td>{{ book.autor }}</td>
          <td>{{ book.godinaIzdanja }}</td>
          <td>{{ getGenreName(book.zanrId) }}</td>
          <td>{{ book.dostupnoKopija }}</td>
          <td>
            <router-link :to="`/student/books/${book.id}`">
              Pregled
            </router-link>
          </td>
        </tr>
      </tbody>
    </table>

    <p v-else>Trenutno nema knjiga.</p>
  </div>
</template>

<script>
export default {
  name: "StudentBooks",
  data() {
    return {
      books: [],
      searchTerm: "",
      isLoading: false,
      errorMessage: "",
    };
  },
  methods: {
    async fetchBooks() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        const { data } = await this.$http.get("/knjige");
        this.books = data;
      } catch {
        this.errorMessage = "Nije moguce dohvatiti knjige.";
      } finally {
        this.isLoading = false;
      }
    },
    async searchBooks() {
      this.isLoading = true;
      this.errorMessage = "";

      try {
        if (!this.searchTerm) {
          await this.fetchBooks();
          return;
        }

        const { data } = await this.$http.get("/knjige/pretraga", {
          params: {
            search: this.searchTerm,
          },
        });
        this.books = data;
      } catch {
        this.errorMessage = "Nije moguce pretraziti knjige.";
      } finally {
        this.isLoading = false;
      }
    },
    async clearSearch() {
      this.searchTerm = "";
      await this.fetchBooks();
    },
    getGenreName(genre) {
      return genre && genre.naziv ? genre.naziv : "Bez zanra";
    },
  },
  created() {
    this.fetchBooks();
  },
};
</script>
